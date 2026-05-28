package Controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Device;
import model.DeviceDetail;
import model.DeviceStatus;
import model.DeviceType;
import service.DeviceDetailLoader;
import service.DeviceService;
import service.DeviceStatusService;
import service.DeviceTypeService;

import java.util.List;
import java.util.Optional;

public class DeviceManagementController {

    @FXML private TextField txtId, txtName, txtPrice, txtQuantity, txtNote;
    @FXML private ComboBox<ComboItem> cboType, cboStatus;
    @FXML private Button btnAdd, btnUpdate, btnDelete, btnClear;

    @FXML private TableView<Device> tblDevice;
    // SỬA LỖI 1: Đổi TableColumn ID từ Integer sang String
    @FXML private TableColumn<Device, String> colId; 
    @FXML private TableColumn<Device, Integer> colQuantity;
    @FXML private TableColumn<Device, String> colName, colType, colStatus, colPrice, colNote;

    private final DeviceService deviceService = new DeviceService();
    private final DeviceTypeService deviceTypeService = new DeviceTypeService();
    private final DeviceStatusService deviceStatusService = new DeviceStatusService();

    private ObservableList<Device> deviceList = FXCollections.observableArrayList();

    public static class ComboItem {
        public String id; // Đã là String, giữ nguyên
        public String label;
        public ComboItem(String id, String label) { this.id = id; this.label = label; }
        @Override public String toString() { return label; }
    }

