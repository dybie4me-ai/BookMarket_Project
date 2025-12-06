let spreadWidth = 0;   // 한 스프레드(좌+우 2페이지)가 차지하는 실제 가로폭

// ★ 실제로는 서버에서 내려주는 전체 HTML 문자열로 교체하면 됨
const bookContentHtml = ''
    + '<div class="page-cover">'
    + '  <img src="/resources/images/sample-cover.jpg" alt="도서 표지">'
    + '  <div class="page-cover-title">조용한 몰입의 작업 공간</div>'
    + '  <div class="page-cover-meta">정세현 · PLAN B 북마켓</div>'
    + '</div>'
    + '<h2>줄거리</h2>'
    + '<p>조용한 음악과 함께하는 작은 작업실. 시각디자인과 학생 세현은 이 공간에서'
    + ' 그림을 그리고, 책을 읽고, 사소한 것들을 기록한다.</p>'
    + '<p>어느 날, 북마켓에서 우연히 발견한 한 권의 책이 세현의 작업과 일상, 그리고 꿈을'
    + ' 완전히 바꾸어 놓는다.</p>'
    + '<h2>1. 몰입의 시작</h2>'
    + '<p>새벽빛이 작업실로 스며들 때, 세현은 어제 그려놓은 스케치들을 한 장씩 넘겨본다.'
    + ' 커피 한 잔과 플레이리스트 하나면, 오늘의 루틴은 충분히 시작될 준비가 되어 있다.</p>'
    + '<p>벽에는 좋아하는 포스터와 메모들이 빼곡히 붙어 있다.'
    + ' 그 모든 것이 세현에게는 \'아이디어의 서랍\'이다.</p>'
    + '<h2>2. 북마켓에서 찾은 영감</h2>'
    + '<p>북마켓의 통로를 걷다 보면, 예상치 못한 제목과 표지가 시선을 붙잡는다.'
    + ' 세현은 표지를 한참 바라보다가, 마치 상대가 먼저 말을 건네는 것 같은'
    + ' 느낌을 받을 때 책을 집어 들곤 한다.</p>'
    + '<p>이 E-book 뷰어는 그런 순간들을 디지털에서도 최대한 자연스럽게 느낄 수 있도록'
    + ' 설계되었다. 좌측 화면을 눌러 이전 장으로, 우측 화면을 눌러 다음 장으로 넘기면 된다.</p>';

