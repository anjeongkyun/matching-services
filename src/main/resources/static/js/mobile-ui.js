/**
 * 모바일 UI 인터랙션 JavaScript
 * 한국 모바일 서비스 UX 패턴에 최적화된 UI 상호작용
 */

// 전역 모바일 UI 관리 객체
const MobileUI = {
    // 초기화 플래그들
    initialized: false,
    touchStartY: 0,
    touchStartX: 0,
    isScrolling: false,
    lastScrollTop: 0,
    
    // 설정값들
    settings: {
        swipeThreshold: 50,
        longPressDelay: 500,
        doubleTapDelay: 300,
        hapticFeedback: true,
        autoHideDelay: 3000
    },
    
    // 초기화
    init() {
        if (this.initialized) return;
        
        this.setupToastSystem();
        this.setupModalSystem();
        this.setupLoadingSystem();
        this.setupHapticFeedback();
        this.setupGestureHandlers();
        this.setupScrollEffects();
        this.setupFormEnhancements();
        this.setupNetworkMonitoring();
        this.setupPerformanceOptimizations();
        
        this.initialized = true;
        console.log('Mobile UI initialized');
    },
    
    // 토스트 메시지 시스템
    setupToastSystem() {
        if (!document.getElementById('toastContainer')) {
            const container = document.createElement('div');
            container.id = 'toastContainer';
            container.className = 'toast-container';
            document.body.appendChild(container);
        }
    },
    
    // 모달 시스템
    setupModalSystem() {
        // 모달 백드롭 클릭 시 닫기
        document.addEventListener('click', (e) => {
            if (e.target.classList.contains('modal-overlay')) {
                this.closeModal(e.target);
            }
        });
        
        // ESC 키로 모달 닫기
        document.addEventListener('keydown', (e) => {
            if (e.key === 'Escape') {
                const activeModal = document.querySelector('.modal-overlay.show');
                if (activeModal) {
                    this.closeModal(activeModal);
                }
            }
        });
    },
    
    // 로딩 시스템
    setupLoadingSystem() {
        if (!document.getElementById('loadingOverlay')) {
            const overlay = document.createElement('div');
            overlay.id = 'loadingOverlay';
            overlay.className = 'loading-overlay';
            overlay.innerHTML = `
                <div class="loading-spinner">
                    <div class="spinner"></div>
                    <p class="loading-text">로딩 중...</p>
                </div>
            `;
            document.body.appendChild(overlay);
        }
    },
    
    // 햅틱 피드백 설정
    setupHapticFeedback() {
        // 진동 패턴 정의
        this.hapticPatterns = {
            light: 10,
            medium: 50,
            heavy: 100,
            success: [50, 50, 50],
            error: [100, 50, 100],
            tap: 10
        };
    },
    
    // 제스처 핸들러 설정
    setupGestureHandlers() {
        let touchStartTime = 0;
        let lastTapTime = 0;
        let tapCount = 0;
        
        document.addEventListener('touchstart', (e) => {
            this.touchStartY = e.touches[0].clientY;
            this.touchStartX = e.touches[0].clientX;
            touchStartTime = Date.now();
            
            // 더블탭 감지
            const currentTime = Date.now();
            if (currentTime - lastTapTime < this.settings.doubleTapDelay) {
                tapCount++;
                if (tapCount === 2) {
                    this.handleDoubleTap(e);
                    tapCount = 0;
                }
            } else {
                tapCount = 1;
            }
            lastTapTime = currentTime;
        }, { passive: true });
        
        document.addEventListener('touchmove', (e) => {
            this.isScrolling = true;
        }, { passive: true });
        
        document.addEventListener('touchend', (e) => {
            const touchEndTime = Date.now();
            const touchDuration = touchEndTime - touchStartTime;
            
            if (!this.isScrolling) {
                // 롱프레스 감지
                if (touchDuration > this.settings.longPressDelay) {
                    this.handleLongPress(e);
                }
                
                // 탭 햅틱 피드백
                if (touchDuration < 200) {
                    this.vibrate('tap');
                }
            }
            
            this.isScrolling = false;
        }, { passive: true });
        
        // 스와이프 제스처 감지
        document.addEventListener('touchend', (e) => {
            if (e.changedTouches.length > 0) {
                const touchEndY = e.changedTouches[0].clientY;
                const touchEndX = e.changedTouches[0].clientX;
                
                const deltaY = touchEndY - this.touchStartY;
                const deltaX = touchEndX - this.touchStartX;
                
                if (Math.abs(deltaY) > this.settings.swipeThreshold) {
                    if (deltaY > 0) {
                        this.handleSwipeDown(e);
                    } else {
                        this.handleSwipeUp(e);
                    }
                }
                
                if (Math.abs(deltaX) > this.settings.swipeThreshold) {
                    if (deltaX > 0) {
                        this.handleSwipeRight(e);
                    } else {
                        this.handleSwipeLeft(e);
                    }
                }
            }
        }, { passive: true });
    },
    
    // 스크롤 효과 설정
    setupScrollEffects() {
        let ticking = false;
        
        window.addEventListener('scroll', () => {
            if (!ticking) {
                requestAnimationFrame(() => {
                    this.handleScroll();
                    ticking = false;
                });
                ticking = true;
            }
        }, { passive: true });
    },
    
    // 폼 개선사항 설정
    setupFormEnhancements() {
        // 입력 필드 포커스 효과
        document.addEventListener('focusin', (e) => {
            if (e.target.matches('input, textarea, select')) {
                this.handleInputFocus(e.target);
            }
        });
        
        document.addEventListener('focusout', (e) => {
            if (e.target.matches('input, textarea, select')) {
                this.handleInputBlur(e.target);
            }
        });
        
        // 실시간 유효성 검사
        document.addEventListener('input', (e) => {
            if (e.target.matches('input, textarea')) {
                this.validateInput(e.target);
            }
        });
    },
    
    // 네트워크 모니터링
    setupNetworkMonitoring() {
        // 온라인/오프라인 상태 감지
        window.addEventListener('online', () => {
            this.showToast('인터넷 연결이 복구되었습니다 🌐', 'success');
            this.updateNetworkStatus(true);
        });
        
        window.addEventListener('offline', () => {
            this.showToast('인터넷 연결이 끊어졌습니다 📶', 'warning');
            this.updateNetworkStatus(false);
        });
        
        // 연결 상태 정보 (지원하는 브라우저만)
        if ('connection' in navigator) {
            navigator.connection.addEventListener('change', () => {
                this.handleConnectionChange();
            });
        }
    },
    
    // 성능 최적화
    setupPerformanceOptimizations() {
        // 이미지 지연 로딩
        this.setupLazyLoading();
        
        // 메모리 관리
        this.setupMemoryManagement();
        
        // 배터리 상태 모니터링 (지원하는 브라우저만)
        if ('getBattery' in navigator) {
            navigator.getBattery().then(battery => {
                this.monitorBatteryStatus(battery);
            });
        }
    },
    
    // 제스처 핸들러들
    handleDoubleTap(e) {
        const target = e.target.closest('[data-double-tap]');
        if (target) {
            const action = target.dataset.doubleTap;
            this.executeAction(action, target);
            this.vibrate('light');
        }
    },
    
    handleLongPress(e) {
        const target = e.target.closest('[data-long-press]');
        if (target) {
            const action = target.dataset.longPress;
            this.executeAction(action, target);
            this.vibrate('medium');
        }
    },
    
    handleSwipeDown(e) {
        // Pull to refresh 감지
        if (window.scrollY === 0) {
            const refreshable = document.querySelector('[data-pull-refresh]');
            if (refreshable) {
                this.triggerPullRefresh(refreshable);
            }
        }
    },
    
    handleSwipeUp(e) {
        // 하단 메뉴 숨기기 등
        const bottomNav = document.querySelector('.bottom-navigation');
        if (bottomNav && window.scrollY > 100) {
            bottomNav.style.transform = 'translateY(100%)';
        }
    },
    
    handleSwipeLeft(e) {
        // 다음 페이지/탭으로 이동
        const swipeable = e.target.closest('[data-swipe-left]');
        if (swipeable) {
            const action = swipeable.dataset.swipeLeft;
            this.executeAction(action, swipeable);
        }
    },
    
    handleSwipeRight(e) {
        // 이전 페이지/탭으로 이동
        const swipeable = e.target.closest('[data-swipe-right]');
        if (swipeable) {
            const action = swipeable.dataset.swipeRight;
            this.executeAction(action, swipeable);
        }
    },
    
    // 스크롤 핸들러
    handleScroll() {
        const scrollTop = window.pageYOffset || document.documentElement.scrollTop;
        const scrollDirection = scrollTop > this.lastScrollTop ? 'down' : 'up';
        
        // 헤더 자동 숨김/표시
        const header = document.querySelector('.app-header');
        if (header) {
            if (scrollDirection === 'down' && scrollTop > 100) {
                header.style.transform = 'translateY(-100%)';
            } else if (scrollDirection === 'up') {
                header.style.transform = 'translateY(0)';
            }
        }
        
        // 하단 네비게이션 자동 숨김/표시
        const bottomNav = document.querySelector('.bottom-navigation');
        if (bottomNav) {
            if (scrollDirection === 'down' && scrollTop > 200) {
                bottomNav.style.transform = 'translateY(100%)';
            } else if (scrollDirection === 'up') {
                bottomNav.style.transform = 'translateY(0)';
            }
        }
        
        // 스크롤 진행률 표시
        this.updateScrollProgress();
        
        this.lastScrollTop = scrollTop;
    },
    
    // 입력 필드 핸들러들
    handleInputFocus(input) {
        const parent = input.closest('.form-group');
        if (parent) {
            parent.classList.add('focused');
        }
        
        // 모바일에서 키보드 올라올 때 뷰포트 조정
        if (this.isMobile()) {
            setTimeout(() => {
                input.scrollIntoView({ behavior: 'smooth', block: 'center' });
            }, 300);
        }
    },
    
    handleInputBlur(input) {
        const parent = input.closest('.form-group');
        if (parent) {
            parent.classList.remove('focused');
            
            if (input.value.trim()) {
                parent.classList.add('has-value');
            } else {
                parent.classList.remove('has-value');
            }
        }
    },
    
    validateInput(input) {
        const parent = input.closest('.form-group');
        if (!parent) return;
        
        let isValid = true;
        let errorMessage = '';
        
        // 기본 유효성 검사
        if (input.required && !input.value.trim()) {
            isValid = false;
            errorMessage = '필수 입력 항목입니다.';
        }
        
        // 타입별 검사
        if (input.type === 'email' && input.value) {
            const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
            if (!emailRegex.test(input.value)) {
                isValid = false;
                errorMessage = '올바른 이메일 형식이 아닙니다.';
            }
        }
        
        // 최소/최대 길이 검사
        if (input.minLength && input.value.length < input.minLength) {
            isValid = false;
            errorMessage = `최소 ${input.minLength}자 이상 입력해주세요.`;
        }
        
        if (input.maxLength && input.value.length > input.maxLength) {
            isValid = false;
            errorMessage = `최대 ${input.maxLength}자까지 입력 가능합니다.`;
        }
        
        // UI 업데이트
        this.updateInputValidation(parent, isValid, errorMessage);
    },
    
    updateInputValidation(parent, isValid, errorMessage) {
        parent.classList.remove('valid', 'invalid');
        
        let errorElement = parent.querySelector('.form-error');
        
        if (isValid) {
            parent.classList.add('valid');
            if (errorElement) {
                errorElement.remove();
            }
        } else {
            parent.classList.add('invalid');
            
            if (!errorElement) {
                errorElement = document.createElement('div');
                errorElement.className = 'form-error';
                parent.appendChild(errorElement);
            }
            
            errorElement.textContent = errorMessage;
        }
    },
    
    // 유틸리티 메서드들
    showToast(message, type = 'info', duration = 3000) {
        const container = document.getElementById('toastContainer');
        if (!container) return;
        
        const toast = document.createElement('div');
        toast.className = `toast ${type}`;
        toast.textContent = message;
        
        container.appendChild(toast);
        
        // 애니메이션
        requestAnimationFrame(() => {
            toast.classList.add('show');
        });
        
        // 자동 제거
        setTimeout(() => {
            toast.classList.remove('show');
            setTimeout(() => {
                if (toast.parentNode) {
                    toast.parentNode.removeChild(toast);
                }
            }, 300);
        }, duration);
        
        // 햅틱 피드백
        if (type === 'success') {
            this.vibrate('success');
        } else if (type === 'error') {
            this.vibrate('error');
        }
    },
    
    showLoading(message = '로딩 중...') {
        const overlay = document.getElementById('loadingOverlay');
        if (overlay) {
            const text = overlay.querySelector('.loading-text');
            if (text) {
                text.textContent = message;
            }
            overlay.classList.add('show');
        }
    },
    
    hideLoading() {
        const overlay = document.getElementById('loadingOverlay');
        if (overlay) {
            overlay.classList.remove('show');
        }
    },
    
    closeModal(modal) {
        if (modal) {
            modal.classList.remove('show');
            this.vibrate('light');
        }
    },
    
    vibrate(pattern) {
        if (!this.settings.hapticFeedback || !navigator.vibrate) return;
        
        const vibrationPattern = this.hapticPatterns[pattern] || pattern;
        navigator.vibrate(vibrationPattern);
    },
    
    executeAction(action, element) {
        try {
            // 함수 이름으로 실행
            if (typeof window[action] === 'function') {
                window[action](element);
                return;
            }
            
            // URL로 이동
            if (action.startsWith('http') || action.startsWith('/')) {
                window.location.href = action;
                return;
            }
            
            // 커스텀 액션
            switch (action) {
                case 'refresh':
                    window.location.reload();
                    break;
                case 'back':
                    window.history.back();
                    break;
                case 'share':
                    this.shareContent();
                    break;
                default:
                    console.warn(`Unknown action: ${action}`);
            }
        } catch (error) {
            console.error('Action execution error:', error);
        }
    },
    
    triggerPullRefresh(element) {
        const refreshCallback = element.dataset.pullRefresh;
        if (refreshCallback && typeof window[refreshCallback] === 'function') {
            window[refreshCallback]();
        } else {
            window.location.reload();
        }
    },
    
    updateScrollProgress() {
        const scrollTop = document.documentElement.scrollTop;
        const scrollHeight = document.documentElement.scrollHeight - document.documentElement.clientHeight;
        const progress = (scrollTop / scrollHeight) * 100;
        
        const progressBar = document.querySelector('.scroll-progress');
        if (progressBar) {
            progressBar.style.width = `${progress}%`;
        }
    },
    
    updateNetworkStatus(isOnline) {
        document.body.classList.toggle('offline', !isOnline);
        
        const statusIndicators = document.querySelectorAll('.network-status');
        statusIndicators.forEach(indicator => {
            indicator.textContent = isOnline ? '온라인' : '오프라인';
            indicator.className = `network-status ${isOnline ? 'online' : 'offline'}`;
        });
    },
    
    handleConnectionChange() {
        const connection = navigator.connection;
        const effectiveType = connection.effectiveType;
        
        // 느린 연결일 때 최적화 모드 활성화
        if (effectiveType === 'slow-2g' || effectiveType === '2g') {
            document.body.classList.add('slow-connection');
            this.showToast('느린 연결이 감지되었습니다. 데이터 절약 모드가 활성화됩니다.', 'warning');
        } else {
            document.body.classList.remove('slow-connection');
        }
    },
    
    setupLazyLoading() {
        const imageObserver = new IntersectionObserver((entries) => {
            entries.forEach(entry => {
                if (entry.isIntersecting) {
                    const img = entry.target;
                    const src = img.dataset.src;
                    
                    if (src) {
                        img.src = src;
                        img.removeAttribute('data-src');
                        imageObserver.unobserve(img);
                    }
                }
            });
        });
        
        document.querySelectorAll('img[data-src]').forEach(img => {
            imageObserver.observe(img);
        });
    },
    
    setupMemoryManagement() {
        // 메모리 사용량 모니터링 (지원하는 브라우저만)
        if ('memory' in performance) {
            setInterval(() => {
                const memInfo = performance.memory;
                const usedMB = Math.round(memInfo.usedJSHeapSize / 1048576);
                
                // 메모리 사용량이 높을 때 정리
                if (usedMB > 100) {
                    this.performMemoryCleanup();
                }
            }, 30000);
        }
    },
    
    performMemoryCleanup() {
        // 불필요한 이벤트 리스너 제거
        const elements = document.querySelectorAll('[data-cleanup]');
        elements.forEach(element => {
            if (element.dataset.cleanup === 'true') {
                element.remove();
            }
        });
        
        // 이미지 캐시 정리
        const oldImages = document.querySelectorAll('img:not([data-keep])');
        oldImages.forEach(img => {
            if (!this.isElementVisible(img)) {
                img.src = '';
            }
        });
    },
    
    monitorBatteryStatus(battery) {
        const updateBatteryStatus = () => {
            const level = Math.floor(battery.level * 100);
            
            if (level < 20) {
                document.body.classList.add('low-battery');
                this.enablePowerSaveMode();
            } else {
                document.body.classList.remove('low-battery');
                this.disablePowerSaveMode();
            }
        };
        
        battery.addEventListener('levelchange', updateBatteryStatus);
        battery.addEventListener('chargingchange', updateBatteryStatus);
        updateBatteryStatus();
    },
    
    enablePowerSaveMode() {
        // 애니메이션 비활성화
        document.body.classList.add('power-save-mode');
        
        // 백그라운드 업데이트 중단
        if (this.updateInterval) {
            clearInterval(this.updateInterval);
        }
        
        this.showToast('배터리 절약 모드가 활성화되었습니다 🔋', 'warning');
    },
    
    disablePowerSaveMode() {
        document.body.classList.remove('power-save-mode');
        this.showToast('배터리 절약 모드가 해제되었습니다 ⚡', 'success');
    },
    
    shareContent(title, text, url) {
        if (navigator.share) {
            navigator.share({
                title: title || document.title,
                text: text || '해수욕장 매칭 서비스',
                url: url || window.location.href
            }).catch(console.error);
        } else {
            // 폴백: URL 복사
            this.copyToClipboard(url || window.location.href);
            this.showToast('링크가 복사되었습니다 📋', 'success');
        }
    },
    
    copyToClipboard(text) {
        if (navigator.clipboard) {
            navigator.clipboard.writeText(text);
        } else {
            // 폴백 방법
            const textArea = document.createElement('textarea');
            textArea.value = text;
            document.body.appendChild(textArea);
            textArea.select();
            document.execCommand('copy');
            document.body.removeChild(textArea);
        }
    },
    
    isMobile() {
        return /Android|iPhone|iPad|iPod|BlackBerry|IEMobile|Opera Mini/i.test(navigator.userAgent);
    },
    
    isElementVisible(element) {
        const rect = element.getBoundingClientRect();
        return (
            rect.top >= 0 &&
            rect.left >= 0 &&
            rect.bottom <= window.innerHeight &&
            rect.right <= window.innerWidth
        );
    },
    
    // 디바이스 정보 가져오기
    getDeviceInfo() {
        return {
            userAgent: navigator.userAgent,
            platform: navigator.platform,
            language: navigator.language,
            cookieEnabled: navigator.cookieEnabled,
            onLine: navigator.onLine,
            screenWidth: screen.width,
            screenHeight: screen.height,
            windowWidth: window.innerWidth,
            windowHeight: window.innerHeight,
            pixelRatio: window.devicePixelRatio || 1
        };
    }
};

