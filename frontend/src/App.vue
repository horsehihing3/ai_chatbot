<template>
  <div v-if="!isAuthPage" class="app-container">
    <!-- 사이드바 -->
    <aside class="sidebar">
      <div class="sidebar-header">
        <div class="sidebar-logo">
          <div class="logo-icon">🏢</div>
          <div class="logo-text">
            현대건설
            <span>AI 분양상담사</span>
          </div>
        </div>
      </div>
      
        <!-- 일반 메뉴 -->
        <router-link to="/" class="nav-item" :class="{ active: $route.path === '/' }">
          <span class="nav-icon">📊</span>
          <span>대시보드</span>
        </router-link>
        <a href="#" class="nav-item">
          <span class="nav-icon">💬</span>
          <span>상담 이력</span>
        </a>
        <a href="#" class="nav-item">
          <span class="nav-icon">📋</span>
          <span>분양 현황</span>
        </a>

        <!-- 설정 메뉴 (슈퍼관리자 전용) -->
        <div v-if="isSuperAdmin" class="nav-group">
          <div class="nav-item has-submenu" :class="{ active: isSettingsOpen }" @click="toggleSettings">
            <span class="nav-icon">⚙️</span>
            <span>설정</span>
            <span class="arrow" :class="{ open: isSettingsOpen }">▼</span>
          </div>
          <div v-if="isSettingsOpen" class="submenu">
            <router-link to="/admin/users" class="submenu-item" :class="{ active: $route.path === '/admin/users' }">
              👥 회원관리
            </router-link>
            <router-link to="/admin/roles" class="submenu-item" :class="{ active: $route.path === '/admin/roles' }">
              🔐 권한관리
            </router-link>
            <router-link to="/admin/complexes" class="submenu-item" :class="{ active: $route.path === '/admin/complexes' }">
              🏠 단지관리
            </router-link>
          </div>
        </div>
      
      <div class="sidebar-footer">
        <div v-if="currentUser" class="user-info">
          <div class="user-avatar">{{ userInitial }}</div>
          <div class="user-details">
            <div class="user-name">{{ currentUser.name }}</div>
            <div class="user-role">{{ isAdmin ? '관리자' : '일반회원' }}</div>
          </div>
          <button @click="handleLogout" class="logout-btn-small" title="로그아웃">🚪</button>
        </div>
        <router-link v-else to="/login" class="login-btn-sidebar">
          <span>🔐</span> 로그인
        </router-link>
      </div>
    </aside>
    
    <!-- 메인 콘텐츠 -->
    <main class="main-content">
      <!-- 상단 헤더에 로그인 버튼 -->
      <div class="top-bar" v-if="!currentUser">
        <div class="top-bar-spacer"></div>
        <router-link to="/login" class="btn-login-top">
          <span>🔐</span> 로그인
        </router-link>
      </div>
      <router-view />
    </main>
  </div>
  
  <!-- 인증 페이지 (로그인/회원가입) -->
  <router-view v-else />
</template>

<script>
import { ref, computed, watch, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'

export default {
  name: 'App',
  setup() {
    const route = useRoute()
    const router = useRouter()
    const currentUser = ref(null)

    // 인증 페이지 여부 확인
    const isAuthPage = computed(() => {
      return route.path === '/login' || route.path === '/signup'
    })

    // 관리자 여부 확인
    const isAdmin = computed(() => {
      return ['SUPER_ADMIN', 'SITE_ADMIN'].includes(currentUser.value?.roleCode)
    })

    // 사용자 이니셜
    const userInitial = computed(() => {
      if (currentUser.value?.name) {
        return currentUser.value.name.charAt(0)
      }
      return '?'
    })

    // 슈퍼관리자 확인
    const isSuperAdmin = computed(() => {
      return currentUser.value?.roleCode === 'SUPER_ADMIN'
    })

    // 설정 메뉴 토글
    const isSettingsOpen = ref(false)
    const toggleSettings = () => {
      isSettingsOpen.value = !isSettingsOpen.value
    }

    // 사용자 정보 로드
    const loadUser = () => {
      const user = localStorage.getItem('user')
      if (user) {
        currentUser.value = JSON.parse(user)
      } else {
        currentUser.value = null
      }
    }

    // 로그아웃
    const handleLogout = () => {
      localStorage.removeItem('user')
      currentUser.value = null
      router.push('/login')
    }

    // 라우트 변경 시 사용자 정보 다시 로드
    watch(route, () => {
      loadUser()
    })

    onMounted(() => {
      loadUser()
    })

    return {
      currentUser,
      isAuthPage,
      isAdmin,
      isSuperAdmin,
      userInitial,
      handleLogout,
      isSettingsOpen,
      toggleSettings
    }
  }
}
</script>

<style scoped>
.logout-btn-small {
  background: none;
  border: none;
  cursor: pointer;
  font-size: 16px;
  padding: 8px;
  opacity: 0.7;
  transition: opacity 0.2s;
}

.logout-btn-small:hover {
  opacity: 1;
}

.login-btn-sidebar {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  width: 100%;
  padding: 12px;
  background: rgba(255, 255, 255, 0.1);
  color: white;
  border-radius: 8px;
  text-decoration: none;
  font-size: 14px;
  transition: all 0.2s;
}

.login-btn-sidebar:hover {
  background: rgba(255, 255, 255, 0.2);
}

.top-bar {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  margin-bottom: 16px;
}

.top-bar-spacer {
  flex: 1;
}

.btn-login-top {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background: linear-gradient(135deg, #00A654 0%, #008544 100%);
  color: white;
  border-radius: 10px;
  text-decoration: none;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.2s;
}

.btn-login-top:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 166, 84, 0.3);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.user-details {
  flex: 1;
}

.nav-item.has-submenu {
  justify-content: space-between;
  cursor: pointer;
}

.arrow {
  font-size: 10px;
  transition: transform 0.2s;
}

.arrow.open {
  transform: rotate(180deg);
}

.submenu {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 8px;
  margin-top: 4px;
  padding: 8px;
}

.submenu-item {
  display: block;
  padding: 8px 12px;
  color: rgba(255, 255, 255, 0.7);
  font-size: 13px;
  text-decoration: none;
  border-radius: 6px;
  transition: all 0.2s;
  margin-bottom: 2px;
}

.submenu-item:hover {
  color: white;
  background: rgba(255, 255, 255, 0.1);
}

.submenu-item.active {
  color: #FFA726;
  background: rgba(255, 167, 38, 0.1);
  font-weight: 500;
}
</style>
