package movieManageDAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import movieManageDTO.SeatDTO;

public class SeatDAO {

	public static void createSeatsForScreen(String screenId) {
		Connection conn = null;
		PreparedStatement pstmt = null;
		String sql = "insert into seat (seat_id, screen_id, seat_name, seat_status) values (?, ?, ?, ?)";

		try {
			conn = DBManager.getInstance();
			pstmt = conn.prepareStatement(sql);

			String[] rows = { "A", "B", "C", "D", "E", "F", "G", "H" };

			for (String row : rows) {
				for (int i = 1; i <= 10; i++) {
					String seatName = row + i;
					String seatId = screenId + "_" + seatName;

					pstmt.setString(1, seatId);
					pstmt.setString(2, screenId);
					pstmt.setString(3, seatName);
					pstmt.setString(4, "예매가능");

					pstmt.executeUpdate();
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBManager.close(pstmt, conn);
		}
	}

	public List<SeatDTO> getSeatsByScreenId(String screenId) {
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;

		List<SeatDTO> list = new ArrayList<SeatDTO>();
		String sql = "SELECT * FROM seat WHERE screen_id = ? ORDER BY seat_id";

		try {
			conn = DBManager.getInstance();
			pstmt = conn.prepareStatement(sql);
			pstmt.setString(1, screenId);
			rs = pstmt.executeQuery();

			while (rs.next()) {
				SeatDTO dto = new SeatDTO();
				dto.setSeatId(rs.getString("seat_id"));
				dto.setScreenId(rs.getString("screen_id"));
				dto.setSeatName(rs.getString("seat_name"));
				dto.setSeatStatus(rs.getString("seat_status"));
				list.add(dto);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		DBManager.close(rs, pstmt, conn);
		return list;
	}

}
