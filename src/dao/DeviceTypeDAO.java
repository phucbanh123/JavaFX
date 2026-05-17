package dao;

import java.lang.reflect.Type;
import java.util.List;

import com.google.gson.reflect.TypeToken;

import model.DeviceType;

public class DeviceTypeDAO {
	private static final String FILE_NAME = "device_types.json";
	private static final Type LIST_TYPE = new TypeToken<List<DeviceType>>() {}.getType();

	public List<DeviceType> getAll() {
		return FileDB.readListFromFile(FILE_NAME, LIST_TYPE);
	}

	private int getNextId(List<DeviceType> list) {
		return list.stream().mapToInt(DeviceType::getId).max().orElse(0) + 1;
	}

	public boolean add(DeviceType dt) {
		List<DeviceType> list = getAll();
		dt.setId(getNextId(list));
		list.add(dt);
		return FileDB.writeListToFile(FILE_NAME, list);
	}

	public boolean update(DeviceType dt) {
		List<DeviceType> list = getAll();
		for (int i = 0; i < list.size(); i++) {
			if (list.get(i).getId() == dt.getId()) {
				list.set(i, dt);
				return FileDB.writeListToFile(FILE_NAME, list);
			}
		}
		return false;
	}

	public boolean delete(int id) {
		List<DeviceType> list = getAll();
		boolean removed = list.removeIf(dt -> dt.getId() == id);
		return removed && FileDB.writeListToFile(FILE_NAME, list);
	}

	public boolean existsByName(String name) {
		return getAll().stream().anyMatch(dt -> dt.getName().equalsIgnoreCase(name));
	}

	public boolean existsByNameExceptId(String name, int id) {
		return getAll().stream().anyMatch(dt -> dt.getName().equalsIgnoreCase(name) && dt.getId() != id);
	}
}