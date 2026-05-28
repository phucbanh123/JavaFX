package service;

import java.util.List;
import dao.DeviceTypeDAO;
import model.DeviceType;

public class DeviceTypeService {
	private final DeviceTypeDAO deviceTypeDAO = new DeviceTypeDAO();

	public List<DeviceType> getAll() {
		return deviceTypeDAO.getAll();
	}

	public boolean add(DeviceType dt) {
		return deviceTypeDAO.add(dt);
	}

	public boolean update(DeviceType dt) {
		return deviceTypeDAO.update(dt);
	}

	public boolean delete(String id) {
		return deviceTypeDAO.delete(id);
	}

	public boolean existsByName(String name) {
		return deviceTypeDAO.existsByName(name);
	}

	public boolean existsByNameExceptId(String name, String id) {
		return deviceTypeDAO.existsByNameExceptId(name, id);
	}
}
