/**
 * API 통신 전용 JavaScript
 * 백엔드 API와의 모든 통신을 담당
 */

// API 기본 설정
const ApiClient = {
    baseURL: '',
    timeout: 30000,
    defaultHeaders: {
        'Content-Type': 'application/json',
        'X-Requested-With': 'XMLHttpRequest'
    },
    
    // CSRF 토큰 관리
    csrfToken: null,
    
    init() {
        // CSRF 토큰 가져오기
        this.updateCSRFToken();
        
        // 요청 인터셉터 설정
        this.setupInterceptors();
    },
    
    updateCSRFToken() {
        const tokenElement = document.querySelector('meta[name="_csrf"]');
        const headerElement = document.querySelector('meta[name="_csrf_header"]');
        
        if (tokenElement && headerElement) {
            this.csrfToken = tokenElement.getAttribute('content');
            this.csrfHeader = headerElement.getAttribute('content');
        }
    },
    
    setupInterceptors() {
        // 전역 fetch 래퍼
        const originalFetch = window.fetch;
        
        window.fetch = async (url, options = {}) => {
            // CSRF 토큰 자동 추가
            if (this.csrfToken && this.csrfHeader) {
                options.headers = {
                    ...options.headers,
                    [this.csrfHeader]: this.csrfToken
                };
            }
            
            // 타임아웃 설정
            const controller = new AbortController();
            const timeoutId = setTimeout(() => controller.abort(), this.timeout);
            
            options.signal = controller.signal;
            
            try {
                const response = await originalFetch(url, options);
                clearTimeout(timeoutId);
                
                // 인증 만료 처리
                if (response.status === 401) {
                    this.handleAuthError();
                }
                
                return response;
            } catch (error) {
                clearTimeout(timeoutId);
                
                if (error.name === 'AbortError') {
                    throw new Error('요청 시간이 초과되었습니다.');
                }
                
                throw error;
            }
        };
    },
    
    handleAuthError() {
        showToast('로그인이 필요합니다. 로그인 페이지로 이동합니다.', 'warning');
        setTimeout(() => {
            window.location.href = '/login';
        }, 2000);
    },
    
    // 기본 요청 메서드
    async request(url, options = {}) {
        const config = {
            headers: { ...this.defaultHeaders, ...options.headers },
            ...options
        };
        
        try {
            const response = await fetch(this.baseURL + url, config);
            return await this.handleResponse(response);
        } catch (error) {
            console.error('API request failed:', error);
            throw this.handleError(error);
        }
    },
    
    async handleResponse(response) {
        const contentType = response.headers.get('content-type');
        
        let data;
        if (contentType && contentType.includes('application/json')) {
            data = await response.json();
        } else {
            data = await response.text();
        }
        
        if (!response.ok) {
            throw new Error(data.message || `HTTP ${response.status}: ${response.statusText}`);
        }
        
        return data;
    },
    
    handleError(error) {
        let message = '알 수 없는 오류가 발생했습니다.';
        
        if (error.message.includes('Failed to fetch')) {
            message = '네트워크 연결을 확인해주세요.';
        } else if (error.message.includes('시간이 초과')) {
            message = '요청 시간이 초과되었습니다. 다시 시도해주세요.';
        } else if (error.message) {
            message = error.message;
        }
        
        return new Error(message);
    },
    
    // HTTP 메서드별 래퍼
    get(url, options = {}) {
        return this.request(url, { ...options, method: 'GET' });
    },
    
    post(url, data, options = {}) {
        return this.request(url, {
            ...options,
            method: 'POST',
            body: JSON.stringify(data)
        });
    },
    
    put(url, data, options = {}) {
        return this.request(url, {
            ...options,
            method: 'PUT',
            body: JSON.stringify(data)
        });
    },
    
    delete(url, options = {}) {
        return this.request(url, { ...options, method: 'DELETE' });
    },
    
    // 파일 업로드
    upload(url, formData, options = {}) {
        const uploadOptions = { ...options };
        delete uploadOptions.headers; // multipart/form-data 자동 설정
        
        return this.request(url, {
            ...uploadOptions,
            method: 'POST',
            body: formData
        });
    }
};

