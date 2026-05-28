package Controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import model.User;
import service.UserService;

public class ForgotPasswordController {
    @FXML private TextField txtUsername, txtAnswer;
    @FXML private Label lblQuestion;
    @FXML private Button btnContinue;

    private final UserService userService = new UserService();
    private User tempUser = null;

    @FXML
    void handleContinue(ActionEvent event) {
        if (tempUser == null) {
            String username = txtUsername.getText().trim();
            tempUser = userService.findByUsername(username);
            if (tempUser == null) {
                showAlert(Alert.AlertType.ERROR, "Lỗi", "Không tìm thấy tài khoản!"); return;
            }
            lblQuestion.setText("Câu hỏi: " + tempUser.getSecurityQuestion());
            lblQuestion.setVisible(true);
            txtAnswer.setVisible(true);
            btnContinue.setText("Xác nhận");
            txtUsername.setEditable(false);
        } else {
            if (txtAnswer.getText().trim().equalsIgnoreCase(tempUser.getSecurityAnswer())) {
                showAlert(Alert.AlertType.INFORMATION, "Thành công", "Mật khẩu của bạn là: " + tempUser.getPassword());
                handleClose(null);
            } else {
                showAlert(Alert.AlertType.ERROR, "Lỗi", "Câu trả lời không đúng!");
            }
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