package view;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

public class MainFrame extends JFrame {

	public MainFrame() {

		setTitle("영화 예매 관리 시스템");

		setSize(1200, 700);

		setLocationRelativeTo(null);

		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		JTabbedPane tab = new JTabbedPane();

		tab.addTab("영화관리", new MoviePanel());

		tab.addTab("상영관리", new ScreenPanel());

		tab.addTab("예매관리", new ReservationPanel());

		tab.addTab("매출통계", new SalesPanel());

		add(tab);

		setVisible(true);

	}

}