// 프로필 API
const ProfileAPI = {
    // 프로필 목록 조회
    async getProfiles(params = {}) {
        const queryString = new URLSearchParams(params).toString();
        const url = `/api/profiles${queryString ? '?' + queryString : ''}`;
        return await ApiClient.get(url);
    },
    
    // 프로필 상세 조회
    async getProfile(profileId) {
        return await ApiClient.get(`/api/profiles/${profileId}`);
    },
    
    // 프로필 요약 정보 조회
    async getProfileSummary(profileId) {
        return await ApiClient.get(`/api/profiles/${profileId}/summary`);
    },
    
    // 내 프로필 조회
    async getMyProfile() {
        return await ApiClient.get('/api/profiles/my');
    },
    
    // 프로필 등록
    async createProfile(formData) {
        return await ApiClient.upload('/api/profiles', formData);
    },
    
    // 프로필 수정
    async updateProfile(formData) {
        return await ApiClient.upload('/api/profiles/my', formData);
    },
    
    // 프로필 삭제
    async deleteProfile() {
        return await ApiClient.delete('/api/profiles/my');
    },
    
    // 프로필 이미지 URL 생성
    getImageUrl(profileId) {
        return `/api/profiles/image/${profileId}`;
    },
    
    // 프로필 조회수 증가
    async incrementViewCount(profileId) {
        return await ApiClient.post(`/api/profiles/${profileId}/view`);
    }
};

// 관심 표현 API
const InterestAPI = {
    // 관심 표현하기
    async expressInterest(profileId) {
        return await ApiClient.post(`/api/interests/${profileId}`);
    },
    
    // 받은 관심 표현 목록
    async getReceivedInterests(params = {}) {
        const queryString = new URLSearchParams(params).toString();
        const url = `/api/interests/received${queryString ? '?' + queryString : ''}`;
        return await ApiClient.get(url);
    },
    
    // 보낸 관심 표현 목록
    async getSentInterests(params = {}) {
        const queryString = new URLSearchParams(params).toString();
        const url = `/api/interests/sent${queryString ? '?' + queryString : ''}`;
        return await ApiClient.get(url);
    },
    
    // 관심 표현 상태 조회
    async getInterestStatus(profileId) {
        return await ApiClient.get(`/api/interests/${profileId}/status`);
    },
    
    // 관심 표현 취소 (구현 예정)
    async cancelInterest(profileId) {
        return await ApiClient.delete(`/api/interests/${profileId}`);
    },
    
    // 새로운 관심 표현 확인
    async checkNewInterests() {
        return await ApiClient.get('/api/interests/refresh');
    }
};

// 해수욕장 API
const BeachAPI = {
    // 해수욕장 목록 조회
    async getBeaches() {
        return await ApiClient.get('/api/beaches');
    },
    
    // 해수욕장 상세 정보
    async getBeach(beachCode) {
        return await ApiClient.get(`/api/beaches/${beachCode}`);
    },
    
    // 해수욕장별 활성 사용자 수
    async getActiveUserCount(beachCode) {
        return await ApiClient.get(`/api/beaches/${beachCode}/users/count`);
    }
};

// 사용자 API
const UserAPI = {
    // 현재 사용자 정보
    async getCurrentUser() {
        return await ApiClient.get('/api/users/me');
    },
    
    // 사용자 설정 조회
    async getUserSettings() {
        return await ApiClient.get('/api/users/settings');
    },
    
    // 사용자 설정 업데이트
    async updateUserSettings(settings) {
        return await ApiClient.put('/api/users/settings', settings);
    },
    
    // 사용자 탈퇴
    async deleteUser() {
        return await ApiClient.delete('/api/users/me');
    }
};

// 채팅 API (확장 예정)
const ChatAPI = {
    // 채팅방 시작
    async startChat(profileId) {
        return await ApiClient.post(`/api/chat/start/${profileId}`);
    },
    
    // 채팅방 목록
    async getChatRooms() {
        return await ApiClient.get('/api/chat/rooms');
    },
    
    // 채팅 메시지 조회
    async getMessages(chatRoomId, params = {}) {
        const queryString = new URLSearchParams(params).toString();
        const url = `/api/chat/${chatRoomId}/messages${queryString ? '?' + queryString : ''}`;
        return await ApiClient.get(url);
    },
    
    // 메시지 보내기
    async sendMessage(chatRoomId, message) {
        return await ApiClient.post(`/api/chat/${chatRoomId}/messages`, { message });
    }
};

