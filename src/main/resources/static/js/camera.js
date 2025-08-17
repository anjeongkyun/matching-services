/**
 * 즉석 카메라 촬영 전용 JavaScript
 * 앨범 업로드 차단, 실시간 카메라만 허용
 */

class CameraCapture {
    constructor() {
        this.video = null;
        this.canvas = null;
        this.context = null;
        this.stream = null;
        this.currentFacingMode = 'user'; // 'user' (전면) 또는 'environment' (후면)
        this.isCapturing = false;
        this.capturedImageBlob = null;
        
        this.init();
    }
    
    init() {
        // DOM 요소들 가져오기
        this.video = document.getElementById('cameraPreview');
        this.canvas = document.getElementById('captureCanvas');
        
        if (!this.video || !this.canvas) {
            console.warn('Camera elements not found');
            return;
        }
        
        this.context = this.canvas.getContext('2d');
        
        // 이벤트 리스너 등록
        this.attachEventListeners();
        
        // 카메라 시작
        this.startCamera();
    }
    
    attachEventListeners() {
        // 촬영 버튼
        const captureBtn = document.getElementById('capturePhoto');
        if (captureBtn) {
            captureBtn.addEventListener('click', () => this.capturePhoto());
        }
        
        // 카메라 전환 버튼
        const switchBtn = document.getElementById('switchCamera');
        if (switchBtn) {
            switchBtn.addEventListener('click', () => this.switchCamera());
        }
        
        // 다시 촬영 버튼
        const retakeBtn = document.getElementById('retakePhoto');
        if (retakeBtn) {
            retakeBtn.addEventListener('click', () => this.retakePhoto());
        }
        
        const retakeBtn2 = document.getElementById('retakePhotoBtn');
        if (retakeBtn2) {
            retakeBtn2.addEventListener('click', () => this.retakePhoto());
        }
        
        // 사진 사용 버튼
        const useBtn = document.getElementById('usePhoto');
        if (useBtn) {
            useBtn.addEventListener('click', () => this.usePhoto());
        }
        
        // 브라우저 호환성 체크
        this.checkBrowserSupport();
    }
    
    checkBrowserSupport() {
        if (!navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) {
            this.showError('카메라를 지원하지 않는 브라우저입니다. 최신 브라우저를 사용해주세요.');
            return false;
        }
        return true;
    }
    
    async startCamera() {
        try {
            // 기존 스트림 정리
            if (this.stream) {
                this.stopCamera();
            }
            
            // 카메라 제약 조건 설정
            const constraints = {
                video: {
                    facingMode: this.currentFacingMode,
                    width: { ideal: 1080, max: 1920 },
                    height: { ideal: 1440, max: 1920 },
                    aspectRatio: { ideal: 3/4 }
                },
                audio: false // 오디오는 사용하지 않음
            };
            
            // 카메라 스트림 요청
            this.stream = await navigator.mediaDevices.getUserMedia(constraints);
            
            if (this.video) {
                this.video.srcObject = this.stream;
                this.video.play();
                
                // 비디오 메타데이터 로드 완료 시
                this.video.addEventListener('loadedmetadata', () => {
                    this.setupCanvas();
                });
            }
            
            this.hideError();
            this.showCameraControls();
            
        } catch (error) {
            console.error('Camera access error:', error);
            this.handleCameraError(error);
        }
    }
    
    setupCanvas() {
        if (!this.video || !this.canvas) return;
        
        // 비디오 실제 크기에 맞춰 캔버스 크기 설정
        const videoWidth = this.video.videoWidth;
        const videoHeight = this.video.videoHeight;
        
        if (videoWidth && videoHeight) {
            this.canvas.width = videoWidth;
            this.canvas.height = videoHeight;
        }
    }
    
    stopCamera() {
        if (this.stream) {
            this.stream.getTracks().forEach(track => track.stop());
            this.stream = null;
        }
        
        if (this.video) {
            this.video.srcObject = null;
        }
    }
    
