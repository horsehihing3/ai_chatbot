<template>
  <div class="main-view">
    <!-- 페이지 헤더 -->
    <header class="page-header">
      <h1 class="page-title">AI 분양상담 대시보드</h1>
      <div class="header-actions">
        <div class="complex-select">
          <div 
            class="select-trigger" 
            :class="{ open: isDropdownOpen }"
            @click="toggleDropdown"
          >
            <span>{{ selectedComplex?.name || '단지 선택' }}</span>
            <span>{{ isDropdownOpen ? '▲' : '▼' }}</span>
          </div>
          <div v-if="isDropdownOpen" class="select-dropdown">
            <div 
              v-for="complex in complexes" 
              :key="complex.id"
              class="select-option"
              :class="{ selected: selectedComplex?.id === complex.id }"
              @click="selectComplex(complex)"
            >
              {{ complex.name }}
            </div>
          </div>
        </div>
      </div>
    </header>

    <!-- 통계 카드 -->
    <div class="dashboard-grid">
      <div class="stat-card">
        <div class="stat-card-header">
          <div class="stat-icon primary">🏠</div>
          <span class="stat-change up">▲ 12%</span>
        </div>
        <div class="stat-value">{{ summary.totalComplexes || 5 }}</div>
        <div class="stat-label">분양 단지 수</div>
      </div>
      
      <div class="stat-card">
        <div class="stat-card-header">
          <div class="stat-icon secondary">💬</div>
          <span class="stat-change up">▲ 24%</span>
        </div>
        <div class="stat-value">{{ summary.totalConsultations || 258 }}</div>
        <div class="stat-label">총 상담 건수</div>
      </div>
      
      <div class="stat-card">
        <div class="stat-card-header">
          <div class="stat-icon warning">📝</div>
          <span class="stat-change up">▲ 8%</span>
        </div>
        <div class="stat-value">{{ summary.totalSubscriptions || 690 }}</div>
        <div class="stat-label">청약 신청</div>
      </div>
      
      <div class="stat-card">
        <div class="stat-card-header">
          <div class="stat-icon info">✅</div>
          <span class="stat-change up">▲ 15%</span>
        </div>
        <div class="stat-value">{{ summary.totalContracts || 188 }}</div>
        <div class="stat-label">계약 완료</div>
      </div>
    </div>

    <!-- 채팅 영역 -->
    <div class="chat-container">
      <ChatInterface 
        :sessionId="sessionId"
        :complexId="selectedComplex?.id"
        @send-message="handleSendMessage"
      />
      <QuestionTemplates 
        :templates="templates"
        @select-question="handleSelectQuestion"
      />
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { chatApi, dashboardApi, templateApi } from '../services/api.js'
import ChatInterface from '../components/ChatInterface.vue'
import QuestionTemplates from '../components/QuestionTemplates.vue'

export default {
  name: 'MainView',
  components: {
    ChatInterface,
    QuestionTemplates
  },
  setup() {
    const sessionId = ref('')
    const complexes = ref([])
    const selectedComplex = ref(null)
    const summary = ref({})
    const templates = ref([])
    const isDropdownOpen = ref(false)

    // 초기 데이터 로드
    const loadInitialData = async () => {
      try {
        // 세션 생성
        const sessionRes = await chatApi.createSession()
        sessionId.value = sessionRes.data.sessionId

        // 단지 목록 로드
        const complexRes = await dashboardApi.getComplexes()
        complexes.value = complexRes.data

        // 사용자 담당 현장 자동 선택
        const userStr = localStorage.getItem('user')
        const user = userStr ? JSON.parse(userStr) : null

        if (complexes.value.length > 0) {
          if (user && user.complexId) {
            const assignedComplex = complexes.value.find(c => c.id === user.complexId)
            selectedComplex.value = assignedComplex || complexes.value[0]
          } else {
            selectedComplex.value = complexes.value[0]
          }
        }

        // 요약 통계 로드
        const summaryRes = await dashboardApi.getSummary()
        summary.value = summaryRes.data

        // 추천 질문 템플릿 로드
        const templateRes = await templateApi.getAll()
        templates.value = templateRes.data
      } catch (error) {
        console.error('데이터 로드 오류:', error)
      }
    }

    const toggleDropdown = () => {
      isDropdownOpen.value = !isDropdownOpen.value
    }

    const selectComplex = (complex) => {
      selectedComplex.value = complex
      isDropdownOpen.value = false
    }

    const handleSendMessage = (message) => {
      console.log('메시지 전송:', message)
    }

    const handleSelectQuestion = (template) => {
      // ChatInterface 컴포넌트로 전달
      const event = new CustomEvent('fill-question', { detail: template.content })
      window.dispatchEvent(event)
    }

    onMounted(() => {
      loadInitialData()
    })

    return {
      sessionId,
      complexes,
      selectedComplex,
      summary,
      templates,
      isDropdownOpen,
      toggleDropdown,
      selectComplex,
      handleSendMessage,
      handleSelectQuestion
    }
  }
}
</script>

<style scoped>
.main-view {
  display: flex;
  flex-direction: column;
  height: 100%;
}
</style>
