package Controller;

import java.util.List;
import java.util.Optional;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell;
import model.User;
import service.UserService;

public class UserManagementController {

	@FXML
	private TextField txtUserId, txtUsername, txtLastName, txtFirstName, txtEmail, txtPhone, txtHometown;
	@FXML
	private PasswordField txtPassword;
	@FXML
	private ComboBox<String> cboRole;
	@FXML
	private Button btnAdd, btnUpdate, btnDelete, btnClear;

	@FXML
	private TableView<User> tblUser;
	// SỬA LỖI 1: Đổi TableColumn ID từ Integer sang String
	@FXML
	private TableColumn<User, String> colId;
	@FXML
	private TableColumn<User, String> colUsername, colLastName, colFirstName, colPassword, colEmail, colPhone,
			colHometown, colRole;

	private final UserService userService = new UserService();
	private User currentUser;
	private ObservableList<User> userList = FXCollections.observableArrayList();

	@FXML
	public void initialize() {
		cboRole.getItems().addAll("Admin", "Employee");
		cboRole.getSelectionModel().selectFirst();

		// Liên kết dữ liệu thuộc tính của User vào các cột
		colId.setCellValueFactory(new PropertyValueFactory<>("id"));
		colUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
		colLastName.setCellValueFactory(new PropertyValueFactory<>("lastName"));
		colFirstName.setCellValueFactory(new PropertyValueFactory<>("firstName"));
		colPassword.setCellValueFactory(new PropertyValueFactory<>("password"));
		colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
		colPhone.setCellValueFactory(new PropertyValueFactory<>("phoneNumber"));
		colHometown.setCellValueFactory(new PropertyValueFactory<>("hometown"));
		colRole.setCellValueFactory(new PropertyValueFactory<>("role"));

		tblUser.setItems(userList);

		// Bắt sự kiện khi click chọn 1 dòng trên bảng
		tblUser.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
			if (newSel != null) {
				// SỬA LỖI 2: newSel.getId() đã là String, set thẳng vào TextField
				txtUserId.setText(newSel.getId());
				txtUsername.setText(newSel.getUsername());
				txtLastName.setText(newSel.getLastName());
				txtFirstName.setText(newSel.getFirstName());
				txtPassword.setText(newSel.getPassword());
				txtEmail.setText(newSel.getEmail());
				txtPhone.setText(newSel.getPhoneNumber());
				txtHometown.setText(newSel.getHometown());
				cboRole.setValue(newSel.getRole());
			}
		});

		tblUser.setEditable(true);

		// 2. Kích hoạt double-click để sửa và tự động lưu xuống DB cho từng cột
		colUsername.setCellFactory(javafx.scene.control.cell.TextFieldTableCell.forTableColumn());
		colUsername.setOnEditCommit(event -> {
			User user = event.getRowValue();
			user.setUsername(event.getNewValue());
			userService.updateUser(user); // Lưu vào file .dat
		});

		colLastName.setCellFactory(javafx.scene.control.cell.TextFieldTableCell.forTableColumn());
		colLastName.setOnEditCommit(event -> {
			User user = event.getRowValue();
			user.setLastName(event.getNewValue());
			userService.updateUser(user);
		});

		colFirstName.setCellFactory(javafx.scene.control.cell.TextFieldTableCell.forTableColumn());
		colFirstName.setOnEditCommit(event -> {
			User user = event.getRowValue();
			user.setFirstName(event.getNewValue());
			userService.updateUser(user);
		});

		colEmail.setCellFactory(javafx.scene.control.cell.TextFieldTableCell.forTableColumn());
		colEmail.setOnEditCommit(event -> {
			User user = event.getRowValue();
			user.setEmail(event.getNewValue());
			userService.updateUser(user);
		});

		colPhone.setCellFactory(javafx.scene.control.cell.TextFieldTableCell.forTableColumn());
		colPhone.setOnEditCommit(event -> {
			User user = event.getRowValue();
			user.setPhoneNumber(event.getNewValue());
			userService.updateUser(user);
		});

		colHometown.setCellFactory(javafx.scene.control.cell.TextFieldTableCell.forTableColumn());
		colHometown.setOnEditCommit(event -> {
			User user = event.getRowValue();
			user.setHometown(event.getNewValue());
			userService.updateUser(user);
		});
	}

	public void initData(User user) {
		this.currentUser = user;
		loadUsersToTable();
	}

	private void loadUsersToTable() {
		userList.clear();
		List<User> list = userService.getAllUsers();
		if (list == null)
			return;

		String role = currentUser.getRole();
		for (User u : list) {
			// System thấy Admin và Employee
			if (role.equalsIgnoreCase("system") && !u.getRole().equalsIgnoreCase("system")) {
				userList.add(u);
			}
			// Admin chỉ thấy Employee
			else if (role.equalsIgnoreCase("admin") && u.getRole().equalsIgnoreCase("employee")) {
				userList.add(u);
			}
		}
	}

	@FXML
	void handleClear(ActionEvent event) {
		txtUserId.clear();
		txtUsername.clear();
		txtPassword.clear();
		txtEmail.clear();
		txtLastName.clear();
		txtFirstName.clear();
		txtPhone.clear();
		txtHometown.clear();
		cboRole.getSelectionModel().selectFirst();
		tblUser.getSelectionModel().clearSelection();
	}

	@FXML
	void handleAdd(ActionEvent event) {
		String username = txtUsername.getText().trim();
		String email = txtEmail.getText().trim();
		String role = cboRole.getValue();
		String pass = txtPassword.getText().trim();

		if (pass.isEmpty())
			pass = "123456"; // Mật khẩu mặc định

		if (username.isEmpty() || email.isEmpty()) {
			showAlert(Alert.AlertType.ERROR, "Lỗi", "Tên đăng nhập và email không được để trống!");
			return;
		}
		if (userService.existsByUsername(username)) {
			showAlert(Alert.AlertType.WARNING, "Lỗi", "Tên đăng nhập đã tồn tại!");
			return;
		}
		if ("Admin".equalsIgnoreCase(currentUser.getRole()) && "Admin".equalsIgnoreCase(role)) {
			showAlert(Alert.AlertType.WARNING, "Lỗi", "Admin không được tạo thêm tài khoản Admin khác!");
			return;
		}

		User u = new User();
		u.setUsername(username);
		u.setPassword(pass);
		u.setEmail(email);
		u.setRole(role);
		u.setLastName(txtLastName.getText().trim());
		u.setFirstName(txtFirstName.getText().trim());
		u.setPhoneNumber(txtPhone.getText().trim());
		u.setHometown(txtHometown.getText().trim());
		u.setSecurityQuestion("Tên thú cưng đầu tiên của bạn?");
		u.setSecurityAnswer("bông");
		// ID sẽ do DAO tự động random bằng UUID.

		if (userService.addUser(u)) {
			loadUsersToTable();
			handleClear(null);
		} else {
			showAlert(Alert.AlertType.ERROR, "Lỗi", "Thêm thất bại!");
		}
	}

	@FXML
	void handleUpdate(ActionEvent event) {
		User selected = tblUser.getSelectionModel().getSelectedItem();
		if (selected == null) {
			showAlert(Alert.AlertType.INFORMATION, "Thông báo", "Hãy chọn 1 dòng để sửa!");
			return;
		}

		String currentRole = currentUser.getRole();
		String targetRole = cboRole.getValue();

		if (currentRole.equalsIgnoreCase("admin") && !targetRole.equalsIgnoreCase("employee")) {
			showAlert(Alert.AlertType.WARNING, "Lỗi", "Admin không được thay đổi vai trò này!");
			return;
		}

		String username = txtUsername.getText().trim();
		if (username.isEmpty()) {
			showAlert(Alert.AlertType.WARNING, "Lỗi", "Tên đăng nhập không được trống!");
			return;
		}
		// SỬA LỖI 4: Truyền String ID vào hàm kiểm tra trùng lặp
		if (!username.equalsIgnoreCase(selected.getUsername())
				&& userService.existsByUsernameExceptId(username, selected.getId())) {
			showAlert(Alert.AlertType.WARNING, "Lỗi", "Tên đăng nhập đã tồn tại!");
			return;
		}

		// SỬA LỖI 5: Không cần gọi lại DB lấy User cũ, dùng luôn selected để giữ lại ID
		// dạng String
		User u = new User();
		u.setId(selected.getId()); // Gán lại String ID
		u.setUsername(username);
		u.setEmail(txtEmail.getText().trim());
		u.setRole(targetRole);
		u.setLastName(txtLastName.getText().trim());
		u.setFirstName(txtFirstName.getText().trim());
		u.setPhoneNumber(txtPhone.getText().trim());
		u.setHometown(txtHometown.getText().trim());
		u.setSecurityQuestion(selected.getSecurityQuestion());
		u.setSecurityAnswer(selected.getSecurityAnswer());

		String pass = txtPassword.getText().trim();
		u.setPassword(!pass.isEmpty() ? pass : selected.getPassword());

		if (userService.updateUser(u)) {
			showAlert(Alert.AlertType.INFORMATION, "Thông báo", "Cập nhật thành công!");
			loadUsersToTable();
			handleClear(null);
		} else {
			showAlert(Alert.AlertType.ERROR, "Lỗi", "Cập nhật thất bại!");
		}
	}

	@FXML
	void handleDelete(ActionEvent event) {
		User selected = tblUser.getSelectionModel().getSelectedItem();
		if (selected == null) {
			showAlert(Alert.AlertType.INFORMATION, "Thông báo", "Hãy chọn 1 dòng để xóa!");
			return;
		}

		Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Bạn có chắc muốn xóa người dùng này?", ButtonType.YES,
				ButtonType.NO);
		confirm.setHeaderText(null);
		Optional<ButtonType> result = confirm.showAndWait();
		if (result.isPresent() && result.get() == ButtonType.YES) {
			// SỬA LỖI 6: Xóa dựa trên String ID
			if (userService.deleteUser(selected.getId())) {
				loadUsersToTable();
				handleClear(null);
				showAlert(Alert.AlertType.INFORMATION, "Thông báo", "Xóa thành công!");
			} else {
				showAlert(Alert.AlertType.ERROR, "Lỗi", "Xóa thất bại!");
			}
		}
	}

	private void showAlert(Alert.AlertType type, String title, String content) {
		Alert alert = new Alert(type);
		alert.setTitle(title);
		alert.setHeaderText(null);
		alert.setContentText(content);
		alert.showAndWait();
	}
}