// 신고 API
const ReportAPI = {
    // 프로필 신고
    async reportProfile(profileId, reason, description) {
        return await ApiClient.post('/api/reports/profile', {
            profileId,
            reason,
            description
        });
    },
    
    // 사용자 신고
    async reportUser(userId, reason, description) {
        return await ApiClient.post('/api/reports/user', {
            userId,
            reason,
            description
        });
    }
};

// 통계 API
const StatsAPI = {
    // 서비스 통계 조회
    async getServiceStats() {
        return await ApiClient.get('/api/stats/service');
    },
    
    // 해수욕장별 통계
    async getBeachStats(beachCode) {
        return await ApiClient.get(`/api/stats/beaches/${beachCode}`);
    }
};

// 알림 API
const NotificationAPI = {
    // 알림 목록 조회
    async getNotifications(params = {}) {
        const queryString = new URLSearchParams(params).toString();
        const url = `/api/notifications${queryString ? '?' + queryString : ''}`;
        return await ApiClient.get(url);
    },
    
    // 알림 읽음 처리
    async markAsRead(notificationId) {
        return await ApiClient.put(`/api/notifications/${notificationId}/read`);
    },
    
    // 모든 알림 읽음 처리
    async markAllAsRead() {
        return await ApiClient.put('/api/notifications/read-all');
    },
    
    // 알림 설정 조회
    async getNotificationSettings() {
        return await ApiClient.get('/api/notifications/settings');
    },
    
    // 알림 설정 업데이트
    async updateNotificationSettings(settings) {
        return await ApiClient.put('/api/notifications/settings', settings);
    }
};

// WebSocket 연결 관리 (실시간 알림용)
const WebSocketClient = {
    socket: null,
    reconnectAttempts: 0,
    maxReconnectAttempts: 5,
    reconnectDelay: 1000,
    
    connect() {
        if (this.socket && this.socket.readyState === WebSocket.OPEN) {
            return;
        }
        
        const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
        const wsUrl = `${protocol}//${window.location.host}/ws/notifications`;
        
        try {
            this.socket = new WebSocket(wsUrl);
            
            this.socket.onopen = () => {
                console.log('WebSocket connected');
                this.reconnectAttempts = 0;
                this.onConnected();
            };
            
            this.socket.onmessage = (event) => {
                try {
                    const data = JSON.parse(event.data);
                    this.handleMessage(data);
                } catch (error) {
                    console.error('WebSocket message parse error:', error);
                }
            };
            
            this.socket.onclose = () => {
                console.log('WebSocket disconnected');
                this.onDisconnected();
                this.attemptReconnect();
            };
            
            this.socket.onerror = (error) => {
                console.error('WebSocket error:', error);
            };
            
        } catch (error) {
            console.error('WebSocket connection error:', error);
            this.attemptReconnect();
        }
    },
    
    disconnect() {
        if (this.socket) {
            this.socket.close();
            this.socket = null;
        }
    },
    
    attemptReconnect() {
        if (this.reconnectAttempts >= this.maxReconnectAttempts) {
            console.log('Max reconnection attempts reached');
            return;
        }
        
        this.reconnectAttempts++;
        const delay = this.reconnectDelay * Math.pow(2, this.reconnectAttempts - 1);
        
        setTimeout(() => {
            console.log(`Attempting to reconnect (${this.reconnectAttempts}/${this.maxReconnectAttempts})`);
            this.connect();
        }, delay);
    },
    
    send(data) {
        if (this.socket && this.socket.readyState === WebSocket.OPEN) {
            this.socket.send(JSON.stringify(data));
        } else {
            console.warn('WebSocket not connected');
        }
    },
    
    onConnected() {
        // 연결 성공 시 처리
        document.body.classList.add('ws-connected');
        document.body.classList.remove('ws-disconnected');
    },
    
    onDisconnected() {
        // 연결 해제 시 처리
        document.body.classList.remove('ws-connected');
        document.body.classList.add('ws-disconnected');
    },
    
    handleMessage(data) {
        switch (data.type) {
            case 'new_interest':
                this.handleNewInterest(data);
                break;
            case 'mutual_interest':
                this.handleMutualInterest(data);
                break;
            case 'new_message':
                this.handleNewMessage(data);
                break;
            case 'profile_expiring':
                this.handleProfileExpiring(data);
                break;
            default:
                console.log('Unknown message type:', data.type);
        }
    },
    
    handleNewInterest(data) {
        showToast(`${data.fromNickname}님이 관심을 표현했습니다! 💖`, 'success');
        
        // 알림 배지 업데이트
        this.updateNotificationBadge('interest', 1);
        
        // 페이지 특정 처리
        if (window.location.pathname === '/interest') {
            // 관심 표현 페이지에서 실시간 업데이트
            if (typeof refreshInterests === 'function') {
                refreshInterests();
            }
        }
    },
    
    handleMutualInterest(data) {
        showToast(`${data.withNickname}님과 서로 관심이 있어요! 💕`, 'success');
        
        // 햅틱 피드백
        if (navigator.vibrate) {
            navigator.vibrate([100, 50, 100, 50, 100]);
        }
    },
    
    handleNewMessage(data) {
        showToast(`${data.fromNickname}님으로부터 새 메시지가 도착했습니다`, 'info');
        
        // 메시지 배지 업데이트
        this.updateNotificationBadge('message', 1);
    },
    
    handleProfileExpiring(data) {
        const hoursLeft = data.hoursLeft;
        if (hoursLeft <= 2) {
            showToast(`프로필이 ${hoursLeft}시간 후 만료됩니다 ⏰`, 'warning');
        }
    },
    
    updateNotificationBadge(type, increment) {
        const badges = document.querySelectorAll(`[data-badge="${type}"]`);
        badges.forEach(badge => {
            const current = parseInt(badge.textContent) || 0;
            const newCount = current + increment;
            
            if (newCount > 0) {
                badge.textContent = newCount;
                badge.style.display = 'block';
            } else {
                badge.style.display = 'none';
            }
        });
    }
};

