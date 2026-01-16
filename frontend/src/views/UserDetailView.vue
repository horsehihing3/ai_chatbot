<template>
  <div class="user-detail-page">
    <div class="detail-container">
      <div class="detail-header">
        <h1>회원 정보 수정</h1>
        <p>회원 정보를 수정합니다.</p>
      </div>

      <div v-if="loading" class="loading">
        로딩 중...
      </div>

      <div v-else-if="error" class="error-message">
        {{ error }}
      </div>

      <form v-else @submit.prevent="handleUpdate" class="detail-form">
        <div class="form-group">
          <label>아이디</label>
          <input type="text" :value="user.userId" disabled class="disabled-input" />
        </div>

        <div class="form-group">
          <label for="name">이름</label>
          <input
            type="text"
            id="name"
            v-model="form.name"
            placeholder="이름을 입력하세요"
            required
          />
        </div>

        <div class="form-group">
          <label for="email">이메일</label>
          <input
            type="email"
            id="email"
            v-model="form.email"
            placeholder="이메일을 입력하세요"
            required
          />
        </div>

        <div class="form-group">
          <label for="role">권한</label>
          <select id="role" v-model="form.roleCode" class="form-select">
            <option v-for="role in roles" :key="role.roleCode" :value="role.roleCode">
              {{ role.roleName }} ({{ role.roleCode }})
            </option>
          </select>
        </div>

        <div class="form-group" v-if="form.roleCode === 'SITE_ADMIN'">
          <label for="complex">담당 현장</label>
          <select id="complex" v-model="form.complexId" class="form-select">
            <option :value="null">선택 안함</option>
            <option :value="1">힐스테이트 도곡 (#1)</option>
            <option :value="2">힐스테이트 판교 (#2)</option>
            <option :value="3">힐스테이트 청라 (#3)</option>
            <option :value="4">힐스테이트 동탄 (#4)</option>
            <option :value="5">힐스테이트 부산센트럴 (#5)</option>
          </select>
        </div>

        <div class="form-group">
          <label>가입일</label>
          <input type="text" :value="formatDate(user.createdAt)" disabled class="disabled-input" />
        </div>

        <div class="button-group">
          <button type="button" class="btn-cancel" @click="$router.push('/admin')">취소</button>
          <button type="submit" class="btn-save" :disabled="saving">
            {{ saving ? '저장 중...' : '저장' }}
          </button>
        </div>
      </form>
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { authApi, roleApi } from '../services/api.js'

export default {
  name: 'UserDetailView',
  setup() {
    const route = useRoute()
    const router = useRouter()
    const userId = route.params.userId
    
    const user = ref(null)
    const roles = ref([])
    const form = ref({
      name: '',
      email: '',
      roleCode: '',
      complexId: null
    })
    const loading = ref(true)
    const error = ref('')
    const saving = ref(false)

    const loadRoles = async () => {
      try {
        const response = await roleApi.getAllRoles()
        roles.value = response.data
      } catch (e) {
        console.error('권한 목록 로드 실패:', e)
      }
    }

    const loadUser = async () => {
      try {
        loading.value = true
        const response = await authApi.getUser(userId)
        user.value = response.data
        form.value.name = user.value.name
        form.value.email = user.value.email || ''
        form.value.roleCode = user.value.roleCode
        form.value.complexId = user.value.complexId
      } catch (e) {
        error.value = '회원 정보를 불러오는데 실패했습니다.'
        console.error(e)
      } finally {
        loading.value = false
      }
    }

    const handleUpdate = async () => {
      try {
        saving.value = true
        
        // 1. 기본 정보 수정
        await authApi.updateUserInfo(userId, form.value.name, form.value.email)

        // 2. 권한 정보가 변경되었다면 수정 (슈퍼관리자는 자신의 권한 변경 불가 등의 로직은 백엔드에서 처리)
        if (form.value.roleCode !== user.value.roleCode || form.value.complexId !== user.value.complexId) {
             const complexIdToSend = form.value.roleCode === 'SITE_ADMIN' ? form.value.complexId : null;
             await authApi.updateUserRole(userId, form.value.roleCode, complexIdToSend)
        }

        alert('회원 정보가 수정되었습니다.')
        router.push('/admin')
      } catch (e) {
        alert(e.response?.data?.message || '수정 중 오류가 발생했습니다.')
      } finally {
        saving.value = false
      }
    }
    
    const formatDate = (dateString) => {
        if (!dateString) return '-'
        return new Date(dateString).toLocaleDateString('ko-KR')
    }

    onMounted(async () => {
      await loadRoles()
      await loadUser()
    })

    return {
      user,
      roles,
      form,
      loading,
      error,
      saving,
      handleUpdate,
      formatDate
    }
  }
}
</script>

<style scoped>
.user-detail-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #F8FAFC;
  padding: 20px;
}

.detail-container {
  background: white;
  border-radius: 20px;
  padding: 40px;
  width: 100%;
  max-width: 500px;
  box-shadow: 0 10px 30px rgba(0,0,0,0.05);
}

.detail-header {
  text-align: center;
  margin-bottom: 30px;
}

.detail-header h1 {
  font-size: 24px;
  color: #1E293B;
  margin-bottom: 8px;
}

.detail-header p {
  color: #64748B;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  font-weight: 500;
  margin-bottom: 8px;
  color: #334155;
}

.form-group input,
.form-select {
  width: 100%;
  padding: 12px;
  border: 1px solid #E2E8F0;
  border-radius: 8px;
  font-size: 14px;
  box-sizing: border-box;
}

.form-select {
  background-color: white;
  cursor: pointer;
}

.disabled-input {
  background: #F1F5F9;
  color: #64748B;
}

.button-group {
  display: flex;
  gap: 12px;
  margin-top: 30px;
}

.btn-cancel, .btn-save {
  flex: 1;
  padding: 12px;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  border: none;
}

.btn-cancel {
  background: #E2E8F0;
  color: #475569;
}

.btn-save {
  background: #3B82F6;
  color: white;
}

.btn-save:disabled {
  background: #94A3B8;
  cursor: not-allowed;
}
</style>