$(function () {
    const $wrapper = $('#ebookWrapper');
    const $book = $('#ebookBook');
    const $columns = $('#pageColumns');

    const $zonePrev = $('#zonePrev');
    const $zoneNext = $('#zoneNext');

    const $btnTheme = $('#btnTheme');
    const $btnFontSmaller = $('#btnFontSmaller');
    const $btnFontBigger = $('#btnFontBigger');

    const $readingStatus = $('#readingStatus');
    const $currentPageText = $('#currentPageText');
    const $totalPageText = $('#totalPageText');

    const $pageJumpPanel = $('#pageJumpPanel');
    const $pageJumpInput = $('#pageJumpInput');
    const $pageJumpGoBtn = $('#pageJumpGoBtn');

    // 2페이지(좌/우) = 1스프레드
    let totalSpreads = 1;
    let currentSpread = 0; // 0-based
    let totalPages = 2;    // 좌우 페이지 합

    // 폰트 크기
    let currentFontSize = 18;
    const minFontSize = 14;
    const maxFontSize = 26;

    // 테마
    const themes = ['theme-light', 'theme-sepia', 'theme-soft', 'theme-dark'];
    let themeIndex = 0;

    /* ---------- 기본 렌더 ---------- */

    // 내용 채우기
    $columns.html(bookContentHtml);

    $columns.css('font-size', currentFontSize + 'px');

    /* ---------- 페이지 수 계산 & 인디케이터 ---------- */

    function recalcPagination() {
        const el = $columns[0];

        // 실제 보여지는 영역(두 페이지 전체 폭)
        const viewportWidth = $columns.innerWidth();

        if (!viewportWidth || !el.scrollWidth) {
            setTimeout(recalcPagination, 50);
            return;
        }

        // CSS 컬럼 정보 가져오기
        const style = window.getComputedStyle(el);
        const colGap = parseFloat(style.columnGap) || 0;
        const colCnt = parseInt(style.columnCount, 10) || 2;

        // 한 컬럼(=한 페이지) 폭 추정 (내용 영역 기준)
        const contentWidth = viewportWidth; // padding은 이미 포함된 상태
        const colWidth = (contentWidth - colGap) / colCnt;

        // ★ 수정 1: "컬럼 + 간격"을 두 번 이동하도록 스프레드 폭 계산
        const colAndGap = colWidth + colGap;
        spreadWidth = colAndGap * 2;   // => 2페이지(2컬럼) 만큼 이동

        // 이상할 때는 보이는 폭으로 대체
        if (!spreadWidth || spreadWidth <= 0 || !isFinite(spreadWidth)) {
            spreadWidth = viewportWidth;
        }

        const totalScrollable = el.scrollWidth;

        // 전체 스프레드 수 = 전체 너비 / 한 스프레드 폭
        totalSpreads = Math.max(1, Math.ceil(totalScrollable / spreadWidth));
        totalPages   = totalSpreads * 2;

        if (currentSpread >= totalSpreads) {
            currentSpread = totalSpreads - 1;
        }

        updateView(false);
    }


    function updateIndicators() {
        const leftPage = currentSpread * 2 + 1;
        const rightPage = Math.min(totalPages, leftPage + 1);

        $currentPageText.text(`${leftPage}-${rightPage}`);
        $totalPageText.text(totalPages);
        $readingStatus.text(`${leftPage} / ${totalPages} 페이지`);
    }

    // 페이드 전환 + 오른쪽 글자 안 보이게 스크롤 정렬
    function updateView(animated = true) {
        const el = $columns[0];
        if (!el) return;

        const viewportWidth = $columns.innerWidth();
        if (!viewportWidth) return;

        // ★ 수정 2: 항상 "한 스프레드 폭(spreadWidth)" 만큼만 이동
        const step = (spreadWidth && isFinite(spreadWidth) && spreadWidth > 0)
            ? spreadWidth
            : viewportWidth;

        let target = currentSpread * step;

        // 스크롤 한계값 보정 (오른쪽 끝 넘지 않게)
        const maxScroll = Math.max(0, el.scrollWidth - viewportWidth);
        if (target > maxScroll) target = maxScroll;
        if (target < 0) target = 0;

        // scroll-behavior: smooth 제거했으므로 그냥 점프
        $columns.scrollLeft(target);

        updateIndicators();
    }


    /* ---------- 페이지 이동 ---------- */

    function goPrev() {
        if (currentSpread > 0) {
            currentSpread--;
            updateView();
        }
    }

    function goNext() {
        if (currentSpread < totalSpreads - 1) {
            currentSpread++;
            updateView();
        }
    }

    $zonePrev.on('click', goPrev);
    $zoneNext.on('click', goNext);

    $(document).on('keydown', function (e) {
        if (e.key === 'ArrowLeft') {
            goPrev();
        } else if (e.key === 'ArrowRight') {
            goNext();
        }
    });

    /* ---------- 폰트 크기 / 테마 ---------- */

    function changeFont(delta) {
        currentFontSize = Math.min(
            maxFontSize,
            Math.max(minFontSize, currentFontSize + delta)
        );
        $columns.css('font-size', currentFontSize + 'px');

        // 폰트 바뀌면 컬럼 재배치 → 페이지 수 다시 계산
        setTimeout(recalcPagination, 120);
    }

    $btnFontSmaller.on('click', function (e) {
        e.stopPropagation();
        changeFont(-2);
    });

    $btnFontBigger.on('click', function (e) {
        e.stopPropagation();
        changeFont(2);
    });

    $btnTheme.on('click', function () {
        themeIndex = (themeIndex + 1) % themes.length;
        $wrapper.removeClass(themes.join(' ')).addClass(themes[themeIndex]);
    });

    /* ---------- 페이지 점프 ---------- */

    $('#btnPageJump').on('click', function (e) {
        e.stopPropagation();
        $pageJumpPanel.toggle();

        if ($pageJumpPanel.is(':visible')) {
            const leftPage = currentSpread * 2 + 1;
            $pageJumpInput.attr('max', totalPages);
            $pageJumpInput.val(leftPage);
            $pageJumpInput.focus().select();
        }
    });

    function goToPage(pageNumber) {
        if (!pageNumber || isNaN(pageNumber)) return;

        let p = parseInt(pageNumber, 10);
        if (p < 1) p = 1;
        if (p > totalPages) p = totalPages;

        currentSpread = Math.floor((p - 1) / 2);
        updateView();
    }

    $pageJumpGoBtn.on('click', function () {
        goToPage($pageJumpInput.val());
        $pageJumpPanel.hide();
    });

    $pageJumpInput.on('keydown', function (e) {
        if (e.key === 'Enter') {
            $pageJumpGoBtn.click();
        }
    });

    $(document).on('click', function (e) {
        if (!$(e.target).closest('#pageJumpPanel, #btnPageJump').length) {
            $pageJumpPanel.hide();
        }
    });

    /* ---------- 리사이즈 대응 ---------- */

    $(window).on('resize', function () {
        recalcPagination();
    });

    /* ---------- 초기 실행 ---------- */

    setTimeout(recalcPagination, 120);
});
