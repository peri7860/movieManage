package view;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import movieManageDAO.MovieDAO;
import movieManageDTO.MovieDTO;

public class MoviePanel extends JPanel {

	// 입력창
	private JTextField tfMovieId;
	private JTextField tfTitle;
	private JTextField tfGenre;
	private JTextField tfDirector;
	private JTextField tfRuntime;
	private JTextField tfRating;
	private JTextField tfReleaseDate;
	private JTextField tfStatus;

	// 버튼
	private JButton btnInsert;
	private JButton btnUpdate;
	private JButton btnDelete;
	private JButton btnSearch;
	private JButton btnClear;

	// 테이블
	private JTable table;
	private DefaultTableModel model;

	private MovieDAO dao;

	public MoviePanel() {

		dao = new MovieDAO();

		initUI();

		loadTable();

	}

	private void initUI() {

		setLayout(new BorderLayout());

		JPanel inputPanel = new JPanel(new GridLayout(2, 8));
		
		tfMovieId = new JTextField(10);
		tfTitle = new JTextField(15);
		tfGenre = new JTextField(10);
		tfDirector = new JTextField(10);
		tfRuntime = new JTextField(5);
		tfRating = new JTextField(10);
		tfReleaseDate = new JTextField(10);
		tfStatus = new JTextField(10);

		inputPanel.add(new JLabel("영화번호"));
		inputPanel.add(tfMovieId);

		inputPanel.add(new JLabel("제목"));
		inputPanel.add(tfTitle);

		inputPanel.add(new JLabel("장르"));
		inputPanel.add(tfGenre);

		inputPanel.add(new JLabel("감독"));
		inputPanel.add(tfDirector);

		inputPanel.add(new JLabel("상영시간"));
		inputPanel.add(tfRuntime);

		inputPanel.add(new JLabel("등급"));
		inputPanel.add(tfRating);

		inputPanel.add(new JLabel("개봉일"));
		inputPanel.add(tfReleaseDate);

		inputPanel.add(new JLabel("상태"));
		inputPanel.add(tfStatus);

		add(inputPanel, BorderLayout.NORTH);

		String[] column = { "번호", "제목", "장르", "감독", "시간", "등급", "개봉일", "상태" };

		model = new DefaultTableModel(column, 0);

		table = new JTable(model);
		
		setTableColumnWidth();
		
		setTableFont();

		add(new JScrollPane(table), BorderLayout.CENTER);

		JPanel buttonPanel = new JPanel();

		btnInsert = new JButton("등록");
		btnUpdate = new JButton("수정");
		btnDelete = new JButton("삭제");
		btnSearch = new JButton("검색");
		btnClear = new JButton("초기화");

		buttonPanel.add(btnInsert);
		buttonPanel.add(btnUpdate);
		buttonPanel.add(btnDelete);
		buttonPanel.add(btnSearch);
		buttonPanel.add(btnClear);

		add(buttonPanel, BorderLayout.SOUTH);

		event();

	}

