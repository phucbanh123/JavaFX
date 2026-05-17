package dao;
import model.Device;
import model.DeviceStatus;
import model.DeviceType;
import model.ReportSummary;
import model.StatisticItem;

import java.util.ArrayList;
import java.util.List;

public class ReportDAO {

	private final DeviceDAO deviceDAO = new DeviceDAO();
	private final DeviceTypeDAO typeDAO = new DeviceTypeDAO();
	private final DeviceStatusDAO statusDAO = new DeviceStatusDAO();

	// TÓM TẮT CHUNG
	public ReportSummary getSummary() {
		List<Device> devices = deviceDAO.findAll();
		ReportSummary summary = new ReportSummary();

		summary.setTotalDevices(devices.size());
		summary.setTotalQuantity(devices.stream().mapToLong(Device::getQuantity).sum());
		summary.setTotalValue(devices.stream().mapToDouble(d -> d.getPrice() * d.getQuantity()).sum());

		return summary;
	}

	// THỐNG KÊ THEO LOẠI THIẾT BỊ
	public List<StatisticItem> getByType() {
		List<StatisticItem> list = new ArrayList<>();
		List<Device> devices = deviceDAO.findAll();

		for (DeviceType type : typeDAO.getAll()) {
			long totalQty = devices.stream().filter(d -> d.getTypeId() == type.getId())
					.mapToLong(Device::getQuantity).sum();
			if(totalQty > 0) { // Chỉ hiển thị các loại có số lượng
				list.add(new StatisticItem(type.getName(), totalQty));
			}
		}
		return list;
	}

	// THỐNG KÊ THEO TÌNH TRẠNG
	public List<StatisticItem> getByStatus() {
		List<StatisticItem> list = new ArrayList<>();
		List<Device> devices = deviceDAO.findAll();

		for (DeviceStatus status : statusDAO.findAll()) {
			long totalQty = devices.stream().filter(d -> d.getStatusId() == status.getId())
					.mapToLong(Device::getQuantity).sum();
			if(totalQty > 0) {
				list.add(new StatisticItem(status.getName(), totalQty));
			}
		}
		return list;
	}
}