package dao;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import model.Device;
import model.DeviceStatus;
import model.DeviceType;
import com.google.gson.reflect.TypeToken;
public class DeviceDAO {
	private static final String FILE_NAME = "devices.json";
	private static final Type LIST_TYPE = new TypeToken<List<Device>>() {}.getType();

	private final DeviceTypeDAO typeDAO = new DeviceTypeDAO();
	private final DeviceStatusDAO statusDAO = new DeviceStatusDAO();

	public List<Device> findAll() {
		return FileDB.readListFromFile(FILE_NAME, LIST_TYPE);
	}

	private int getNextId(List<Device> list) {
		return list.stream().mapToInt(Device::getId).max().orElse(0) + 1;
	}

	public boolean insert(Device d) {
		List<Device> list = findAll();
		d.setId(getNextId(list));
		list.add(d);
		return FileDB.writeListToFile(FILE_NAME, list);
	}

	public boolean update(Device d) {
		List<Device> list = findAll();
		for (int i = 0; i < list.size(); i++) {
			if (list.get(i).getId() == d.getId()) {
				list.set(i, d);
				return FileDB.writeListToFile(FILE_NAME, list);
			}
		}
		return false;
	}

	public boolean delete(int id) {
		List<Device> list = findAll();
		boolean removed = list.removeIf(d -> d.getId() == id);
		return removed && FileDB.writeListToFile(FILE_NAME, list);
	}

	public boolean existsByName(String name) {
		return findAll().stream().anyMatch(d -> d.getName().equalsIgnoreCase(name));
	}

	public boolean existsByNameExceptId(String name, int id) {
		return findAll().stream().anyMatch(d -> d.getName().equalsIgnoreCase(name) && d.getId() != id);
	}

	// Lọc tìm kiếm thiết bị
	public List<Device> findDevices(Double minPrice, Double maxPrice, int typeId, int statusId, String keyword) {
		return findAll().stream()
				.filter(d -> (minPrice == null || d.getPrice() >= minPrice))
				.filter(d -> (maxPrice == null || d.getPrice() <= maxPrice))
				.filter(d -> (typeId <= 0 || d.getTypeId() == typeId))
				.filter(d -> (statusId <= 0 || d.getStatusId() == statusId))
				.filter(d -> (keyword == null || keyword.trim().isEmpty()
						|| d.getName().toLowerCase().contains(keyword.toLowerCase())))
				.collect(Collectors.toList());
	}

	public boolean updateStatusAndNote(int id, int statusId, String note) {
		List<Device> list = findAll();
		for (Device d : list) {
			if (d.getId() == id) {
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
		int targetTypeId = typeDAO.getAll().stream().filter(t -> t.getName().equalsIgnoreCase(typeName))
				.map(DeviceType::getId).findFirst().orElse(-1);

		if (targetTypeId == -1)
			return result;

		List<DeviceStatus> statuses = statusDAO.findAll();

		for (Device d : findAll()) {
			if (d.getTypeId() == targetTypeId) {
				String statusName = statuses.stream().filter(s -> s.getId() == d.getStatusId())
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
			String statusName = statuses.stream().filter(s -> s.getId() == d.getStatusId()).map(DeviceStatus::getName)
					.findFirst().orElse("N/A");
			result.add(new Object[] { d.getName(), statusName, d.getQuantity(), d.getPrice() });
		}
		return result;
	}
}