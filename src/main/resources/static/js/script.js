// 掲示板アプリケーション - JavaScript

document.addEventListener('DOMContentLoaded', function() {
    // ページ読み込み時のアニメーション
    document.body.classList.add('fade-in');
    
    // テーマシステムの初期化
    initThemeSystem();
    
    // アラートの自動非表示
    autoHideAlerts();
    
    // フォームバリデーション
    initFormValidation();
    
    // 検索フォームの機能強化
    enhanceSearchForm();
    
    // ツールチップの初期化
    initTooltips();
    
    // スムーススクロール
    initSmoothScroll();
});

/**
 * アラートの自動非表示
 */
function autoHideAlerts() {
    const alerts = document.querySelectorAll('.alert-dismissible');
    alerts.forEach(alert => {
        // 5秒後に自動で非表示
        setTimeout(() => {
            const bsAlert = new bootstrap.Alert(alert);
            bsAlert.close();
        }, 5000);
    });
}

/**
 * フォームバリデーション
 */
function initFormValidation() {
    const forms = document.querySelectorAll('form');
    forms.forEach(form => {
        form.addEventListener('submit', function(event) {
            if (!form.checkValidity()) {
                event.preventDefault();
                event.stopPropagation();
            }
            form.classList.add('was-validated');
        });
    });
}

/**
 * 検索フォームの機能強化
 */
function enhanceSearchForm() {
    const searchInput = document.querySelector('input[name="keyword"]');
    if (searchInput) {
        // Enterキーでの検索
        searchInput.addEventListener('keypress', function(e) {
            if (e.key === 'Enter') {
                e.preventDefault();
                this.closest('form').submit();
            }
        });
        
        // 検索履歴の保存（ローカルストレージ）
        searchInput.addEventListener('input', function() {
            const value = this.value.trim();
            if (value.length > 2) {
                saveSearchHistory(value);
            }
        });
        
        // 検索候補の表示
        showSearchSuggestions(searchInput);
    }
}

/**
 * 検索履歴の保存
 */
function saveSearchHistory(keyword) {
    let history = JSON.parse(localStorage.getItem('searchHistory') || '[]');
    
    // 重複を削除
    history = history.filter(item => item !== keyword);
    
    // 先頭に追加
    history.unshift(keyword);
    
    // 最大10件まで保存
    history = history.slice(0, 10);
    
    localStorage.setItem('searchHistory', JSON.stringify(history));
}

/**
 * 検索候補の表示
 */
function showSearchSuggestions(input) {
    const history = JSON.parse(localStorage.getItem('searchHistory') || '[]');
    
    if (history.length === 0) return;
    
    // データリストを作成
    const datalist = document.createElement('datalist');
    datalist.id = 'searchSuggestions';
    
    history.forEach(item => {
        const option = document.createElement('option');
        option.value = item;
        datalist.appendChild(option);
    });
    
    input.setAttribute('list', 'searchSuggestions');
    input.parentNode.appendChild(datalist);
}

/**
 * ツールチップの初期化
 */
function initTooltips() {
    const tooltipTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="tooltip"]'));
    tooltipTriggerList.map(function(tooltipTriggerEl) {
        return new bootstrap.Tooltip(tooltipTriggerEl);
    });
}

/**
 * スムーススクロール
 */
function initSmoothScroll() {
    document.querySelectorAll('a[href^="#"]').forEach(anchor => {
        anchor.addEventListener('click', function(e) {
            e.preventDefault();
            const target = document.querySelector(this.getAttribute('href'));
            if (target) {
                target.scrollIntoView({
                    behavior: 'smooth',
                    block: 'start'
                });
            }
        });
    });
}

/**
 * 削除確認ダイアログ
 */
function confirmDelete(button) {
    const postId = button.getAttribute('data-post-id');
    const postTitle = button.getAttribute('data-post-title');
    
    // カスタム確認ダイアログ
    showConfirmModal(
        '投稿の削除',
        `「${postTitle}」を削除してもよろしいですか？\n\nこの操作は取り消すことができません。`,
        'danger',
        function() {
            // 削除処理
            const form = document.createElement('form');
            form.method = 'POST';
            form.action = `/posts/${postId}/delete`;
            document.body.appendChild(form);
            form.submit();
        }
    );
}

/**
 * カスタム確認モーダル
 */
