package view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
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

import movieManageDAO.ScreenDAO;
import movieManageDTO.ScreenDTO;

public class ScreenPanel extends JPanel {

	private JTextField tfScreenId;
	private JTextField tfMovieId;
	private JTextField tfTheaterName;
	private JTextField tfScreenNo;
	private JTextField tfStartTime;
	private JTextField tfEndTime;

	private JButton btnInsert, btnDelete, btnSearch, btnClear;

	private JTable table;
	private DefaultTableModel model;

	private ScreenDAO dao;

	public ScreenPanel() {
		dao = new ScreenDAO();
		initUI();
		loadTable();
	}

	private void initUI() {
		setLayout(new BorderLayout());

		Font labelFont = new Font("맑은 고딕", Font.BOLD, 14);
		Font textFont = new Font("맑은 고딕", Font.PLAIN, 14);

		tfScreenId = new JTextField();
		tfMovieId = new JTextField();
		tfTheaterName = new JTextField();
		tfScreenNo = new JTextField();
		tfStartTime = new JTextField();
		tfEndTime = new JTextField();

		JTextField[] fields = { tfScreenId, tfMovieId, tfTheaterName, tfScreenNo, tfStartTime, tfEndTime };
		for (JTextField tf : fields) {
			tf.setFont(textFont);
		}

		JPanel inputPanel = new JPanel(new GridLayout(2, 3, 15, 15));
		inputPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));

		inputPanel.add(createInputGroup("상영코드", tfScreenId, labelFont));
		inputPanel.add(createInputGroup("영화번호", tfMovieId, labelFont));
		inputPanel.add(createInputGroup("상영관", tfTheaterName, labelFont));
		inputPanel.add(createInputGroup("회차", tfScreenNo, labelFont));
		inputPanel.add(createInputGroup("시작시간", tfStartTime, labelFont));
		inputPanel.add(createInputGroup("종료시간", tfEndTime, labelFont));

		add(inputPanel, BorderLayout.NORTH);

		String[] column = { "상영코드", "영화번호", "영화제목", "상영관", "회차", "시작시간", "종료시간" };
		
		model = new DefaultTableModel(column, 0);
		
		table = new JTable(model);
		
		setTableColumnWidth();
		
		setTableFont();
		
		add(new JScrollPane(table), BorderLayout.CENTER);

		JPanel buttonPanel = new JPanel();
		btnInsert = new JButton("등록");
		btnDelete = new JButton("삭제");
		btnSearch = new JButton("검색");
		btnClear = new JButton("초기화");

		buttonPanel.add(btnInsert);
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
				ScreenDTO dto = getInputData();
				boolean result = dao.insertScreen(dto);
				if (result) {

					movieManageDAO.SeatDAO.createSeatsForScreen(dto.getScreenId());

					JOptionPane.showMessageDialog(null, "상영 일정 및 80석의 좌석이 자동 등록되었습니다.");

					loadTable();
					clear();
				} else {
					JOptionPane.showMessageDialog(null, "등록 실패");
				}
			} catch (Exception ex) {
				JOptionPane.showMessageDialog(null, ex.getMessage(), "입력 오류", JOptionPane.WARNING_MESSAGE);
			}
		});

		// 삭제
		btnDelete.addActionListener(e -> {
			String id = tfScreenId.getText().trim();
			if (id.isEmpty()) {
				JOptionPane.showMessageDialog(null, "삭제할 상영코드를 입력하세요.");
				return;
			}
			boolean result = dao.deleteScreen(id);
			if (result) {
				JOptionPane.showMessageDialog(null, "삭제되었습니다");
				loadTable();
				clear();
			} else {
				JOptionPane.showMessageDialog(null, "삭제 실패");
			}
		});

		// 검색
		btnSearch.addActionListener(e -> {
			String screenId = tfScreenId.getText().trim();
			ScreenDTO dto = dao.getScreenById(screenId);
			if (dto != null) {
				tfMovieId.setText(dto.getMovieId());
				tfTheaterName.setText(dto.getTheaterName());
				tfScreenNo.setText(String.valueOf(dto.getScreenNo()));
				tfStartTime.setText(dto.getStartTime());
				tfEndTime.setText(dto.getEndTime());
			} else {
				JOptionPane.showMessageDialog(null, "해당 상영 일정이 없습니다.");
			}
		});

		// 초기화
		btnClear.addActionListener(e -> clear());

		// 테이블 클릭
		table.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				int row = table.getSelectedRow();
				if (row >= 0) {
					tfScreenId.setText(table.getValueAt(row, 0).toString());
					tfMovieId.setText(table.getValueAt(row, 1).toString());
					tfTheaterName.setText(table.getValueAt(row, 3).toString());
					tfScreenNo.setText(table.getValueAt(row, 4).toString());
					tfStartTime.setText(table.getValueAt(row, 5).toString());
					tfEndTime.setText(table.getValueAt(row, 6).toString());
				}
			}
		});
	}

	// 예외 처리
	private ScreenDTO getInputData() throws Exception {
		String screenId = tfScreenId.getText().trim();
		String movieId = tfMovieId.getText().trim();
		String theaterName = tfTheaterName.getText().trim();
		String screenNoStr = tfScreenNo.getText().trim();
		String startTime = tfStartTime.getText().trim();
		String endTime = tfEndTime.getText().trim();

		if (screenId.isEmpty() || movieId.isEmpty() || theaterName.isEmpty() || screenNoStr.isEmpty()
				|| startTime.isEmpty() || endTime.isEmpty()) {
			throw new Exception("모든 항목을 빈칸 없이 입력해 주세요.");
		}

		int screenNo = 0;
		try {
			screenNo = Integer.parseInt(screenNoStr);
		} catch (NumberFormatException e) {
			throw new Exception("회차는 숫자만 입력해야 합니다.");
		}

		ScreenDTO dto = new ScreenDTO();
		dto.setScreenId(screenId);
		dto.setMovieId(movieId);
		dto.setTheaterName(theaterName);
		dto.setScreenNo(screenNo);
		dto.setStartTime(startTime);
		dto.setEndTime(endTime);

		return dto;
	}

	private void loadTable() {
		model.setRowCount(0);
		List<ScreenDTO> list = dao.getScreenList();
		for (ScreenDTO dto : list) {
			model.addRow(new Object[] { dto.getScreenId(), dto.getMovieId(), dto.getMovieTitle(), dto.getTheaterName(),
					dto.getScreenNo(), dto.getStartTime(), dto.getEndTime() });
		}
	}

	private void clear() {
		tfScreenId.setText("");
		tfMovieId.setText("");
		tfTheaterName.setText("");
		tfScreenNo.setText("");
		tfStartTime.setText("");
		tfEndTime.setText("");
	}

	private void setTableColumnWidth() {
		table.getColumnModel().getColumn(0).setPreferredWidth(60);
		table.getColumnModel().getColumn(1).setPreferredWidth(60);
		table.getColumnModel().getColumn(2).setPreferredWidth(250);
		table.getColumnModel().getColumn(3).setPreferredWidth(70);
		table.getColumnModel().getColumn(4).setPreferredWidth(40);
		table.getColumnModel().getColumn(5).setPreferredWidth(100);
		table.getColumnModel().getColumn(6).setPreferredWidth(100);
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
		label.setPreferredSize(new Dimension(65, 30));
		panel.add(label, BorderLayout.WEST);
		panel.add(textField, BorderLayout.CENTER);
		return panel;
	}
}