	private void event() {

		// 등록
		btnInsert.addActionListener(e -> {

			MovieDTO dto = getInputData();

			boolean result = dao.insertMovie(dto);

			if (result) {

				JOptionPane.showMessageDialog(null, "등록되었습니다");

				loadTable();
				clear();

			} else {

				JOptionPane.showMessageDialog(null, "등록 실패");

			}

		});

		// 수정
		btnUpdate.addActionListener(e -> {

			MovieDTO dto = getInputData();

			boolean result = dao.updateMovie(dto);

			if (result) {

				JOptionPane.showMessageDialog(null, "수정되었습니다");

				loadTable();

			} else {

				JOptionPane.showMessageDialog(null, "수정 실패");

			}

		});

		// 삭제
		btnDelete.addActionListener(e -> {

			String id = tfMovieId.getText();

			boolean result = dao.deleteMovie(id);

			if (result) {

				JOptionPane.showMessageDialog(null, "삭제되었습니다");

				loadTable();
				clear();

			} else {

				JOptionPane.showMessageDialog(null, "삭제 실패");

			}

		});

		// 조회
		btnSearch.addActionListener(e -> {

		    String movieId = tfMovieId.getText();

		    MovieDTO dto = dao.getMovieById(movieId);


		    if(dto != null) {

		        tfTitle.setText(dto.getTitle());
		        tfGenre.setText(dto.getGenre());
		        tfDirector.setText(dto.getDirector());
		        tfRuntime.setText(String.valueOf(dto.getRuntime()));
		        tfRating.setText(dto.getRating());
		        tfReleaseDate.setText(dto.getReleaseDate());
		        tfStatus.setText(dto.getStatus());

		    } else {

		        JOptionPane.showMessageDialog(null, "해당 영화가 없습니다.");

		    }

		});

		// 초기화

		btnClear.addActionListener(e -> {

			clear();

		});

		// 테이블 클릭

		table.addMouseListener(new MouseAdapter() {

			public void mouseClicked(MouseEvent e) {

				int row = table.getSelectedRow();

				tfMovieId.setText(table.getValueAt(row, 0).toString());

				tfTitle.setText(table.getValueAt(row, 1).toString());

				tfGenre.setText(table.getValueAt(row, 2).toString());

				tfDirector.setText(table.getValueAt(row, 3).toString());

				tfRuntime.setText(table.getValueAt(row, 4).toString());

				tfRating.setText(table.getValueAt(row, 5).toString());

				tfReleaseDate.setText(table.getValueAt(row, 6).toString());

				tfStatus.setText(table.getValueAt(row, 7).toString());

			}

		});

	}

	private MovieDTO getInputData() {

		MovieDTO dto = new MovieDTO();

		dto.setMovieId(tfMovieId.getText());
		dto.setTitle(tfTitle.getText());
		dto.setGenre(tfGenre.getText());
		dto.setDirector(tfDirector.getText());

		dto.setRuntime(Integer.parseInt(tfRuntime.getText()));

		dto.setRating(tfRating.getText());
		dto.setReleaseDate(tfReleaseDate.getText());
		dto.setStatus(tfStatus.getText());

		return dto;

	}

	private void loadTable() {

		model.setRowCount(0);

		List<MovieDTO> list = dao.getMovieList();

		for (MovieDTO dto : list) {

			model.addRow(new Object[] {

					dto.getMovieId(), dto.getTitle(), dto.getGenre(), dto.getDirector(), dto.getRuntime(),
					dto.getRating(), dto.getReleaseDate(), dto.getStatus()

			});

		}

	}

	private void clear() {

		tfMovieId.setText("");
		tfTitle.setText("");
		tfGenre.setText("");
		tfDirector.setText("");
		tfRuntime.setText("");
		tfRating.setText("");
		tfReleaseDate.setText("");
		tfStatus.setText("");

	}
	
	private void setTableColumnWidth() {

	    table.getColumnModel().getColumn(0).setPreferredWidth(70);   // 번호
	    table.getColumnModel().getColumn(1).setPreferredWidth(200);  // 제목
	    table.getColumnModel().getColumn(2).setPreferredWidth(100);  // 장르
	    table.getColumnModel().getColumn(3).setPreferredWidth(120);  // 감독
	    table.getColumnModel().getColumn(4).setPreferredWidth(70);   // 시간
	    table.getColumnModel().getColumn(5).setPreferredWidth(80);   // 등급
	    table.getColumnModel().getColumn(6).setPreferredWidth(100);  // 개봉일
	    table.getColumnModel().getColumn(7).setPreferredWidth(80);   // 상태

	}
	
	private void setTableFont() {

	    Font font = new Font("맑은 고딕", Font.PLAIN, 12);

	    table.setFont(font);

	    table.setRowHeight(30);

	    table.getTableHeader().setFont(
	        new Font("맑은 고딕", Font.BOLD, 12)
	    );

	}

}