// 전역 함수들 (하위 호환성)
function showToast(message, type = 'info', duration = 3000) {
    MobileUI.showToast(message, type, duration);
}

function showLoading(message = '로딩 중...') {
    MobileUI.showLoading(message);
}

function hideLoading() {
    MobileUI.hideLoading();
}

function closeModal() {
    const activeModal = document.querySelector('.modal-overlay.show');
    if (activeModal) {
        MobileUI.closeModal(activeModal);
    }
}

// API 호출 헬퍼
const API = {
    baseURL: '',
    
    async request(url, options = {}) {
        const defaultOptions = {
            headers: {
                'Content-Type': 'application/json',
                'X-Requested-With': 'XMLHttpRequest'
            }
        };
        
        const finalOptions = { ...defaultOptions, ...options };
        
        try {
            const response = await fetch(this.baseURL + url, finalOptions);
            
            if (!response.ok) {
                throw new Error(`HTTP ${response.status}: ${response.statusText}`);
            }
            
            const contentType = response.headers.get('content-type');
            if (contentType && contentType.includes('application/json')) {
                return await response.json();
            } else {
                return await response.text();
            }
        } catch (error) {
            console.error('API request failed:', error);
            throw error;
        }
    },
    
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
    }
};

// FormData 업로드 헬퍼
API.upload = function(url, formData, options = {}) {
    const uploadOptions = { ...options };
    delete uploadOptions.headers['Content-Type']; // multipart/form-data 자동 설정
    
    return this.request(url, {
        ...uploadOptions,
        method: 'POST',
        body: formData
    });
};

