package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.text.DecimalFormat;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import movieManageDAO.ReservationDAO;
import movieManageDTO.SalesDTO;

public class SalesPanel extends JPanel {

	private JTable salesTable;
	private DefaultTableModel model;
	private JLabel lblTotalSum;
	private JButton btnRefresh;
	
	private ReservationDAO reservationDAO;
	private DecimalFormat df = new DecimalFormat("#,###");

	public SalesPanel() {
		reservationDAO = new ReservationDAO();
		
		setLayout(new BorderLayout());
		setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

		JPanel topPanel = new JPanel(new BorderLayout());
		JLabel titleLabel = new JLabel("🎬 영화별 매출 통계");
		titleLabel.setFont(new Font("맑은 고딕", Font.BOLD, 20));
		topPanel.add(titleLabel, BorderLayout.WEST);
		
		btnRefresh = new JButton("새로고침");
		btnRefresh.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
		topPanel.add(btnRefresh, BorderLayout.EAST);
		
		add(topPanel, BorderLayout.NORTH);

		String[] columnNames = {"영화 제목", "총 예매 건수", "총 매출액(원)"};
		model = new DefaultTableModel(columnNames, 0) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};
		
		salesTable = new JTable(model);
		salesTable.setFont(new Font("맑은 고딕", Font.PLAIN, 15));
		salesTable.setRowHeight(30);
		salesTable.getTableHeader().setFont(new Font("맑은 고딕", Font.BOLD, 15));
		
		salesTable.getColumnModel().getColumn(0).setPreferredWidth(300); // 제목 칸 넓게
		
		DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
		rightRenderer.setHorizontalAlignment(JLabel.RIGHT);
		salesTable.getColumnModel().getColumn(1).setCellRenderer(rightRenderer);
		salesTable.getColumnModel().getColumn(2).setCellRenderer(rightRenderer);

		JScrollPane scrollPane = new JScrollPane(salesTable);
		scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
		add(scrollPane, BorderLayout.CENTER);

		JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		lblTotalSum = new JLabel("전체 누적 매출액: 0 원");
		lblTotalSum.setFont(new Font("맑은 고딕", Font.BOLD, 22));
		lblTotalSum.setForeground(Color.BLUE);
		bottomPanel.add(lblTotalSum);
		
		add(bottomPanel, BorderLayout.SOUTH);

		btnRefresh.addActionListener(e -> loadSalesData());
		loadSalesData();
	}

	private void loadSalesData() {
		model.setRowCount(0); 
		List<SalesDTO> list = ReservationDAO.getSalesStatistics();
		
		long totalSystemSales = 0;
		
		for (SalesDTO dto : list) {
			String formattedSales = df.format(dto.getTotalSales());
			
			model.addRow(new Object[] {
				dto.getMovieTitle(), 
				dto.getReserveCount() + " 건", 
				formattedSales + " 원"
			});
			
			totalSystemSales += dto.getTotalSales();
		}
		
		lblTotalSum.setText("총 누적 매출액 : " + df.format(totalSystemSales) + " 원");
	}
}
