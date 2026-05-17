package service;

import java.util.List;
import dao.DeviceDAO;
import model.Device;

public class DeviceService {

	private final DeviceDAO deviceDAO = new DeviceDAO();

	public List<Device> getAll() {
		return deviceDAO.findAll();
	}

	public boolean add(Device d) {
		return deviceDAO.insert(d);
	}

	public boolean update(Device d) {
		return deviceDAO.update(d);
	}

	public boolean delete(int id) {
		return deviceDAO.delete(id);
	}

	public boolean existsByName(String name) {
		return deviceDAO.existsByName(name);
	}

	public boolean existsByNameExceptId(String name, int id) {
		return deviceDAO.existsByNameExceptId(name, id);
	}

	public List<Device> search(Double minPrice, Double maxPrice, int typeId, int statusId, String keyword) {
		return deviceDAO.findDevices(minPrice, maxPrice, typeId, statusId, keyword);
	}

	public boolean updateStatusAndNote(int id, int statusId, String note) {
		return deviceDAO.updateStatusAndNote(id, statusId, note);
	}

	public List<Object[]> getDevicesByTypeName(String typeName) {
		return deviceDAO.getDevicesByTypeName(typeName);
	}

	public List<Object[]> getAllDevicesForReport() {
		return deviceDAO.getAllDevicesForReport();
	}
}