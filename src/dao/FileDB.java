package dao;

import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;

public class FileDB {

	// Hàm dùng chung để đọc danh sách từ file Binary
	@SuppressWarnings("unchecked")
	public static <T> List<T> readListFromFile(String fileName) {
	    // Lấy đường dẫn của thư mục chứa file jar đang chạy
	    String jarPath = new File(FileDB.class.getProtectionDomain().getCodeSource().getLocation().getPath()).getParent();
	    File file = new File(jarPath, fileName); // Ghép đường dẫn thư mục với tên file
	    
	    if (!file.exists()) {
	        return new ArrayList<>();
	    }
		try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
			Object obj = ois.readObject();
			if (obj instanceof List) {
				return (List<T>) obj;
			}
		} catch (EOFException e) {
			// File rỗng hoặc chưa có dữ liệu, không sao cả
			return new ArrayList<>();
		} catch (IOException | ClassNotFoundException e) {
			System.err.println("Lỗi đọc file nhị phân " + fileName + ": " + e.getMessage());
		}
		return new ArrayList<>();
	}

	// Hàm dùng chung để ghi danh sách xuống file Binary
	public static <T> boolean writeListToFile(String fileName, List<T> list) {
		try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileName))) {
			oos.writeObject(list);
			return true;
		} catch (IOException e) {
			System.err.println("Lỗi ghi file nhị phân " + fileName + ": " + e.getMessage());
			return false;
		}
	}
}