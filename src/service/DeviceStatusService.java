package service;

import java.util.List;

import dao.DeviceStatusDAO;
import model.DeviceStatus;

public class DeviceStatusService {
	private final DeviceStatusDAO dao = new DeviceStatusDAO();

	public List<DeviceStatus> getAll() {
		return dao.findAll();
	}

	public boolean add(DeviceStatus status) {
		return dao.insert(status);
	}

	public boolean update(DeviceStatus status) {
		return dao.update(status);
	}

	public boolean delete(String id) {
		return dao.delete(id);
	}

	public DeviceStatus findById(String id) {
		return dao.findById(id);
	}
}