    async switchCamera() {
        try {
            // 카메라 전환 (전면 ↔ 후면)
            this.currentFacingMode = this.currentFacingMode === 'user' ? 'environment' : 'user';
            await this.startCamera();
            
            // 사용자 피드백
            const switchBtn = document.getElementById('switchCamera');
            if (switchBtn) {
                switchBtn.style.transform = 'rotate(180deg)';
                setTimeout(() => {
                    switchBtn.style.transform = 'rotate(0deg)';
                }, 300);
            }
            
        } catch (error) {
            console.error('Camera switch error:', error);
            
            // 전환 실패 시 원래 카메라로 복구
            this.currentFacingMode = this.currentFacingMode === 'user' ? 'environment' : 'user';
            
            if (window.showToast) {
                showToast('카메라 전환을 할 수 없습니다', 'warning');
            }
        }
    }
    
    capturePhoto() {
        if (!this.video || !this.canvas || !this.context || this.isCapturing) {
            return;
        }
        
        try {
            this.isCapturing = true;
            
            // 캔버스에 현재 비디오 프레임 그리기
            const videoWidth = this.video.videoWidth;
            const videoHeight = this.video.videoHeight;
            
            if (!videoWidth || !videoHeight) {
                throw new Error('비디오 크기를 가져올 수 없습니다');
            }
            
            this.canvas.width = videoWidth;
            this.canvas.height = videoHeight;
            
            // 전면 카메라의 경우 좌우 반전
            if (this.currentFacingMode === 'user') {
                this.context.translate(videoWidth, 0);
                this.context.scale(-1, 1);
            }
            
            this.context.drawImage(this.video, 0, 0, videoWidth, videoHeight);
            
            // 변환 행렬 초기화
            this.context.setTransform(1, 0, 0, 1, 0, 0);
            
            // 이미지 데이터를 Blob으로 변환
            this.canvas.toBlob((blob) => {
                if (blob) {
                    this.capturedImageBlob = blob;
                    this.showCapturePreview(blob);
                    this.hideCameraView();
                    
                    // 촬영 완료 이벤트 발생
                    this.dispatchCaptureEvent();
                    
                    // 진동 피드백 (지원하는 경우)
                    if (navigator.vibrate) {
                        navigator.vibrate(100);
                    }
                    
                    if (window.showToast) {
                        showToast('사진이 촬영되었습니다! 📸', 'success');
                    }
                } else {
                    throw new Error('이미지 생성에 실패했습니다');
                }
                
                this.isCapturing = false;
            }, 'image/jpeg', 0.85); // JPEG 품질 85%
            
        } catch (error) {
            console.error('Photo capture error:', error);
            this.isCapturing = false;
            
            if (window.showToast) {
                showToast('사진 촬영에 실패했습니다', 'error');
            }
        }
    }
    
    showCapturePreview(blob) {
        const previewSection = document.getElementById('capturePreview');
        const capturedImage = document.getElementById('capturedImage');
        
        if (previewSection && capturedImage) {
            // Blob을 이미지 URL로 변환
            const imageUrl = URL.createObjectURL(blob);
            capturedImage.src = imageUrl;
            
            // 미리보기 표시
            previewSection.style.display = 'block';
            
            // 이전 URL 정리 (메모리 누수 방지)
            setTimeout(() => {
                if (capturedImage.src !== imageUrl) {
                    URL.revokeObjectURL(imageUrl);
                }
            }, 1000);
        }
    }
    
    hideCameraView() {
        const cameraContainer = document.querySelector('.camera-container');
        if (cameraContainer) {
            cameraContainer.style.display = 'none';
        }
        
        // 카메라 스트림 일시 정지 (완전 정지는 안함)
        if (this.video) {
            this.video.pause();
        }
    }
    
    showCameraView() {
        const cameraContainer = document.querySelector('.camera-container');
        if (cameraContainer) {
            cameraContainer.style.display = 'block';
        }
        
        // 카메라 스트림 재시작
        if (this.video && this.stream) {
            this.video.play();
        }
    }
    
