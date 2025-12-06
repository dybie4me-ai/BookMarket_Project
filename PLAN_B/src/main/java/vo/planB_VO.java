package vo;

import java.sql.Date;

/**
 * 북마켓 마이페이지 전용 VO
 * - 기존 DEPT 테스트 필드는 그대로 두고
 * - 사용자 / 도서 / 주문 / 리뷰 / 독서목표 정보를 한 번에 표현할 수 있게 확장
 */
public class planB_VO {

	// ================= 기존 DEPT 예제 필드 =================
	private String DEPTNO;
	private String DNAME;
	private String LOC;

	public planB_VO() {
	}

	public planB_VO(String deptNo, String dname, String loc) {
		DEPTNO = deptNo;
		DNAME = dname;
		LOC = loc;
	}

	public String getDeptNo() {
		return DEPTNO;
	}

	public String getDname() {
		return DNAME;
	}

	public String getLoc() {
		return LOC;
	}

	// ================= 마이페이지 - 사용자 기본 정보 =================
	private String userId;
	private String password;
	private String name;
	private String email;
	private String phoneNumber;
	private Date joinDate;
	private String userType;
	private String status;

	// ================= 마이페이지 - 요약 통계 =================
	private int totalReadingMinutes;   // 전체 독서 시간(분)
	private int purchasedBookCount;    // 구매 도서 수
	private int reviewCount;           // 작성 리뷰 수
	private int weeklyReadingMinutes;  // 이번 주 독서 시간(분)
	private int monthlyCompletedBooks; // 이번 달 완독 권수
	private int monthlyGoalBooks;      // 이번 달 목표 권수
	private double overallProgressRate; // 독서 목표 평균 달성률(0~100)

	// ================= 월별 독서 목표 / 달성 =================
	private String yearMonth;   // 'YYYY-MM'
	private int targetBooks;    // 목표 권수
	private int achievedBooks;  // 달성 권수

	// ================= 도서 / 독서 기록 공통 =================
	private String historyId;
	private String bookCode;
	private String title;
	private String author;
	private int pageCount;
	private Integer maxReadPage;
	private String readingStatus;  // READING, COMPLETE ...
	private double progressPercent;

	// ================= 주문 / 찜 공통 =================
	private String orderId;
	private Date orderDate;
	private double price;
	private String orderStatus;

	private String wishlistId;
	private Date addedDate;

	// ================= 리뷰 =================
	private String reviewId;
	private int rating;
	private String reviewText;
	private String reviewShortText;
	private Date reviewCreatedDate;
	private String coverImageUrl;

	// ---------- 사용자 ----------
	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public Date getJoinDate() {
		return joinDate;
	}

	public void setJoinDate(Date joinDate) {
		this.joinDate = joinDate;
	}

	public String getUserType() {
		return userType;
	}

