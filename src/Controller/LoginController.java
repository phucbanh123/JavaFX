package Controller;

import app.DataInitializer;
import app.MainApp;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.User;
import service.UserService;

public class LoginController {

    // Liên kết với các thẻ trong FXML
    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private ComboBox<String> cboRole;

    private final UserService userService = new UserService();

    // Hàm này tự động chạy sau khi FXML được load xong
    @FXML
    public void initialize() {
        cboRole.getItems().addAll("Admin", "Employee", "System");
        cboRole.getSelectionModel().selectFirst();
        
//        DataInitializer.generateSampleData();
    }

    // Liên kết với sự kiện onAction của nút Đăng nhập
    @FXML
    void doLogin(ActionEvent event) {
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText();
        String selectedRole = cboRole.getValue();

        if (username.isEmpty() || password.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Lỗi", "Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu.");
            return;
        }

        User user = userService.login(username, password);
        if (user == null) {
            showAlert(Alert.AlertType.ERROR, "Lỗi", "Sai tên đăng nhập hoặc mật khẩu.");
            return;
        }

        if (!user.getRole().equalsIgnoreCase(selectedRole)) {
            showAlert(Alert.AlertType.ERROR, "Lỗi", "Tài khoản này không thuộc vai trò '" + selectedRole + "'.");
            return;
        }

        showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đăng nhập thành công! Xin chào " + user.getUsername());

        Stage loginStage = (Stage) txtUsername.getScene().getWindow();

        MainApp mainApp = new MainApp(user);
        try {
            Stage mainStage = new Stage();
            
            mainApp.start(mainStage);
            
            mainStage.setMaximized(true); 
           
            loginStage.close(); 
            
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    @FXML
    void openRegister(ActionEvent event) {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/view/Register.fxml"));
            Stage stage = new Stage();
            stage.setScene(new javafx.scene.Scene(loader.load()));
            stage.setTitle("Đăng ký tài khoản");
            stage.showAndWait();
        } catch (Exception e) { e.printStackTrace(); }
    }

    @FXML
    void openForgotPassword(ActionEvent event) {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/view/ForgotPassword.fxml"));
            Stage stage = new Stage();
            stage.setScene(new javafx.scene.Scene(loader.load()));
            stage.setTitle("Quên mật khẩu");
            stage.showAndWait();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
    
}