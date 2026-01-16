<template>
  <div class="login-page">
    <div class="login-container">
      <div class="login-header">
        <div class="logo-icon">🏢</div>
        <h1>현대건설 AI 분양상담사</h1>
        <p>로그인하여 서비스를 이용하세요</p>
      </div>

      <form v-if="mode === 'login'" @submit.prevent="handleLogin" class="login-form">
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
          <label for="password">비밀번호</label>
          <input
            type="password"
            id="password"
            v-model="password"
            placeholder="비밀번호를 입력하세요"
            required
          />
        </div>

        <div v-if="errorMessage" class="error-message">
          {{ errorMessage }}
        </div>

        <button type="submit" class="btn-login" :disabled="isLoading">
          {{ isLoading ? '로그인 중...' : '로그인' }}
        </button>

        <div class="password-actions">
          <a @click="mode = 'reset'">비밀번호 초기화</a>
          <a @click="mode = 'change'">비밀번호 변경</a>
        </div>
      </form>

      <!-- 비밀번호 초기화 폼 -->
      <form v-else-if="mode === 'reset'" @submit.prevent="handleResetPassword" class="login-form">
        <h3>비밀번호 초기화</h3>
        <p style="margin-bottom: 20px; font-size: 13px; color: #64748B;">
          가입하신 아이디와 이메일을 입력하시면<br>임시 비밀번호를 발송해 드립니다.
        </p>

        <div class="form-group">
          <label for="resetUserId">아이디</label>
          <input
            type="text"
            id="resetUserId"
            v-model="userId"
            placeholder="아이디를 입력하세요"
            required
          />
        </div>

        <div class="form-group">
          <label for="resetEmail">이메일</label>
          <input
            type="email"
            id="resetEmail"
            v-model="resetEmail"
            placeholder="이메일을 입력하세요"
            required
          />
        </div>

        <div v-if="errorMessage" class="error-message">
          {{ errorMessage }}
        </div>

        <button type="submit" class="btn-login" :disabled="isLoading">
          {{ isLoading ? '전송 중...' : '임시 비밀번호 전송' }}
        </button>
        <button type="button" class="btn-secondary" @click="mode = 'login'">
          취소
        </button>
      </form>

      <!-- 비밀번호 변경 폼 -->
      <form v-else-if="mode === 'change'" @submit.prevent="handleChangePassword" class="login-form">
        <h3>비밀번호 변경</h3>
        
        <div class="form-group">
          <label for="changeUserId">아이디</label>
          <input
            type="text"
            id="changeUserId"
            v-model="userId"
            placeholder="아이디를 입력하세요"
            required
          />
        </div>

        <div class="form-group">
          <label for="oldPassword">현재 비밀번호</label>
          <input
            type="password"
            id="oldPassword"
            v-model="oldPassword"
            placeholder="현재 비밀번호"
            required
          />
        </div>

        <div class="form-group">
          <label for="newPassword">새 비밀번호</label>
          <input
            type="password"
            id="newPassword"
            v-model="newPassword"
            placeholder="새 비밀번호"
            required
          />
        </div>

        <div v-if="errorMessage" class="error-message">
          {{ errorMessage }}
        </div>

        <button type="submit" class="btn-login" :disabled="isLoading">
          {{ isLoading ? '변경 중...' : '비밀번호 변경' }}
        </button>
        <button type="button" class="btn-secondary" @click="mode = 'login'">
          취소
        </button>
      </form>

      <div class="login-footer">
        <p>계정이 없으신가요?</p>
        <router-link to="/signup" class="btn-signup-link">회원가입</router-link>
      </div>
    </div>
  </div>
</template>

<script>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { authApi } from '../services/api.js'

