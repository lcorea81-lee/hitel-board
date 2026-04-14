/* 하이텔 축구 아카이브 — board.js */
document.addEventListener('DOMContentLoaded', function () {

    /* ── 햄버거 메뉴 토글 ── */
    const toggle = document.getElementById('navToggle');
    const nav    = document.getElementById('boardNav');
    if (toggle && nav) {
        toggle.addEventListener('click', function () {
            const open = nav.classList.toggle('open');
            toggle.classList.toggle('open', open);
            toggle.setAttribute('aria-expanded', open);
        });
        // 네비 링크 클릭 시 닫기
        nav.querySelectorAll('a').forEach(function (a) {
            a.addEventListener('click', function () {
                nav.classList.remove('open');
                toggle.classList.remove('open');
            });
        });
        // 바깥 클릭 시 닫기
        document.addEventListener('click', function (e) {
            if (!toggle.contains(e.target) && !nav.contains(e.target)) {
                nav.classList.remove('open');
                toggle.classList.remove('open');
            }
        });
    }

    /* ── 날짜 유효성 검사 ── */
    const form = document.getElementById('searchForm');
    if (form) {
        form.addEventListener('submit', function (e) {
            const from = form.querySelector('[name="dateFrom"]');
            const to   = form.querySelector('[name="dateTo"]');
            if (from && to && from.value && to.value && from.value > to.value) {
                e.preventDefault();
                alert('시작일이 종료일보다 늦을 수 없습니다.');
                from.focus();
            }
        });
        // Enter 키 검색
        const kw = form.querySelector('.inp-keyword');
        if (kw) {
            kw.addEventListener('keydown', function (e) {
                if (e.key === 'Enter') { e.preventDefault(); form.submit(); }
            });
        }
    }

    /* ── 본문 키워드 하이라이트 ── */
    const bodyEl = document.querySelector('.post-body pre');
    const kw = new URLSearchParams(location.search).get('keyword');
    if (bodyEl && kw && kw.trim()) {
        const esc = kw.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
        bodyEl.innerHTML = bodyEl.textContent.replace(
            new RegExp('(' + esc + ')', 'gi'),
            '<mark style="background:rgba(251,191,36,.2);color:#fbbf24;border-radius:2px;padding:0 2px;">$1</mark>'
        );
    }

    /* ── iOS 안전 영역 대응 ── */
    document.documentElement.style.setProperty(
        '--safe-bottom', 'env(safe-area-inset-bottom, 0px)'
    );
});
