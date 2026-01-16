import { createApp } from 'vue'
import { createRouter, createWebHistory } from 'vue-router'
import App from './App.vue'
import './assets/main.css'

// 라우터 설정
const routes = [
    {
        path: '/',
        name: 'Main',
        component: () => import('./views/MainView.vue'),
        meta: { requiresAuth: true }
    },
    {
        path: '/login',
        name: 'Login',
        component: () => import('./views/LoginView.vue')
    },
    {
        path: '/signup',
        name: 'Signup',
        component: () => import('./views/SignupView.vue')
    },
    {
        path: '/admin',
        redirect: '/admin/users'
    },
    {
        path: '/admin/dashboard',
        name: 'AdminDashboard',
        component: () => import('./views/AdminView.vue'),
        props: { defaultTab: 'dashboard' },
        meta: { requiresAuth: true, requiresAdmin: true }
    },
    {
        path: '/admin/users',
        name: 'AdminUsers',
        component: () => import('./views/AdminView.vue'),
        props: { defaultTab: 'users' },
        meta: { requiresAuth: true, requiresAdmin: true }
    },
    {
        path: '/admin/roles',
        name: 'AdminRoles',
        component: () => import('./views/AdminView.vue'),
        props: { defaultTab: 'roles' },
        meta: { requiresAuth: true, requiresAdmin: true }
    },
    {
        path: '/admin/complexes',
        name: 'AdminComplexes',
        component: () => import('./views/AdminView.vue'),
        props: { defaultTab: 'complexes' },
        meta: { requiresAuth: true, requiresAdmin: true }
    },
    {
        path: '/admin/users/:userId',
        name: 'UserDetail',
        component: () => import('./views/UserDetailView.vue'),
        meta: { requiresAuth: true, requiresAdmin: true }
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

// 네비게이션 가드 - 권한 체크
router.beforeEach((to, from, next) => {
    const user = JSON.parse(localStorage.getItem('user') || 'null')

    // 인증이 필요한 페이지
    if (to.meta.requiresAuth && !user) {
        next('/login')
        return
    }

    // 관리자 권한이 필요한 페이지
    if (to.meta.requiresAdmin && !['SUPER_ADMIN', 'SITE_ADMIN'].includes(user?.roleCode)) {
        alert('관리자 권한이 필요합니다.')
        next('/')
        return
    }

    // 이미 로그인한 사용자가 로그인/회원가입 페이지 접근 시
    if ((to.path === '/login' || to.path === '/signup') && user) {
        if (['SUPER_ADMIN', 'SITE_ADMIN'].includes(user.roleCode)) {
            next('/admin')
        } else {
            next('/')
        }
        return
    }

    next()
})

// 앱 생성 및 마운트
const app = createApp(App)
app.use(router)
app.mount('#app')
