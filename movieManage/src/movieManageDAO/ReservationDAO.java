package movieManageDAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import movieManageDTO.ReservationDTO;
import movieManageDTO.SalesDTO;

public class ReservationDAO {

	// 저장
	public boolean makeReservationTransaction(ReservationDTO resDto) {
		Connection conn = null;
		PreparedStatement pstmtRes = null;
		PreparedStatement pstmtSeat = null;

		String insertResSql = "INSERT INTO reservation (reservation_id, customer_name, screen_id, seat_id, reservation_date, payment_amount) VALUES (?, ?, ?, ?, ?, ?)";
		String updateSeatSql = "UPDATE seat SET seat_status = '예매완료' WHERE seat_id = ?";

		try {
			conn = DBManager.getInstance();
			conn.setAutoCommit(false); 

			pstmtRes = conn.prepareStatement(insertResSql);
			pstmtRes.setString(1, resDto.getReservationId());
			pstmtRes.setString(2, resDto.getCustomerName());
			pstmtRes.setString(3, resDto.getScreenId());
			pstmtRes.setString(4, resDto.getSeatId());
			pstmtRes.setString(5, resDto.getReservationDate());
			pstmtRes.setInt(6, resDto.getPaymentAmount());
			
			int resResult = pstmtRes.executeUpdate();

			pstmtSeat = conn.prepareStatement(updateSeatSql);
			pstmtSeat.setString(1, resDto.getSeatId());
			
			int seatResult = pstmtSeat.executeUpdate();

			if (resResult > 0 && seatResult > 0) {
				conn.commit();
				return true;
			} else {
				conn.rollback();
			}

		} catch (Exception e) {
			try {
				if (conn != null) conn.rollback();
			} catch (Exception ex) {
				ex.printStackTrace();
			}
			e.printStackTrace();
		} finally {
			try {
				if (conn != null) conn.setAutoCommit(true);
			} catch (Exception e) {
				e.printStackTrace();
			}

			DBManager.close(pstmtRes, null); 
			DBManager.close(pstmtSeat, conn);
		}
		
		return false;
	}

	// 조회
	public List<ReservationDTO> getReservationList() {

		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;

		List<ReservationDTO> list = new ArrayList<ReservationDTO>();

		String sql = "select * from reservation order by reservation_id";

		try {
			conn = DBManager.getInstance();
			pstmt = conn.prepareStatement(sql);
			rs = pstmt.executeQuery();

			while (rs.next()) {
				ReservationDTO dto = new ReservationDTO();
				dto.setReservationId(rs.getString("reservation_id"));
				dto.setCustomerName(rs.getString("customer_name"));
				dto.setScreenId(rs.getString("screen_id"));
				dto.setSeatId(rs.getString("seat_id"));
				dto.setReservationDate(rs.getString("reservation_date"));
				dto.setPaymentAmount(rs.getInt("payment_amount"));

				list.add(dto);
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		DBManager.close(rs, pstmt, conn);

		return list;
	}

	// 수정
	public boolean updateReservation(ReservationDTO dto) {

		Connection conn = null;
		PreparedStatement pstmt = null;

		String sql = """
				update reservation
				set
				    customer_name = ?,
				    screen_id = ?,
				    seat_id = ?,
				    reservation_date = ?,
				    payment_amount = ?
				where reservation_id = ?
								""";

		try {
			conn = DBManager.getInstance();
			pstmt = conn.prepareStatement(sql);
			pstmt.setString(1, dto.getCustomerName());
			pstmt.setString(2, dto.getScreenId());
			pstmt.setString(3, dto.getSeatId());
			pstmt.setString(4, dto.getReservationDate());
			pstmt.setInt(5, dto.getPaymentAmount());
			pstmt.setString(6, dto.getReservationId());

			int result = pstmt.executeUpdate();

			if (result > 0) {
				DBManager.close(pstmt, conn);
				return true;
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		DBManager.close(pstmt, conn);
		return false;
	}

	// 삭제
	public boolean deleteReservation(String reservationId) {

		Connection conn = null;
		PreparedStatement pstmt = null;

		String sql = "delete from reservation where reservation_id=?";

		try {
			conn = DBManager.getInstance();
			pstmt = conn.prepareStatement(sql);
			pstmt.setString(1, reservationId);

			int result = pstmt.executeUpdate();

			if (result > 0) {
				DBManager.close(pstmt, conn);
				return true;
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		DBManager.close(pstmt, conn);
		return false;

	}

	// 예매 아이디로 조회
	public ReservationDTO getReservationById(String reservationId) {

		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;

		String sql = "select * from reservation where reservation_id=?";

		try {
			conn = DBManager.getInstance();
			pstmt = conn.prepareStatement(sql);
			pstmt.setString(1, reservationId);
			rs = pstmt.executeQuery();

			if (rs.next()) {
				ReservationDTO dto = new ReservationDTO();
				dto.setReservationId(rs.getString("reservation_id"));
				dto.setCustomerName(rs.getString("customer_name"));
				dto.setScreenId(rs.getString("screen_id"));
				dto.setSeatId(rs.getString("seat_id"));
				dto.setReservationDate(rs.getString("reservation_date"));
				dto.setPaymentAmount(rs.getInt("payment_amount"));

				return dto;
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		DBManager.close(rs, pstmt, conn);
		return null;
	}
	
	public static List<SalesDTO> getSalesStatistics() {
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;

		List<SalesDTO> list = new ArrayList<SalesDTO>();

		String sql = """
				SELECT m.title,
				       COUNT(r.reservation_id) AS reserve_count,
				       SUM(r.payment_amount) AS total_sales
				FROM reservation r
				JOIN screen s ON r.screen_id = s.screen_id
				JOIN movie m ON s.movie_id = m.movie_id
				GROUP BY m.title
				ORDER BY total_sales DESC
				""";

		try {
			conn = DBManager.getInstance();
			pstmt = conn.prepareStatement(sql);
			rs = pstmt.executeQuery();

			while (rs.next()) {
				movieManageDTO.SalesDTO dto = new movieManageDTO.SalesDTO();
				dto.setMovieTitle(rs.getString("title"));
				dto.setReserveCount(rs.getInt("reserve_count"));
				dto.setTotalSales(rs.getInt("total_sales"));

				list.add(dto);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBManager.close(rs, pstmt, conn);
		}
		return list;
	}

}