function showConfirmModal(title, message, type = 'primary', onConfirm = null) {
    // 既存のモーダルがあれば削除
    const existingModal = document.getElementById('customConfirmModal');
    if (existingModal) {
        existingModal.remove();
    }
    
    // モーダルHTML作成
    const modalHtml = `
        <div class="modal fade" id="customConfirmModal" tabindex="-1">
            <div class="modal-dialog">
                <div class="modal-content">
                    <div class="modal-header">
                        <h5 class="modal-title">
                            <i class="fas fa-exclamation-triangle text-warning me-2"></i>
                            ${title}
                        </h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                    </div>
                    <div class="modal-body">
                        <p style="white-space: pre-line;">${message}</p>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">
                            キャンセル
                        </button>
                        <button type="button" class="btn btn-${type}" id="confirmButton">
                            <i class="fas fa-check me-2"></i>確認
                        </button>
                    </div>
                </div>
            </div>
        </div>
    `;
    
    // モーダルをDOMに追加
    document.body.insertAdjacentHTML('beforeend', modalHtml);
    
    const modal = new bootstrap.Modal(document.getElementById('customConfirmModal'));
    
    // 確認ボタンのイベント
    document.getElementById('confirmButton').addEventListener('click', function() {
        if (onConfirm) {
            onConfirm();
        }
        modal.hide();
    });
    
    // モーダル非表示時にDOMから削除
    document.getElementById('customConfirmModal').addEventListener('hidden.bs.modal', function() {
        this.remove();
    });
    
    modal.show();
}

/**
 * 成功メッセージの表示
 */
function showSuccessMessage(message) {
    showMessage(message, 'success');
}

/**
 * エラーメッセージの表示
 */
function showErrorMessage(message) {
    showMessage(message, 'danger');
}

/**
 * メッセージの表示
 */
function showMessage(message, type = 'info') {
    // 既存のメッセージがあれば削除
    const existingMessage = document.querySelector('.dynamic-message');
    if (existingMessage) {
        existingMessage.remove();
    }
    
    const alertHtml = `
        <div class="alert alert-${type} alert-dismissible fade show dynamic-message" role="alert">
            <i class="fas fa-${type === 'success' ? 'check-circle' : type === 'danger' ? 'exclamation-circle' : 'info-circle'} me-2"></i>
            ${message}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
    `;
    
    const container = document.querySelector('.container');
    if (container) {
        container.insertAdjacentHTML('afterbegin', alertHtml);
        
        // 5秒後に自動削除
        setTimeout(() => {
            const alert = document.querySelector('.dynamic-message');
            if (alert) {
                const bsAlert = new bootstrap.Alert(alert);
                bsAlert.close();
            }
        }, 5000);
    }
}

/**
 * ローディング表示
 */
function showLoading(element) {
    const originalContent = element.innerHTML;
    element.innerHTML = '<span class="loading"></span> 処理中...';
    element.disabled = true;
    
    return function hideLoading() {
        element.innerHTML = originalContent;
        element.disabled = false;
    };
}

/**
 * 文字数カウンター（汎用）
 */
function setupCharCounter(inputId, counterId, maxLength) {
    const input = document.getElementById(inputId);
    const counter = document.getElementById(counterId);
    
    if (!input || !counter) return;
    
    function updateCount() {
        const currentLength = input.value.length;
        counter.textContent = currentLength;
        
        // 色の変更
        const parent = counter.parentElement;
        parent.classList.remove('text-warning', 'text-danger');
        
        if (currentLength > maxLength * 0.9) {
            parent.classList.add('text-warning');
        }
        
        if (currentLength >= maxLength) {
            parent.classList.add('text-danger');
            parent.classList.remove('text-warning');
        }
    }
    
    input.addEventListener('input', updateCount);
    updateCount(); // 初期化
}

/**
 * 日付フォーマット
 */
function formatDate(dateString) {
    const date = new Date(dateString);
    const now = new Date();
    const diff = now - date;
    
    // 1分未満
    if (diff < 60000) {
        return 'たった今';
    }
    
    // 1時間未満
    if (diff < 3600000) {
        const minutes = Math.floor(diff / 60000);
        return `${minutes}分前`;
    }
    
    // 24時間未満
    if (diff < 86400000) {
        const hours = Math.floor(diff / 3600000);
        return `${hours}時間前`;
    }
    
    // それ以外は通常の日付表示
    return date.toLocaleDateString('ja-JP', {
        year: 'numeric',
        month: 'numeric',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
    });
}

/**
 * デバウンス関数
 */
function debounce(func, wait) {
    let timeout;
    return function executedFunction(...args) {
        const later = () => {
            clearTimeout(timeout);
            func(...args);
        };
        clearTimeout(timeout);
        timeout = setTimeout(later, wait);
    };
}

/**
 * エラーハンドリング
 */
