package Controller;

import java.io.File;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import model.Device;
import model.DeviceDetail;

public class DeviceDetailController {

    // Khai báo các nhãn (Label) bên trái
    @FXML private Label lblId;
    @FXML private Label lblName;
    @FXML private Label lblType;
    @FXML private Label lblStatus;
    @FXML private Label lblPrice;
    @FXML private Label lblQuantity;
    @FXML private Label lblNote;
    @FXML private Label lblDesc;
    @FXML private Label lblSpec;

    // Khai báo khu vực hình ảnh bên phải
    @FXML private ImageView imageView;
    @FXML private Label lblNoImage;

    /**
     * Hàm này được gọi từ màn hình Quản lý thiết bị để truyền dữ liệu sang
     */
    public void initData(Device device, String typeName, String statusName, DeviceDetail detail) {
        // 1. Đổ dữ liệu thông tin cơ bản
        lblId.setText(String.valueOf(device.getId()));
        lblName.setText(device.getName());
        lblType.setText(typeName);
        lblStatus.setText(statusName);
        lblPrice.setText(String.format("%,.0f VNĐ", device.getPrice()));
        lblQuantity.setText(String.valueOf(device.getQuantity()));
        lblNote.setText((device.getNote() != null && !device.getNote().trim().isEmpty()) ? device.getNote() : "Không có");

        // 2. Đổ dữ liệu JSON chi tiết
        String desc = (detail != null && detail.getDescription() != null) ? detail.getDescription() : "Chưa có mô tả chi tiết.";
        String spec = (detail != null && detail.getSpec() != null) ? detail.getSpec() : "Chưa có thông số kỹ thuật.";
        
        lblDesc.setText(desc);
        lblSpec.setText(spec);

        // 3. Xử lý tải hình ảnh
        if (detail != null && detail.getImages() != null && !detail.getImages().isEmpty()) {
            try {
                File imgFile = new File(detail.getImages().get(0));
                if (imgFile.exists()) {
                    Image image = new Image(imgFile.toURI().toString());
                    imageView.setImage(image);
                    
                    // Ẩn dòng chữ "Chưa có hình ảnh"
                    lblNoImage.setVisible(false);
                    lblNoImage.setManaged(false);
                }
            } catch (Exception e) {
                lblNoImage.setText("Lỗi khi tải ảnh");
            }
        } else {
            // Nếu không có ảnh thì ẩn ImageView đi
            imageView.setVisible(false);
            imageView.setManaged(false);
        }
    }

    /**
     * Sự kiện nút Đóng
     */
    @FXML
    void closeWindow(ActionEvent event) {
        // Lấy Stage (cửa sổ) hiện tại dựa vào nút bấm và đóng nó lại
        Stage currentStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        currentStage.close();
    }
}