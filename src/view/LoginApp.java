package view;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class LoginApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            // Tải file FXML. Đảm bảo file Login.fxml nằm cùng thư mục view với LoginApp.java
            Parent root = FXMLLoader.load(getClass().getResource("Login.fxml"));
            
            primaryStage.setTitle("Giao diện LogIn");
            primaryStage.setScene(new Scene(root, 800, 800));
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Lỗi tải file FXML! Hãy kiểm tra lại đường dẫn.");
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}