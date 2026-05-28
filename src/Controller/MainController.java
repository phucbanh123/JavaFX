package Controller;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import model.User;

public class MainController {

	// 1. Khung chính và các nút Menu bên Sidebar
	@FXML
	private BorderPane mainBorderPane;
	@FXML
	private Button btnPersonalInfo;
	@FXML
	private Button btnUser;
	@FXML
	private Button btnDeviceStatus;
	@FXML
	private Button btnDevice;
	@FXML
	private Button btnReport;

	private User currentUser;

	@FXML
	private void start() {
		setActiveButton(btnPersonalInfo);
	}
	// Tủ lưu trữ các màn hình đã tải để chống lag
	private Map<String, Parent> viewCache = new HashMap<>();

	// Biến lưu trữ Controller (chỉ giữ lại những cái cần tương tác sau này)
	private DeviceManagementController deviceManagementController;
	/**
	 * Hàm này được gọi từ form Login để truyền user vào
	 */
	public void initData(User user) {
		this.currentUser = user;
		applyRoleToSidebar();

		// Mở màn hình mặc định và BÔI XÁM nút đầu tiên
		setView("PersonalInfo.fxml");
		setActiveButton(btnPersonalInfo);
	}

	/**
	 * Phân quyền UI trên thanh Sidebar
	 */
	private void applyRoleToSidebar() {
		String role = currentUser.getRole();
		boolean isAdmin = "Admin".equalsIgnoreCase(role);
		boolean isSystem = "System".equalsIgnoreCase(role);

		boolean canManageUser = isAdmin || isSystem;

		// Thay vì Disable (làm mờ), kiểu Dashboard thường sẽ Ẩn hẳn nút đi nếu ko có
		// quyền
		btnUser.setVisible(canManageUser);
		btnUser.setManaged(canManageUser); // Quan trọng: Co lại để không để lại khoảng trống trong VBox
	}

	// ================= SỰ KIỆN CLICK MENU =================

	@FXML
	void showPersonalInfo(ActionEvent event) {
		setView("PersonalInfo.fxml");
		setActiveButton(btnPersonalInfo); // Thêm dòng này
	}

	@FXML
	void showUser(ActionEvent event) {
		setView("UserManagement.fxml");
		setActiveButton(btnUser);
	}

	@FXML
	void showDeviceStatus(ActionEvent event) {
		setView("DeviceStatus.fxml");
		setActiveButton(btnDeviceStatus);
	}

	@FXML
	void showDevice(ActionEvent event) {
		setView("DeviceManagement.fxml");
		setActiveButton(btnDevice);
	}

	@FXML
	void showReport(ActionEvent event) {
		setView("Report.fxml");
		setActiveButton(btnReport);
	}

	// ================= BỘ MÁY XỬ LÝ (CORE) =================

	/**
	 * Hàm trung tâm: Load màn hình, phân quyền ruột, và hiển thị
	 */
	private void setView(String fxmlFile) {
		try {
			// 1. Nếu màn hình chưa từng được mở -> Load mới và lưu vào tủ
			if (!viewCache.containsKey(fxmlFile)) {
				FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/" + fxmlFile));
				Parent view = loader.load();
				Object controller = loader.getController();

				// Bơm dữ liệu và phân quyền cho TỪNG controller ngay khi vừa load xong
				setupController(controller);

				viewCache.put(fxmlFile, view); // Cất vào tủ
			}

			// 2. Tương đương với listener chuyển tab cũ: Xử lý sự kiện "làm mới" khi ấn vào
			// Device
			if (fxmlFile.equals("DeviceManagement.fxml") && deviceManagementController != null) {
				deviceManagementController.loadDeviceTypeToComboBox();
				deviceManagementController.reloadDevices();
			}

			// 3. Hiển thị màn hình lên Center
			mainBorderPane.setCenter(viewCache.get(fxmlFile));

		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	/**
	 * Bơm dữ liệu User và phân quyền vào các Controller con
	 */
	private void setupController(Object controller) {
		String role = currentUser.getRole();
		boolean isAdmin = "Admin".equalsIgnoreCase(role);
		boolean isSystem = "System".equalsIgnoreCase(role);
		boolean isEmployee = "Employee".equalsIgnoreCase(role);
		boolean canManageDevice = isAdmin || isSystem || isEmployee;

		if (controller instanceof PersonalInfoController) {
			((PersonalInfoController) controller).initData(currentUser);
		} else if (controller instanceof UserManagementController) {
			((UserManagementController) controller).initData(currentUser);
		} else if (controller instanceof DeviceManagementController) {
			deviceManagementController = (DeviceManagementController) controller;
			deviceManagementController.setAdminMode(canManageDevice);
		}
	}

	private void setActiveButton(Button activeButton) {
		// 1. Gom tất cả các nút menu vào một mảng
		Button[] allMenuButtons = { btnPersonalInfo, btnUser, btnDeviceStatus, btnDevice, btnReport };

		// 2. Vòng lặp: Xóa màu xám ở TẤT CẢ các nút
		for (Button btn : allMenuButtons) {
			if (btn != null) {
				btn.getStyleClass().remove("active-menu-btn");
			}
		}

		// 3. Thêm màu xám riêng cho nút vừa được bấm
		if (activeButton != null && !activeButton.getStyleClass().contains("active-menu-btn")) {
			activeButton.getStyleClass().add("active-menu-btn");
		}
	}
}