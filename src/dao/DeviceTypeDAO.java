package dao;

import java.util.List;
import java.util.UUID;

import model.DeviceType;

public class DeviceTypeDAO {
	private static final String FILE_NAME = "device_types.bin";

	public List<DeviceType> getAll() {
		return FileDB.readListFromFile(FILE_NAME);
	}

	public boolean add(DeviceType dt) {
		List<DeviceType> list = getAll();
		dt.setId(UUID.randomUUID().toString());
		list.add(dt);
		return FileDB.writeListToFile(FILE_NAME, list);
	}

	public boolean update(DeviceType dt) {
		List<DeviceType> list = getAll();
		for (int i = 0; i < list.size(); i++) {
			if (list.get(i).getId().equals(dt.getId())) {
				list.set(i, dt);
				return FileDB.writeListToFile(FILE_NAME, list);
			}
		}
		return false;
	}

	public boolean delete(String id) {
		List<DeviceType> list = getAll();
		boolean removed = list.removeIf(dt -> dt.getId().equals(id));
		return removed && FileDB.writeListToFile(FILE_NAME, list);
	}

	public boolean existsByName(String name) {
		return getAll().stream().anyMatch(dt -> dt.getName().equalsIgnoreCase(name));
	}

	public boolean existsByNameExceptId(String name, String id) {
		return getAll().stream().anyMatch(dt -> dt.getName().equalsIgnoreCase(name) && !dt.getId().equals(id));
	}
}