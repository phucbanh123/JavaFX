package app;

import java.awt.BorderLayout;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;

import model.User;
import view.DeviceManagementPanel;
import view.DeviceStatusPanel;
import view.DeviceTypePanel;
import view.PersonalInfoPanel; // <<=== THÊM DÒNG NÀY
import view.ReportPanel;
import view.UserPanel;

public class MainFrame extends JFrame {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private final User currentUser;
	private JTabbedPane tabbedPane;
	private UserPanel userPanel;
	private DeviceStatusPanel deviceStatusPanel;
	private DeviceManagementPanel deviceManagementPanel;
	private DeviceTypePanel deviceTypePanel;
	private ReportPanel reportPanel;
	private PersonalInfoPanel personalInfoPanel; // <<=== THÊM BIẾN

	public MainFrame(User user) {
		this.currentUser = user;

		setTitle("Quản lý thiết bị - " + user.getUsername() + " (" + user.getRole() + ")");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(1100, 650);
		setLocationRelativeTo(null);

		initUI();
		applyRole();
		tabbedPane.addChangeListener(e -> {
			int index = tabbedPane.getSelectedIndex();
			String title = tabbedPane.getTitleAt(index);

			if (title.equals("Quản lý thiết bị")) {
				deviceManagementPanel.reloadDevices();
			}
		});
	}

	private void initUI() {

		userPanel = new UserPanel(currentUser);
		deviceStatusPanel = new DeviceStatusPanel();
		deviceManagementPanel = new DeviceManagementPanel();
		deviceTypePanel = new DeviceTypePanel();
		reportPanel = new ReportPanel();
		personalInfoPanel = new PersonalInfoPanel(currentUser);

		tabbedPane = new JTabbedPane();

		tabbedPane.addTab("Thông tin cá nhân", personalInfoPanel);
		tabbedPane.addTab("Quản lý người dùng", userPanel);
		tabbedPane.addTab("Quản lý tình trạng thiết bị", deviceStatusPanel);
		tabbedPane.addTab("Quản lý thiết bị", deviceManagementPanel);
		tabbedPane.addTab("Quản lý loại thiết bị", deviceTypePanel);
		tabbedPane.addTab("Báo cáo thống kê", reportPanel);

		getContentPane().add(tabbedPane, BorderLayout.CENTER);

	}

	private void applyRole() {
		String role = currentUser.getRole();

		boolean isAdmin = "Admin".equalsIgnoreCase(role);
		boolean isSystem = "System".equalsIgnoreCase(role);
		boolean isEmployee = "Employee".equalsIgnoreCase(role);

		// ---- QUẢN LÝ NGƯỜI DÙNG ----
		boolean canManageUser = isAdmin || isSystem; // Employee = false

		userPanel.setAdminMode(canManageUser);
		// khóa/cho phép bấm tab "Quản lý người dùng"
		int userTabIndex = 1; // tab thứ 2 (bắt đầu từ 0)
		tabbedPane.setEnabledAt(userTabIndex, canManageUser);

		// ---- QUẢN LÝ THIẾT BỊ: Admin + System + Employee ----
		boolean canManageDevice = isAdmin || isSystem || isEmployee;
		deviceManagementPanel.setAdminMode(canManageDevice);
		deviceTypePanel.setAdminMode(canManageDevice);
	}

	public void reloadDeviceTypeComboBox() {
		deviceManagementPanel.loadDeviceTypeToComboBox(); // ✅
	}

}
