package view;

import javax.swing.*;
import javax.swing.border.TitledBorder;

import model.User;
import service.UserService;
import dao.UserDAO;

import java.awt.*;

public class PersonalInfoPanel extends JPanel {

	private static final long serialVersionUID = 1L;

	private JTextField txtId;
	private JTextField txtUsername;
	private JTextField txtEmail;
	private JTextField txtRole;
	private JTextField txtLastName;
	private JTextField txtFirstName;
	private JTextField txtPhone;
	private JTextField txtHometown;
	private JComboBox<String> cboSecurityQuestion;
	private JTextField txtSecurityAnswer;

	private JButton btnEdit, btnChangePassword, btnLogout, btnClose;

	private final User currentUser;
	private final UserService userService = new UserService();
	private final UserDAO userDAO = new UserDAO();

	public PersonalInfoPanel(User user) {
		this.currentUser = user;

		setLayout(new BorderLayout(10, 10));
		setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

		JPanel infoPanel = new JPanel(new GridBagLayout());
		infoPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(180, 180, 180)),
				"Thông tin tài khoản", TitledBorder.LEFT, TitledBorder.TOP));

		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(8, 8, 8, 8);
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.weightx = 1.0;

		txtId = createField(false);
		txtUsername = createField(false);
		txtEmail = createField(false);
		txtRole = createField(false);
		txtLastName = createField(false);
		txtFirstName = createField(false);
		txtPhone = createField(false);
		txtHometown = createField(false);

		int row = 0;

		// ====== HÀNG 0: ID ======
		gbc.gridx = 0;
		gbc.gridy = row;
		infoPanel.add(new JLabel("Mã người dùng:"), gbc);
		gbc.gridx = 1;
		infoPanel.add(txtId, gbc);
		row++;

		// ====== HÀNG 1: Tên tài khoản ======
		gbc.gridx = 0;
		gbc.gridy = row;
		infoPanel.add(new JLabel("Tên tài khoản:"), gbc);
		gbc.gridx = 1;
		infoPanel.add(txtUsername, gbc);
		row++;

		// ====== HÀNG 2: Họ ======
		gbc.gridx = 0;
		gbc.gridy = row;
		infoPanel.add(new JLabel("Họ:"), gbc);
		gbc.gridx = 1;
		infoPanel.add(txtLastName, gbc);
		row++;

		// ====== HÀNG 3: Tên ======
		gbc.gridx = 0;
		gbc.gridy = row;
		infoPanel.add(new JLabel("Tên:"), gbc);
		gbc.gridx = 1;
		infoPanel.add(txtFirstName, gbc);
		row++;

		// ====== HÀNG 4: Email ======
		gbc.gridx = 0;
		gbc.gridy = row;
		infoPanel.add(new JLabel("Email:"), gbc);
		gbc.gridx = 1;
		infoPanel.add(txtEmail, gbc);
		row++;

		// ====== HÀNG 5: Số điện thoại ======
		gbc.gridx = 0;
		gbc.gridy = row;
		infoPanel.add(new JLabel("Số điện thoại:"), gbc);
		gbc.gridx = 1;
		infoPanel.add(txtPhone, gbc);
		row++;

		// ====== HÀNG 6: Quê quán ======
		gbc.gridx = 0;
		gbc.gridy = row;
		infoPanel.add(new JLabel("Quê quán:"), gbc);
		gbc.gridx = 1;
		infoPanel.add(txtHometown, gbc);
		row++;

		// ====== HÀNG 7: Câu hỏi bảo mật ======
		gbc.gridx = 0;
		gbc.gridy = row;
		infoPanel.add(new JLabel("Câu hỏi bảo mật:"), gbc);

		cboSecurityQuestion = new JComboBox<>(new String[] { "Tên thú cưng đầu tiên?", "Tên trường tiểu học của bạn?",
				"Ngày sinh của mẹ bạn?", "Món ăn bạn thích nhất?", "Bộ phim bạn thích nhất?" });
		cboSecurityQuestion.setEnabled(false); // không cho sửa trước
		gbc.gridx = 1;
		infoPanel.add(cboSecurityQuestion, gbc);
		row++;

		// ====== HÀNG 8: Câu trả lời ======
		gbc.gridx = 0;
		gbc.gridy = row;
		infoPanel.add(new JLabel("Câu trả lời:"), gbc);

		txtSecurityAnswer = createField(false);
		gbc.gridx = 1;
		infoPanel.add(txtSecurityAnswer, gbc);
		row++;

		// ====== HÀNG 9: Vai trò ======
		gbc.gridx = 0;
		gbc.gridy = row;
		infoPanel.add(new JLabel("Vai trò:"), gbc);
		gbc.gridx = 1;
		infoPanel.add(txtRole, gbc);

		// Panel chứa nút
		JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));

		btnEdit = new JButton("Sửa thông tin");
		btnChangePassword = new JButton("Đổi mật khẩu");
		btnLogout = new JButton("Đăng xuất");
		btnClose = new JButton("Close");

		btnPanel.add(btnEdit);
		btnPanel.add(btnChangePassword);
		btnPanel.add(btnLogout);
		btnPanel.add(btnClose);
		btnClose.setVisible(false); // ẩn mặc định

		add(infoPanel, BorderLayout.CENTER);
		add(btnPanel, BorderLayout.SOUTH);

		loadUserInfo();
		initActions();
	}

	private JTextField createField(boolean editable) {
		JTextField f = new JTextField(25);
		f.setEditable(editable);
		return f;
	}

	private void setEditableFields(boolean editable) {
		// Cho phép sửa: username, email, họ, tên, sđt, quê
		txtUsername.setEditable(editable);
		txtEmail.setEditable(editable);
		txtLastName.setEditable(editable);
		txtFirstName.setEditable(editable);
		txtPhone.setEditable(editable);
		txtHometown.setEditable(editable);
		cboSecurityQuestion.setEnabled(editable);
		txtSecurityAnswer.setEditable(editable);
		// Không cho sửa ID và vai trò
		txtId.setEditable(false);
		txtRole.setEditable(false);
	}

	private void loadUserInfo() {
		txtId.setText(String.valueOf(currentUser.getId()));
		txtUsername.setText(currentUser.getUsername());
		txtEmail.setText(currentUser.getEmail());
		txtRole.setText(currentUser.getRole());
		txtLastName.setText(currentUser.getLastName());
		txtFirstName.setText(currentUser.getFirstName());
		txtPhone.setText(currentUser.getPhoneNumber());
		txtHometown.setText(currentUser.getHometown());
		cboSecurityQuestion.setSelectedItem(currentUser.getSecurityQuestion());
		txtSecurityAnswer.setText(currentUser.getSecurityAnswer());
	}

	private void initActions() {

		// ======= NÚT SỬA THÔNG TIN =======
		btnEdit.addActionListener(e -> {
			// Nếu đang ở chế độ xem → chuyển sang chế độ sửa
			if (!txtUsername.isEditable()) {
				setEditableFields(true);

				btnEdit.setText("Lưu");

				btnChangePassword.setEnabled(false);
				btnLogout.setEnabled(false);

				btnClose.setVisible(true);
				return;
			}

			// ======= BẤM LƯU =======
			String newName = txtUsername.getText().trim();
			String newEmail = txtEmail.getText().trim();
			String newLastName = txtLastName.getText().trim();
			String newFirstName = txtFirstName.getText().trim();
			String newPhone = txtPhone.getText().trim();
			String newHometown = txtHometown.getText().trim();
			String newtxtSecurityAnswer = txtSecurityAnswer.getText().trim();

			if (newName.isEmpty() || newEmail.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Tên tài khoản và Email không được để trống!", "Lỗi",
						JOptionPane.ERROR_MESSAGE);
				return;
			}

			// Check trùng username, trừ chính mình
			if (userService.existsByUsernameExceptId(newName, currentUser.getId())) {
				JOptionPane.showMessageDialog(this, "Tên đăng nhập đã tồn tại, vui lòng chọn tên khác!", "Lỗi",
						JOptionPane.WARNING_MESSAGE);
				return;
			}

			// Cập nhật dữ liệu vào object currentUser
			currentUser.setUsername(newName);
			currentUser.setEmail(newEmail);
			currentUser.setLastName(newLastName);
			currentUser.setFirstName(newFirstName);
			currentUser.setPhoneNumber(newPhone);
			currentUser.setHometown(newHometown);
			currentUser.setSecurityQuestion((String) cboSecurityQuestion.getSelectedItem());
			currentUser.setSecurityAnswer(newtxtSecurityAnswer);

			// Gọi service để update DB
			if (userService.updateUser(currentUser)) {
				JOptionPane.showMessageDialog(this, "Cập nhật thành công!");

				setEditableFields(false);

				btnChangePassword.setEnabled(true);
				btnLogout.setEnabled(true);
				btnEdit.setText("Sửa thông tin");
				btnClose.setVisible(false);

			} else {
				JOptionPane.showMessageDialog(this, "Cập nhật thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
			}
		});

		// ======= NÚT ĐỔI MẬT KHẨU =======
		btnChangePassword.addActionListener(e -> {
			JPanel panel = new JPanel(new GridLayout(0, 1));
			JPasswordField oldPassField = new JPasswordField();
			JPasswordField newPassField = new JPasswordField();
			JPasswordField confirmPassField = new JPasswordField();

			panel.add(new JLabel("Nhập mật khẩu hiện tại:"));
			panel.add(oldPassField);
			panel.add(new JLabel("Nhập mật khẩu mới:"));
			panel.add(newPassField);
			panel.add(new JLabel("Xác nhận mật khẩu mới:"));
			panel.add(confirmPassField);

			int result = JOptionPane.showConfirmDialog(this, panel, "Đổi mật khẩu", JOptionPane.OK_CANCEL_OPTION,
					JOptionPane.PLAIN_MESSAGE);

			if (result == JOptionPane.OK_OPTION) {
				User freshUser = userDAO.getUserById(currentUser.getId());
				if (freshUser == null) {
					JOptionPane.showMessageDialog(this, "Không thể lấy thông tin người dùng!", "Lỗi",
							JOptionPane.ERROR_MESSAGE);
					return;
				}

				String oldPass = new String(oldPassField.getPassword()).trim();
				String newPass = new String(newPassField.getPassword()).trim();
				String confirmPass = new String(confirmPassField.getPassword()).trim();

				if (!oldPass.equals(freshUser.getPassword())) {
					JOptionPane.showMessageDialog(this, "Mật khẩu hiện tại không đúng!", "Lỗi",
							JOptionPane.ERROR_MESSAGE);
					return;
				}

				if (newPass.isEmpty()) {
					JOptionPane.showMessageDialog(this, "Mật khẩu mới không được để trống!", "Lỗi",
							JOptionPane.ERROR_MESSAGE);
					return;
				}

				if (!newPass.equals(confirmPass)) {
					JOptionPane.showMessageDialog(this, "Mật khẩu xác nhận không khớp!", "Lỗi",
							JOptionPane.ERROR_MESSAGE);
					return;
				}

				freshUser.setPassword(newPass);
				if (userDAO.updateUser(freshUser)) {
					currentUser.setPassword(newPass);
					JOptionPane.showMessageDialog(this, "Đổi mật khẩu thành công!", "Thông báo",
							JOptionPane.INFORMATION_MESSAGE);
				} else {
					JOptionPane.showMessageDialog(this, "Đổi mật khẩu thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
				}
			}
		});

		// ======= NÚT ĐĂNG XUẤT =======
		btnLogout.addActionListener(e -> {
			int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc chắn muốn đăng xuất?", "Xác nhận",
					JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

			if (confirm != JOptionPane.YES_OPTION)
				return;

			java.awt.Window window = SwingUtilities.getWindowAncestor(this);
			if (window != null)
				window.dispose();

			new view.LoginFrame(new UserService()).setVisible(true);
		});

		// ======= NÚT CLOSE (HỦY SỬA) =======
		btnClose.addActionListener(e -> {
			// 1. Hoàn nguyên dữ liệu về ban đầu
			loadUserInfo();

			// 2. Khóa chỉnh sửa
			setEditableFields(false);

			// 3. Khôi phục giao diện
			btnEdit.setText("Sửa thông tin");
			btnChangePassword.setEnabled(true);
			btnLogout.setEnabled(true);

			btnClose.setVisible(false);
		});
	}
}