window.addEventListener('error', function(e) {
    console.error('JavaScript Error:', e.error);
    // 本番環境では詳細なエラーを表示しない
    if (window.location.hostname !== 'localhost') {
        showErrorMessage('予期しないエラーが発生しました。ページを再読み込みしてください。');
    }
});

/**
 * テーマシステムの初期化
 */
function initThemeSystem() {
    // 保存されたテーマを読み込み（最初に実行）
    loadSavedTheme();
    
    // テーマ切り替えボタンを作成
    createThemeToggleButton();
    
    // システムテーマ変更の監視
    if (window.matchMedia) {
        window.matchMedia('(prefers-color-scheme: dark)').addEventListener('change', function(e) {
            // 自動切り替えが無効でない場合のみ反応
            if (localStorage.getItem('autoThemeDisabled') !== 'true') {
                const newTheme = e.matches ? 'dark' : 'light';
                setTheme(newTheme);
                saveTheme(newTheme);
            }
        });
    }
    
    // 日の出・日の入り時刻に基づく自動切り替えを初期化
    initAutoThemeSwitch();
}

/**
 * テーマ切り替えボタンの作成
 */
function createThemeToggleButton() {
    // ナビゲーションバーのボタンを設定
    const navbarToggle = document.getElementById('navbar-theme-toggle');
    if (navbarToggle) {
        navbarToggle.addEventListener('click', toggleTheme);
    }
    
    // フローティングボタンも作成（モバイル用）
    const themeToggle = document.createElement('div');
    themeToggle.className = 'theme-toggle d-md-none';
    themeToggle.innerHTML = `
        <i class="fas fa-moon" id="theme-icon"></i>
        <span id="theme-text">ダーク</span>
    `;
    
    themeToggle.addEventListener('click', toggleTheme);
    document.body.appendChild(themeToggle);
}

/**
 * テーマの切り替え
 */
function toggleTheme() {
    const currentTheme = document.documentElement.getAttribute('data-theme');
    const newTheme = currentTheme === 'dark' ? 'light' : 'dark';
    
    setTheme(newTheme);
    saveTheme(newTheme);
    
    // 自動切り替えを無効化（手動で切り替えた場合）
    localStorage.setItem('autoThemeDisabled', 'true');
}

/**
 * テーマの設定
 */
function setTheme(theme) {
    // ナビゲーションバーのアイコンとテキスト
    const navbarThemeIcon = document.getElementById('navbar-theme-icon');
    const navbarThemeText = document.getElementById('navbar-theme-text');
    
    // フローティングボタンのアイコンとテキスト
    const themeIcon = document.getElementById('theme-icon');
    const themeText = document.getElementById('theme-text');
    
    if (theme === 'dark') {
        document.documentElement.setAttribute('data-theme', 'dark');
        
        // ナビゲーションバーのボタンを更新
        if (navbarThemeIcon) {
            navbarThemeIcon.className = 'fas fa-sun me-1';
        }
        if (navbarThemeText) {
            navbarThemeText.textContent = 'ライト';
        }
        
        // フローティングボタンを更新
        if (themeIcon) {
            themeIcon.className = 'fas fa-sun';
        }
        if (themeText) {
            themeText.textContent = 'ライト';
        }
    } else {
        document.documentElement.removeAttribute('data-theme');
        
        // ナビゲーションバーのボタンを更新
        if (navbarThemeIcon) {
            navbarThemeIcon.className = 'fas fa-moon me-1';
        }
        if (navbarThemeText) {
            navbarThemeText.textContent = 'ダーク';
        }
        
        // フローティングボタンを更新
        if (themeIcon) {
            themeIcon.className = 'fas fa-moon';
        }
        if (themeText) {
            themeText.textContent = 'ダーク';
        }
    }
}

/**
 * テーマの保存
 */
function saveTheme(theme) {
    localStorage.setItem('theme', theme);
}

/**
 * 保存されたテーマの読み込み
 */
function loadSavedTheme() {
    const savedTheme = localStorage.getItem('theme');
    if (savedTheme) {
        setTheme(savedTheme);
    } else {
        // システムの設定を確認
        const prefersDark = window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches;
        const defaultTheme = prefersDark ? 'dark' : 'light';
        setTheme(defaultTheme);
        saveTheme(defaultTheme);
    }
}

/**
 * 日の出・日の入り時刻に基づく自動切り替えの初期化
 */
