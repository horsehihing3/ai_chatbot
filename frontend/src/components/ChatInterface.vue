<template>
  <div class="chat-main">
    <div class="chat-header">
      <div class="chat-title">
        <span>💬</span>
        AI 분양상담 챗봇
      </div>
      <div class="chat-status">
        <span class="status-dot"></span>
        온라인
      </div>
    </div>

    <div class="chat-messages" ref="messagesContainer">
      <!-- 환영 메시지 -->
      <div v-if="messages.length === 0" class="message ai">
        <div class="message-avatar">🤖</div>
        <div class="message-content">
          <p>안녕하세요! 현대건설 AI 분양상담사입니다. 🏢</p>
          <p style="margin-top: 12px;">분양 관련 궁금하신 점을 물어봐 주세요. 다음과 같은 내용을 도와드릴 수 있습니다:</p>
          <ul style="margin-top: 8px; padding-left: 20px; list-style: disc;">
            <li>청약 자격 및 조건</li>
            <li>계약 절차 안내</li>
            <li>중도금/대출 문의</li>
            <li>단지 시설 안내</li>
            <li>입주 일정 확인</li>
          </ul>
          <p style="margin-top: 12px;">무엇이든 편하게 질문해 주세요!</p>
        </div>
      </div>

      <!-- 대화 메시지 -->
      <template v-for="(msg, index) in messages" :key="index">
        <!-- 사용자 메시지 -->
        <div class="message user">
          <div class="message-avatar">👤</div>
          <div class="message-content">
            {{ msg.userMessage }}
            <div class="message-time">{{ formatTime(msg.createdAt) }}</div>
          </div>
        </div>
        
        <!-- AI 응답 -->
        <div class="message ai">
          <div class="message-avatar">🤖</div>
          <div class="message-content" v-html="formatMessage(msg.aiResponse)">
          </div>
        </div>
      </template>

      <!-- 타이핑 인디케이터 -->
      <div v-if="isLoading" class="message ai">
        <div class="message-avatar">🤖</div>
        <div class="message-content">
          <div class="typing-indicator">
            <span class="typing-dot"></span>
            <span class="typing-dot"></span>
            <span class="typing-dot"></span>
          </div>
        </div>
      </div>
    </div>

    <div class="chat-input-area">
      <div class="chat-input-wrapper">
        <textarea 
          v-model="inputMessage"
          class="chat-input"
          placeholder="메시지를 입력하세요..."
          @keydown.enter.exact.prevent="sendMessage"
          rows="1"
        ></textarea>
        <button 
          class="send-btn" 
          @click="sendMessage"
          :disabled="!inputMessage.trim() || isLoading"
        >
          ➤
        </button>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, nextTick, onMounted, onUnmounted } from 'vue'
import { chatApi } from '../services/api.js'

export default {
  name: 'ChatInterface',
  props: {
    sessionId: {
      type: String,
      required: true
    },
    complexId: {
      type: Number,
      default: null
    }
  },
  emits: ['send-message'],
  setup(props, { emit }) {
    const inputMessage = ref('')
    const messages = ref([])
    const isLoading = ref(false)
    const messagesContainer = ref(null)

    const sendMessage = async () => {
      const message = inputMessage.value.trim()
      if (!message || isLoading.value) return

      inputMessage.value = ''
      isLoading.value = true

      try {
        const response = await chatApi.sendMessage(
          props.sessionId,
          props.complexId,
          message
        )
        
        messages.value.push(response.data)
        emit('send-message', message)
        
        await nextTick()
        scrollToBottom()
      } catch (error) {
        console.error('메시지 전송 오류:', error)
        // 오류 시에도 화면에 표시
        messages.value.push({
          userMessage: message,
          aiResponse: '죄송합니다. 일시적인 오류가 발생했습니다. 잠시 후 다시 시도해 주세요.',
          createdAt: new Date().toISOString()
        })
      } finally {
        isLoading.value = false
      }
    }

    const scrollToBottom = () => {
      if (messagesContainer.value) {
        messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
      }
    }

    const formatTime = (timestamp) => {
      if (!timestamp) return ''
      const date = new Date(timestamp)
      return date.toLocaleTimeString('ko-KR', { 
        hour: '2-digit', 
        minute: '2-digit' 
      })
    }

    const formatMessage = (text) => {
      if (!text) return ''
      // 마크다운 스타일 변환
      return text
        .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
        .replace(/\n/g, '<br>')
    }

    // 추천 질문 선택 이벤트 처리
    const handleFillQuestion = (event) => {
      inputMessage.value = event.detail
    }

    onMounted(() => {
      window.addEventListener('fill-question', handleFillQuestion)
    })

    onUnmounted(() => {
      window.removeEventListener('fill-question', handleFillQuestion)
    })

    return {
      inputMessage,
      messages,
      isLoading,
      messagesContainer,
      sendMessage,
      formatTime,
      formatMessage
    }
  }
}
</script>
