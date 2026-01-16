<template>
  <div class="admin-page">


    <main class="admin-content">
      <header class="admin-header">
        <h1>{{ tabTitle }}</h1>
        <div class="admin-user">
          <span class="admin-badge">{{ getRoleLabel(currentUser?.roleCode) }}</span>
          <span>{{ currentUser?.name || '관리자' }}</span>
        </div>
      </header>

      <!-- 대시보드 탭 -->
      <div v-if="activeTab === 'dashboard'">
        <div class="admin-stats">
          <div class="stat-card">
            <div class="stat-icon users">👥</div>
            <div class="stat-info">
              <div class="stat-value">{{ userCount }}</div>
              <div class="stat-label">등록 회원</div>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon complexes">🏢</div>
            <div class="stat-info">
              <div class="stat-value">{{ roleCount }}</div>
              <div class="stat-label">권한 종류</div>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon chats">💬</div>
            <div class="stat-info">
              <div class="stat-value">258</div>
              <div class="stat-label">총 상담</div>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon today">📅</div>
            <div class="stat-info">
              <div class="stat-value">32</div>
              <div class="stat-label">오늘 상담</div>
            </div>
          </div>
        </div>
      </div>

      <!-- 회원 관리 탭 -->
      <div v-if="activeTab === 'users' || activeTab === 'dashboard'" class="admin-section">
        <h2>등록된 회원 목록</h2>
        <div class="user-table">
          <table>
            <thead>
              <tr>
                <th>아이디</th>
                <th>이름</th>
                <th>권한</th>
                <th>담당 현장</th>
                <th>가입일</th>
                <th v-if="isSuperAdmin">관리</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="user in users" :key="user.userId">
                <td>
                  <router-link :to="`/admin/users/${user.userId}`" class="user-link">
                    {{ user.userId }}
                  </router-link>
                </td>
                <td>{{ user.name }}</td>
                <td>
                  <span class="role-badge" :class="getRoleBadgeClass(user.roleCode)">
                    {{ getRoleLabel(user.roleCode) }}
                  </span>
                </td>
                <td>{{ user.complexId ? `현장 #${user.complexId}` : '-' }}</td>
                <td>{{ formatDate(user.createdAt) }}</td>
                <td v-if="isSuperAdmin">
                  <div class="dropdown-container">
                    <button 
                      class="settings-btn" 
                      style="border: 2px solid red; z-index: 99999;"
                      onclick="alert('Native Click Check!')"
                      @click="toggleDropdown(user.userId)"
                    >
                      ⚙️
                    </button>
                    
                    <div v-if="activeDropdown === user.userId" class="dropdown-menu">
                      <button 
                        class="dropdown-item" 
                        @click="$router.push(`/admin/users/${user.userId}`)"
                      >
                        📝 회원정보수정
                      </button>
                      <button 
                        v-if="user.userId !== 'admin'" 
                        class="dropdown-item" 
                        @click="openRoleModal(user)"
                      >
                        ✏️ 권한변경
                      </button>
                    </div>
                  </div>
                </td>
              </tr>
              <tr v-if="users.length === 0">
                <td :colspan="isSuperAdmin ? 6 : 5" class="empty-message">등록된 회원이 없습니다.</td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>

      <!-- 권한 관리 탭 -->
      <div v-if="activeTab === 'roles'" class="admin-section">
        <div class="section-header">
          <h2>권한 관리</h2>
        </div>
        
        <div class="role-cards">
          <div v-for="role in roles" :key="role.roleCode" class="role-card" :class="getRoleBadgeClass(role.roleCode)">
            <div class="role-card-header">
              <span class="role-icon">{{ getRoleIcon(role.roleCode) }}</span>
              <h3>{{ role.roleName }}</h3>
            </div>
            <div class="role-code">{{ role.roleCode }}</div>
            <p class="role-description">{{ role.description }}</p>
            <div class="role-permissions">
              <div v-if="role.roleCode === 'SUPER_ADMIN'" class="permission-list">
                <span class="permission-item">✅ 모든 메뉴 접근</span>
                <span class="permission-item">✅ 모든 현장 관리</span>
                <span class="permission-item">✅ 회원 권한 변경</span>
                <span class="permission-item">✅ 시스템 설정</span>
              </div>
              <div v-else-if="role.roleCode === 'SITE_ADMIN'" class="permission-list">
                <span class="permission-item">✅ 담당 현장 관리</span>
                <span class="permission-item">✅ 상담 이력 조회</span>
                <span class="permission-item">⛔ 다른 현장 접근 불가</span>
                <span class="permission-item">⛔ 회원 권한 변경 불가</span>
              </div>
              <div v-else class="permission-list">
                <span class="permission-item">✅ AI 챗봇 이용</span>
                <span class="permission-item">✅ 분양 정보 조회</span>
                <span class="permission-item">⛔ 관리자 메뉴 접근 불가</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 단지 관리 탭 -->
      <div v-if="activeTab === 'complexes'" class="admin-section">
        <h2>분양 단지 관리</h2>
        <p class="coming-soon">🚧 개발 예정입니다.</p>
      </div>

      <!-- 상담 이력 탭 -->
      <div v-if="activeTab === 'history'" class="admin-section">
        <h2>상담 이력</h2>
        <p class="coming-soon">🚧 개발 예정입니다.</p>
      </div>
    </main>

    <!-- 권한 변경 모달 -->
    <div v-if="showRoleModal" class="modal-overlay" @click.self="closeRoleModal">
      <div class="modal-content">
        <div class="modal-header">
          <h3>권한 변경</h3>
          <button class="modal-close" @click="closeRoleModal">✕</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>회원 아이디</label>
            <input type="text" :value="selectedUser?.userId" disabled />
          </div>
          <div class="form-group">
            <label>회원 이름</label>
            <input type="text" :value="selectedUser?.name" disabled />
          </div>
          <div class="form-group">
            <label>권한 선택</label>
            <select v-model="newRoleCode">
              <option v-for="role in roles" :key="role.roleCode" :value="role.roleCode">
                {{ role.roleName }} ({{ role.roleCode }})
              </option>
            </select>
          </div>
          <div class="form-group" v-if="newRoleCode === 'SITE_ADMIN'">
            <label>담당 현장</label>
            <select v-model="newComplexId">
              <option :value="null">선택 안함</option>
              <option :value="1">힐스테이트 도곡 (#1)</option>
              <option :value="2">힐스테이트 판교 (#2)</option>
              <option :value="3">힐스테이트 청라 (#3)</option>
              <option :value="4">힐스테이트 동탄 (#4)</option>
              <option :value="5">힐스테이트 부산센트럴 (#5)</option>
            </select>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn-cancel" @click="closeRoleModal">취소</button>
          <button class="btn-save" @click="saveRoleChange" :disabled="saving">{{ saving ? '저장 중...' : '저장' }}</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { authApi, roleApi } from '../services/api.js'

export default {
  name: 'AdminView',
  props: {
    defaultTab: {
      type: String,
      default: 'dashboard'
    }
  },
  setup(props) {
    const router = useRouter()
    const users = ref([])
    const roles = ref([])
    const currentUser = ref(null)
    const activeTab = ref(props.defaultTab)
    
    // Props 변경 감지
    watch(() => props.defaultTab, (newTab) => {
      activeTab.value = newTab
    })
    
    const activeDropdown = ref(null) // 드롭다운 상태 관리
    
    // 권한 변경 모달 관련
    const showRoleModal = ref(false)
    const selectedUser = ref(null)
    const newRoleCode = ref('')
    const newComplexId = ref(null)
    const saving = ref(false)

    const userCount = computed(() => users.value.length)
    const roleCount = computed(() => roles.value.length)
    const isSuperAdmin = computed(() => currentUser.value?.roleCode === 'SUPER_ADMIN')

    const tabTitle = computed(() => {
      const titles = {
        dashboard: '관리자 대시보드',
        users: '회원 관리',
        roles: '권한 관리',
        complexes: '단지 관리',
        history: '상담 이력'
      }
      return titles[activeTab.value] || '관리자 대시보드'
    })

    const loadUsers = async () => {
      try {
        const response = await authApi.getAllUsers()
        users.value = response.data
      } catch (error) {
        console.error('회원 목록 로드 오류:', error)
      }
    }

    const loadRoles = async () => {
      try {
        const response = await roleApi.getAllRoles()
        roles.value = response.data
      } catch (error) {
        console.error('권한 목록 로드 오류:', error)
      }
    }

    const loadCurrentUser = () => {
      const user = localStorage.getItem('user')
      if (user) {
        currentUser.value = JSON.parse(user)
      }
    }

    const handleLogout = () => {
      localStorage.removeItem('user')
      router.push('/login')
    }

    const formatDate = (dateString) => {
      if (!dateString) return '-'
      const date = new Date(dateString)
      return date.toLocaleDateString('ko-KR')
    }

    const getRoleLabel = (roleCode) => {
      const labels = {
        'SUPER_ADMIN': '슈퍼관리자',
        'SITE_ADMIN': '현장관리자',
        'USER': '일반회원'
      }
      return labels[roleCode] || roleCode
    }

    const getRoleBadgeClass = (roleCode) => {
      const classes = {
        'SUPER_ADMIN': 'super-admin',
        'SITE_ADMIN': 'site-admin',
        'USER': 'user'
      }
      return classes[roleCode] || 'user'
    }

    const getRoleIcon = (roleCode) => {
      const icons = {
        'SUPER_ADMIN': '👑',
        'SITE_ADMIN': '🏗️',
        'USER': '👤'
      }
      return icons[roleCode] || '👤'
    }

    // 권한 변경 모달 열기
    const openRoleModal = (user) => {
      selectedUser.value = user
      newRoleCode.value = user.roleCode
      newComplexId.value = user.complexId
      showRoleModal.value = true
    }

    // 권한 변경 모달 닫기
    const closeRoleModal = () => {
      showRoleModal.value = false
      selectedUser.value = null
      newRoleCode.value = ''
      newComplexId.value = null
    }

    // 권한 변경 저장
    const saveRoleChange = async () => {
      if (!selectedUser.value) return
      
      saving.value = true
      try {
        await authApi.updateUserRole(
          selectedUser.value.userId, 
          newRoleCode.value, 
          newRoleCode.value === 'SITE_ADMIN' ? newComplexId.value : null
        )
        await loadUsers() // 목록 새로고침
        closeRoleModal()
        alert('권한이 변경되었습니다.')
      } catch (error) {
        console.error('권한 변경 오류:', error)
        alert(error.response?.data?.message || '권한 변경 중 오류가 발생했습니다.')
      } finally {
        saving.value = false
      }
    }

    // 드롭다운 토글
    const toggleDropdown = (userId) => {
      console.log('Toggle Dropdown Clicked:', userId)
      console.log('Current Active:', activeDropdown.value)
      if (activeDropdown.value === userId) {
        activeDropdown.value = null
      } else {
        activeDropdown.value = userId
      }
      console.log('New Active:', activeDropdown.value)
    }

    // 외부 클릭 시 드롭다운 닫기 (선택적)
    onMounted(() => {
      document.addEventListener('click', (e) => {
        if (!e.target.closest('.dropdown-container')) {
          activeDropdown.value = null
        }
      })
      loadCurrentUser()
      loadUsers()
      loadRoles()
    })

    return {
      users,
      roles,
      currentUser,
      activeTab,
      activeDropdown,
      toggleDropdown,
      userCount,
      roleCount,
      tabTitle,
      isSuperAdmin,
      showRoleModal,
      selectedUser,
      newRoleCode,
      newComplexId,
      saving,
      handleLogout,
      formatDate,
      getRoleLabel,
      getRoleBadgeClass,
      getRoleIcon,
      openRoleModal,
      closeRoleModal,
      saveRoleChange
    }
  }
}
</script>

<style scoped>
.admin-page {
  display: flex;
  min-height: 100vh;
  background: #F8FAFC;
}



.admin-content {
  flex: 1;
  padding: 24px;
  /* margin-left removed */
}

.admin-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.admin-header h1 {
  font-size: 24px;
  font-weight: 700;
  color: #1E293B;
}

.admin-user {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 14px;
  color: #64748B;
}

.admin-badge {
  background: #FFA726;
  color: white;
  padding: 4px 10px;
  border-radius: 20px;
  font-size: 11px;
  font-weight: 600;
}

.admin-stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.stat-card {
  background: white;
  border-radius: 16px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.stat-icon.users { background: #EEF2FF; }
.stat-icon.complexes { background: #F0FDF4; }
.stat-icon.chats { background: #FEF3C7; }
.stat-icon.today { background: #FCE7F3; }

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #1E293B;
}

.stat-label {
  font-size: 13px;
  color: #64748B;
}

.admin-section {
  background: white;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  margin-bottom: 24px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.admin-section h2 {
  font-size: 18px;
  font-weight: 600;
  color: #1E293B;
  margin-bottom: 20px;
}

.section-header h2 {
  margin-bottom: 0;
}

.user-table {
  overflow: visible; /* 드롭다운 잘림 방지 */
}

.user-table table {
  width: 100%;
  border-collapse: collapse;
}

.user-table th,
.user-table td {
  padding: 14px 16px;
  text-align: left;
  border-bottom: 1px solid #E2E8F0;
  font-size: 14px;
}

.user-table th {
  font-weight: 600;
  color: #64748B;
  background: #F8FAFC;
}

.user-table td {
  color: #1E293B;
}

.role-badge {
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
}

.role-badge.super-admin {
  background: #FEF3C7;
  color: #D97706;
}

.role-badge.site-admin {
  background: #DBEAFE;
  color: #2563EB;
}

.role-badge.user {
  background: #E0F2FE;
  color: #0284C7;
}

.empty-message {
  text-align: center;
  color: #94A3B8;
  padding: 32px !important;
}

/* 권한 관리 카드 */
.role-cards {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.role-card {
  background: white;
  border-radius: 16px;
  padding: 24px;
  border: 2px solid #E2E8F0;
  transition: all 0.3s;
}

.role-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
}

.role-card.super-admin {
  border-color: #FFA726;
  background: linear-gradient(135deg, #FFFBEB 0%, #FEF3C7 100%);
}

.role-card.site-admin {
  border-color: #3B82F6;
  background: linear-gradient(135deg, #EFF6FF 0%, #DBEAFE 100%);
}

.role-card.user {
  border-color: #10B981;
  background: linear-gradient(135deg, #ECFDF5 0%, #D1FAE5 100%);
}

.role-card-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.role-icon {
  font-size: 32px;
}

.role-card h3 {
  font-size: 18px;
  font-weight: 700;
  color: #1E293B;
}

.role-code {
  font-size: 12px;
  color: #64748B;
  font-family: monospace;
  background: rgba(0, 0, 0, 0.05);
  padding: 4px 8px;
  border-radius: 4px;
  display: inline-block;
  margin-bottom: 12px;
}

.role-description {
  font-size: 14px;
  color: #475569;
  margin-bottom: 16px;
  line-height: 1.5;
}

.permission-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.permission-item {
  font-size: 13px;
  color: #334155;
}

.coming-soon {
  text-align: center;
  color: #94A3B8;
  padding: 48px;
  font-size: 16px;
}

/* 편집 버튼 */
.edit-btn {
  padding: 6px 12px;
  background: #3B82F6;
  color: white;
  border: none;
  border-radius: 6px;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s;
}

.edit-btn:hover {
  background: #2563EB;
}

.info-btn {
  background: #10B981;
}

.info-btn:hover {
  background: #059669;
}

/* 드롭다운 스타일 */
.dropdown-container {
  position: relative;
  display: inline-block;
}

.settings-btn {
  background: none;
  border: 1px solid #E2E8F0;
  border-radius: 8px;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  font-size: 16px;
  transition: all 0.2s;
  position: relative;
  z-index: 10;
}

.settings-btn:hover {
  background: #F1F5F9;
  transform: rotate(45deg);
}

.dropdown-menu {
  position: absolute;
  top: 100%;
  right: 0;
  margin-top: 8px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 10px 25px rgba(0,0,0,0.1);
  border: 1px solid #E2E8F0;
  width: 160px;
  z-index: 9999;
  overflow: hidden;
  animation: dropdownFade 0.2s ease-out;
}

@keyframes dropdownFade {
  from { opacity: 0; transform: translateY(-10px); }
  to { opacity: 1; transform: translateY(0); }
}

.dropdown-item {
  width: 100%;
  padding: 12px 16px;
  text-align: left;
  background: none;
  border: none;
  font-size: 14px;
  color: #334155;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 8px;
  transition: all 0.2s;
}

.dropdown-item:hover {
  background: #F8FAFC;
  color: #0F172A;
}

.dropdown-item + .dropdown-item {
  border-top: 1px solid #F1F5F9;
}

.no-edit {
  color: #94A3B8;
}

/* 모달 스타일 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-content {
  background: white;
  border-radius: 16px;
  width: 400px;
  max-width: 90%;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  animation: modalFadeIn 0.2s ease-out;
}

@keyframes modalFadeIn {
  from {
    opacity: 0;
    transform: translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid #E2E8F0;
}

.modal-header h3 {
  font-size: 18px;
  font-weight: 600;
  color: #1E293B;
}

.modal-close {
  width: 32px;
  height: 32px;
  border: none;
  background: #F1F5F9;
  border-radius: 8px;
  cursor: pointer;
  font-size: 16px;
  color: #64748B;
  transition: all 0.2s;
}

.modal-close:hover {
  background: #E2E8F0;
}

.modal-body {
  padding: 24px;
}

.form-group {
  margin-bottom: 16px;
}

.form-group label {
  display: block;
  font-size: 13px;
  font-weight: 500;
  color: #475569;
  margin-bottom: 6px;
}

.form-group input,
.form-group select {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #E2E8F0;
  border-radius: 8px;
  font-size: 14px;
  color: #1E293B;
  transition: all 0.2s;
}

.form-group input:disabled {
  background: #F8FAFC;
  color: #64748B;
}

.form-group select:focus,
.form-group input:focus {
  outline: none;
  border-color: #3B82F6;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 16px 24px;
  border-top: 1px solid #E2E8F0;
}

.btn-cancel {
  padding: 10px 20px;
  background: #F1F5F9;
  color: #64748B;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-cancel:hover {
  background: #E2E8F0;
}

.btn-save {
  padding: 10px 20px;
  background: #3B82F6;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-save:hover {
  background: #2563EB;
}

.btn-save:disabled {
  background: #94A3B8;
  cursor: not-allowed;
}

.user-link {
  color: #3B82F6;
  text-decoration: none;
  font-weight: 500;
  cursor: pointer;
}

.user-link:hover {
  text-decoration: underline;
  color: #2563EB;
}
</style>
