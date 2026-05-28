package Controller;

import dao.UserDAO;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import model.User;
import service.UserService;
import view.LoginApp;

import java.util.Optional;

public class PersonalInfoController {

    @FXML private TextField txtId;
    @FXML private TextField txtUsername;
    @FXML private TextField txtLastName;
    @FXML private TextField txtFirstName;
    @FXML private TextField txtEmail;
    @FXML private TextField txtPhone;
    @FXML private TextField txtHometown;
    @FXML private ComboBox<String> cboSecurityQuestion;
    @FXML private TextField txtSecurityAnswer;
    @FXML private TextField txtRole;

    @FXML private Button btnEdit;
    @FXML private Button btnChangePassword;
    @FXML private Button btnLogout;
    @FXML private Button btnClose;

    private User currentUser;
    private final UserService userService = new UserService();
    private final UserDAO userDAO = new UserDAO();

    @FXML
    public void initialize() {
        cboSecurityQuestion.getItems().addAll(
                "Tên thú cưng đầu tiên của bạn?",
                "Tên trường tiểu học của bạn?",
                "Ngày sinh của mẹ bạn?",
                "Món ăn bạn thích nhất?",
                "Bộ phim bạn thích nhất?"
        );
    }

    // Hàm nhận user từ MainController truyền sang
    public void initData(User user) {
        this.currentUser = user;
        loadUserInfo();
    }

    private void loadUserInfo() {
        // SỬA LỖI 1: getId() đã là String nên gán thẳng trực tiếp vào TextField
        txtId.setText(currentUser.getId());
        txtUsername.setText(currentUser.getUsername());
        txtLastName.setText(currentUser.getLastName());
        txtFirstName.setText(currentUser.getFirstName());
        txtEmail.setText(currentUser.getEmail());
        txtPhone.setText(currentUser.getPhoneNumber());
        txtHometown.setText(currentUser.getHometown());
        cboSecurityQuestion.setValue(currentUser.getSecurityQuestion());
        txtSecurityAnswer.setText(currentUser.getSecurityAnswer());
        txtRole.setText(currentUser.getRole());
    }

    private void setEditableFields(boolean editable) {
        txtUsername.setEditable(editable);
        txtEmail.setEditable(editable);
        txtLastName.setEditable(editable);
        txtFirstName.setEditable(editable);
        txtPhone.setEditable(editable);
        txtHometown.setEditable(editable);
        txtSecurityAnswer.setEditable(editable);
        cboSecurityQuestion.setDisable(!editable);
    }

    @FXML
    void handleEdit(ActionEvent event) {
        // Đang ở chế độ xem -> Chuyển sang chế độ Sửa
        if (!txtUsername.isEditable()) {
            setEditableFields(true);
            btnEdit.setText("Lưu");
            btnChangePassword.setDisable(true);
            btnLogout.setDisable(true);
            
            btnClose.setVisible(true);
            btnClose.setManaged(true);
            return;
        }

        // Đang ở chế độ Sửa -> Xử lý LƯU
        String newName = txtUsername.getText().trim();
        String newEmail = txtEmail.getText().trim();

        if (newName.isEmpty() || newEmail.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Lỗi", "Tên tài khoản và Email không được để trống!");
            return;
        }

        if (userService.existsByUsernameExceptId(newName, currentUser.getId())) {
            showAlert(Alert.AlertType.WARNING, "Lỗi", "Tên đăng nhập đã tồn tại!");
            return;
        }

        currentUser.setUsername(newName);
        currentUser.setEmail(newEmail);
        currentUser.setLastName(txtLastName.getText().trim());
        currentUser.setFirstName(txtFirstName.getText().trim());
        currentUser.setPhoneNumber(txtPhone.getText().trim());
        currentUser.setHometown(txtHometown.getText().trim());
        currentUser.setSecurityQuestion(cboSecurityQuestion.getValue());
        currentUser.setSecurityAnswer(txtSecurityAnswer.getText().trim());

        if (userService.updateUser(currentUser)) {
            showAlert(Alert.AlertType.INFORMATION, "Thành công", "Cập nhật thành công!");
            handleCancel(null); // Tái sử dụng hàm Hủy để khóa form lại
        } else {
            showAlert(Alert.AlertType.ERROR, "Lỗi", "Cập nhật thất bại!");
        }
    }

    @FXML
    void handleCancel(ActionEvent event) {
        loadUserInfo();
        setEditableFields(false);
        btnEdit.setText("Sửa thông tin");
        btnChangePassword.setDisable(false);
        btnLogout.setDisable(false);
        
        btnClose.setVisible(false);
        btnClose.setManaged(false);
    }

    @FXML
    void handleChangePassword(ActionEvent event) {
        Dialog<Boolean> dialog = new Dialog<>();
        dialog.setTitle("Đổi mật khẩu");
        dialog.setHeaderText("Vui lòng nhập thông tin bảo mật");

        ButtonType btnSaveType = new ButtonType("Xác nhận", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnSaveType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        PasswordField oldPassField = new PasswordField();
        PasswordField newPassField = new PasswordField();
        PasswordField confirmPassField = new PasswordField();

        grid.add(new Label("Mật khẩu hiện tại:"), 0, 0); grid.add(oldPassField, 1, 0);
        grid.add(new Label("Mật khẩu mới:"), 0, 1); grid.add(newPassField, 1, 1);
        grid.add(new Label("Xác nhận mật khẩu:"), 0, 2); grid.add(confirmPassField, 1, 2);

        dialog.getDialogPane().setContent(grid);

        // Bắt sự kiện khi bấm nút Lưu trong hộp thoại
        final Button btOk = (Button) dialog.getDialogPane().lookupButton(btnSaveType);
        btOk.addEventFilter(javafx.event.ActionEvent.ACTION, e -> {
            String oldPass = oldPassField.getText().trim();
            String newPass = newPassField.getText().trim();
            String confirmPass = confirmPassField.getText().trim();

            User freshUser = userDAO.getUserById(currentUser.getId());

            if (!oldPass.equals(freshUser.getPassword())) {
                showAlert(Alert.AlertType.ERROR, "Lỗi", "Mật khẩu hiện tại không đúng!");
                e.consume(); // Chặn việc đóng Dialog
                return;
            }
            if (newPass.isEmpty()) {
                showAlert(Alert.AlertType.ERROR, "Lỗi", "Mật khẩu mới không được để trống!");
                e.consume(); return;
            }
            if (!newPass.equals(confirmPass)) {
                showAlert(Alert.AlertType.ERROR, "Lỗi", "Mật khẩu xác nhận không khớp!");
                e.consume(); return;
            }

            freshUser.setPassword(newPass);
            // SỬA LỖI 2: Thay đổi UserDAO.updateUser thành gọi qua biến userService
            if (userService.updateUser(freshUser)) {
                currentUser.setPassword(newPass);
            } else {
                showAlert(Alert.AlertType.ERROR, "Lỗi", "Đổi mật khẩu thất bại trên CSDL!");
                e.consume();
            }
        });

        dialog.showAndWait().ifPresent(result -> {
            if (result) showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đổi mật khẩu thành công!");
        });
    }

    @FXML
    void handleLogout(ActionEvent event) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Xác nhận");
        confirm.setHeaderText(null);
        confirm.setContentText("Bạn có chắc chắn muốn đăng xuất?");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            // Đóng MainApp hiện tại
            Stage currentStage = (Stage) btnLogout.getScene().getWindow();
            currentStage.close();

            // Mở lại màn hình Login
            try {
                new LoginApp().start(new Stage());
            } catch (Exception e) {
                e.printStackTrace();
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