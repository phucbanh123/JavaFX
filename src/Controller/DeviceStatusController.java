package Controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Device;
import model.DeviceStatus;
import model.DeviceType;
import service.DeviceService;
import service.DeviceStatusService;
import service.DeviceTypeService;

import java.util.List;

public class DeviceStatusController {

    @FXML private ComboBox<String> cboFilterPrice;
    @FXML private ComboBox<ComboItem> cboFilterType;
    @FXML private ComboBox<ComboItem> cboFilterStatus;
    @FXML private TextField txtSearchKeyword;

    @FXML private TableView<Device> tblDevice;
    // SỬA LỖI 1: Đổi TableColumn ID sang String
    @FXML private TableColumn<Device, String> colId;
    @FXML private TableColumn<Device, String> colName, colType, colStatus, colPrice, colNote;

    @FXML private ComboBox<ComboItem> cboEditStatus;
    @FXML private TextField txtNote;

    private final DeviceService deviceService = new DeviceService();
    private final DeviceTypeService deviceTypeService = new DeviceTypeService();
    private final DeviceStatusService deviceStatusService = new DeviceStatusService();

    private ObservableList<Device> deviceList = FXCollections.observableArrayList();
    
    // SỬA LỖI 2: Đổi selectedDeviceId sang String và khởi tạo là null
    private String selectedDeviceId = null;

    // Lớp hỗ trợ ComboBox map Tên <-> ID
    public static class ComboItem {
        // SỬA LỖI 3: id đổi thành String
        public String id;
        public String label;
        public ComboItem(String id, String label) { this.id = id; this.label = label; }
        @Override public String toString() { return label; }
    }

    @FXML
    public void initialize() {
        cboFilterPrice.getItems().addAll("Tất cả mức giá", "< 1 triệu", "1 - 5 triệu", "5 - 20 triệu", "> 20 triệu");

        // Cấu hình các cột của Table
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colNote.setCellValueFactory(new PropertyValueFactory<>("note"));
        
        // Map ID Loại và Tình trạng sang Tên
        colType.setCellValueFactory(cell -> new SimpleStringProperty(findTypeName(cell.getValue().getTypeId())));
        colStatus.setCellValueFactory(cell -> new SimpleStringProperty(findStatusName(cell.getValue().getStatusId())));
        colPrice.setCellValueFactory(cell -> new SimpleStringProperty(String.format("%,.0f", cell.getValue().getPrice())));

        tblDevice.setItems(deviceList);

        // Bắt sự kiện chọn 1 dòng
        tblDevice.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                selectedDeviceId = newSel.getId(); // newSel.getId() đã là String
                txtNote.setText(newSel.getNote() != null ? newSel.getNote() : "");
                for (ComboItem item : cboEditStatus.getItems()) {
                    // SỬA LỖI 4: So sánh chuỗi bằng .equals()
                    if (newSel.getStatusId() != null && newSel.getStatusId().equals(item.id)) {
                        cboEditStatus.setValue(item);
                        break;
                    }
                }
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
        
        
        loadDataToCombos();
        loadDevicesToTable(null);
        tblDevice.setEditable(true);

        colName.setCellFactory(javafx.scene.control.cell.TextFieldTableCell.forTableColumn());
        colName.setOnEditCommit(event -> {
            Device d = event.getRowValue();
            d.setName(event.getNewValue());
            deviceService.update(d);
        });

        colNote.setCellFactory(javafx.scene.control.cell.TextFieldTableCell.forTableColumn());
        colNote.setOnEditCommit(event -> {
            Device d = event.getRowValue();
            d.setNote(event.getNewValue());
            deviceService.update(d);
        });

        colPrice.setCellFactory(javafx.scene.control.cell.TextFieldTableCell.forTableColumn());
        colPrice.setOnEditCommit(event -> {
            Device d = event.getRowValue();
            try {
                String cleanNumber = event.getNewValue().replaceAll("[^\\d]", "");
                d.setPrice(Double.parseDouble(cleanNumber));
                deviceService.update(d);
                tblDevice.refresh();
            } catch (Exception e) {
                tblDevice.refresh();
            }
        });
    }

