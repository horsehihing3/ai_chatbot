import axios from 'axios'

const api = axios.create({
    baseURL: '/api',
    timeout: 30000,
    headers: {
        'Content-Type': 'application/json'
    }
})

// 요청 인터셉터 추가 (JWT 토큰 자동 포함)
api.interceptors.request.use(
    (config) => {
        const userStr = localStorage.getItem('user')
        if (userStr) {
            const user = JSON.parse(userStr)
            if (user.token) {
                config.headers.Authorization = `Bearer ${user.token}`
            }
        }
        return config
    },
    (error) => {
        return Promise.reject(error)
    }
)

// 채팅 관련 API
export const chatApi = {
    // 새 세션 생성
    createSession() {
        return api.get('/chat/session')
    },

    // 메시지 전송
    sendMessage(sessionId, complexId, message) {
        return api.post('/chat/send', {
            sessionId,
            complexId,
            message
        })
    },

    // 대화 이력 조회
    getHistory(sessionId) {
        return api.get(`/chat/history/${sessionId}`)
    }
}

// 대시보드 관련 API
export const dashboardApi = {
    // 모든 단지 목록 조회
    getComplexes() {
        return api.get('/dashboard/complexes')
    },

    // 특정 단지 정보 조회
    getComplexById(id) {
        return api.get(`/dashboard/complexes/${id}`)
    },

    // 단지별 통계 조회
    getStats(complexId) {
        return api.get(`/dashboard/stats/${complexId}`)
    },

    // 전체 요약 통계
    getSummary() {
        return api.get('/dashboard/summary')
    }
}

// 추천 질문 템플릿 API
export const templateApi = {
    // 모든 템플릿 조회
    getAll() {
        return api.get('/templates')
    },

    // 카테고리별 템플릿 조회
    getByCategory(category) {
        return api.get(`/templates/category/${category}`)
    }
}

// 인증 관련 API
export const authApi = {
    // 로그인
    login(userId, password) {
        return api.post('/auth/login', { userId, password })
    },

    // 회원가입
    signup(userId, password, name, email) {
        return api.post('/auth/signup', { userId, password, name, email })
    },

    // 아이디 중복 확인
    checkUserId(userId) {
        return api.get(`/auth/check/${userId}`)
    },

    // 모든 회원 조회 (관리자용)
    getAllUsers() {
        return api.get('/auth/users')
    },

    // 회원 권한 변경 (슈퍼관리자 전용)
    updateUserRole(userId, roleCode, complexId) {
        return api.put(`/auth/users/${userId}/role`, { roleCode, complexId })
    },

    // 회원 상세 조회
    getUser(userId) {
        return api.get(`/auth/users/${userId}`)
    },

    // 회원 정보 수정
    updateUserInfo(userId, name, email) {
        return api.put(`/auth/users/${userId}`, { name, email })
    },

    // 비밀번호 초기화
    resetPassword(userId, email) {
        return api.post('/auth/reset-password', { userId, email })
    },

    // 비밀번호 변경
    changePassword(userId, oldPassword, newPassword) {
        return api.post('/auth/change-password', { userId, oldPassword, newPassword })
    }
}

// 권한 관리 API
export const roleApi = {
    // 모든 권한 조회
    getAllRoles() {
        return api.get('/roles')
    },

    // 권한 상세 조회
    getRole(roleCode) {
        return api.get(`/roles/${roleCode}`)
    },

    // 권한 생성
    createRole(roleCode, roleName, description) {
        return api.post('/roles', { roleCode, roleName, description })
    },

    // 권한 수정
    updateRole(roleCode, roleName, description) {
        return api.put(`/roles/${roleCode}`, { roleName, description })
    },

    // 권한 삭제
    deleteRole(roleCode) {
        return api.delete(`/roles/${roleCode}`)
    }
}

export default api
