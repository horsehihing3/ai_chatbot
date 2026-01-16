<template>
  <div class="question-panel">
    <div class="panel-header">
      <div class="panel-title">
        <span>💡</span>
        추천 질문
      </div>
    </div>
    
    <div class="panel-body">
      <!-- 카테고리별 그룹화 -->
      <div 
        v-for="(group, category) in groupedTemplates" 
        :key="category"
        class="question-category"
      >
        <div class="category-label">{{ getCategoryLabel(category) }}</div>
        <button 
          v-for="template in group" 
          :key="template.id"
          class="question-btn"
          @click="selectQuestion(template)"
        >
          <span class="question-btn-icon">{{ getCategoryIcon(category) }}</span>
          {{ template.title }}
        </button>
      </div>

      <!-- 템플릿이 없을 때 기본 질문 -->
      <div v-if="Object.keys(groupedTemplates).length === 0" class="question-category">
        <div class="category-label">자주 묻는 질문</div>
        <button 
          v-for="question in defaultQuestions" 
          :key="question.id"
          class="question-btn"
          @click="selectDefaultQuestion(question)"
        >
          <span class="question-btn-icon">{{ question.icon }}</span>
          {{ question.title }}
        </button>
      </div>
    </div>
  </div>
</template>

<script>
import { computed } from 'vue'

export default {
  name: 'QuestionTemplates',
  props: {
    templates: {
      type: Array,
      default: () => []
    }
  },
  emits: ['select-question'],
  setup(props, { emit }) {
    // 기본 질문 목록
    const defaultQuestions = [
      { id: 1, icon: '📋', title: '청약 자격 확인', content: '청약 자격 조건과 필요 서류를 알려주세요.' },
      { id: 2, icon: '📝', title: '계약 절차 안내', content: '분양 계약 절차와 일정을 안내해 주세요.' },
      { id: 3, icon: '💰', title: '중도금/대출 문의', content: '중도금 납부 일정과 대출 조건을 알려주세요.' },
      { id: 4, icon: '🏊', title: '단지 시설 안내', content: '커뮤니티 시설과 편의시설을 안내해 주세요.' },
      { id: 5, icon: '🏠', title: '입주 일정 확인', content: '입주 예정일과 입주 절차를 알려주세요.' },
      { id: 6, icon: '🎁', title: '분양 혜택 문의', content: '현재 진행 중인 분양 혜택과 프로모션을 알려주세요.' }
    ]

    // 카테고리 아이콘 매핑
    const categoryIcons = {
      '청약': '📋',
      '계약': '📝',
      '금융': '💰',
      '시설': '🏊',
      '입주': '🏠',
      '혜택': '🎁'
    }

    // 카테고리 라벨 매핑
    const categoryLabels = {
      '청약': '청약 관련',
      '계약': '계약 관련',
      '금융': '금융/대출',
      '시설': '시설 안내',
      '입주': '입주 관련',
      '혜택': '혜택/프로모션'
    }

    // 템플릿을 카테고리별로 그룹화
    const groupedTemplates = computed(() => {
      return props.templates.reduce((acc, template) => {
        const category = template.category
        if (!acc[category]) {
          acc[category] = []
        }
        acc[category].push(template)
        return acc
      }, {})
    })

    const getCategoryIcon = (category) => {
      return categoryIcons[category] || '❓'
    }

    const getCategoryLabel = (category) => {
      return categoryLabels[category] || category
    }

    const selectQuestion = (template) => {
      emit('select-question', template)
    }

    const selectDefaultQuestion = (question) => {
      emit('select-question', question)
    }

    return {
      defaultQuestions,
      groupedTemplates,
      getCategoryIcon,
      getCategoryLabel,
      selectQuestion,
      selectDefaultQuestion
    }
  }
}
</script>