	public void setUserType(String userType) {
		this.userType = userType;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	// ---------- 요약 통계 ----------
	public int getTotalReadingMinutes() {
		return totalReadingMinutes;
	}

	public void setTotalReadingMinutes(int totalReadingMinutes) {
		this.totalReadingMinutes = totalReadingMinutes;
	}

	public int getPurchasedBookCount() {
		return purchasedBookCount;
	}

	public void setPurchasedBookCount(int purchasedBookCount) {
		this.purchasedBookCount = purchasedBookCount;
	}

	public int getReviewCount() {
		return reviewCount;
	}

	public void setReviewCount(int reviewCount) {
		this.reviewCount = reviewCount;
	}

	public int getWeeklyReadingMinutes() {
		return weeklyReadingMinutes;
	}

	public void setWeeklyReadingMinutes(int weeklyReadingMinutes) {
		this.weeklyReadingMinutes = weeklyReadingMinutes;
	}

	public int getMonthlyCompletedBooks() {
		return monthlyCompletedBooks;
	}

	public void setMonthlyCompletedBooks(int monthlyCompletedBooks) {
		this.monthlyCompletedBooks = monthlyCompletedBooks;
	}

	public int getMonthlyGoalBooks() {
		return monthlyGoalBooks;
	}

	public void setMonthlyGoalBooks(int monthlyGoalBooks) {
		this.monthlyGoalBooks = monthlyGoalBooks;
	}

	public double getOverallProgressRate() {
		return overallProgressRate;
	}

	public void setOverallProgressRate(double overallProgressRate) {
		this.overallProgressRate = overallProgressRate;
	}

	// ---------- 월별 목표 ----------
	public String getYearMonth() {
		return yearMonth;
	}

	public void setYearMonth(String yearMonth) {
		this.yearMonth = yearMonth;
	}

	public int getTargetBooks() {
		return targetBooks;
	}

	public void setTargetBooks(int targetBooks) {
		this.targetBooks = targetBooks;
	}

	public int getAchievedBooks() {
		return achievedBooks;
	}

	public void setAchievedBooks(int achievedBooks) {
		this.achievedBooks = achievedBooks;
	}

	// ---------- 독서 기록 ----------
	public String getHistoryId() {
		return historyId;
	}

	public void setHistoryId(String historyId) {
		this.historyId = historyId;
	}

	public String getBookCode() {
		return bookCode;
	}

	public void setBookCode(String bookCode) {
		this.bookCode = bookCode;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getAuthor() {
		return author;
	}

	public void setAuthor(String author) {
		this.author = author;
	}

	public int getPageCount() {
		return pageCount;
	}

	public void setPageCount(int pageCount) {
		this.pageCount = pageCount;
	}

	public Integer getMaxReadPage() {
		return maxReadPage;
	}

	public void setMaxReadPage(Integer maxReadPage) {
		this.maxReadPage = maxReadPage;
	}

	public String getReadingStatus() {
		return readingStatus;
	}

	public void setReadingStatus(String readingStatus) {
		this.readingStatus = readingStatus;
	}

	public double getProgressPercent() {
		return progressPercent;
	}

	public void setProgressPercent(double progressPercent) {
		this.progressPercent = progressPercent;
	}

	// ---------- 주문 / 찜 ----------
	public String getOrderId() {
		return orderId;
	}

	public void setOrderId(String orderId) {
		this.orderId = orderId;
	}

	public Date getOrderDate() {
		return orderDate;
	}

	public void setOrderDate(Date orderDate) {
		this.orderDate = orderDate;
	}

	public double getPrice() {
		return price;
	}

	public void setPrice(double price) {
		this.price = price;
	}

	public String getOrderStatus() {
		return orderStatus;
	}

	public void setOrderStatus(String orderStatus) {
		this.orderStatus = orderStatus;
	}

	public String getWishlistId() {
		return wishlistId;
	}

	public void setWishlistId(String wishlistId) {
		this.wishlistId = wishlistId;
	}

	public Date getAddedDate() {
		return addedDate;
	}

	public void setAddedDate(Date addedDate) {
		this.addedDate = addedDate;
	}

	// ---------- 리뷰 ----------
	public String getReviewId() {
		return reviewId;
	}

	public void setReviewId(String reviewId) {
		this.reviewId = reviewId;
	}

	public int getRating() {
		return rating;
	}

	public void setRating(int rating) {
		this.rating = rating;
	}

	public String getReviewText() {
		return reviewText;
	}

	public void setReviewText(String reviewText) {
		this.reviewText = reviewText;
	}

	public String getReviewShortText() {
		return reviewShortText;
	}

	public void setReviewShortText(String reviewShortText) {
		this.reviewShortText = reviewShortText;
	}

	public Date getReviewCreatedDate() {
		return reviewCreatedDate;
	}

	public void setReviewCreatedDate(Date reviewCreatedDate) {
		this.reviewCreatedDate = reviewCreatedDate;
	}

	public String getCoverImageUrl() {
		return coverImageUrl;
	}

	public void setCoverImageUrl(String coverImageUrl) {
		this.coverImageUrl = coverImageUrl;
	}
}
