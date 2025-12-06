<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ page import="dao.planB_DAO, vo.planB_VO, java.util.ArrayList" %>

<%
request.setCharacterEncoding("UTF-8");

// 로그인 사용자 (나중에 세션으로 교체)
String loginUserId = "user01";

// 알림 메시지
String msgProfile = null;
String msgPassword = null;

// DAO 생성
planB_DAO dao = new planB_DAO();

// POST 요청 처리 (회원정보 / 비밀번호 변경)
if ("POST".equalsIgnoreCase(request.getMethod())) {
    String action = request.getParameter("action");
    
    if ("profile".equals(action)) {
        String name  = request.getParameter("name");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        
        int updated = dao.updateUserProfile(loginUserId, name, email, phone);
        if (updated > 0) {
            msgProfile = "회원 정보가 저장되었습니다.";
        } else {
            msgProfile = "회원 정보 저장에 실패했습니다.";
        }
        
    } else if ("password".equals(action)) {
        String currentPw = request.getParameter("currentPw");
        String newPw     = request.getParameter("newPw");
        String newPw2    = request.getParameter("newPw2");
        
        if (newPw != null && newPw.equals(newPw2)) {
            int updated = dao.updateUserPassword(loginUserId, currentPw, newPw);
            if (updated > 0) {
                msgPassword = "비밀번호가 변경되었습니다.";
            } else {
                msgPassword = "현재 비밀번호가 일치하지 않습니다.";
            }
        } else {
            msgPassword = "새 비밀번호와 확인이 일치하지 않습니다.";
        }
    }
}

// 화면에 사용할 데이터 로딩
planB_VO user = dao.getUserProfile(loginUserId);
ArrayList<planB_VO> readingList  = dao.getMyReadingList(loginUserId);
ArrayList<planB_VO> purchaseList = dao.getPurchaseHistory(loginUserId);
ArrayList<planB_VO> wishList     = dao.getWishlist(loginUserId);
ArrayList<planB_VO> reviewList   = dao.getMyReviews(loginUserId);
ArrayList<planB_VO> goalList     = dao.getMonthlyGoals(loginUserId);

// 프로필용 계산 값들
int totalMin   = (user != null) ? user.getTotalReadingMinutes() : 0;
int totalHour  = totalMin / 60;
int totalMinR  = totalMin % 60;

int weeklyMin  = (user != null) ? user.getWeeklyReadingMinutes() : 0;
int weeklyHour = weeklyMin / 60;
int weeklyMinR = weeklyMin % 60;

int purchasedCnt     = (user != null) ? user.getPurchasedBookCount() : 0;
int reviewCnt        = (user != null) ? user.getReviewCount() : 0;
int monthlyCompleted = (user != null) ? user.getMonthlyCompletedBooks() : 0;
int monthlyGoal      = (user != null) ? user.getMonthlyGoalBooks() : 0;
double overallRate   = (user != null) ? user.getOverallProgressRate() : 0.0;

String userName = "홍길동";
String avatarInitial = "홍";
if (user != null && user.getName() != null && user.getName().length() > 0) {
    userName = user.getName();
    avatarInitial = userName.substring(0, 1);
}
%>

<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<title>PLAN B - 마이페이지</title>

<link rel="preconnect" href="https://fonts.googleapis.com">
<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
<link
	href="https://fonts.googleapis.com/css2?family=Noto+Sans+KR:wght@300;400;500;700&display=swap"
	rel="stylesheet">

