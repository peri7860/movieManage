package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import movieManageDAO.DBManager;
import movieManageDAO.ReservationDAO;
import movieManageDAO.ScreenDAO;
import movieManageDAO.SeatDAO;
import movieManageDTO.ReservationDTO;
import movieManageDTO.SalesDTO;
import movieManageDTO.ScreenDTO;
import movieManageDTO.SeatDTO;

public class ReservationPanel extends JPanel {

	private ScreenDAO screenDAO;
	private SeatDAO seatDAO;
	private ReservationDAO reservationDAO;

	private JTable screenTable;
	private DefaultTableModel model;
	private JPanel seatPanel;
	private JButton[][] seatButtons = new JButton[8][10];

	private JTextField tfCustomerName;
	private JTextField tfSelectedSeat;
	private JButton btnReserve;

	private String selectedScreenId = "";
	private JButton selectedSeatBtn = null;

	public ReservationPanel() {
		screenDAO = new ScreenDAO();
		seatDAO = new SeatDAO();
		reservationDAO = new ReservationDAO();

		setLayout(new BorderLayout());

		initLeftPanel();
		initRightPanel();

		loadScreenTable();
		event();
	}

	private void initLeftPanel() {
		JPanel leftPanel = new JPanel(new BorderLayout());
		leftPanel.setPreferredSize(new Dimension(450, 0));
		leftPanel.setBorder(BorderFactory.createTitledBorder("상영 일정 선택"));

		String[] columnNames = { "상영코드", "영화제목", "시작시간", "종료시간" };
		model = new DefaultTableModel(columnNames, 0) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};

		screenTable = new JTable(model);
		screenTable.getTableHeader().setFont(new Font("맑은 고딕", Font.BOLD, 14));
		screenTable.setFont(new Font("맑은 고딕", Font.PLAIN, 13));
		screenTable.setRowHeight(20);

		JScrollPane scrollPane = new JScrollPane(screenTable);
		leftPanel.add(scrollPane, BorderLayout.CENTER);
		add(leftPanel, BorderLayout.WEST);
	}

	private void initRightPanel() {
		JPanel rightPanel = new JPanel(new BorderLayout());
		rightPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		JPanel infoPanel = new JPanel();
		infoPanel.add(new JLabel("고객명:"));
		tfCustomerName = new JTextField(10);
		infoPanel.add(tfCustomerName);

		infoPanel.add(new JLabel(" 선택좌석:"));
		tfSelectedSeat = new JTextField(5);
		tfSelectedSeat.setEditable(false);
		tfSelectedSeat.setBackground(Color.WHITE);
		infoPanel.add(tfSelectedSeat);

		rightPanel.add(infoPanel, BorderLayout.NORTH);

		seatPanel = new JPanel(new GridLayout(8, 10, 5, 5));
		seatPanel.setBorder(BorderFactory.createTitledBorder("스크린"));

		char rowChar = 'A';
		for (int i = 0; i < 8; i++) {
			for (int j = 0; j < 10; j++) {
				String seatName = rowChar + String.valueOf(j + 1);
				seatButtons[i][j] = new JButton(seatName);
				seatButtons[i][j].setBackground(Color.WHITE);
				seatButtons[i][j].setFont(new Font("Arial", Font.PLAIN, 10));

				seatPanel.add(seatButtons[i][j]);
			}
			rowChar++;
		}

		rightPanel.add(seatPanel, BorderLayout.CENTER);

		JPanel bottomPanel = new JPanel();
		btnReserve = new JButton("예매하기");
		btnReserve.setFont(new Font("맑은 고딕", Font.BOLD, 16));
		bottomPanel.add(btnReserve);

		rightPanel.add(bottomPanel, BorderLayout.SOUTH);
		add(rightPanel, BorderLayout.CENTER);
	}

	private void event() {
		screenTable.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				int row = screenTable.getSelectedRow();
				if (row >= 0) {
					selectedScreenId = screenTable.getValueAt(row, 0).toString();

					loadSeats(selectedScreenId);

					tfSelectedSeat.setText("");
					selectedSeatBtn = null;
				}
			}
		});

		for (int i = 0; i < 8; i++) {
			for (int j = 0; j < 10; j++) {
				seatButtons[i][j].addActionListener(new ActionListener() {
					@Override
					public void actionPerformed(ActionEvent e) {
						if (selectedScreenId.isEmpty()) {
							JOptionPane.showMessageDialog(null, "먼저 왼쪽에서 상영 일정을 선택해주세요.");
							return;
						}

						JButton clickedBtn = (JButton) e.getSource();

						if (clickedBtn.getBackground() == Color.GRAY) {
							return;
						}

						if (selectedSeatBtn != null && selectedSeatBtn.getBackground() != Color.GRAY) {
							selectedSeatBtn.setBackground(Color.WHITE);
						}

						clickedBtn.setBackground(Color.CYAN);
						selectedSeatBtn = clickedBtn;
						tfSelectedSeat.setText(clickedBtn.getText());
					}
				});
			}
		}

		btnReserve.addActionListener(e -> {
			String customerName = tfCustomerName.getText().trim();
			String seatName = tfSelectedSeat.getText().trim();

			if (selectedScreenId.isEmpty()) {
				JOptionPane.showMessageDialog(null, "상영 일정을 선택해 주세요.");
				return;
			}
			if (customerName.isEmpty()) {
				JOptionPane.showMessageDialog(null, "고객명을 입력해 주세요.");
				return;
			}
			if (seatName.isEmpty()) {
				JOptionPane.showMessageDialog(null, "좌석을 선택해 주세요.");
				return;
			}

			ReservationDTO dto = new ReservationDTO();

			String resId = "R" + UUID.randomUUID().toString().substring(0, 8);
			dto.setReservationId(resId);
			dto.setCustomerName(customerName);
			dto.setScreenId(selectedScreenId);

			dto.setSeatId(selectedScreenId + "_" + seatName);

			SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm");
			dto.setReservationDate(sdf.format(new Date()));

			dto.setPaymentAmount(15000);

			boolean result = reservationDAO.makeReservationTransaction(dto);

			if (result) {
				JOptionPane.showMessageDialog(null, "예매가 완료되었습니다!\n예매번호: " + resId);

				tfCustomerName.setText("");
				tfSelectedSeat.setText("");
				selectedSeatBtn = null;
				loadSeats(selectedScreenId);
			} else {
				JOptionPane.showMessageDialog(null, "예매 처리 중 오류가 발생했습니다.");
			}
		});
	}

	private void loadScreenTable() {
		model.setRowCount(0);
		List<ScreenDTO> list = screenDAO.getScreenList();

		for (ScreenDTO dto : list) {
			model.addRow(new Object[] { dto.getScreenId(), dto.getMovieTitle(), dto.getStartTime(), dto.getEndTime() });
		}
	}

	private void loadSeats(String screenId) {
		List<SeatDTO> seatList = seatDAO.getSeatsByScreenId(screenId);

		for (int i = 0; i < 8; i++) {
			for (int j = 0; j < 10; j++) {
				JButton btn = seatButtons[i][j];
				String btnName = btn.getText();

				SeatDTO matchedSeat = null;
				for (SeatDTO seat : seatList) {
					if (seat.getSeatName().equals(btnName)) {
						matchedSeat = seat;
						break;
					}
				}

				if (matchedSeat != null && "예매완료".equals(matchedSeat.getSeatStatus())) {
					btn.setBackground(Color.GRAY);
					btn.setEnabled(false);
				} else {
					btn.setBackground(Color.WHITE);
					btn.setEnabled(true);
				}
			}
		}
	}
}