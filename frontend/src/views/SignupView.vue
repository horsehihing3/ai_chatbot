<template>
  <div class="signup-page">
    <div class="signup-container">
      <div class="signup-header">
        <div class="logo-icon">🏢</div>
        <h1>회원가입</h1>
        <p>현대건설 AI 분양상담사 서비스에 가입하세요</p>
      </div>

      <form @submit.prevent="handleSignup" class="signup-form">
        <div class="form-group">
          <label for="userId">아이디</label>
          <input
            type="text"
            id="userId"
            v-model="userId"
            placeholder="아이디를 입력하세요"
            required
          />
        </div>

        <div class="form-group">
          <label for="name">이름</label>
          <input
            type="text"
            id="name"
            v-model="name"
            placeholder="이름을 입력하세요"
            required
          />
        </div>

        <div class="form-group">
          <label for="email">이메일</label>
          <input
            type="email"
            id="email"
            v-model="email"
            placeholder="비밀번호 찾기용 이메일"
            required
          />
        </div>

        <div class="form-group">
          <label for="password">비밀번호</label>
          <input
            type="password"
            id="password"
            v-model="password"
            placeholder="비밀번호를 입력하세요"
            required
          />
        </div>

        <div class="form-group">
          <label for="confirmPassword">비밀번호 확인</label>
          <input
            type="password"
            id="confirmPassword"
            v-model="confirmPassword"
            placeholder="비밀번호를 다시 입력하세요"
            required
          />
        </div>

        <div v-if="errorMessage" class="error-message">
          {{ errorMessage }}
        </div>

        <div v-if="successMessage" class="success-message">
          {{ successMessage }}
        </div>

        <button type="submit" class="btn-signup" :disabled="isLoading">
          {{ isLoading ? '가입 중...' : '회원가입' }}
        </button>
      </form>

      <div class="signup-footer">
        <p>이미 계정이 있으신가요?</p>
        <router-link to="/login" class="btn-login-link">로그인</router-link>
      </div>
    </div>
  </div>
</template>

<script>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { authApi } from '../services/api.js'

export default {
  name: 'SignupView',
  setup() {
    const router = useRouter()
    const userId = ref('')
    const name = ref('')
    const email = ref('')
    const password = ref('')
    const confirmPassword = ref('')
    const errorMessage = ref('')
    const successMessage = ref('')
    const isLoading = ref(false)

    const handleSignup = async () => {
      errorMessage.value = ''
      successMessage.value = ''

      // 유효성 검사
      if (password.value !== confirmPassword.value) {
        errorMessage.value = '비밀번호가 일치하지 않습니다.'
        return
      }

      if (password.value.length < 4) {
        errorMessage.value = '비밀번호는 4자 이상이어야 합니다.'
        return
      }

      isLoading.value = true

      try {
        // 백엔드 API로 회원가입
        await authApi.signup(userId.value, password.value, name.value, email.value)
        successMessage.value = '회원가입이 완료되었습니다!'

        // 2초 후 로그인 페이지로 이동
        setTimeout(() => {
          router.push('/login')
        }, 2000)

      } catch (error) {
        if (error.response && error.response.data && error.response.data.message) {
          errorMessage.value = error.response.data.message
        } else {
          errorMessage.value = '회원가입 중 오류가 발생했습니다.'
        }
      } finally {
        isLoading.value = false
      }
    }

    return {
      userId,
      name,
      email,
      password,
      confirmPassword,
      errorMessage,
      successMessage,
      isLoading,
      handleSignup
    }
  }
}
</script>

<style scoped>
.signup-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1E3A5F 0%, #152B47 100%);
  padding: 20px;
}

.signup-container {
  background: white;
  border-radius: 20px;
  padding: 48px;
  width: 100%;
  max-width: 420px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.signup-header {
  text-align: center;
  margin-bottom: 32px;
}

.logo-icon {
  width: 64px;
  height: 64px;
  background: linear-gradient(135deg, #00A654 0%, #008544 100%);
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
  margin: 0 auto 16px;
}

.signup-header h1 {
  font-size: 24px;
  font-weight: 700;
  color: #1E293B;
  margin-bottom: 8px;
}

.signup-header p {
  font-size: 14px;
  color: #64748B;
}

.signup-form {
  margin-bottom: 24px;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  font-size: 14px;
  font-weight: 500;
  color: #1E293B;
  margin-bottom: 8px;
}

.form-group input {
  width: 100%;
  padding: 14px 16px;
  border: 1px solid #E2E8F0;
  border-radius: 10px;
  font-size: 14px;
  transition: all 0.2s ease;
  box-sizing: border-box;
}

.form-group input:focus {
  border-color: #00A654;
  box-shadow: 0 0 0 3px rgba(0, 166, 84, 0.1);
  outline: none;
}

.error-message {
  background: #FEF2F2;
  color: #DC2626;
  padding: 12px 16px;
  border-radius: 8px;
  font-size: 13px;
  margin-bottom: 16px;
}

.success-message {
  background: #F0FDF4;
  color: #16A34A;
  padding: 12px 16px;
  border-radius: 8px;
  font-size: 13px;
  margin-bottom: 16px;
}

.btn-signup {
  width: 100%;
  padding: 14px;
  background: linear-gradient(135deg, #00A654 0%, #008544 100%);
  color: white;
  border: none;
  border-radius: 10px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s ease;
}

.btn-signup:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(0, 166, 84, 0.3);
}

.btn-signup:disabled {
  background: #94A3B8;
  cursor: not-allowed;
  transform: none;
}

.signup-footer {
  text-align: center;
  padding-top: 24px;
  border-top: 1px solid #E2E8F0;
}

.signup-footer p {
  font-size: 14px;
  color: #64748B;
  margin-bottom: 12px;
}

.btn-login-link {
  color: #00A654;
  font-weight: 600;
  text-decoration: none;
  font-size: 14px;
}

.btn-login-link:hover {
  text-decoration: underline;
}
</style>
