<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <title>PLAN B - E-Book Reader</title>

    <!-- 폰트 -->
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Noto+Sans+KR:wght@300;400;500;700&display=swap" rel="stylesheet">

    <!-- 아이콘 -->
    <link rel="stylesheet"
          href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.2/css/all.min.css"
          crossorigin="anonymous" referrerpolicy="no-referrer" />

    <!-- E-book 전용 CSS -->
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/resources/css/ebook.css"/>

    <!-- jQuery -->
    <script src="https://code.jquery.com/jquery-3.7.1.min.js"></script>
</head>
<body>
<div id="ebookWrapper" class="ebook-wrapper theme-light">
    <header class="ebook-header">
        <div class="book-meta">
            <div class="book-title">조용한 몰입의 작업 공간</div>
            <div class="book-sub">
                <span class="book-author">정세현</span>
                <span class="dot">•</span>
                <span class="book-publisher">PLAN B 북마켓</span>
            </div>
        </div>
        <div class="reading-info">
            <span id="readingStatus">1 / 1 페이지</span>
        </div>
    </header>

    <main class="ebook-main">
        <section class="ebook-reader" id="ebookReader">
            <!-- 실제 책 화면 -->
            <div class="ebook-book" id="ebookBook">
                <!-- 컬럼으로 흐르는 전체 내용 -->
                <div class="ebook-page-columns" id="pageColumns"></div>

                <!-- 좌/우 클릭 영역 -->
                <div class="click-zone click-prev" id="zonePrev" title="이전 페이지"></div>
                <div class="click-zone click-next" id="zoneNext" title="다음 페이지"></div>
            </div>

            <!-- 하단 컨트롤 바 -->
            <div class="control-bar" id="controlBar">
                <div class="control-item" id="btnTheme" title="배경색 변경">
                    <i class="fa-solid fa-circle-half-stroke"></i>
                    <span>배경</span>
                </div>

                <div class="control-item font-controls">
                    <button type="button" class="control-icon-btn" id="btnFontSmaller" title="폰트 크기 축소">
                        <i class="fa-solid fa-text-height"></i><span class="icon-label">−</span>
                    </button>
                    <button type="button" class="control-icon-btn" id="btnFontBigger" title="폰트 크기 확대">
                        <i class="fa-solid fa-text-height"></i><span class="icon-label">+</span>
                    </button>
                </div>

                <div class="control-item" id="btnPageJump" title="페이지 이동">
                    <i class="fa-solid fa-location-arrow"></i>
                    <span>이동</span>
                </div>

                <div class="page-indicator">
                    <span id="currentPageText">1-2</span>
                    <span>/</span>
                    <span id="totalPageText">2</span>
                </div>
            </div>

            <!-- 페이지 점프 패널 -->
            <div class="page-jump-panel" id="pageJumpPanel">
                <label for="pageJumpInput">이동할 페이지</label>
                <div class="page-jump-input-wrap">
                    <input type="number" id="pageJumpInput" min="1" value="1"/>
                    <button type="button" id="pageJumpGoBtn">GO</button>
                </div>
            </div>
        </section>
    </main>
</div>

<!-- E-book 전용 스크립트 -->
<script src="${pageContext.request.contextPath}/resources/js/ebook.js"></script>
</body>
</html>