    private void loadDataToCombos() {
        cboFilterType.getItems().clear();
        // SỬA LỖI 5: Dùng chuỗi rỗng "" thay vì 0 cho "Tất cả"
        cboFilterType.getItems().add(new ComboItem("", "--- Tất cả loại ---"));
        for (DeviceType t : deviceTypeService.getAll()) {
            cboFilterType.getItems().add(new ComboItem(t.getId(), t.getName()));
        }

        cboFilterStatus.getItems().clear();
        cboEditStatus.getItems().clear();
        // SỬA LỖI 6: Dùng chuỗi rỗng "" thay vì 0 cho "Tất cả"
        cboFilterStatus.getItems().add(new ComboItem("", "--- Tất cả tình trạng ---"));
        for (DeviceStatus s : deviceStatusService.getAll()) {
            ComboItem item = new ComboItem(s.getId(), s.getName());
            cboFilterStatus.getItems().add(item);
            cboEditStatus.getItems().add(item);
        }

        cboFilterPrice.getSelectionModel().selectFirst();
        cboFilterType.getSelectionModel().selectFirst();
        cboFilterStatus.getSelectionModel().selectFirst();
    }

    private void loadDevicesToTable(List<Device> list) {
        deviceList.clear();
        if (list == null) list = deviceService.getAll();
        deviceList.addAll(list);
    }

    private String findTypeName(String id) {
        if (id == null) return "N/A";
        for (ComboItem item : cboFilterType.getItems()) {
            // SỬA LỖI 7: So sánh chuỗi
            if (id.equals(item.id)) return item.label;
        }
        return "N/A";
    }

    private String findStatusName(String id) {
        if (id == null) return "N/A";
        for (ComboItem item : cboEditStatus.getItems()) {
            // SỬA LỖI 8: So sánh chuỗi
            if (id.equals(item.id)) return item.label;
        }
        return "N/A";
    }

    @FXML
    void handleSearch(ActionEvent event) {
        Double min = null, max = null;
        int priceIdx = cboFilterPrice.getSelectionModel().getSelectedIndex();
        if (priceIdx == 1) max = 1000000.0;
        else if (priceIdx == 2) { min = 1000000.0; max = 5000000.0; }
        else if (priceIdx == 3) { min = 5000000.0; max = 20000000.0; }
        else if (priceIdx == 4) min = 20000000.0;

        // SỬA LỖI 9: ID lấy từ ComboBox giờ là String
        String typeId = cboFilterType.getValue() != null ? cboFilterType.getValue().id : "";
        String statusId = cboFilterStatus.getValue() != null ? cboFilterStatus.getValue().id : "";
        String key = txtSearchKeyword.getText().trim();

        List<Device> result = deviceService.search(min, max, typeId, statusId, key);
        loadDevicesToTable(result);

        if (result.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Thông báo"); alert.setHeaderText(null);
            // Kiểm tra chuỗi rỗng thay vì > 0
            if (!typeId.isEmpty() && !key.isEmpty()) {
                alert.setContentText(key + " không nằm trong mục " + cboFilterType.getValue().label);
            } else {
                alert.setContentText("Không tìm thấy thiết bị nào!");
            }
            alert.showAndWait();
        }
    }

    @FXML
    void handleRefresh(ActionEvent event) {
        cboFilterPrice.getSelectionModel().selectFirst();
        cboFilterType.getSelectionModel().selectFirst();
        cboFilterStatus.getSelectionModel().selectFirst();
        txtSearchKeyword.clear();
        
        // SỬA LỖI 10: Reset về null thay vì -1
        selectedDeviceId = null;
        txtNote.clear();
        if (!cboEditStatus.getItems().isEmpty()) cboEditStatus.getSelectionModel().selectFirst();
        
        tblDevice.getSelectionModel().clearSelection();
        loadDevicesToTable(null);
    }

    @FXML
    void handleUpdateStatus(ActionEvent event) {
        // SỬA LỖI 11: Kiểm tra null thay vì -1
        if (selectedDeviceId == null || selectedDeviceId.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Lỗi", "Chưa chọn thiết bị từ bảng!"); return;
        }
        ComboItem selectedStatus = cboEditStatus.getValue();
        if (selectedStatus == null || selectedStatus.id.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Lỗi", "Vui lòng chọn trạng thái hợp lệ!"); return;
        }
        
        String note = txtNote.getText().trim();
        // Cả selectedDeviceId và selectedStatus.id đều đã là String, map chuẩn với method trong DeviceService
        if (deviceService.updateStatusAndNote(selectedDeviceId, selectedStatus.id, note)) {
            showAlert(Alert.AlertType.INFORMATION, "Thành công", "Cập nhật thành công!");
            handleSearch(null); // Load lại dữ liệu theo filter hiện tại
        } else {
            showAlert(Alert.AlertType.ERROR, "Lỗi", "Lỗi cập nhật!");
        }
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title); alert.setHeaderText(null); alert.setContentText(content);
        alert.showAndWait();
    }
}