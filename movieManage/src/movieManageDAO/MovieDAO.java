package movieManageDAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import movieManageDTO.MovieDTO;

public class MovieDAO {

	// 저장
	public boolean insertMovie(MovieDTO dto) {

		Connection conn = null;
		PreparedStatement pstmt = null;

		String sql = "insert into movie values(?, ?, ?, ?, ?, ?, ?, ?)";

		try {
			conn = DBManager.getInstance();
			pstmt = conn.prepareStatement(sql);
			pstmt.setString(1, dto.getMovieId());
			pstmt.setString(2, dto.getTitle());
			pstmt.setString(3, dto.getGenre());
			pstmt.setString(4, dto.getDirector());
			pstmt.setInt(5, dto.getRuntime());
			pstmt.setString(6, dto.getRating());
			pstmt.setString(7, dto.getReleaseDate());
			pstmt.setString(8, dto.getStatus());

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
	public List<MovieDTO> getMovieList() {

		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;

		List<MovieDTO> list = new ArrayList<MovieDTO>();

		String sql = "select * from movie order by movie_id";

		try {
			conn = DBManager.getInstance();
			pstmt = conn.prepareStatement(sql);
			rs = pstmt.executeQuery();

			while (rs.next()) {
				MovieDTO dto = new MovieDTO();
				dto.setMovieId(rs.getString("movie_id"));
				dto.setTitle(rs.getString("title"));
				dto.setGenre(rs.getString("genre"));
				dto.setDirector(rs.getString("director"));
				dto.setRuntime(rs.getInt("runtime"));
				dto.setRating(rs.getString("rating"));
				dto.setReleaseDate(rs.getString("release_date"));
				dto.setStatus(rs.getString("status"));

				list.add(dto);

			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		DBManager.close(rs, pstmt, conn);

		return list;
	}

	// 수정
	public boolean updateMovie(MovieDTO dto) {

		Connection conn = null;
		PreparedStatement pstmt = null;

		String sql = """
				update movie
				set
				    title = ?,
				    genre = ?,
				    director = ?,
				    runtime = ?,
				    rating = ?,
				    release_date = ?,
				    status = ?
				where movie_id = ?
								""";

		try {
			conn = DBManager.getInstance();
			pstmt = conn.prepareStatement(sql);
			pstmt.setString(1, dto.getTitle());
			pstmt.setString(2, dto.getGenre());
			pstmt.setString(3, dto.getDirector());
			pstmt.setInt(4, dto.getRuntime());
			pstmt.setString(5, dto.getRating());
			pstmt.setString(6, dto.getReleaseDate());
			pstmt.setString(7, dto.getStatus());
			pstmt.setString(8, dto.getMovieId());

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
	public boolean deleteMovie(String movieId) {

		Connection conn = null;
		PreparedStatement pstmt = null;

		String sql = "delete from movie where movie_id=?";

		try {
			conn = DBManager.getInstance();
			pstmt = conn.prepareStatement(sql);
			pstmt.setString(1, movieId);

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

	// 영화 아이디로 조회
	public MovieDTO getMovieById(String movieId) {
		
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		String sql = "select * from movie where movie_id=?";
		
		try {
			conn = DBManager.getInstance();
			pstmt = conn.prepareStatement(sql);
			pstmt.setString(1, movieId);
			rs = pstmt.executeQuery();
			
			if (rs.next()) {
				MovieDTO dto = new MovieDTO(); 
				dto.setMovieId(rs.getString("movie_id"));
				dto.setTitle(rs.getString("title"));
				dto.setGenre(rs.getString("genre"));
				dto.setDirector(rs.getString("director"));
				dto.setRuntime(rs.getInt("runtime"));
				dto.setRating(rs.getString("rating"));
				dto.setReleaseDate(rs.getString("release_date"));
				dto.setStatus(rs.getString("status"));
				
				return dto;
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}

}
