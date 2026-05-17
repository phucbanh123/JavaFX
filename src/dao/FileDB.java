package dao;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
public class FileDB {
	private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

	// Hàm dùng chung để đọc danh sách từ file JSON
	public static <T> List<T> readListFromFile(String fileName, Type type) {
		File file = new File(fileName);
		if (!file.exists()) {
			return new ArrayList<>();
		}
		try (Reader reader = new FileReader(file)) {
			List<T> list = gson.fromJson(reader, type);
			return list != null ? list : new ArrayList<>();
		} catch (IOException e) {
			e.printStackTrace();
			return new ArrayList<>();
		}
	}

	// Hàm dùng chung để ghi danh sách xuống file JSON
	public static <T> boolean writeListToFile(String fileName, List<T> list) {
		try (Writer writer = new FileWriter(fileName)) {
			gson.toJson(list, writer);
			return true;
		} catch (IOException e) {
			e.printStackTrace();
			return false;
		}
	}
}