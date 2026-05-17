package dao;

import java.lang.reflect.Type;
import java.util.List;

import com.google.gson.reflect.TypeToken;

import model.DeviceStatus;

public class DeviceStatusDAO {
	private static final String FILE_NAME = "device_statuses.json";
	private static final Type LIST_TYPE = new TypeToken<List<DeviceStatus>>() {}.getType();

	// Lấy danh sách tất cả tình trạng thiết bị
	public List<DeviceStatus> findAll() {
		return FileDB.readListFromFile(FILE_NAME, LIST_TYPE);
	}

	// Tự động tạo ID mới tăng dần
	private int getNextId(List<DeviceStatus> list) {
		return list.stream().mapToInt(DeviceStatus::getId).max().orElse(0) + 1;
	}

	// Thêm mới tình trạng thiết bị
	public boolean insert(DeviceStatus status) {
		List<DeviceStatus> list = findAll();
		status.setId(getNextId(list));
		list.add(status);
		return FileDB.writeListToFile(FILE_NAME, list);
	}

	// Cập nhật thông tin tình trạng
	public boolean update(DeviceStatus status) {
		List<DeviceStatus> list = findAll();
		for (int i = 0; i < list.size(); i++) {
			if (list.get(i).getId() == status.getId()) {
				list.set(i, status);
				return FileDB.writeListToFile(FILE_NAME, list);
			}
		}
		return false;
	}

	// Xóa tình trạng theo ID
	public boolean delete(int id) {
		List<DeviceStatus> list = findAll();
		boolean removed = list.removeIf(status -> status.getId() == id);
		return removed && FileDB.writeListToFile(FILE_NAME, list);
	}

	// Tìm kiếm tình trạng theo ID
	public DeviceStatus findById(int id) {
		return findAll().stream()
				.filter(status -> status.getId() == id)
				.findFirst()
				.orElse(null);
	}
}