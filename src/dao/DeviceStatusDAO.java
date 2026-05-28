package dao;

import java.util.List;
import java.util.UUID;

import model.DeviceStatus;

public class DeviceStatusDAO {
	private static final String FILE_NAME = "device_statuses.bin";

	public List<DeviceStatus> findAll() {
		return FileDB.readListFromFile(FILE_NAME);
	}

	// Thêm mới tình trạng thiết bị với ID String random
	public boolean insert(DeviceStatus status) {
		List<DeviceStatus> list = findAll();
		status.setId(UUID.randomUUID().toString());
		list.add(status);
		return FileDB.writeListToFile(FILE_NAME, list);
	}

	// Cập nhật thông tin tình trạng
	public boolean update(DeviceStatus status) {
		List<DeviceStatus> list = findAll();
		for (int i = 0; i < list.size(); i++) {
			if (list.get(i).getId().equals(status.getId())) {
				list.set(i, status);
				return FileDB.writeListToFile(FILE_NAME, list);
			}
		}
		return false;
	}

	// Xóa tình trạng theo ID
	public boolean delete(String id) {
		List<DeviceStatus> list = findAll();
		boolean removed = list.removeIf(status -> status.getId().equals(id));
		return removed && FileDB.writeListToFile(FILE_NAME, list);
	}

	// Tìm kiếm tình trạng theo ID
	public DeviceStatus findById(String id) {
		return findAll().stream().filter(status -> status.getId().equals(id)).findFirst().orElse(null);
	}
}