export default {
  name: 'LoginView',
  setup() {
    const router = useRouter()
    const userId = ref('')
    const password = ref('')
    const errorMessage = ref('')
    const isLoading = ref(false)
    const mode = ref('login') // 'login', 'reset', 'change'

    const handleLogin = async () => {
      errorMessage.value = ''
      isLoading.value = true

      try {
        const response = await authApi.login(userId.value, password.value)
        const user = response.data
        
        // 로그인 성공 - 사용자 정보 저장
        localStorage.setItem('user', JSON.stringify(user))
        
        // 모든 사용자 메인으로 이동
        router.push('/')
      } catch (error) {
        if (error.response && error.response.data && error.response.data.message) {
          errorMessage.value = error.response.data.message
        } else {
          errorMessage.value = '로그인 중 오류가 발생했습니다.'
        }
      } finally {
        isLoading.value = false
      }
    }

    // 비밀번호 초기화 관련
    const resetEmail = ref('')
    const handleResetPassword = async () => {
      errorMessage.value = ''
      isLoading.value = true
      try {
        const response = await authApi.resetPassword(userId.value, resetEmail.value)
        alert(response.data.message)
        mode.value = 'login'
      } catch (error) {
        errorMessage.value = error.response?.data?.message || '초기화 실패'
      } finally {
        isLoading.value = false
      }
    }

    // 비밀번호 변경 관련
    const oldPassword = ref('')
    const newPassword = ref('')
    const handleChangePassword = async () => {
      errorMessage.value = ''
      isLoading.value = true
      try {
        const response = await authApi.changePassword(userId.value, oldPassword.value, newPassword.value)
        alert(response.data.message)
        mode.value = 'login'
        // 입력 필드 초기화
        oldPassword.value = ''
        newPassword.value = ''
        password.value = ''
      } catch (error) {
        errorMessage.value = error.response?.data?.message || '변경 실패'
      } finally {
        isLoading.value = false
      }
    }

    return {
      mode,
      userId,
      password,
      resetEmail,
      oldPassword,
      newPassword,
      errorMessage,
      isLoading,
      handleLogin,
      handleResetPassword,
      handleChangePassword
    }
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1E3A5F 0%, #152B47 100%);
  padding: 20px;
}

.login-container {
  background: white;
  border-radius: 20px;
  padding: 48px;
  width: 100%;
  max-width: 420px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.login-header {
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

.login-header h1 {
  font-size: 24px;
  font-weight: 700;
  color: #1E293B;
  margin-bottom: 8px;
}

.login-header p {
  font-size: 14px;
  color: #64748B;
}

.login-form {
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

.form-group input::placeholder {
  color: #94A3B8;
}

.error-message {
  background: #FEF2F2;
  color: #DC2626;
  padding: 12px 16px;
  border-radius: 8px;
  font-size: 13px;
  margin-bottom: 16px;
}

.btn-login {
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

.btn-login:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(0, 166, 84, 0.3);
}

.btn-login:disabled {
  background: #94A3B8;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

.login-footer {
  text-align: center;
  padding-top: 24px;
  border-top: 1px solid #E2E8F0;
}

.login-footer p {
  font-size: 14px;
  color: #64748B;
  margin-bottom: 12px;
}

.btn-signup-link {
  color: #00A654;
  font-weight: 600;
  text-decoration: none;
  font-size: 14px;
}

.btn-signup-link:hover {
  text-decoration: underline;
}
.password-actions {
  display: flex;
  justify-content: space-between;
  margin-top: 16px;
  font-size: 13px;
}

.password-actions a {
  color: #64748B;
  text-decoration: none;
  cursor: pointer;
  transition: color 0.2s;
}

.password-actions a:hover {
  color: #00A654;
}

.btn-secondary {
  width: 100%;
  padding: 14px;
  background: white;
  color: #64748B;
  border: 1px solid #E2E8F0;
  border-radius: 10px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  margin-top: 12px;
  transition: all 0.2s ease;
}

.btn-secondary:hover {
  background: #F8FAFC;
  border-color: #CBD5E1;
}

.success-message {
  background: #F0FDF4;
  color: #16A34A;
  padding: 12px 16px;
  border-radius: 8px;
  font-size: 13px;
  margin-bottom: 16px;
}
</style>