    retakePhoto() {
        // 미리보기 숨기기
        const previewSection = document.getElementById('capturePreview');
        if (previewSection) {
            previewSection.style.display = 'none';
        }
        
        // 카메라 뷰 다시 표시
        this.showCameraView();
        
        // 캡처된 이미지 정리
        this.capturedImageBlob = null;
        
        const capturedImage = document.getElementById('capturedImage');
        if (capturedImage && capturedImage.src) {
            URL.revokeObjectURL(capturedImage.src);
            capturedImage.src = '';
        }
        
        // 다시 촬영 이벤트 발생
        this.dispatchRetakeEvent();
    }
    
    usePhoto() {
        if (!this.capturedImageBlob) {
            if (window.showToast) {
                showToast('사용할 사진이 없습니다', 'error');
            }
            return;
        }
        
        // 사진 사용 확인 이벤트 발생
        this.dispatchUsePhotoEvent();
        
        if (window.showToast) {
            showToast('사진이 선택되었습니다! ✓', 'success');
        }
    }
    
    handleCameraError(error) {
        let errorMessage = '카메라에 접근할 수 없습니다.';
        
        switch (error.name) {
            case 'NotAllowedError':
                errorMessage = '카메라 권한을 허용해주세요. 브라우저 설정에서 카메라 권한을 확인해주세요.';
                break;
            case 'NotFoundError':
                errorMessage = '카메라를 찾을 수 없습니다. 기기에 카메라가 연결되어 있는지 확인해주세요.';
                break;
            case 'NotReadableError':
                errorMessage = '카메라가 다른 앱에서 사용 중입니다. 다른 앱을 종료하고 다시 시도해주세요.';
                break;
            case 'OverconstrainedError':
                errorMessage = '요청한 카메라 설정을 지원하지 않습니다.';
                break;
            case 'SecurityError':
                errorMessage = '보안상의 이유로 카메라에 접근할 수 없습니다. HTTPS 연결을 확인해주세요.';
                break;
            case 'AbortError':
                errorMessage = '카메라 접근이 중단되었습니다.';
                break;
            default:
                errorMessage = `카메라 오류: ${error.message || '알 수 없는 오류'}`;
        }
        
        this.showError(errorMessage);
        this.hideCameraControls();
    }
    
    showError(message) {
        // 에러 메시지 표시
        const cameraContainer = document.querySelector('.camera-container');
        if (cameraContainer) {
            let errorDiv = cameraContainer.querySelector('.camera-error');
            
            if (!errorDiv) {
                errorDiv = document.createElement('div');
                errorDiv.className = 'camera-error';
                cameraContainer.appendChild(errorDiv);
            }
            
            errorDiv.innerHTML = `
                <div class="error-content">
                    <div class="error-icon">📷</div>
                    <h3 class="error-title">카메라 오류</h3>
                    <p class="error-message">${message}</p>
                    <button class="btn btn-primary" onclick="window.cameraCapture.startCamera()">
                        다시 시도하기
                    </button>
                </div>
            `;
            
            errorDiv.style.cssText = `
                position: absolute;
                top: 0;
                left: 0;
                right: 0;
                bottom: 0;
                background: rgba(0, 0, 0, 0.8);
                color: white;
                display: flex;
                align-items: center;
                justify-content: center;
                z-index: 10;
                text-align: center;
                padding: 20px;
            `;
        }
        
        if (window.showToast) {
            showToast(message, 'error');
        }
    }
    
    hideError() {
        const errorDiv = document.querySelector('.camera-error');
        if (errorDiv) {
            errorDiv.remove();
        }
    }
    
    showCameraControls() {
        const controls = document.querySelector('.camera-controls');
        if (controls) {
            controls.style.display = 'flex';
        }
    }
    
    hideCameraControls() {
        const controls = document.querySelector('.camera-controls');
        if (controls) {
            controls.style.display = 'none';
        }
    }
    
    dispatchCaptureEvent() {
        const event = new CustomEvent('photoTaken', {
            detail: {
                blob: this.capturedImageBlob,
                timestamp: Date.now()
            }
        });
        document.dispatchEvent(event);
    }
    
    dispatchRetakeEvent() {
        const event = new CustomEvent('photoRetaken', {
            detail: {
                timestamp: Date.now()
            }
        });
        document.dispatchEvent(event);
    }
    