function initAutoThemeSwitch() {
    // 自動切り替えが無効化されている場合はスキップ
    if (localStorage.getItem('autoThemeDisabled') === 'true') {
        return;
    }
    
    // 位置情報を取得して日の出・日の入り時刻を計算
    if (navigator.geolocation) {
        navigator.geolocation.getCurrentPosition(
            position => {
                const { latitude, longitude } = position.coords;
                calculateSunTimes(latitude, longitude);
            },
            error => {
                console.log('位置情報の取得に失敗しました。デフォルトの時刻を使用します。');
                // デフォルトの時刻（東京）を使用
                useDefaultSunTimes();
            }
        );
    } else {
        console.log('位置情報がサポートされていません。デフォルトの時刻を使用します。');
        useDefaultSunTimes();
    }
}

/**
 * 日の出・日の入り時刻の計算
 */
function calculateSunTimes(latitude, longitude) {
    const now = new Date();
    const sunTimes = getSunTimes(now, latitude, longitude);
    
    checkAndSetAutoTheme(sunTimes.sunrise, sunTimes.sunset);
    
    // 1分ごとにチェック
    setInterval(() => {
        const currentTime = new Date();
        const currentSunTimes = getSunTimes(currentTime, latitude, longitude);
        checkAndSetAutoTheme(currentSunTimes.sunrise, currentSunTimes.sunset);
    }, 60000);
}

/**
 * デフォルトの日の出・日の入り時刻を使用
 */
function useDefaultSunTimes() {
    // 東京の平均的な時刻を使用
    const now = new Date();
    const sunrise = new Date(now);
    sunrise.setHours(6, 0, 0, 0); // 6:00
    
    const sunset = new Date(now);
    sunset.setHours(18, 0, 0, 0); // 18:00
    
    checkAndSetAutoTheme(sunrise, sunset);
    
    // 1分ごとにチェック
    setInterval(() => {
        const currentTime = new Date();
        const currentSunrise = new Date(currentTime);
        currentSunrise.setHours(6, 0, 0, 0);
        
        const currentSunset = new Date(currentTime);
        currentSunset.setHours(18, 0, 0, 0);
        
        checkAndSetAutoTheme(currentSunrise, currentSunset);
    }, 60000);
}

/**
 * 自動テーマ切り替えのチェックと設定
 */
function checkAndSetAutoTheme(sunrise, sunset) {
    // 自動切り替えが無効化されている場合はスキップ
    if (localStorage.getItem('autoThemeDisabled') === 'true') {
        return;
    }
    
    const now = new Date();
    const shouldBeDark = now < sunrise || now > sunset;
    const currentTheme = document.documentElement.getAttribute('data-theme');
    
    if (shouldBeDark && currentTheme !== 'dark') {
        setTheme('dark');
        saveTheme('dark');
        showSuccessMessage('ダークモードに自動切り替えしました');
    } else if (!shouldBeDark && currentTheme === 'dark') {
        setTheme('light');
        saveTheme('light');
        showSuccessMessage('ライトモードに自動切り替えしました');
    }
}

/**
 * 簡易的な日の出・日の入り時刻計算
 */
function getSunTimes(date, latitude, longitude) {
    // 簡易計算（実際の天文計算ではありませんが、デモ用途には十分）
    const dayOfYear = Math.floor((date - new Date(date.getFullYear(), 0, 0)) / 86400000);
    const p = Math.asin(0.39795 * Math.cos(0.98563 * (dayOfYear - 173) * Math.PI / 180));
    
    const argument = -Math.tan(latitude * Math.PI / 180) * Math.tan(p);
    let hourAngle = Math.acos(Math.max(-1, Math.min(1, argument)));
    
    const sunrise = new Date(date);
    const sunset = new Date(date);
    
    const sunriseHour = 12 - (hourAngle * 12 / Math.PI) - (longitude / 15);
    const sunsetHour = 12 + (hourAngle * 12 / Math.PI) - (longitude / 15);
    
    sunrise.setHours(Math.floor(sunriseHour), (sunriseHour % 1) * 60, 0, 0);
    sunset.setHours(Math.floor(sunsetHour), (sunsetHour % 1) * 60, 0, 0);
    
    return { sunrise, sunset };
}

/**
 * 自動テーマ切り替えの再有効化
 */
function enableAutoTheme() {
    localStorage.removeItem('autoThemeDisabled');
    initAutoThemeSwitch();
    showSuccessMessage('自動テーマ切り替えを有効にしました');
}

// ユーティリティ関数をグローバルに公開
window.KeijimanUtils = {
    showSuccessMessage,
    showErrorMessage,
    showConfirmModal,
    showLoading,
    setupCharCounter,
    formatDate,
    debounce,
    toggleTheme,
    setTheme,
    enableAutoTheme
};
