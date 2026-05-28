package service;

import java.util.List;
import dao.UserDAO;
import model.User;

public class UserService {
	private final UserDAO userDAO = new UserDAO();

	public boolean usernameExists(String username) {
		if (username == null) return false;
		return userDAO.existsByUsername(username.trim());
	}

	public User getUser(String id) {
		return userDAO.getUserById(id);
	}

	public boolean idExists(String id) {
		return userDAO.getUserById(id) != null;
	}

	public boolean register(String username, String password, String email, String role, String lastName,
			String firstName, String phoneNumber, String hometown, String question, String answer) {
		if (usernameExists(username)) return false;
		User u = new User(username, password, email, role, lastName, firstName, phoneNumber, hometown, question, answer);
		return userDAO.insert(u);
	}

	public User login(String username, String password) {
		return userDAO.login(username, password);
	}

	public String findPasswordByUsername(String username) {
		return userDAO.findPasswordByUsername(username);
	}

	public User findByUsername(String username) {
		return userDAO.findByUsername(username);
	}

	public boolean addUser(User u) {
		return userDAO.insert(u);
	}

	public boolean deleteUser(String id) {
		return userDAO.deleteUser(id);
	}

	public List<User> getAllUsers() {
		return userDAO.findAll();
	}

	public boolean updateUser(User u) {
		return userDAO.updateUser(u); 
	}

	public boolean existsByUsername(String username) {
		return userDAO.existsByUsername(username);
	}

	public boolean existsByUsernameExceptId(String username, String id) {
		return userDAO.existsByUsernameExceptId(username, id);
	}
}