    dispatchUsePhotoEvent() {
        const event = new CustomEvent('photoSelected', {
            detail: {
                blob: this.capturedImageBlob,
                timestamp: Date.now()
            }
        });
        document.dispatchEvent(event);
    }
    
    // 외부에서 호출 가능한 메서드들
    getCapturedBlob() {
        return this.capturedImageBlob;
    }
    
    hasCapturedPhoto() {
        return this.capturedImageBlob !== null;
    }
    
    reset() {
        this.retakePhoto();
    }
    
    destroy() {
        this.stopCamera();
        this.capturedImageBlob = null;
        
        // 이벤트 리스너 제거
        const captureBtn = document.getElementById('capturePhoto');
        const switchBtn = document.getElementById('switchCamera');
        const retakeBtn = document.getElementById('retakePhoto');
        const retakeBtn2 = document.getElementById('retakePhotoBtn');
        const useBtn = document.getElementById('usePhoto');
        
        [captureBtn, switchBtn, retakeBtn, retakeBtn2, useBtn].forEach(btn => {
            if (btn) {
                btn.replaceWith(btn.cloneNode(true));
            }
        });
    }
}

// 카메라 관련 유틸리티 함수들
const CameraUtils = {
    // 이미지 크기 최적화
    resizeImage(blob, maxWidth = 1080, maxHeight = 1440, quality = 0.85) {
        return new Promise((resolve) => {
            const canvas = document.createElement('canvas');
            const ctx = canvas.getContext('2d');
            const img = new Image();
            
            img.onload = function() {
                // 비율 유지하면서 리사이즈
                let { width, height } = this;
                
                if (width > maxWidth) {
                    height = (height * maxWidth) / width;
                    width = maxWidth;
                }
                
                if (height > maxHeight) {
                    width = (width * maxHeight) / height;
                    height = maxHeight;
                }
                
                canvas.width = width;
                canvas.height = height;
                
                // 이미지 품질 개선
                ctx.imageSmoothingEnabled = true;
                ctx.imageSmoothingQuality = 'high';
                
                ctx.drawImage(this, 0, 0, width, height);
                
                canvas.toBlob(resolve, 'image/jpeg', quality);
            };
            
            img.src = URL.createObjectURL(blob);
        });
    },
    
    // 이미지 EXIF 방향 정보 처리
    getImageOrientation(blob) {
        return new Promise((resolve) => {
            const reader = new FileReader();
            reader.onload = function(e) {
                const view = new DataView(e.target.result);
                
                if (view.getUint16(0, false) !== 0xFFD8) {
                    resolve(1); // JPEG가 아닌 경우 기본값
                    return;
                }
                
                const length = view.byteLength;
                let offset = 2;
                
                while (offset < length) {
                    const marker = view.getUint16(offset, false);
                    offset += 2;
                    
                    if (marker === 0xFFE1) {
                        const exifLength = view.getUint16(offset, false);
                        offset += 2;
                        
                        if (view.getUint32(offset, false) === 0x45786966) { // "Exif"
                            // EXIF 데이터 파싱하여 방향 정보 추출
                            // 복잡한 구현이므로 기본값 반환
                            resolve(1);
                            return;
                        }
                    }
                    
                    offset += view.getUint16(offset, false);
                }
                
                resolve(1); // 방향 정보 없음
            };
            
            reader.readAsArrayBuffer(blob);
        });
    },
    
    // 브라우저 카메라 지원 여부 확인
    isCameraSupported() {
        return !!(navigator.mediaDevices && navigator.mediaDevices.getUserMedia);
    },
    
    // 사용 가능한 카메라 목록 가져오기
    async getAvailableCameras() {
        try {
            const devices = await navigator.mediaDevices.enumerateDevices();
            return devices.filter(device => device.kind === 'videoinput');
        } catch (error) {
            console.error('Camera enumeration error:', error);
            return [];
        }
    }
};

// 전역 인스턴스 생성 (페이지 로드 시)
let cameraCapture = null;

