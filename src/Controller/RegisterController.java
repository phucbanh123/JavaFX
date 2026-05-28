package Controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import service.UserService;

public class RegisterController {
    @FXML private TextField txtUsername, txtEmail, txtLastName, txtFirstName, txtPhone, txtHometown, txtSecurityAnswer;
    @FXML private PasswordField txtPassword, txtConfirm;
    @FXML private ComboBox<String> cboSecurityQuestion;

    private final UserService userService = new UserService();

    @FXML
    public void initialize() {
        cboSecurityQuestion.getItems().addAll(
            "Tên thú cưng đầu tiên của bạn?", "Tên trường tiểu học của bạn?", 
            "Món ăn bạn thích nhất?", "Ngày sinh của mẹ bạn?", "Bộ phim bạn thích nhất?"
        );
        cboSecurityQuestion.getSelectionModel().selectFirst();
    }

    @FXML
    void handleRegister(ActionEvent event) {
        if (txtUsername.getText().isEmpty() || txtPassword.getText().isEmpty() || txtConfirm.getText().isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Lỗi", "Vui lòng nhập đủ thông tin!"); return;
        }
        if (!txtPassword.getText().equals(txtConfirm.getText())) {
            showAlert(Alert.AlertType.ERROR, "Lỗi", "Mật khẩu không khớp!"); return;
        }

        boolean ok = userService.register(
            txtUsername.getText().trim(), txtPassword.getText(), txtEmail.getText().trim(), "Employee",
            txtLastName.getText().trim(), txtFirstName.getText().trim(), txtPhone.getText().trim(), 
            txtHometown.getText().trim(), cboSecurityQuestion.getValue(), txtSecurityAnswer.getText().trim()
        );

        if (!ok) {
            showAlert(Alert.AlertType.ERROR, "Lỗi", "Tên đăng nhập đã tồn tại!");
        } else {
            showAlert(Alert.AlertType.INFORMATION, "Thông báo", "Đăng ký thành công!");
            handleClose(null);
        }
    }

    @FXML
    void handleClose(ActionEvent event) {
        ((Stage) txtUsername.getScene().getWindow()).close();
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert a = new Alert(type); a.setTitle(title); a.setHeaderText(null); a.setContentText(content); a.showAndWait();
    }
}