    @FXML
    public void initialize() {
        // Ánh xạ các cột
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colQuantity.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colNote.setCellValueFactory(new PropertyValueFactory<>("note"));
        
        colType.setCellValueFactory(cell -> new SimpleStringProperty(findTypeNameById(cell.getValue().getTypeId())));
        colStatus.setCellValueFactory(cell -> new SimpleStringProperty(findStatusNameById(cell.getValue().getStatusId())));
        colPrice.setCellValueFactory(cell -> new SimpleStringProperty(String.format("%,.0f", cell.getValue().getPrice())));

        tblDevice.setItems(deviceList);

        // Xử lý Double Click mở chi tiết
        tblDevice.setRowFactory(tv -> {
            TableRow<Device> tableRow = new TableRow<>();
            tableRow.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && (!tableRow.isEmpty())) {
                    showDeviceDetail(tableRow.getItem());
                }
            });
            return tableRow;
        });

        // Click chọn 1 dòng đưa lên Form
        tblDevice.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                // SỬA LỖI 2: newSel.getId() đã là String, không cần String.valueOf() nữa, nhưng dùng vẫn an toàn
                txtId.setText(newSel.getId()); 
                txtName.setText(newSel.getName());
                txtPrice.setText(String.format("%.0f", newSel.getPrice()));
                txtQuantity.setText(String.valueOf(newSel.getQuantity()));
                txtNote.setText(newSel.getNote() != null ? newSel.getNote() : "");

                selectComboItem(cboType, newSel.getTypeId());
                selectComboItem(cboStatus, newSel.getStatusId());
            }
        });
        
        colPrice.setComparator((price1, price2) -> {
            try {
                String cleanP1 = price1.replaceAll("[^\\d]", "");
                String cleanP2 = price2.replaceAll("[^\\d]", "");

                Double d1 = cleanP1.isEmpty() ? 0.0 : Double.parseDouble(cleanP1);
                Double d2 = cleanP2.isEmpty() ? 0.0 : Double.parseDouble(cleanP2);

                return d1.compareTo(d2);
            } catch (Exception e) {
                return 0;
            }
        });
        loadDeviceTypeToComboBox();
        reloadDevices();
    }

    private void showDeviceDetail(Device rowData) {
        String typeName = findTypeNameById(rowData.getTypeId());
        String statusName = findStatusNameById(rowData.getStatusId());
        DeviceDetail detail = null;
        try {
            // Lưu ý: Đảm bảo DeviceDetailLoader.getDetail() cũng nhận tham số kiểu String nhé!
            detail = DeviceDetailLoader.getDetail(rowData.getId()); 
        } catch (Exception ex) {
            System.out.println("Lỗi load chi tiết JSON: " + ex.getMessage());
        }
        
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/view/DeviceDetail.fxml"));
            javafx.scene.Parent root = loader.load();
            
            DeviceDetailController controller = loader.getController();
            controller.initData(rowData, typeName, statusName, detail);
            
            javafx.stage.Stage stage = new javafx.stage.Stage();
            stage.setTitle("Chi tiết thiết bị - " + rowData.getName());
            stage.initModality(javafx.stage.Modality.APPLICATION_MODAL); 
            stage.setScene(new javafx.scene.Scene(root));
            stage.setResizable(false); 
            
            stage.showAndWait(); 
            
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Lỗi không thể mở form chi tiết thiết bị!");
        }
    }

    public void loadDeviceTypeToComboBox() {
        cboType.getItems().clear();
        for (DeviceType t : deviceTypeService.getAll()) {
            cboType.getItems().add(new ComboItem(t.getId(), t.getName()));
        }
        if(!cboType.getItems().isEmpty()) cboType.getSelectionModel().selectFirst();

        cboStatus.getItems().clear();
        for (DeviceStatus s : deviceStatusService.getAll()) {
            cboStatus.getItems().add(new ComboItem(s.getId(), s.getName()));
        }
        if(!cboStatus.getItems().isEmpty()) cboStatus.getSelectionModel().selectFirst();
    }

    public void reloadDevices() {
        deviceList.clear();
        List<Device> list = deviceService.getAll();
        if (list != null) deviceList.addAll(list);
    }

    @FXML
    void handleClear(ActionEvent event) {
        txtId.clear(); txtName.clear(); txtPrice.clear(); txtQuantity.clear(); txtNote.clear();
        if(!cboType.getItems().isEmpty()) cboType.getSelectionModel().selectFirst();
        if(!cboStatus.getItems().isEmpty()) cboStatus.getSelectionModel().selectFirst();
        tblDevice.getSelectionModel().clearSelection();
    }

    @FXML
    void handleAdd(ActionEvent event) {
        String name = txtName.getText().trim();
        if (name.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Lỗi", "Tên thiết bị không được để trống!"); return;
        }
        if (deviceService.existsByName(name)) {
            showAlert(Alert.AlertType.WARNING, "Lỗi", "Tên thiết bị đã tồn tại!"); return;
        }

        double price; int qty;
        try {
            price = txtPrice.getText().trim().isEmpty() ? 0 : Double.parseDouble(txtPrice.getText().trim());
            qty = txtQuantity.getText().trim().isEmpty() ? 0 : Integer.parseInt(txtQuantity.getText().trim());
        } catch (NumberFormatException ex) {
            showAlert(Alert.AlertType.ERROR, "Lỗi", "Giá hoặc số lượng không hợp lệ!"); return;
        }

        Device d = new Device();
        // Không set ID ở đây nữa, DAO sẽ tự generate UUID
        d.setName(name); d.setPrice(price); d.setQuantity(qty); d.setNote(txtNote.getText().trim());
        
        // SỬA LỖI 3: ID giờ là String, nếu không chọn ComboBox thì set là null hoặc ""
        d.setTypeId(cboType.getValue() != null ? cboType.getValue().id : null);
        d.setStatusId(cboStatus.getValue() != null ? cboStatus.getValue().id : null);

        if (deviceService.add(d)) {
            showAlert(Alert.AlertType.INFORMATION, "Thành công", "Thêm thiết bị thành công!");
            reloadDevices(); handleClear(null);
        } else {
            showAlert(Alert.AlertType.ERROR, "Lỗi", "Thêm thiết bị thất bại!");
        }
    }

    @FXML
    void handleUpdate(ActionEvent event) {
        Device selected = tblDevice.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.INFORMATION, "Thông báo", "Hãy chọn 1 dòng để sửa!"); return;
        }

        String name = txtName.getText().trim();
        if (name.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Lỗi", "Tên thiết bị không được để trống!"); return;
        }
        if (deviceService.existsByNameExceptId(name, selected.getId())) {
            showAlert(Alert.AlertType.WARNING, "Lỗi", "Tên thiết bị đã tồn tại!"); return;
        }

        double price; int qty;
        try {
            price = txtPrice.getText().trim().isEmpty() ? 0 : Double.parseDouble(txtPrice.getText().trim());
            qty = txtQuantity.getText().trim().isEmpty() ? 0 : Integer.parseInt(txtQuantity.getText().trim());
        } catch (NumberFormatException ex) {
            showAlert(Alert.AlertType.ERROR, "Lỗi", "Giá hoặc số lượng không hợp lệ!"); return;
        }

        selected.setName(name); selected.setPrice(price); selected.setQuantity(qty);
        selected.setNote(txtNote.getText().trim());
        
        // SỬA LỖI 4: Gán null nếu không chọn thay vì 0
        selected.setTypeId(cboType.getValue() != null ? cboType.getValue().id : null);
        selected.setStatusId(cboStatus.getValue() != null ? cboStatus.getValue().id : null);

        if (deviceService.update(selected)) {
            showAlert(Alert.AlertType.INFORMATION, "Thành công", "Cập nhật thiết bị thành công!");
            reloadDevices(); handleClear(null);
        } else {
            showAlert(Alert.AlertType.ERROR, "Lỗi", "Cập nhật thất bại!");
        }
    }

    @FXML
    void handleDelete(ActionEvent event) {
        Device selected = tblDevice.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.INFORMATION, "Thông báo", "Hãy chọn 1 dòng để xóa!"); return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Bạn có chắc muốn xóa thiết bị này?", ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText(null);
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.YES) {
            if (deviceService.delete(selected.getId())) {
                showAlert(Alert.AlertType.INFORMATION, "Thành công", "Xóa thiết bị thành công!");
                reloadDevices(); handleClear(null);
            } else {
                showAlert(Alert.AlertType.ERROR, "Lỗi", "Xóa thiết bị thất bại!");
            }
        }
    }

    public void setAdminMode(boolean canManage) {
        btnAdd.setDisable(!canManage);
        btnUpdate.setDisable(!canManage);
        btnDelete.setDisable(!canManage);
    }

    private String findTypeNameById(String id) {
        // SỬA LỖI 5: So sánh String phải dùng .equals(), cẩn thận trường hợp null
        if (id == null) return "";
        for (ComboItem item : cboType.getItems()) {
            if (id.equals(item.id)) return item.label;
        }
        return "";
    }

    private String findStatusNameById(String id) {
        // SỬA LỖI 6: So sánh String phải dùng .equals(), cẩn thận trường hợp null
        if (id == null) return "";
        for (ComboItem item : cboStatus.getItems()) {
            if (id.equals(item.id)) return item.label;
        }
        return "";
    }

    private void selectComboItem(ComboBox<ComboItem> combo, String id) {
        // SỬA LỖI 7: So sánh String phải dùng .equals(), cẩn thận trường hợp null
        if (id == null) return;
        for (ComboItem item : combo.getItems()) {
            if (id.equals(item.id)) { combo.setValue(item); break; }
        }
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title); alert.setHeaderText(null); alert.setContentText(content);
        alert.showAndWait();
    }
}