package view;

import java.awt.BorderLayout;
import java.awt.Dimension;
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

		Font labelFont = new Font("맑은 고딕", Font.BOLD, 14);
		Font textFont = new Font("맑은 고딕", Font.PLAIN, 14);

		tfMovieId = new JTextField();
		tfTitle = new JTextField();
		tfGenre = new JTextField();
		tfDirector = new JTextField();
		tfRuntime = new JTextField();
		tfRating = new JTextField();
		tfReleaseDate = new JTextField();
		tfStatus = new JTextField();

		JTextField[] fields = { tfMovieId, tfTitle, tfGenre, tfDirector, tfRuntime, tfRating, tfReleaseDate, tfStatus };
		for (JTextField tf : fields) {
			tf.setFont(textFont);
		}

		JPanel inputPanel = new JPanel(new GridLayout(2, 1, 0, 15));
		inputPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));

		JPanel row1 = new JPanel(new java.awt.GridBagLayout());
		java.awt.GridBagConstraints gbc = new java.awt.GridBagConstraints();
		gbc.fill = java.awt.GridBagConstraints.HORIZONTAL;
		gbc.insets = new java.awt.Insets(0, 5, 0, 5);

		gbc.gridy = 0;
		gbc.gridx = 0;
		gbc.weightx = 0.2;
		row1.add(createInputGroup("영화번호", tfMovieId, labelFont), gbc);

		gbc.gridx = 1;
		gbc.weightx = 1.0;
		row1.add(createInputGroup("제목", tfTitle, labelFont), gbc);

		gbc.gridx = 2;
		gbc.weightx = 0.3;
		row1.add(createInputGroup("장르", tfGenre, labelFont), gbc);

		gbc.gridx = 3;
		gbc.weightx = 0.2;
		row1.add(createInputGroup("감독", tfDirector, labelFont), gbc);

		JPanel row2 = new JPanel(new GridLayout(1, 4, 10, 0));
		row2.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 5, 0, 5));

		row2.add(createInputGroup("상영시간", tfRuntime, labelFont));
		row2.add(createInputGroup("등급", tfRating, labelFont));
		row2.add(createInputGroup("개봉일", tfReleaseDate, labelFont));
		row2.add(createInputGroup("상태", tfStatus, labelFont));

		inputPanel.add(row1);
		inputPanel.add(row2);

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
			try {
				MovieDTO dto = getInputData();

				boolean result = dao.insertMovie(dto);

				if (result) {
					JOptionPane.showMessageDialog(null, "등록되었습니다");
					loadTable();
					clear();
				} else {
					JOptionPane.showMessageDialog(null, "등록 실패");
				}

			} catch (Exception ex) {
				JOptionPane.showMessageDialog(null, ex.getMessage(), "입력 오류", JOptionPane.WARNING_MESSAGE);
			}
		});

		// 수정
		btnUpdate.addActionListener(e -> {
			try {
				MovieDTO dto = getInputData();

				boolean result = dao.updateMovie(dto);

				if (result) {
					JOptionPane.showMessageDialog(null, "수정되었습니다");
					loadTable();
				} else {
					JOptionPane.showMessageDialog(null, "수정 실패");
				}

			} catch (Exception ex) {
				JOptionPane.showMessageDialog(null, ex.getMessage(), "입력 오류", JOptionPane.WARNING_MESSAGE);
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

			if (dto != null) {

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

	private MovieDTO getInputData() throws Exception {

		String id = tfMovieId.getText().trim();
		String title = tfTitle.getText().trim();
		String genre = tfGenre.getText().trim();
		String director = tfDirector.getText().trim();
		String runtimeStr = tfRuntime.getText().trim();
		String rating = tfRating.getText().trim();
		String releaseDate = tfReleaseDate.getText().trim();
		String status = tfStatus.getText().trim();

		// 예외 처리
		if (id.isEmpty() || title.isEmpty() || genre.isEmpty() || director.isEmpty() || runtimeStr.isEmpty()
				|| rating.isEmpty() || releaseDate.isEmpty() || status.isEmpty()) {
			throw new Exception("모든 항목을 빈칸 없이 입력해 주세요.");
		}

		if (id.length() > 10) {
			throw new Exception("영화 번호는 10자리를 초과할 수 없습니다.");
		}
		if (releaseDate.length() != 8) {
			throw new Exception("개봉일은 8자리 숫자로 입력해 주세요. (예: 20260725)");
		}

		int runtime = 0;
		try {
			runtime = Integer.parseInt(runtimeStr);
			if (runtime <= 0) {
				throw new Exception("상영 시간은 0보다 커야 합니다.");
			}
		} catch (NumberFormatException e) {
			throw new Exception("상영 시간은 숫자만 입력해야 합니다.");
		}

		MovieDTO dto = new MovieDTO();
		dto.setMovieId(id);
		dto.setTitle(title);
		dto.setGenre(genre);
		dto.setDirector(director);
		dto.setRuntime(runtime);
		dto.setRating(rating);
		dto.setReleaseDate(releaseDate);
		dto.setStatus(status);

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

		table.getColumnModel().getColumn(0).setPreferredWidth(50); // 번호
		table.getColumnModel().getColumn(1).setPreferredWidth(220); // 제목
		table.getColumnModel().getColumn(2).setPreferredWidth(70); // 장르
		table.getColumnModel().getColumn(3).setPreferredWidth(80); // 감독
		table.getColumnModel().getColumn(4).setPreferredWidth(60); // 시간
		table.getColumnModel().getColumn(5).setPreferredWidth(70); // 등급
		table.getColumnModel().getColumn(6).setPreferredWidth(100); // 개봉일
		table.getColumnModel().getColumn(7).setPreferredWidth(70); // 상태

	}

	private void setTableFont() {

		Font font = new Font("맑은 고딕", Font.PLAIN, 15);

		table.setFont(font);

		table.setRowHeight(20);

		table.getTableHeader().setFont(new Font("맑은 고딕", Font.BOLD, 15));

	}

	private JPanel createInputGroup(String labelText, JTextField textField, Font labelFont) {

		JPanel panel = new JPanel(new BorderLayout(10, 0));

		JLabel label = new JLabel(labelText);
		label.setFont(labelFont);

		panel.add(label, BorderLayout.WEST);
		panel.add(textField, BorderLayout.CENTER);

		return panel;
	}

}
