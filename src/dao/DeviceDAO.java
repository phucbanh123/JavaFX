package dao;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import model.Device;
import model.DeviceStatus;
import model.DeviceType;

public class DeviceDAO {
	private static final String FILE_NAME = "devices.bin";

	private final DeviceTypeDAO typeDAO = new DeviceTypeDAO();
	private final DeviceStatusDAO statusDAO = new DeviceStatusDAO();

	public List<Device> findAll() {
		return FileDB.readListFromFile(FILE_NAME);
	}

	public boolean insert(Device d) {
		List<Device> list = findAll();
		java.util.Random random = new java.util.Random();
		String newId;
		boolean isDuplicate;

		do {
			int num = random.nextInt(10000);
			newId = String.format("DV%04d", num);

			String checkId = newId;
			isDuplicate = list.stream().anyMatch(dev -> dev.getId() != null && dev.getId().equals(checkId));

		} while (isDuplicate);

		d.setId(newId);
		list.add(d);

		return FileDB.writeListToFile(FILE_NAME, list);
	}

	public boolean update(Device d) {
		List<Device> list = findAll();
		for (int i = 0; i < list.size(); i++) {
			if (list.get(i).getId().equals(d.getId())) {
				list.set(i, d);
				return FileDB.writeListToFile(FILE_NAME, list);
			}
		}
		return false;
	}

	public boolean delete(String id) {
		List<Device> list = findAll();
		boolean removed = list.removeIf(d -> d.getId().equals(id));
		return removed && FileDB.writeListToFile(FILE_NAME, list);
	}

	public boolean existsByName(String name) {
		return findAll().stream().anyMatch(d -> d.getName().equalsIgnoreCase(name));
	}

	public boolean existsByNameExceptId(String name, String id) {
		return findAll().stream().anyMatch(d -> d.getName().equalsIgnoreCase(name) && !d.getId().equals(id));
	}

	// Lọc tìm kiếm thiết bị với kiểu String cho typeId và statusId
	public List<Device> findDevices(Double minPrice, Double maxPrice, String typeId, String statusId, String keyword) {
		return findAll().stream().filter(d -> (minPrice == null || d.getPrice() >= minPrice))
				.filter(d -> (maxPrice == null || d.getPrice() <= maxPrice))
				.filter(d -> (typeId == null || typeId.trim().isEmpty() || d.getTypeId().equals(typeId)))
				.filter(d -> (statusId == null || statusId.trim().isEmpty() || d.getStatusId().equals(statusId)))
				.filter(d -> (keyword == null || keyword.trim().isEmpty()
						|| d.getName().toLowerCase().contains(keyword.toLowerCase())))
				.collect(Collectors.toList());
	}

	public boolean updateStatusAndNote(String id, String statusId, String note) {
		List<Device> list = findAll();
		for (Device d : list) {
			if (d.getId().equals(id)) {
				d.setStatusId(statusId);
				d.setNote(note);
				return FileDB.writeListToFile(FILE_NAME, list);
			}
		}
		return false;
	}

	// Mô phỏng JOIN để lấy danh sách hiển thị trên Báo cáo
	public List<Object[]> getDevicesByTypeName(String typeName) {
		List<Object[]> result = new ArrayList<>();
		String targetTypeId = typeDAO.getAll().stream().filter(t -> t.getName().equalsIgnoreCase(typeName))
				.map(DeviceType::getId).findFirst().orElse(null);

		if (targetTypeId == null)
			return result;

		List<DeviceStatus> statuses = statusDAO.findAll();

		for (Device d : findAll()) {
			if (d.getTypeId() != null && d.getTypeId().equals(targetTypeId)) {
				String statusName = statuses.stream().filter(s -> s.getId().equals(d.getStatusId()))
						.map(DeviceStatus::getName).findFirst().orElse("N/A");

				result.add(new Object[] { d.getName(), statusName, d.getQuantity(), d.getPrice() });
			}
		}
		return result;
	}

	// Mô phỏng JOIN để lấy danh sách hiển thị chi tiết
	public List<Object[]> getAllDevicesForReport() {
		List<Object[]> result = new ArrayList<>();
		List<DeviceStatus> statuses = statusDAO.findAll();

		for (Device d : findAll()) {
			String statusName = statuses.stream().filter(s -> s.getId().equals(d.getStatusId()))
					.map(DeviceStatus::getName).findFirst().orElse("N/A");
			result.add(new Object[] { d.getName(), statusName, d.getQuantity(), d.getPrice() });
		}
		return result;
	}
}