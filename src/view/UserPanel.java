package view;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

import model.User;
import service.UserService;

public class UserPanel extends JPanel {
	private static final long serialVersionUID = 1L;

	private final UserService userService = new UserService();
	private User currentUser;

	private JTextField txtUserId;
	private JTextField txtUsername;
	private JPasswordField txtPassword;
	private JTextField txtEmail;
	private JTextField txtLastName;
	private JTextField txtFirstName;
	private JTextField txtPhone;
	private JTextField txtHometown;

	private JComboBox<String> cboRole;
	private DefaultTableModel userTableModel;
	private JTable tblUser;

	private JButton btnAdd;
	private JButton btnUpdate;
	private JButton btnDelete;
	private JButton btnClear;

	public UserPanel(User currentUser) {
		this.currentUser = currentUser;
		setLayout(new BorderLayout(10, 10));
		setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		// ===== PANEL TRÊN: FORM + NÚT =====
		JPanel topPanel = new JPanel(new BorderLayout(15, 0));
		topPanel.setOpaque(false);

		// ---------- FORM THÔNG TIN NGƯỜI DÙNG ----------
		JPanel formPanel = new JPanel(new GridBagLayout());
		formPanel.setOpaque(false);
		formPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(180, 180, 180)),
				"Thông tin người dùng", TitledBorder.LEFT, TitledBorder.TOP));

		txtUserId = new JTextField(20);
		txtUserId.setEditable(false);
		txtUsername = new JTextField(20);
		txtPassword = new JPasswordField(20);
		txtEmail = new JTextField(20);
		txtLastName = new JTextField(20);
		txtFirstName = new JTextField(20);
		txtPhone = new JTextField(20);
		txtHometown = new JTextField(20);
		cboRole = new JComboBox<>(new String[] { "Admin", "Employee" });

		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(4, 8, 4, 8);
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.weightx = 1.0;

		int row = 0;

		// ===== Hàng 0: Mã =====
		gbc.gridx = 0;
		gbc.gridy = row;
		gbc.anchor = GridBagConstraints.WEST;
		formPanel.add(new JLabel("Mã người dùng:"), gbc);
		gbc.gridx = 1;
		formPanel.add(txtUserId, gbc);
		row++;

		// ===== Hàng 1: Tên đăng nhập =====
		gbc.gridx = 0;
		gbc.gridy = row;
		gbc.anchor = GridBagConstraints.WEST;
		formPanel.add(new JLabel("Tên đăng nhập:"), gbc);
		gbc.gridx = 1;
		formPanel.add(txtUsername, gbc);
		row++;

		// ===== Hàng 2: Họ =====
		gbc.gridx = 0;
		gbc.gridy = row;
		gbc.anchor = GridBagConstraints.WEST;
		formPanel.add(new JLabel("Họ:"), gbc);
		gbc.gridx = 1;
		formPanel.add(txtLastName, gbc);
		row++;

		// ===== Hàng 3: Tên =====
		gbc.gridx = 0;
		gbc.gridy = row;
		gbc.anchor = GridBagConstraints.WEST;
		formPanel.add(new JLabel("Tên:"), gbc);
		gbc.gridx = 1;
		formPanel.add(txtFirstName, gbc);
		row++;

		// ===== Hàng 4: Mật khẩu =====
		gbc.gridx = 0;
		gbc.gridy = row;
		gbc.anchor = GridBagConstraints.WEST;
		formPanel.add(new JLabel("Mật khẩu:"), gbc);
		gbc.gridx = 1;
		formPanel.add(txtPassword, gbc);
		row++;

		// ===== Hàng 5: Email =====
		gbc.gridx = 0;
		gbc.gridy = row;
		gbc.anchor = GridBagConstraints.WEST;
		formPanel.add(new JLabel("Email:"), gbc);
		gbc.gridx = 1;
		formPanel.add(txtEmail, gbc);
		row++;

		// ===== Hàng 6: Số điện thoại =====
		gbc.gridx = 0;
		gbc.gridy = row;
		gbc.anchor = GridBagConstraints.WEST;
		formPanel.add(new JLabel("Số điện thoại:"), gbc);
		gbc.gridx = 1;
		formPanel.add(txtPhone, gbc);
		row++;

		// ===== Hàng 7: Quê quán =====
		gbc.gridx = 0;
		gbc.gridy = row;
		gbc.anchor = GridBagConstraints.WEST;
		formPanel.add(new JLabel("Quê quán:"), gbc);
		gbc.gridx = 1;
		formPanel.add(txtHometown, gbc);
		row++;

		// ===== Hàng 8: Vai trò =====
		gbc.gridx = 0;
		gbc.gridy = row;
		gbc.anchor = GridBagConstraints.WEST;
		formPanel.add(new JLabel("Vai trò:"), gbc);
		gbc.gridx = 1;
		formPanel.add(cboRole, gbc);

		topPanel.add(formPanel, BorderLayout.CENTER);

		// ---------- PANEL NÚT CHỨC NĂNG ----------
		JPanel buttonPanel = new JPanel(new GridBagLayout());
		buttonPanel.setOpaque(false);
		buttonPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(180, 180, 180)),
				"Chức năng", TitledBorder.LEFT, TitledBorder.TOP));
		buttonPanel.setPreferredSize(new Dimension(260, 0));

		btnAdd = createButton("Thêm", new Color(52, 152, 219), Color.WHITE);
		btnUpdate = createButton("Sửa", new Color(41, 128, 185), Color.WHITE);
		btnDelete = createButton("Xóa", new Color(231, 76, 60), Color.WHITE);
		btnClear = createButton("Làm mới", new Color(236, 240, 241), Color.BLACK);

		GridBagConstraints gbcBtn = new GridBagConstraints();
		gbcBtn.insets = new Insets(5, 8, 0, 8);
		gbcBtn.fill = GridBagConstraints.HORIZONTAL;
		gbcBtn.gridx = 0;
		gbcBtn.gridy = 0;
		buttonPanel.add(btnAdd, gbcBtn);
		gbcBtn.gridy = 1;
		buttonPanel.add(btnUpdate, gbcBtn);
		gbcBtn.gridy = 2;
		buttonPanel.add(btnDelete, gbcBtn);
		gbcBtn.gridy = 3;
		buttonPanel.add(btnClear, gbcBtn);

		topPanel.add(buttonPanel, BorderLayout.EAST);

		add(topPanel, BorderLayout.NORTH);

		// ---------- BẢNG DANH SÁCH ----------
		String[] columnNames = { "Mã", "Tên đăng nhập", "Họ", "Tên", "Mật khẩu", "Email", "Số ĐT", "Quê quán",
				"Vai trò" };
		userTableModel = new DefaultTableModel(columnNames, 0);
		tblUser = new JTable(userTableModel);
		tblUser.setRowHeight(24);

		JScrollPane scrollPane = new JScrollPane(tblUser);
		scrollPane.setPreferredSize(new Dimension(800, 300));
		scrollPane.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(180, 180, 180)),
				"Danh sách người dùng", TitledBorder.LEFT, TitledBorder.TOP));

		add(scrollPane, BorderLayout.CENTER);

		// ===== XỬ LÝ NÚT =====

		// Thêm
		btnAdd.addActionListener(e -> {
			String username = txtUsername.getText().trim();
			String email = txtEmail.getText().trim();
			String role = cboRole.getSelectedItem().toString();
			String pass = new String(txtPassword.getPassword()).trim();
			String lastName = txtLastName.getText().trim();
			String firstName = txtFirstName.getText().trim();
			String phone = txtPhone.getText().trim();
			String hometown = txtHometown.getText().trim();

			if (pass.isEmpty())
				pass = "123456";

			if (username.isEmpty() || email.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Tên đăng nhập và email không được để trống!", "Lỗi",
						JOptionPane.ERROR_MESSAGE);
				return;
			}
			if (userService.existsByUsername(username)) {
				JOptionPane.showMessageDialog(this, "Tên đăng nhập đã tồn tại, vui lòng chọn tên khác!", "Lỗi",
						JOptionPane.WARNING_MESSAGE);
				return;
			}

			// Admin không được thêm tài khoản Admin
			if ("Admin".equalsIgnoreCase(currentUser.getRole()) && "Admin".equalsIgnoreCase(role)) {

				JOptionPane.showMessageDialog(this, "Admin không được tạo thêm tài khoản Admin khác!",
						"Không được phép", JOptionPane.WARNING_MESSAGE);
				return;
			}

			User u = new User();
			u.setUsername(username);
			u.setPassword(pass);
			u.setEmail(email);
			u.setRole(role);
			u.setLastName(lastName);
			u.setFirstName(firstName);
			u.setPhoneNumber(phone);
			u.setHometown(hometown);
			u.setSecurityQuestion("Tên thú cưng đầu tiên của bạn?");
			u.setSecurityAnswer("bông");

			if (userService.addUser(u)) {
				loadUsersToTable();
				clearForm();
			} else {
				JOptionPane.showMessageDialog(this, "Thêm thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
			}
		});

		// Sửa
		btnUpdate.addActionListener(e -> {
			int rowSel = tblUser.getSelectedRow();
			if (rowSel < 0) {
				JOptionPane.showMessageDialog(this, "Hãy chọn 1 dòng để sửa!", "Thông báo",
						JOptionPane.INFORMATION_MESSAGE);
				return;
			}

			String currentRole = currentUser.getRole(); // Vai trò người đang đăng nhập
			String targetRole = cboRole.getSelectedItem().toString(); // Vai trò muốn set cho tài khoản đang sửa

			// ----------- ADMIN -------------
			if (currentRole.equalsIgnoreCase("admin")) {
				// admin không được đổi role employee → admin/system
				if (!targetRole.equalsIgnoreCase("employee")) {
					JOptionPane.showMessageDialog(this, "Admin không được thay đổi vai trò này!", "Lỗi phân quyền",
							JOptionPane.WARNING_MESSAGE);
					return;
				}
			}

			String idStr = txtUserId.getText().trim();
			String username = txtUsername.getText().trim();
			String email = txtEmail.getText().trim();
			String pass = new String(txtPassword.getPassword()).trim();
			String lastName = txtLastName.getText().trim();
			String firstName = txtFirstName.getText().trim();
			String phone = txtPhone.getText().trim();
			String hometown = txtHometown.getText().trim();

			if (idStr.isEmpty() || username.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Mã và tên đăng nhập không được để trống!", "Lỗi",
						JOptionPane.WARNING_MESSAGE);
				return;
			}

			int id = Integer.parseInt(idStr);

			String originalUsername = userTableModel.getValueAt(rowSel, 1).toString();

			// Chỉ check trùng username nếu username đã bị đổi so với ban đầu
			if (!username.equalsIgnoreCase(originalUsername) && userService.existsByUsername(username)) {
				JOptionPane.showMessageDialog(this, "Tên đăng nhập đã tồn tại!", "Lỗi", JOptionPane.WARNING_MESSAGE);
				return;
			}
			User oldUser = userService.getUser(id);

			User u = new User();
			u.setId(id);
			u.setUsername(username);
			u.setEmail(email);
			u.setRole(targetRole);
			u.setLastName(lastName);
			u.setFirstName(firstName);
			u.setPhoneNumber(phone);
			u.setHometown(hometown);
			u.setSecurityQuestion(oldUser.getSecurityQuestion());
			u.setSecurityAnswer(oldUser.getSecurityAnswer());

			if (!pass.isEmpty()) {
				u.setPassword(pass);
			} else {
				String oldPass = userTableModel.getValueAt(rowSel, 4).toString();
				u.setPassword(oldPass);
			}

			if (userService.updateUser(u)) {
				JOptionPane.showMessageDialog(this, "Cập nhật thành công!", "Thông báo",
						JOptionPane.INFORMATION_MESSAGE);
				loadUsersToTable();
				clearForm();
			} else {
				JOptionPane.showMessageDialog(this, "Cập nhật thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
			}
		});

		// Xóa
		btnDelete.addActionListener(e -> {
			int rowSel = tblUser.getSelectedRow();
			if (rowSel < 0) {
				JOptionPane.showMessageDialog(this, "Hãy chọn 1 dòng để xóa!", "Thông báo",
						JOptionPane.INFORMATION_MESSAGE);
				return;
			}

			String idText = txtUserId.getText().trim();
			if (idText.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Không xác định được mã người dùng!", "Lỗi",
						JOptionPane.ERROR_MESSAGE);
				return;
			}

			try {
				int id = Integer.parseInt(idText);
				int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn xóa người dùng này?", "Xác nhận",
						JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
				if (confirm != JOptionPane.YES_OPTION)
					return;

				if (userService.deleteUser(id)) {
					loadUsersToTable();
					clearForm();
					JOptionPane.showMessageDialog(this, "Xóa người dùng thành công!", "Thông báo",
							JOptionPane.INFORMATION_MESSAGE);
				} else {
					JOptionPane.showMessageDialog(this, "Xóa thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
				}

			} catch (NumberFormatException ex) {
				JOptionPane.showMessageDialog(this, "Mã người dùng không hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
			}
		});

		btnClear.addActionListener(e -> clearForm());

		// Click bảng -> đổ lên form
		tblUser.getSelectionModel().addListSelectionListener(e -> {
			int rowSel = tblUser.getSelectedRow();
			if (rowSel >= 0) {
				txtUserId.setText(userTableModel.getValueAt(rowSel, 0).toString());
				txtUsername.setText(userTableModel.getValueAt(rowSel, 1).toString());
				txtLastName.setText(userTableModel.getValueAt(rowSel, 2).toString());
				txtFirstName.setText(userTableModel.getValueAt(rowSel, 3).toString());
				txtPassword.setText(userTableModel.getValueAt(rowSel, 4).toString());
				txtEmail.setText(userTableModel.getValueAt(rowSel, 5).toString());
				txtPhone.setText(userTableModel.getValueAt(rowSel, 6).toString());
				txtHometown.setText(userTableModel.getValueAt(rowSel, 7).toString());
				cboRole.setSelectedItem(userTableModel.getValueAt(rowSel, 8).toString());
			}
		});

		loadUsersToTable();
	}

	private JButton createButton(String text, Color bg, Color fg) {
		JButton btn = new JButton(text);
		btn.setFocusPainted(false);
		btn.setBackground(bg);
		btn.setForeground(fg);
		btn.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
		return btn;
	}

	private void clearForm() {
		txtUserId.setText("");
		txtUsername.setText("");
		txtPassword.setText("");
		txtEmail.setText("");
		txtLastName.setText("");
		txtFirstName.setText("");
		txtPhone.setText("");
		txtHometown.setText("");
		cboRole.setSelectedIndex(0);
		tblUser.clearSelection();
	}

	private void loadUsersToTable() {
		userTableModel.setRowCount(0);

		var list = userService.getAllUsers();
		if (list == null)
			return;

		String role = currentUser.getRole(); // vai trò người đang đăng nhập

		for (User u : list) {

			// SYSTEM → xem Admin + Employee (ẩn System)
			if (role.equalsIgnoreCase("system")) {
				if (!u.getRole().equalsIgnoreCase("system")) {
					userTableModel.addRow(new Object[] { u.getId(), u.getUsername(), u.getLastName(), u.getFirstName(),
							u.getPassword(), u.getEmail(), u.getPhoneNumber(), u.getHometown(), u.getRole() });
				}
			}

			// ADMIN → chỉ xem Employee
			else if (role.equalsIgnoreCase("admin")) {
				if (u.getRole().equalsIgnoreCase("employee")) {
					userTableModel.addRow(new Object[] { u.getId(), u.getUsername(), u.getLastName(), u.getFirstName(),
							u.getPassword(), u.getEmail(), u.getPhoneNumber(), u.getHometown(), u.getRole() });
				}
			}

			// EMPLOYEE → hiện tại không thấy ai (nếu sau này muốn cho xem chính mình thì
			// sửa thêm)
		}
	}

	public void setAdminMode(boolean isAdmin) {
		btnAdd.setEnabled(isAdmin);
		btnUpdate.setEnabled(isAdmin);
		btnDelete.setEnabled(isAdmin);
	}
}
