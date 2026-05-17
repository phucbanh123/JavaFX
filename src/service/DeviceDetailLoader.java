package service;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.File;
import java.io.FileReader;
import java.io.Reader;
import java.lang.reflect.Type;
import java.util.Map;

import model.DeviceDetail;

public class DeviceDetailLoader {
	private static final String FILE_NAME = "device_details.json";

	public static DeviceDetail getDetail(int id) {
		File file = new File(FILE_NAME);
		
		// Nếu chưa có file JSON, trả về null. 
		// (DeviceDetailDialog của bạn đã xử lý trường hợp null rất tốt nên sẽ không bị lỗi)
		if (!file.exists()) {
			return null; 
		}

		try (Reader reader = new FileReader(file)) {
			Gson gson = new Gson();
			
			// Cấu trúc JSON sẽ là một Map với Key là ID (chuỗi) và Value là object DeviceDetail
			Type type = new TypeToken<Map<String, DeviceDetail>>() {}.getType();
			Map<String, DeviceDetail> map = gson.fromJson(reader, type);

			// Kiểm tra xem trong file JSON có chứa id đang click không
			if (map != null && map.containsKey(String.valueOf(id))) {
				return map.get(String.valueOf(id));
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}
}