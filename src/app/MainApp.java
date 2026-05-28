package app;

import Controller.MainController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import model.User;
import model.User;
import service.UserService;

public class MainApp extends Application {

    private final User currentUser;

    public MainApp(User user) {
        this.currentUser = user;
    }

    @Override
    public void start(Stage primaryStage) {
        try {
            // Tải file Main.fxml từ package view
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/Main.fxml"));
            Parent root = loader.load();

            // Lấy controller ra để gọi hàm initData() truyền thông tin User vào
            MainController controller = loader.getController();
            controller.initData(currentUser);

            primaryStage.setTitle("Quản lý thiết bị - " + currentUser.getUsername() + " (" + currentUser.getRole() + ")");
            primaryStage.setScene(new Scene(root, 1100, 650));
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Lỗi tải file Main.fxml!");
        }
    }
    
}