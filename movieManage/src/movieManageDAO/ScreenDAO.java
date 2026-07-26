package movieManageDAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import movieManageDTO.ScreenDTO;

public class ScreenDAO {

	// 등록
	public boolean insertScreen(ScreenDTO dto) {
		Connection conn = null;
		PreparedStatement pstmt = null;

		String sql = "insert into screen values(?, ?, ?, ?, ?, ?)";

		try {
			conn = DBManager.getInstance();
			pstmt = conn.prepareStatement(sql);
			pstmt.setString(1, dto.getScreenId());
			pstmt.setString(2, dto.getMovieId());
			pstmt.setString(3, dto.getTheaterName());
			pstmt.setInt(4, dto.getScreenNo());
			pstmt.setString(5, dto.getStartTime());
			pstmt.setString(6, dto.getEndTime());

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

	// 조회
	public List<ScreenDTO> getScreenList() {
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;

		List<ScreenDTO> list = new ArrayList<ScreenDTO>();

		String sql = """
				SELECT s.*, m.title
				FROM screen s
				JOIN movie m
				ON s.movie_id = m.movie_id
								""";

		try {
			conn = DBManager.getInstance();
			pstmt = conn.prepareStatement(sql);
			rs = pstmt.executeQuery();

			while (rs.next()) {
				ScreenDTO dto = new ScreenDTO();
				dto.setScreenId(rs.getString("screen_id"));
				dto.setMovieId(rs.getString("movie_id"));
				dto.setTheaterName(rs.getString("theater_name"));
				dto.setScreenNo(rs.getInt("screen_no"));
				dto.setStartTime(rs.getString("start_time"));
				dto.setEndTime(rs.getString("end_time"));
				dto.setMovieTitle(rs.getString("title"));
				
				list.add(dto);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		DBManager.close(rs, pstmt, conn);
		return list;
	}

	// 삭제
	public boolean deleteScreen(String screenId) {
		Connection conn = null;
		PreparedStatement pstmt = null;

		String sql = "delete from screen where screen_id=?";

		try {
			conn = DBManager.getInstance();
			pstmt = conn.prepareStatement(sql);
			pstmt.setString(1, screenId);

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

	// 상영 아이디로 검색
	public ScreenDTO getScreenById(String screenId) {
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;

		String sql = "select * from screen where screen_id=?";

		try {
			conn = DBManager.getInstance();
			pstmt = conn.prepareStatement(sql);
			pstmt.setString(1, screenId);
			rs = pstmt.executeQuery();

			if (rs.next()) {
				ScreenDTO dto = new ScreenDTO();
				dto.setScreenId(rs.getString("screen_id"));
				dto.setMovieId(rs.getString("movie_id"));
				dto.setTheaterName(rs.getString("theater_name"));
				dto.setScreenNo(rs.getInt("screen_no"));
				dto.setStartTime(rs.getString("start_time"));
				dto.setEndTime(rs.getString("end_time"));
				return dto;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		DBManager.close(rs, pstmt, conn);
		return null;
	}
}