// 오프라인 지원을 위한 캐시 매니저
const CacheManager = {
    cacheName: 'matching-services-v1',
    
    async cache(key, data) {
        try {
            const cache = await caches.open(this.cacheName);
            const response = new Response(JSON.stringify(data));
            await cache.put(key, response);
        } catch (error) {
            console.error('Cache write error:', error);
        }
    },
    
    async get(key) {
        try {
            const cache = await caches.open(this.cacheName);
            const response = await cache.match(key);
            
            if (response) {
                return await response.json();
            }
        } catch (error) {
            console.error('Cache read error:', error);
        }
        
        return null;
    },
    
    async clear() {
        try {
            await caches.delete(this.cacheName);
        } catch (error) {
            console.error('Cache clear error:', error);
        }
    }
};

// 에러 리포팅
const ErrorReporter = {
    async reportError(error, context = {}) {
        try {
            await ApiClient.post('/api/errors/report', {
                message: error.message,
                stack: error.stack,
                url: window.location.href,
                userAgent: navigator.userAgent,
                timestamp: new Date().toISOString(),
                context
            });
        } catch (reportError) {
            console.error('Error reporting failed:', reportError);
        }
    }
};

// 초기화
document.addEventListener('DOMContentLoaded', function() {
    ApiClient.init();
    
    // WebSocket 연결 (로그인된 사용자만)
    if (document.body.classList.contains('authenticated')) {
        WebSocketClient.connect();
    }
});

// 페이지 언로드 시 정리
window.addEventListener('beforeunload', function() {
    WebSocketClient.disconnect();
});

// 네트워크 상태 변경 시 처리
window.addEventListener('online', function() {
    if (document.body.classList.contains('authenticated')) {
        WebSocketClient.connect();
    }
});

window.addEventListener('offline', function() {
    WebSocketClient.disconnect();
});

// 전역 객체로 노출
window.ProfileAPI = ProfileAPI;
window.InterestAPI = InterestAPI;
window.BeachAPI = BeachAPI;
window.UserAPI = UserAPI;
window.ChatAPI = ChatAPI;
window.ReportAPI = ReportAPI;
window.StatsAPI = StatsAPI;
window.NotificationAPI = NotificationAPI;
window.CacheManager = CacheManager;
window.ErrorReporter = ErrorReporter;