package Controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import model.ReportSummary;
import model.StatisticItem;
import service.DeviceService;
import service.ReportService;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.text.DecimalFormat;
import java.util.List;

public class ReportController {

	@FXML
	private Label lblTotalDevices, lblTotalQuantity, lblTotalValue;
	@FXML
	private PieChart pieChart;
	@FXML
	private BarChart<String, Number> barChart;

	@FXML
	private TableView<StatisticItem> tblByType;
	@FXML
	private TableColumn<StatisticItem, String> colTypeName, colTypeQty;

	@FXML
	private TableView<String[]> tblDetails;
	@FXML
	private TableColumn<String[], String> colName, colStatus, colQty, colPrice;

	private final ReportService reportService = new ReportService();
	private final DeviceService deviceService = new DeviceService();

	private ObservableList<StatisticItem> typeList = FXCollections.observableArrayList();
	private ObservableList<String[]> detailList = FXCollections.observableArrayList();

	private final DecimalFormat numberFormat = new DecimalFormat("#,##0");
	private final DecimalFormat moneyFormat = new DecimalFormat("#,##0 VNĐ");

	@FXML
	public void initialize() {
		colTypeName.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getName()));
		colTypeQty
				.setCellValueFactory(cell -> new SimpleStringProperty(numberFormat.format(cell.getValue().getCount())));
		tblByType.setItems(typeList);

		colName.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue()[0]));
		colStatus.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue()[1]));
		colQty.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue()[2]));
		colPrice.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue()[3]));
		tblDetails.setItems(detailList);

		// Bắt sự kiện bấm vào Bảng Thống kê Loại
		tblByType.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
			if (newV != null)
				loadDetailData(newV.getName());
		});
		
		colPrice.setComparator((price1, price2) -> {
            try {
                // Xóa sạch dấu phẩy, khoảng trắng, chữ VNĐ... chỉ giữ lại các con số
                String cleanP1 = price1.replaceAll("[^\\d]", "");
                String cleanP2 = price2.replaceAll("[^\\d]", "");

                // Ép kiểu về số thực và so sánh
                Double d1 = cleanP1.isEmpty() ? 0.0 : Double.parseDouble(cleanP1);
                Double d2 = cleanP2.isEmpty() ? 0.0 : Double.parseDouble(cleanP2);

                return d1.compareTo(d2);
            } catch (Exception e) {
                return 0;
            }
        });

		loadData();
	}

	@FXML
	void handleReload(ActionEvent event) {
		loadData();
		tblByType.getSelectionModel().clearSelection();
	}

	private void loadData() {
		ReportSummary summary = reportService.getSummary();
		if (summary != null) {
			lblTotalDevices.setText(numberFormat.format(summary.getTotalDevices()));
			lblTotalQuantity.setText(numberFormat.format(summary.getTotalQuantity()));
			lblTotalValue.setText(moneyFormat.format(summary.getTotalValue()));
		}

		List<StatisticItem> byType = reportService.getByType();
		typeList.clear();
		pieChart.getData().clear();
		if (byType != null) {
			typeList.addAll(byType);
			for (StatisticItem item : byType) {
				pieChart.getData().add(new PieChart.Data(item.getName(), item.getCount()));
			}
		}

		List<StatisticItem> byStatus = reportService.getByStatus();
		barChart.getData().clear();
		if (byStatus != null) {
			XYChart.Series<String, Number> series = new XYChart.Series<>();
			for (StatisticItem item : byStatus) {
				series.getData().add(new XYChart.Data<>(item.getName(), item.getCount()));
			}
			barChart.getData().add(series);
		}

		loadAllDetailData();
	}

	private void loadAllDetailData() {
		detailList.clear();
		List<Object[]> list = deviceService.getAllDevicesForReport();
		for (Object[] row : list) {
			detailList.add(new String[] { (String) row[0], (String) row[1], numberFormat.format((Integer) row[2]),
					moneyFormat.format((Double) row[3]) });
		}
	}

	private void loadDetailData(String typeName) {
		detailList.clear();
		List<Object[]> list = deviceService.getDevicesByTypeName(typeName);
		for (Object[] row : list) {
			detailList.add(new String[] { (String) row[0], (String) row[1], numberFormat.format((Integer) row[2]),
					moneyFormat.format((Double) row[3]) });
		}
	}

	@FXML
	void handleExportExcel(ActionEvent event) {
		FileChooser fileChooser = new FileChooser();
		fileChooser.setTitle("Lưu file Excel");
		fileChooser.setInitialFileName("BaoCaoThongKe.csv");
		fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));

		File file = fileChooser.showSaveDialog(lblTotalDevices.getScene().getWindow());
		if (file != null) {
			try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
				bw.write("\ufeff");
				bw.write("Tên thiết bị,Tình trạng,Số lượng,Giá tiền\n");

				for (String[] row : detailList) {
					String[] formattedRow = new String[row.length];

					for (int i = 0; i < row.length; i++) {
						String cellValue = row[i] != null ? row[i] : "";

						cellValue = cellValue.replace("\"", "\"\"");

						formattedRow[i] = "\"" + cellValue + "\"";
					}

					bw.write(String.join(",", formattedRow) + "\n");
				}

				Alert alert = new Alert(Alert.AlertType.INFORMATION, "Đã xuất file báo cáo thành công!");
				alert.setHeaderText(null);
				alert.showAndWait();
			} catch (Exception ex) {
				Alert alert = new Alert(Alert.AlertType.ERROR, "Không thể lưu file!\n" + ex.getMessage());
				alert.showAndWait();
			}
		}
	}
}