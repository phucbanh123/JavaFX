package dao;

import java.util.List;
import java.util.UUID;
import model.User;
import java.util.Random;

public class UserDAO {
	private static final String FILE_NAME = "users.bin"; 
	// Xóa dòng khai báo LIST_TYPE cũ đi

	public List<User> findAll() {
        return FileDB.readListFromFile(FILE_NAME); // Xóa tham số LIST_TYPE đi
    }

	public boolean insert(User u) {
        List<User> list = findAll();
        Random random = new Random();
        String newId;
        boolean isDuplicate;

        do {
            int num = random.nextInt(100000);
            newId = String.format("%05d", num);
            
            String checkId = newId; 
            isDuplicate = list.stream().anyMatch(user -> user.getId().equals(checkId));
        } while (isDuplicate);

        u.setId(newId);
        list.add(u);
        return FileDB.writeListToFile(FILE_NAME, list);
    }

	public User getUserById(String id) {
		return findAll().stream().filter(u -> u.getId().equals(id)).findFirst().orElse(null);
	}

	public User findByUsername(String username) {
		return findAll().stream().filter(u -> u.getUsername().equalsIgnoreCase(username.trim())).findFirst()
				.orElse(null);
	}

	public User login(String username, String password) {
		return findAll().stream()
				.filter(u -> u.getUsername().equals(username) && u.getPassword().equals(password))
				.findFirst().orElse(null);
	}

	public boolean deleteUser(String id) {
		List<User> list = findAll();
		boolean removed = list.removeIf(u -> u.getId().equals(id));
		return removed && FileDB.writeListToFile(FILE_NAME, list);
	}

	public String findPasswordByUsername(String username) {
		User u = findByUsername(username);
		return u != null ? u.getPassword() : null;
	}

	public boolean updateUser(User updatedUser) {
		List<User> list = findAll();
		for (int i = 0; i < list.size(); i++) {
			if (list.get(i).getId().equals(updatedUser.getId())) {
				list.set(i, updatedUser);
				return FileDB.writeListToFile(FILE_NAME, list);
			}
		}
		return false;
	}

	public User findByUsernameAndPassword(String username, String password) {
		return login(username, password);
	}

	public boolean existsByUsername(String username) {
		return findByUsername(username) != null;
	}

	public boolean existsByUsernameExceptId(String username, String id) {
		return findAll().stream()
				.anyMatch(u -> u.getUsername().equalsIgnoreCase(username) && !u.getId().equals(id));
	}
}