<link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/mypage.css">
</head>
<body>
	<div class="wrap">

		<!-- 헤더 -->
		<header class="header">
			<div class="header-inner">
				<div class="logo-area">
					<div class="logo-box">
						<span>PLAN B</span>
					</div>
					<ul class="gnb">
						<li>메인</li>
						<li>카테고리</li>
						<li>장바구니</li>
						<li class="active">마이페이지</li>
						<li>고객센터</li>
					</ul>
				</div>

				<div class="header-right">
					<div class="header-icon"></div>
					<div class="header-profile"><%= avatarInitial %></div>
				</div>
			</div>
		</header>

		<!-- 메인 -->
		<main class="main">
			<div class="main-inner">
				<section class="profile-area">
					<!-- 내 정보 카드 -->
					<div class="profile-card">
						<div class="profile-main">
							<div class="profile-avatar">
								<div class="profile-avatar-inner"><%= avatarInitial %></div>
							</div>
							<div>
								<div class="profile-label">MY PAGE</div>
								<div class="profile-name"><%= userName %></div>
								<div class="profile-meta">오늘도 한 페이지씩 쌓이는 기록</div>
							</div>
						</div>

						<div class="profile-stat-badges">
							<div class="profile-stat-badge">
								<span class="profile-stat-label">총 독서 시간</span>
								<span class="profile-stat-value">
									<%= totalHour %>시간 <%= totalMinR %>분
								</span>
							</div>
							<div class="profile-stat-badge">
								<span class="profile-stat-label">구매 도서</span>
								<span class="profile-stat-value"><%= purchasedCnt %>권</span>
							</div>
							<div class="profile-stat-badge">
								<span class="profile-stat-label">리뷰</span>
								<span class="profile-stat-value"><%= reviewCnt %>개</span>
							</div>
						</div>

						<div class="profile-extra">
							<div class="profile-extra-item">
								<div class="profile-extra-icon">W</div>
								<div class="profile-extra-text">
									<div class="profile-extra-label">이번 주 독서 시간</div>
									<div class="profile-extra-value">
										<%= weeklyHour %>시간 <%= weeklyMinR %>분
									</div>
								</div>
							</div>

							<div class="profile-extra-item">
								<div class="profile-extra-icon">🔥</div>
								<div class="profile-extra-text">
									<div class="profile-extra-label">연속 독서 일수</div>
									<!-- 스키마 상 정확한 연속일 계산 컬럼이 없어 일단 예시 값 고정 -->
									<div class="profile-extra-value">7일 연속</div>
								</div>
							</div>

							<div class="profile-extra-item">
								<div class="profile-extra-icon">📚</div>
								<div class="profile-extra-text">
									<div class="profile-extra-label">이번 달 완독 권수</div>
									<div class="profile-extra-value">
										<%= monthlyCompleted %>권 / 목표 <%= monthlyGoal %>권
									</div>
								</div>
							</div>
						</div>

						<!-- 전체 독서 진척도 -->
						<div class="profile-progress-wrapper">
							<div class="profile-progress-meta">
								<div class="profile-progress-meta-title">전체 독서 진척도</div>
								<span>지금까지 목표 대비 얼마나 읽었는지 한눈에 확인해 보세요.</span>
							</div>
							<div class="profile-progress">
								<div class="profile-progress-header">
									<span class="profile-progress-title">전체 진척도</span>
								</div>
								<div class="profile-progress-track">
									<div class="profile-progress-fill"
										style="width: <%= (int)Math.round(overallRate) %>%;"></div>
								</div>
								<div class="profile-progress-footer">
									<span class="profile-progress-percent">
										<%= (int)Math.round(overallRate) %>% 달성
									</span>
								</div>
							</div>
						</div>
					</div>

					<!-- 우측 그래프 카드 (그래프 막대 높이는 일단 예시 값 유지) -->
					<aside class="summary-card">
						<div class="summary-title">전체 사용자 대비 독서량 비교</div>
						<div class="summary-sub">지난 5개월간 내 독서량과 전체 사용자 평균 비교</div>

						<div class="summary-chart">
							<div class="bar-wrap">
								<div class="bar-pair">
									<div class="bar-month" style="height: 90px;"></div>
									<div class="bar-avg" style="height: 60px;"></div>
								</div>
								<span>1월</span>
							</div>

							<div class="bar-wrap">
								<div class="bar-pair">
									<div class="bar-month" style="height: 95px;"></div>
									<div class="bar-avg" style="height: 70px;"></div>
								</div>
								<span>2월</span>
							</div>

							<div class="bar-wrap">
								<div class="bar-pair">
									<div class="bar-month" style="height: 110px;"></div>
									<div class="bar-avg" style="height: 75px;"></div>
								</div>
								<span>3월</span>
							</div>

							<div class="bar-wrap">
								<div class="bar-pair">
									<div class="bar-month" style="height: 120px;"></div>
									<div class="bar-avg" style="height: 80px;"></div>
								</div>
								<span>4월</span>
							</div>

							<div class="bar-wrap">
								<div class="bar-pair">
									<div class="bar-month" style="height: 130px;"></div>
									<div class="bar-avg" style="height: 85px;"></div>
								</div>
								<span>5월</span>
							</div>
						</div>

						<div class="bar-legend">
							<span class="bar-legend-dot me"></span> 내 독서량 &nbsp;&nbsp;
							<span class="bar-legend-dot avg"></span> 전체 사용자 평균
						</div>
					</aside>
				</section>
			</div>

			<!-- 상단 탭 -->
			<div class="tab-wrap">
				<div class="tabs-container">
					<div class="tabs">
						<div class="tab-item trans active" data-tab="library">내 서재</div>
						<div class="tab-item trans" data-tab="order">구매 내역 / 찜 목록</div>
						<div class="tab-item trans" data-tab="profile">회원 정보 수정 /
							비밀번호 변경</div>
						<div class="tab-item trans" data-tab="review">나의 리뷰 / 독서 기록</div>
					</div>
				</div>
			</div>

			<!-- 하단 콘텐츠 영역들 -->
			<div class="main-inner">
				<!-- 1. 내 서재 -->
				<section class="content-area content-section active"
					id="section-library">
					<div class="left-column">
						<div class="card">
							<div class="card-title">현재 읽는 중인 책</div>

							<div class="reading-list">
								<%
								if (readingList != null && readingList.size() > 0) {
									for (planB_VO item : readingList) {
										int progressInt = (int)Math.round(item.getProgressPercent());
								%>
								<div class="reading-item">
									<div class="reading-thumb"></div>
									<div class="reading-info">
										<div class="reading-title"><%= item.getTitle() %></div>
										<div class="reading-author"><%= item.getAuthor() %></div>
										<div class="progress">
											<div class="progress-bar" style="width: <%= progressInt %>%;"></div>
										</div>
										<div class="progress-text"><%= progressInt %>% 완독</div>
									</div>
								</div>
								<%
									}
								} else {
								%>
								<p style="font-size:13px; color:#777;">현재 읽는 중인 책이 없습니다.</p>
								<%
								}
								%>
							</div>
							<!-- /.reading-list -->
						</div>
					</div>
				</section>

				<!-- 2. 구매 내역 / 찜 목록 -->
				<section class="content-area content-section" id="section-order">
					<div class="left-column">
						<div class="purchase-card">
							<div class="purchase-title">구매 내역 / 찜 목록</div>

							<!-- 서브 탭 -->
							<div class="sub-tabs-wrapper">
								<div class="sub-tabs">
									<div class="sub-tab active" data-sub="purchase">구매 내역</div>
									<div class="sub-tab" data-sub="wish">찜 목록</div>
								</div>
							</div>

							<!-- 구매 내역 테이블 -->
							<div class="purchase-table-wrap sub-content active"
								id="sub-purchase">
								<table class="purchase-table">
									<thead>
										<tr>
											<th>항목</th>
											<th>날짜</th>
											<th>가격</th>
											<th>상태</th>
										</tr>
									</thead>
									<tbody>
										<%
										if (purchaseList != null && purchaseList.size() > 0) {
											for (planB_VO item : purchaseList) {
												String status = item.getOrderStatus();
												String badgeClass = "badge-status";
												String label = status;
												if ("COMPLETE".equalsIgnoreCase(status)) {
													badgeClass += " badge-complete";
													label = "완료";
												} else if ("SHIPPING".equalsIgnoreCase(status)) {
													badgeClass += " badge-shipping";
													label = "배송중";
												} else if ("CANCEL".equalsIgnoreCase(status)) {
													badgeClass += " badge-cancel";
													label = "취소";
												}
										%>
										<tr>
											<td><%= item.getTitle() %></td>
											<td><%= item.getOrderDate() %></td>
											<td><%= String.format("%,d원", (long)item.getPrice()) %></td>
											<td><span class="<%= badgeClass %>"><%= label %></span></td>
										</tr>
										<%
											}
										} else {
										%>
										<tr>
											<td colspan="4">구매 내역이 없습니다.</td>
										</tr>
										<%
										}
										%>
									</tbody>
								</table>
							</div>

							<!-- 찜 목록 테이블 -->
							<div class="purchase-table-wrap sub-content" id="sub-wish">
								<table class="purchase-table">
									<thead>
										<tr>
											<th>항목</th>
											<th>등록일</th>
											<th>가격</th>
											<th>비고</th>
										</tr>
									</thead>
									<tbody>
										<%
										if (wishList != null && wishList.size() > 0) {
											for (planB_VO item : wishList) {
										%>
										<tr>
											<td><%= item.getTitle() %></td>
											<td><%= item.getAddedDate() %></td>
											<td><%= String.format("%,d원", (long)item.getPrice()) %></td>
											<td></td>
										</tr>
										<%
											}
										} else {
										%>
										<tr>
											<td colspan="4">찜 목록이 없습니다.</td>
										</tr>
										<%
										}
										%>
									</tbody>
								</table>
							</div>

						</div>
					</div>
				</section>

				<!-- 3. 회원 정보 수정 / 비밀번호 변경 -->
				<section class="content-area content-section" id="section-profile">
					<div class="left-column">
						<div class="settings-wrapper">
							<!-- 회원 정보 수정 -->
							<div class="settings-column">
								<div class="settings-section-title">회원정보 수정</div>

								<form method="post" action="mypage.jsp">
									<input type="hidden" name="action" value="profile" />
									<div class="form-group">
										<label class="form-label">이름</label>
										<input type="text"
											class="form-input"
											name="name"
											value="<%= (user != null && user.getName()!=null) ? user.getName() : "" %>">
									</div>

									<div class="form-group">
										<label class="form-label">이메일</label>
										<input type="email"
											class="form-input"
											name="email"
											value="<%= (user != null && user.getEmail()!=null) ? user.getEmail() : "" %>">
									</div>

									<div class="form-group">
										<label class="form-label">전화번호</label>
										<input type="text"
											class="form-input"
											name="phone"
											value="<%= (user != null && user.getPhoneNumber()!=null) ? user.getPhoneNumber() : "" %>">
									</div>

									<div style="margin-top: 14px;">
										<button class="btn btn-primary">저장</button>
									</div>
									<%
									if (msgProfile != null) {
									%>
									<p style="margin-top:8px; font-size:12px; color:#b23b5a;"><%= msgProfile %></p>
									<%
									}
									%>
								</form>
							</div>

							<!-- 비밀번호 변경 -->
							<div class="settings-column">
								<div class="settings-section-title">비밀번호 변경</div>

								<form method="post" action="mypage.jsp">
									<input type="hidden" name="action" value="password" />
									<div class="form-group">
										<label class="form-label">현재 비밀번호</label>
										<input
											type="password"
											name="currentPw"
											class="form-input"
											placeholder="현재 비밀번호">
									</div>

									<div class="form-group">
										<label class="form-label">새 비밀번호</label>
										<input
											type="password"
											name="newPw"
											class="form-input"
											placeholder="새 비밀번호">
									</div>

									<div class="form-group">
										<label class="form-label">새 비밀번호 확인</label>
										<input
											type="password"
											name="newPw2"
											class="form-input"
											placeholder="새 비밀번호 확인">
									</div>

									<div style="margin-top: 14px;">
										<button class="btn btn-outline">변경</button>
									</div>
									<%
									if (msgPassword != null) {
									%>
									<p style="margin-top:8px; font-size:12px; color:#b23b5a;"><%= msgPassword %></p>
									<%
									}
									%>
								</form>
							</div>
						</div>
					</div>
				</section>

				<!-- 4. 나의 리뷰 / 독서 기록 -->
				<section class="content-area content-section" id="section-review">
					<div class="left-column">
						<div class="review-card-wrapper">
							<div class="review-section-title">나의 리뷰</div>

							<div class="review-grid">
								<%
								if (reviewList != null && reviewList.size() > 0) {
									for (planB_VO item : reviewList) {
										String snippet = item.getReviewShortText();
										if (snippet == null || snippet.trim().length() == 0) {
											snippet = item.getReviewText();
										}
								%>
								<div class="review-card">
									<div class="review-thumb"
										<% if (item.getCoverImageUrl()!=null) { %>
										style="background-image:url('<%= item.getCoverImageUrl() %>'); background-size:cover; background-position:center;"
										<% } %>></div>
									<div class="review-info">
										<div>
											<div class="review-title"><%= item.getTitle() %></div>
											<div class="review-rating">
												★ <%= item.getRating() %>.0
											</div>
											<div class="review-snippet"><%= snippet %></div>
										</div>
										<div class="review-date"><%= item.getReviewCreatedDate() %></div>
									</div>
								</div>
								<%
									}
								} else {
								%>
								<p style="font-size:13px; color:#777;">아직 작성한 리뷰가 없습니다.</p>
								<%
								}
								%>
							</div>
						</div>
					</div>
				</section>

			</div>
			<!-- /.main-inner -->
		</main>

		<!-- 푸터 -->
		<footer class="footer">
			<div class="footer-inner">
				<div class="footer-logo-box">
					<div class="footer-logo">
						<span>PLAN B</span>
					</div>
				</div>
				<div class="footer-menu">
					<span>이용약관</span> <span>개인정보처리방침</span>
				</div>
				<div class="footer-copy">© 2025 PLAN B. All rights reserved.</div>
			</div>
		</footer>
	</div>

	<script src="https://code.jquery.com/jquery-3.7.1.min.js"></script>
	<script src="${pageContext.request.contextPath}/resources/js/mypage.js"></script>
</body>
</html>
