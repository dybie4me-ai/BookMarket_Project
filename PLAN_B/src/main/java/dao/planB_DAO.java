package dao;
import vo.planB_VO;
import java.sql.*;
import java.util.ArrayList;

public class planB_DAO {
	private Connection conn;
	private PreparedStatement ps;
	private ResultSet rs;

	// region DB 연결, 해제, 결과 출력
	public Connection getConnect() {
		String url = "jdbc:oracle:thin:@localhost:1521/xe";
		String user = "admin";
		String pw = "1234";
		//String url = "jdbc:oracle:thin:@203.237.96.200:21521/orcl";
		//String user = "planb";
		//String pw = "1234";
		try {
			Class.forName("oracle.jdbc.driver.OracleDriver");
			conn = DriverManager.getConnection(url, user, pw);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return conn;
	}

	private void dbClose() {
		try {
			if(rs!=null) rs.close();
			if(ps!=null) ps.close();
			if(conn!=null) conn.close();
		} catch (Exception e) {
			e.printStackTrace();
		}		
	}
	
	public void print(int cnt, String s) {
		if(cnt>0) System.out.println(s+"성공");
		else System.out.println(s+"실패");		
	}
	
	public void printList(ArrayList<planB_VO> list) {
		System.out.println("번호\t이름\t나이\t주소\t전화번호");
		System.out.println("-----------------------------------------");
		for (planB_VO vo : list) {
			System.out.println(vo);
		}	
	}

	public void printVo(planB_VO vo) {
		System.out.println("번호\t이름\t나이\t주소\t전화번호");
		System.out.println("-----------------------------------------");
		System.out.println(vo);		
	}	
	// endregion
	
	// region Data I/F
	public planB_VO getDeptInfo(String deptNo) {
		conn = getConnect();
		String sql = "SELECT * FROM DEPT WHERE DEPTNO = ?";
		planB_VO vo= null;
		try {
			ps=conn.prepareStatement(sql);
			ps.setString(1, deptNo);
			rs=ps.executeQuery();
			if(rs.next()) {
				String deptno =rs.getString("DEPTNO");
				String dname=rs.getString("DNAME");
				String loc=rs.getString("LOC");
				vo = new planB_VO(deptno,dname,loc);
			}			
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			dbClose();
		}
		return vo;
	}
	
	// =========================
	// 마이페이지 전용 Data I/F
	// =========================
	
	// 1) 사용자 기본 정보 + 요약 통계
	public planB_VO getUserProfile(String userId) {
		planB_VO vo = null;
		try {
			conn = getConnect();
			
			// 1-1. 기본 정보
			String sql = "SELECT USER_ID, NAME, EMAIL, PHONE_NUMBER, JOIN_DATE, USER_TYPE, STATUS "
					   + "FROM PLNB_USER "
					   + "WHERE USER_ID = ?";
			ps = conn.prepareStatement(sql);
			ps.setString(1, userId);
			rs = ps.executeQuery();
			if (rs.next()) {
				vo = new planB_VO();
				vo.setUserId(rs.getString("USER_ID"));
				vo.setName(rs.getString("NAME"));
				vo.setEmail(rs.getString("EMAIL"));
				vo.setPhoneNumber(rs.getString("PHONE_NUMBER"));
				vo.setJoinDate(rs.getDate("JOIN_DATE"));
				vo.setUserType(rs.getString("USER_TYPE"));
				vo.setStatus(rs.getString("STATUS"));
			}
			if (rs != null) rs.close();
			if (ps != null) ps.close();
			
			if (vo == null) {
				return null;
			}
			
			// 1-2. 총 독서 시간
			sql = "SELECT NVL(SUM(TOTAL_READING_MIN),0) AS TOTAL_MIN "
				+ "FROM PLNB_READING_HISTORY "
				+ "WHERE USER_ID = ?";
			ps = conn.prepareStatement(sql);
			ps.setString(1, userId);
			rs = ps.executeQuery();
			if (rs.next()) {
				vo.setTotalReadingMinutes(rs.getInt("TOTAL_MIN"));
			}
			if (rs != null) rs.close();
			if (ps != null) ps.close();
			
			// 1-3. 구매 도서 수
			sql = "SELECT NVL(SUM(QUANTITY),0) AS CNT "
				+ "FROM PLNB_ORDER_DETAIL OD "
				+ "JOIN PLNB_ORDER O ON OD.ORDER_ID = O.ORDER_ID "
				+ "WHERE O.USER_ID = ?";
			ps = conn.prepareStatement(sql);
			ps.setString(1, userId);
			rs = ps.executeQuery();
			if (rs.next()) {
				vo.setPurchasedBookCount(rs.getInt("CNT"));
			}
			if (rs != null) rs.close();
			if (ps != null) ps.close();
			
			// 1-4. 작성 리뷰 수
			sql = "SELECT COUNT(*) AS CNT "
				+ "FROM PLNB_REVIEW "
				+ "WHERE USER_ID = ?";
			ps = conn.prepareStatement(sql);
			ps.setString(1, userId);
			rs = ps.executeQuery();
			if (rs.next()) {
				vo.setReviewCount(rs.getInt("CNT"));
			}
			if (rs != null) rs.close();
			if (ps != null) ps.close();
			
			// 1-5. 이번 주 독서 시간 (월요일 시작 주간)
			sql = "SELECT NVL(SUM(TOTAL_READING_MIN),0) AS WEEK_MIN "
				+ "FROM PLNB_READING_HISTORY "
				+ "WHERE USER_ID = ? "
				+ "AND START_DATE >= TRUNC(SYSDATE, 'IW')";
			ps = conn.prepareStatement(sql);
			ps.setString(1, userId);
			rs = ps.executeQuery();
			if (rs.next()) {
				vo.setWeeklyReadingMinutes(rs.getInt("WEEK_MIN"));
			}
			if (rs != null) rs.close();
			if (ps != null) ps.close();
			
			// 1-6. 이번 달 완독 권수 & 목표 권수
			sql = "SELECT NVL((SELECT COUNT(*) "
				+ "          FROM PLNB_READING_HISTORY "
				+ "          WHERE USER_ID = ? "
				+ "            AND STATUS = 'COMPLETE' "
				+ "            AND TRUNC(END_DATE, 'MM') = TRUNC(SYSDATE, 'MM')), 0) AS COMPLETE_CNT, "
				+ "       NVL((SELECT TARGET_BOOKS "
				+ "          FROM PLNB_READING_GOAL "
				+ "          WHERE USER_ID = ? "
				+ "            AND YEAR_MONTH = TO_CHAR(SYSDATE, 'YYYY-MM')), 0) AS TARGET_CNT "
				+ "FROM DUAL";
			ps = conn.prepareStatement(sql);
			ps.setString(1, userId);
			ps.setString(2, userId);
			rs = ps.executeQuery();
			if (rs.next()) {
				vo.setMonthlyCompletedBooks(rs.getInt("COMPLETE_CNT"));
				vo.setMonthlyGoalBooks(rs.getInt("TARGET_CNT"));
			}
			if (rs != null) rs.close();
			if (ps != null) ps.close();
			
			// 1-7. 전체 독서 목표 대비 평균 달성률 (READING_GOAL 사용)
			sql = "SELECT NVL(AVG(PROGRESS_RATE),0) AS AVG_RATE "
				+ "FROM PLNB_READING_GOAL "
				+ "WHERE USER_ID = ?";
			ps = conn.prepareStatement(sql);
			ps.setString(1, userId);
			rs = ps.executeQuery();
			if (rs.next()) {
				vo.setOverallProgressRate(rs.getDouble("AVG_RATE"));
			}
			
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			dbClose();
		}
		return vo;
	}
	
	// 2) 내 서재 - 현재 읽는 중인 책 목록
	public ArrayList<planB_VO> getMyReadingList(String userId) {
		ArrayList<planB_VO> list = new ArrayList<>();
		try {
			conn = getConnect();
			String sql = "SELECT RH.HISTORY_ID, RH.BOOK_CODE, RH.STATUS, RH.MAX_READ_PAGE, "
					   + "       B.TITLE, B.AUTHOR, B.PAGE_COUNT "
					   + "FROM PLNB_READING_HISTORY RH "
					   + "JOIN PLNB_BOOK B ON RH.BOOK_CODE = B.BOOK_CODE "
					   + "WHERE RH.USER_ID = ? "
					   + "  AND RH.STATUS IN ('READING','PAUSED') "
					   + "ORDER BY NVL(RH.START_DATE, RH.FST_REG_DT) DESC";
			ps = conn.prepareStatement(sql);
			ps.setString(1, userId);
			rs = ps.executeQuery();
			while (rs.next()) {
				planB_VO vo = new planB_VO();
				vo.setHistoryId(rs.getString("HISTORY_ID"));
				vo.setBookCode(rs.getString("BOOK_CODE"));
				vo.setReadingStatus(rs.getString("STATUS"));
				vo.setMaxReadPage((Integer)rs.getObject("MAX_READ_PAGE"));
				vo.setTitle(rs.getString("TITLE"));
				vo.setAuthor(rs.getString("AUTHOR"));
				vo.setPageCount(rs.getInt("PAGE_COUNT"));
				
				// 진척도 계산
				if (vo.getPageCount() > 0 && vo.getMaxReadPage() != null) {
					double progress = (vo.getMaxReadPage() * 100.0) / vo.getPageCount();
					vo.setProgressPercent(progress);
				} else {
					vo.setProgressPercent(0);
				}
				list.add(vo);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			dbClose();
		}
		return list;
	}
	
	// 3) 구매 내역 - 주문 상세 기준
	public ArrayList<planB_VO> getPurchaseHistory(String userId) {
		ArrayList<planB_VO> list = new ArrayList<>();
		try {
			conn = getConnect();
			String sql = "SELECT O.ORDER_ID, O.ORDER_DATE, O.ORDER_STATUS, "
					   + "       OD.ORDER_DETAIL_ID, OD.QUANTITY, OD.UNIT_PRICE, OD.DISCOUNT_RATE, "
					   + "       B.TITLE "
					   + "FROM PLNB_ORDER O "
					   + "JOIN PLNB_ORDER_DETAIL OD ON O.ORDER_ID = OD.ORDER_ID "
					   + "JOIN PLNB_BOOK B ON OD.BOOK_CODE = B.BOOK_CODE "
					   + "WHERE O.USER_ID = ? "
					   + "ORDER BY O.ORDER_DATE DESC, O.ORDER_ID DESC";
			ps = conn.prepareStatement(sql);
			ps.setString(1, userId);
			rs = ps.executeQuery();
			while (rs.next()) {
				planB_VO vo = new planB_VO();
				vo.setOrderId(rs.getString("ORDER_ID"));
				vo.setOrderDate(rs.getDate("ORDER_DATE"));
				vo.setOrderStatus(rs.getString("ORDER_STATUS"));
				vo.setTitle(rs.getString("TITLE"));
				
				double unitPrice = rs.getDouble("UNIT_PRICE");
				int qty = rs.getInt("QUANTITY");
				double dcRate = rs.getDouble("DISCOUNT_RATE"); // NULL이면 0으로 들어옴
				double amount = unitPrice * qty;
				if (!rs.wasNull() && dcRate > 0) {
					amount = amount * (100.0 - dcRate) / 100.0;
				}
				vo.setPrice(amount);
				list.add(vo);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			dbClose();
		}
		return list;
	}
	
	// 4) 찜 목록
	public ArrayList<planB_VO> getWishlist(String userId) {
		ArrayList<planB_VO> list = new ArrayList<>();
		try {
			conn = getConnect();
			String sql = "SELECT W.WISHLIST_ID, W.ADDED_DATE, B.TITLE, B.PRICE "
					   + "FROM PLNB_WISHLIST W "
					   + "JOIN PLNB_BOOK B ON W.BOOK_CODE = B.BOOK_CODE "
					   + "WHERE W.USER_ID = ? "
					   + "ORDER BY W.ADDED_DATE DESC";
			ps = conn.prepareStatement(sql);
			ps.setString(1, userId);
			rs = ps.executeQuery();
			while (rs.next()) {
				planB_VO vo = new planB_VO();
				vo.setWishlistId(rs.getString("WISHLIST_ID"));
				vo.setAddedDate(rs.getDate("ADDED_DATE"));
				vo.setTitle(rs.getString("TITLE"));
				vo.setPrice(rs.getDouble("PRICE"));
				list.add(vo);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			dbClose();
		}
		return list;
	}
	
	// 5) 나의 리뷰
	public ArrayList<planB_VO> getMyReviews(String userId) {
		ArrayList<planB_VO> list = new ArrayList<>();
		try {
			conn = getConnect();
			String sql = "SELECT R.REVIEW_ID, R.RATING, R.REVIEW_TEXT, R.CREATED_DATE, "
					   + "       B.TITLE, B.COVER_IMAGE_URL "
					   + "FROM PLNB_REVIEW R "
					   + "JOIN PLNB_BOOK B ON R.BOOK_CODE = B.BOOK_CODE "
					   + "WHERE R.USER_ID = ? "
					   + "ORDER BY R.CREATED_DATE DESC";
			ps = conn.prepareStatement(sql);
			ps.setString(1, userId);
			rs = ps.executeQuery();
			while (rs.next()) {
				planB_VO vo = new planB_VO();
				vo.setReviewId(rs.getString("REVIEW_ID"));
				vo.setRating(rs.getInt("RATING"));
				vo.setReviewText(rs.getString("REVIEW_TEXT"));
				vo.setReviewCreatedDate(rs.getDate("CREATED_DATE"));
				vo.setTitle(rs.getString("TITLE"));
				vo.setCoverImageUrl(rs.getString("COVER_IMAGE_URL"));
				
				// 한 줄 요약용 스니펫 (80자 제한)
				String full = vo.getReviewText();
				if (full != null) {
					full = full.replaceAll("\\s+", " ").trim();
					if (full.length() > 80) {
						vo.setReviewShortText(full.substring(0, 80) + "...");
					} else {
						vo.setReviewShortText(full);
					}
				}
				list.add(vo);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			dbClose();
		}
		return list;
	}
	
	// 6) 월별 독서 목표 / 달성 (그래프)
	public ArrayList<planB_VO> getMonthlyGoals(String userId) {
		ArrayList<planB_VO> list = new ArrayList<>();
		try {
			conn = getConnect();
			String sql = "SELECT YEAR_MONTH, TARGET_BOOKS, ACHIEVED_BOOKS, PROGRESS_RATE "
					   + "FROM PLNB_READING_GOAL "
					   + "WHERE USER_ID = ? "
					   + "ORDER BY YEAR_MONTH";
			ps = conn.prepareStatement(sql);
			ps.setString(1, userId);
			rs = ps.executeQuery();
			while (rs.next()) {
				planB_VO vo = new planB_VO();
				vo.setYearMonth(rs.getString("YEAR_MONTH"));
				vo.setTargetBooks(rs.getInt("TARGET_BOOKS"));
				vo.setAchievedBooks(rs.getInt("ACHIEVED_BOOKS"));
				vo.setOverallProgressRate(rs.getDouble("PROGRESS_RATE"));
				list.add(vo);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			dbClose();
		}
		return list;
	}
	
	// 7) 프로필 정보 수정
	public int updateUserProfile(String userId, String name, String email, String phoneNumber) {
		int cnt = 0;
		try {
			conn = getConnect();
			String sql = "UPDATE PLNB_USER "
					   + "SET NAME = ?, EMAIL = ?, PHONE_NUMBER = ?, "
					   + "    FNL_UPD_DT = SYSTIMESTAMP, FNL_UPD_USER = ? "
					   + "WHERE USER_ID = ?";
			ps = conn.prepareStatement(sql);
			ps.setString(1, name);
			ps.setString(2, email);
			ps.setString(3, phoneNumber);
			ps.setString(4, userId);
			ps.setString(5, userId);
			cnt = ps.executeUpdate();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			dbClose();
		}
		return cnt;
	}
	
	// 8) 비밀번호 변경 (현재 비밀번호 일치 여부는 Where 절에서 체크)
	public int updateUserPassword(String userId, String currentPw, String newPw) {
		int cnt = 0;
		try {
			conn = getConnect();
			String sql = "UPDATE PLNB_USER "
					   + "SET PASSWORD = ?, FNL_UPD_DT = SYSTIMESTAMP, FNL_UPD_USER = ? "
					   + "WHERE USER_ID = ? "
					   + "  AND PASSWORD = ?";
			ps = conn.prepareStatement(sql);
			ps.setString(1, newPw);
			ps.setString(2, userId);
			ps.setString(3, userId);
			ps.setString(4, currentPw);
			cnt = ps.executeUpdate();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			dbClose();
		}
		return cnt;
	}

	// endregion
}
