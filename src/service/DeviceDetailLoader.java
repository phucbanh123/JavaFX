package service;

import java.io.File;
import java.io.FileInputStream;
import java.io.ObjectInputStream;
import java.util.Map;

import model.DeviceDetail;

public class DeviceDetailLoader {
	private static final String FILE_NAME = "device_details.bin";

	@SuppressWarnings("unchecked")
	public static DeviceDetail getDetail(String id) {
		File file = new File(FILE_NAME);
		
		if (!file.exists()) {
			return null; 
		}

		try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
			Object obj = ois.readObject();
			
			if (obj instanceof Map) {
				Map<String, DeviceDetail> map = (Map<String, DeviceDetail>) obj;
				
				if (map != null && map.containsKey(id)) {
					return map.get(id);
				}
			}
		} catch (Exception e) {
			System.err.println("Lỗi load chi tiết thiết bị từ file nhị phân: " + e.getMessage());
		}

		return null;
	}
}