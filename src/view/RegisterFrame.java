package view;

import service.UserService;

import javax.swing.*;
import java.awt.*;

public class RegisterFrame extends JFrame {
	private static final long serialVersionUID = 1L;

	private final UserService userService;

	private JTextField txtUsername;
	private JPasswordField txtPassword;
	private JPasswordField txtConfirm;
	private JTextField txtEmail;
	private JTextField txtLastName;
	private JTextField txtFirstName;
	private JTextField txtPhone;
	private JTextField txtHometown;
	private JTextField txtSecurityAnswer;
	private JComboBox<String> cboSecurityQuestion;

	public RegisterFrame(UserService userService) {
		this.userService = userService;

		setTitle("Đăng ký tài khoản");
		setSize(480, 620);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setResizable(false);

		initUI();
	}

	private void initUI() {
		JPanel panel = new JPanel(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(8, 8, 8, 8);
		gbc.fill = GridBagConstraints.HORIZONTAL;

		int row = 0;

		// ===== TIÊU ĐỀ =====
		JLabel lblTitle = new JLabel("ĐĂNG KÝ", SwingConstants.CENTER);
		lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
		gbc.gridx = 0;
		gbc.gridy = row++;
		gbc.gridwidth = 2;
		panel.add(lblTitle, gbc);

		gbc.gridwidth = 1;

		// ===== TÊN ĐĂNG NHẬP =====
		gbc.gridx = 0;
		gbc.gridy = row;
		panel.add(new JLabel("Tên đăng nhập:"), gbc);

		txtUsername = new JTextField();
		txtUsername.setColumns(25);
		gbc.gridx = 1;
		panel.add(txtUsername, gbc);
		row++;

		// ===== MẬT KHẨU =====
		gbc.gridx = 0;
		gbc.gridy = row;
		panel.add(new JLabel("Mật khẩu:"), gbc);

		txtPassword = new JPasswordField();
		gbc.gridx = 1;
		panel.add(txtPassword, gbc);
		row++;

		// ===== NHẬP LẠI MẬT KHẨU =====
		gbc.gridx = 0;
		gbc.gridy = row;
		panel.add(new JLabel("Nhập lại mật khẩu:"), gbc);

		txtConfirm = new JPasswordField();
		gbc.gridx = 1;
		panel.add(txtConfirm, gbc);
		row++;

		// ===== EMAIL =====
		gbc.gridx = 0;
		gbc.gridy = row;
		panel.add(new JLabel("Email:"), gbc);

		txtEmail = new JTextField();
		gbc.gridx = 1;
		panel.add(txtEmail, gbc);
		row++;

		// ===== HỌ =====
		gbc.gridx = 0;
		gbc.gridy = row;
		panel.add(new JLabel("Họ:"), gbc);

		txtLastName = new JTextField();
		gbc.gridx = 1;
		panel.add(txtLastName, gbc);
		row++;

		// ===== TÊN =====
		gbc.gridx = 0;
		gbc.gridy = row;
		panel.add(new JLabel("Tên:"), gbc);

		txtFirstName = new JTextField();
		gbc.gridx = 1;
		panel.add(txtFirstName, gbc);
		row++;

		// ===== SỐ ĐIỆN THOẠI =====
		gbc.gridx = 0;
		gbc.gridy = row;
		panel.add(new JLabel("Số điện thoại:"), gbc);

		txtPhone = new JTextField();
		gbc.gridx = 1;
		panel.add(txtPhone, gbc);
		row++;

		// ===== QUÊ QUÁN =====
		gbc.gridx = 0;
		gbc.gridy = row;
		panel.add(new JLabel("Quê quán:"), gbc);

		txtHometown = new JTextField();
		gbc.gridx = 1;
		panel.add(txtHometown, gbc);
		row++;

		// ===== Câu hỏi bảo mật =====
		gbc.gridx = 0;
		gbc.gridy = row;
		panel.add(new JLabel("Câu hỏi bảo mật:"), gbc);

		cboSecurityQuestion = new JComboBox<>(
				new String[] { "Tên thú cưng đầu tiên của bạn?", "Tên trường tiểu học của bạn?",
						"Món ăn bạn thích nhất?", "Ngày sinh của mẹ bạn?", "Bộ phim bạn thích nhất?" });

		gbc.gridx = 1;
		panel.add(cboSecurityQuestion, gbc);
		row++;

		// ===== TRẢ LỜI BẢO MẬT =====
		gbc.gridx = 0;
		gbc.gridy = row;
		panel.add(new JLabel("Câu trả lời:"), gbc);

		txtSecurityAnswer = new JTextField();
		gbc.gridx = 1;
		panel.add(txtSecurityAnswer, gbc);
		row++;

		// ===== NÚT =====
		JButton btnRegister = new JButton("Đăng ký");
		JButton btnClose = new JButton("Đóng");

		JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
		buttonPanel.add(btnRegister);
		buttonPanel.add(btnClose);

		gbc.gridx = 0;
		gbc.gridy = row;
		gbc.gridwidth = 2;
		panel.add(buttonPanel, gbc);

		add(panel);

		// ===== SỰ KIỆN =====
		btnRegister.addActionListener(e -> doRegister());
		btnClose.addActionListener(e -> dispose());
	}

	private boolean isEmpty(JTextField field, String fieldName) {
		if (field.getText().trim().isEmpty()) {
			JOptionPane.showMessageDialog(this, fieldName + " không được để trống!", "Lỗi", JOptionPane.ERROR_MESSAGE);
			field.requestFocus();
			return true; // TRỐNG
		}
		return false; // OK
	}

	private boolean isEmpty(JPasswordField field, String fieldName) {
		String value = new String(field.getPassword()).trim();
		if (value.isEmpty()) {
			JOptionPane.showMessageDialog(this, fieldName + " không được để trống!", "Lỗi", JOptionPane.ERROR_MESSAGE);
			field.requestFocus();
			return true; // TRỐNG
		}
		return false; // OK
	}

	private boolean validateRequiredFields() {
		if (isEmpty(txtUsername, "Tên đăng nhập"))
			return false;
		if (isEmpty(txtPassword, "Mật khẩu"))
			return false;
		if (isEmpty(txtConfirm, "Nhập lại mật khẩu"))
			return false;
		if (isEmpty(txtEmail, "Email"))
			return false;
		if (isEmpty(txtLastName, "Họ"))
			return false;
		if (isEmpty(txtFirstName, "Tên"))
			return false;
		if (isEmpty(txtPhone, "Số điện thoại"))
			return false;
		if (isEmpty(txtHometown, "Quê quán"))
			return false;
		if (isEmpty(txtSecurityAnswer, "Câu hỏi bảo mật"))
			return false;

		return true; // tất cả đều OK
	}

	// Xử lý đăng ký
	private void doRegister() {
		String username = txtUsername.getText().trim();
		String password = new String(txtPassword.getPassword());
		String confirm = new String(txtConfirm.getPassword());
		String email = txtEmail.getText().trim();

		String lastName = txtLastName.getText().trim();
		String firstName = txtFirstName.getText().trim();
		String phone = txtPhone.getText().trim();
		String hometown = txtHometown.getText().trim();

		String question = (String) cboSecurityQuestion.getSelectedItem();
		String answer = txtSecurityAnswer.getText().trim();
		if (!validateRequiredFields()) {
			return; // có ô trống, đã báo lỗi ở trên
		}
		// MẶC ĐỊNH ROLE LÀ EMPLOYEE
		String role = "Employee";

		// Kiểm tra basic: bắt buộc mấy ô chính
		if (username.isEmpty() || password.isEmpty() || confirm.isEmpty() || email.isEmpty()) {
			JOptionPane.showMessageDialog(this,
					"Tên đăng nhập, mật khẩu, nhập lại mật khẩu và email không được để trống!", "Lỗi",
					JOptionPane.ERROR_MESSAGE);
			return;
		}

		if (!password.equals(confirm)) {
			JOptionPane.showMessageDialog(this, "Mật khẩu nhập lại không khớp!", "Lỗi", JOptionPane.ERROR_MESSAGE);
			return;
		}

		// Họ, tên, sđt, quê có thể để trống, tuỳ bạn muốn bắt buộc hay không
		boolean ok = userService.register(username, password, email, role, lastName, firstName, phone, hometown,
				question, answer);

		if (!ok) {
			JOptionPane.showMessageDialog(this, "Tên đăng nhập đã tồn tại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
		} else {
			JOptionPane.showMessageDialog(this, "Đăng ký thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
			dispose();
		}

	}

}
