package model;

import java.io.Serializable;

public class User implements Serializable {
	private static final long serialVersionUID = 1L;
	private String id;
	private String username;
	private String password;
	private String email;
	private String role;
	private String lastName;
	private String firstName;
	private String phoneNumber;
	private String hometown;
	private String securityQuestion;
	private String securityAnswer;

	public User() {
	}

	public User(String id, String username, String password, String email, String role, String lastName, String firstName,
			String phoneNumber, String hometown, String securityQuestion, String securityAnswer) {
		super();
		this.id = id;
		this.username = username;
		this.password = password;
		this.email = email;
		this.role = role;
		this.lastName = lastName;
		this.firstName = firstName;
		this.phoneNumber = phoneNumber;
		this.hometown = hometown;
		this.securityQuestion = securityQuestion;
		this.securityAnswer = securityAnswer;
	}

	public User(String username, String password, String email, String role, String lastName, String firstName,
			String phoneNumber, String hometown, String securityQuestion, String securityAnswer) {
		super();
		this.username = username;
		this.password = password;
		this.email = email;
		this.role = role;
		this.lastName = lastName;
		this.firstName = firstName;
		this.phoneNumber = phoneNumber;
		this.hometown = hometown;
		this.securityQuestion = securityQuestion;
		this.securityAnswer = securityAnswer;
	}

	public String getId() {
		return id;
	}

	public String getUsername() {
		return username;
	}

	public String getPassword() {
		return password;
	}

	public String getEmail() {
		return email;
	}

	public String getRole() {
		return role;
	}

	public String getLastName() {
		return lastName;
	}

	public String getFirstName() {
		return firstName;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public String getHometown() {
		return hometown;
	}

	public void setId(String id) {
		this.id = id;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public void setRole(String role) {
		this.role = role;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public void setHometown(String hometown) {
		this.hometown = hometown;
	}

	public String getSecurityQuestion() {
		return securityQuestion;
	}

	public void setSecurityQuestion(String q) {
		this.securityQuestion = q;
	}

	public String getSecurityAnswer() {
		return securityAnswer;
	}

	public void setSecurityAnswer(String a) {
		this.securityAnswer = a;
	}

}