// DOM이 준비되면 카메라 초기화
document.addEventListener('DOMContentLoaded', function() {
    const cameraElement = document.getElementById('cameraPreview');
    if (cameraElement) {
        cameraCapture = new CameraCapture();
        
        // 전역 참조 설정 (디버깅 및 외부 호출용)
        window.cameraCapture = cameraCapture;
    }
});

// 페이지 언로드 시 정리
window.addEventListener('beforeunload', function() {
    if (cameraCapture) {
        cameraCapture.destroy();
    }
});

// 모바일 환경에서 화면 방향 변경 시 처리
window.addEventListener('orientationchange', function() {
    if (cameraCapture) {
        // 방향 변경 후 잠시 대기한 다음 카메라 재설정
        setTimeout(() => {
            cameraCapture.setupCanvas();
        }, 100);
    }
});

// Visibility API를 사용한 탭 전환 처리
document.addEventListener('visibilitychange', function() {
    if (cameraCapture) {
        if (document.hidden) {
            // 탭이 숨겨지면 카메라 일시 정지
            if (cameraCapture.video) {
                cameraCapture.video.pause();
            }
        } else {
            // 탭이 다시 활성화되면 카메라 재시작
            if (cameraCapture.video && cameraCapture.stream) {
                cameraCapture.video.play();
            }
        }
    }
});

// 사진 촬영 관련 이벤트 리스너 예시
document.addEventListener('photoTaken', function(event) {
    console.log('Photo taken:', event.detail);
    
    // 폼 유효성 검사 트리거 등의 추가 작업
    if (typeof checkFormValidity === 'function') {
        checkFormValidity();
    }
});

document.addEventListener('photoSelected', function(event) {
    console.log('Photo selected:', event.detail);
    
    // 선택된 사진을 폼에 첨부하는 로직 등
    if (typeof attachPhotoToForm === 'function') {
        attachPhotoToForm(event.detail.blob);
    }
});

// 앨범 업로드 차단 (보안 강화)
document.addEventListener('change', function(event) {
    const target = event.target;
    
    // file input 요소에서 앨범 선택 시도 차단
    if (target.type === 'file' && target.accept && target.accept.includes('image')) {
        event.preventDefault();
        target.value = '';
        
        if (window.showToast) {
            showToast('앨범에서 선택할 수 없습니다. 즉석 촬영만 가능합니다.', 'warning');
        }
        
        console.warn('Album upload blocked - instant camera capture only');
    }
});

// 드래그 앤 드롭 이미지 업로드 차단
document.addEventListener('dragover', function(event) {
    event.preventDefault();
});

document.addEventListener('drop', function(event) {
    event.preventDefault();
    
    // 이미지 파일 드롭 시도 차단
    const files = Array.from(event.dataTransfer.files);
    const hasImageFile = files.some(file => file.type.startsWith('image/'));
    
    if (hasImageFile) {
        if (window.showToast) {
            showToast('이미지 업로드는 허용되지 않습니다. 즉석 촬영만 가능합니다.', 'warning');
        }
        
        console.warn('Image drop blocked - instant camera capture only');
    }
});

// 클립보드 이미지 붙여넣기 차단
document.addEventListener('paste', function(event) {
    const items = Array.from(event.clipboardData.items);
    const hasImageItem = items.some(item => item.type.startsWith('image/'));
    
    if (hasImageItem) {
        event.preventDefault();
        
        if (window.showToast) {
            showToast('이미지 붙여넣기는 허용되지 않습니다. 즉석 촬영만 가능합니다.', 'warning');
        }
        
        console.warn('Image paste blocked - instant camera capture only');
    }
});

// 개발자 도구 등에서 직접 파일 선택 시도 차단을 위한 추가 보안
Object.defineProperty(HTMLInputElement.prototype, 'files', {
    set: function(files) {
        if (this.type === 'file' && this.accept && this.accept.includes('image')) {
            console.warn('Direct file assignment blocked - instant camera capture only');
            return;
        }
        
        // 원래 setter 호출
        Object.getOwnPropertyDescriptor(HTMLInputElement.prototype, 'files').set.call(this, files);
    },
    configurable: true
});