// DOM 준비 시 초기화
document.addEventListener('DOMContentLoaded', function() {
    MobileUI.init();
});

// 페이지 가시성 변경 시 처리
document.addEventListener('visibilitychange', function() {
    if (document.hidden) {
        // 페이지가 숨겨질 때 리소스 절약
        MobileUI.performMemoryCleanup();
    }
});

// 윈도우 크기 변경 시 처리
window.addEventListener('resize', function() {
    // 모바일에서 키보드 표시/숨김 감지
    const currentHeight = window.innerHeight;
    
    if (MobileUI.isMobile()) {
        if (currentHeight < screen.height * 0.7) {
            document.body.classList.add('keyboard-visible');
        } else {
            document.body.classList.remove('keyboard-visible');
        }
    }
});

// 에러 처리
window.addEventListener('error', function(e) {
    console.error('Global error:', e.error);
    
    // 사용자에게 친숙한 에러 메시지 표시
    if (e.error && !e.error.toString().includes('Script error')) {
        showToast('일시적인 오류가 발생했습니다. 잠시 후 다시 시도해주세요.', 'error');
    }
});

// 약속되지 않은 거부 처리
window.addEventListener('unhandledrejection', function(e) {
    console.error('Unhandled promise rejection:', e.reason);
    
    // 네트워크 오류 등 특정 케이스 처리
    if (e.reason && e.reason.message) {
        if (e.reason.message.includes('fetch')) {
            showToast('네트워크 연결을 확인해주세요.', 'error');
        }
    }
});

// 브라우저 호환성 체크
function checkBrowserCompatibility() {
    const unsupportedFeatures = [];
    
    if (!('fetch' in window)) {
        unsupportedFeatures.push('Fetch API');
    }
    
    if (!('Promise' in window)) {
        unsupportedFeatures.push('Promise');
    }
    
    if (!('IntersectionObserver' in window)) {
        unsupportedFeatures.push('Intersection Observer');
    }
    
    if (unsupportedFeatures.length > 0) {
        showToast(`브라우저 업데이트가 필요합니다: ${unsupportedFeatures.join(', ')}`, 'warning', 10000);
    }
}

// 초기 호환성 체크
checkBrowserCompatibility();

// 전역 객체로 노출 (디버깅용)
window.MobileUI = MobileUI;
window.API = API;