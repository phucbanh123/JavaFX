package dao;

import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.List;
import model.User;

public class UserDAO {
	private static final String FILE_NAME = "users.json";
	private static final Type LIST_TYPE = new TypeToken<List<User>>() {}.getType();

	public List<User> findAll() {
		return FileDB.readListFromFile(FILE_NAME, LIST_TYPE);
	}

	private int getNextId(List<User> list) {
		return list.stream().mapToInt(User::getId).max().orElse(0) + 1;
	}

	public boolean insert(User u) {
		List<User> list = findAll();
		u.setId(getNextId(list));
		list.add(u);
		return FileDB.writeListToFile(FILE_NAME, list);
	}

	public User getUserById(int id) {
		return findAll().stream().filter(u -> u.getId() == id).findFirst().orElse(null);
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

	public boolean deleteUser(int id) {
		List<User> list = findAll();
		boolean removed = list.removeIf(u -> u.getId() == id);
		return removed && FileDB.writeListToFile(FILE_NAME, list);
	}

	public String findPasswordByUsername(String username) {
		User u = findByUsername(username);
		return u != null ? u.getPassword() : null;
	}

	public boolean updateUser(User updatedUser) {
		List<User> list = findAll();
		for (int i = 0; i < list.size(); i++) {
			if (list.get(i).getId() == updatedUser.getId()) {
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

	public boolean existsByUsernameExceptId(String username, int id) {
		return findAll().stream()
				.anyMatch(u -> u.getUsername().equalsIgnoreCase(username) && u.getId() != id);
	}
}