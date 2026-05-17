package view;

import service.UserService;
import model.User;

import javax.swing.*;
import java.awt.*;

public class ForgotPasswordFrame extends JFrame {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	private final UserService userService;

	private JTextField txtUsername;
	private JTextField txtAnswer;
	private JLabel lblQuestion;

	private JButton btnContinue;
	private JButton btnClose;

	private User tempUser = null;

	public ForgotPasswordFrame(UserService userService) {
		this.userService = userService;

		setTitle("Quên mật khẩu");
		setSize(430, 280);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setResizable(false);

		initUI();
	}

	private void initUI() {

		JPanel panel = new JPanel(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(10, 10, 10, 10);
		gbc.fill = GridBagConstraints.HORIZONTAL;

		int row = 0;

		// ===== TIÊU ĐỀ =====
		JLabel lblTitle = new JLabel("KHÔI PHỤC MẬT KHẨU", SwingConstants.CENTER);
		lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
		gbc.gridx = 0;
		gbc.gridy = row++;
		gbc.gridwidth = 2;
		panel.add(lblTitle, gbc);

		// ===== TÊN ĐĂNG NHẬP =====
		gbc.gridwidth = 1;
		gbc.gridx = 0;
		gbc.gridy = row;
		panel.add(new JLabel("Tên đăng nhập:"), gbc);

		txtUsername = new JTextField();
		txtUsername.setColumns(20); // kéo dài ô nhập
		gbc.gridx = 1;
		panel.add(txtUsername, gbc);
		row++;

		// ===== CÂU HỎI BẢO MẬT (ẩn ban đầu) =====
		lblQuestion = new JLabel();
		lblQuestion.setVisible(false);

		gbc.gridx = 0;
		gbc.gridy = row;
		panel.add(lblQuestion, gbc);

		txtAnswer = new JTextField();
		txtAnswer.setVisible(false);
		gbc.gridx = 1;
		panel.add(txtAnswer, gbc);
		row++;

		// ===== NÚT =====
		btnContinue = new JButton("Tiếp tục");
		btnClose = new JButton("Đóng");

		JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
		btnPanel.add(btnContinue);
		btnPanel.add(btnClose);

		gbc.gridx = 0;
		gbc.gridy = row;
		gbc.gridwidth = 2;
		panel.add(btnPanel, gbc);

		add(panel);

		// ===== EVENT =====
		btnContinue.addActionListener(e -> onContinue());
		btnClose.addActionListener(e -> dispose());
	}

	private void onContinue() {

		// ---------- BƯỚC 1: NHẬP USERNAME ----------
		if (tempUser == null) {
			String username = txtUsername.getText().trim();
			if (username.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Bạn chưa nhập tên đăng nhập!", "Lỗi", JOptionPane.ERROR_MESSAGE);
				return;
			}

			tempUser = userService.findByUsername(username);

			if (tempUser == null) {
				JOptionPane.showMessageDialog(this, "Không tìm thấy tài khoản!", "Lỗi", JOptionPane.ERROR_MESSAGE);
				return;
			}

			// Hiện câu hỏi bảo mật
			lblQuestion.setText("Câu hỏi: " + tempUser.getSecurityQuestion());
			lblQuestion.setVisible(true);
			txtAnswer.setVisible(true);

			// Đổi nút
			btnContinue.setText("Xác nhận");

			// Khóa ô username
			txtUsername.setEditable(false);

			return;
		}

		// ---------- BƯỚC 2: TRẢ LỜI BẢO MẬT ----------
		String answer = txtAnswer.getText().trim();

		if (answer.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Bạn chưa nhập câu trả lời!", "Lỗi", JOptionPane.ERROR_MESSAGE);
			return;
		}

		if (!answer.equalsIgnoreCase(tempUser.getSecurityAnswer())) {
			JOptionPane.showMessageDialog(this, "Câu trả lời không đúng!", "Sai", JOptionPane.ERROR_MESSAGE);
			return;
		}

		// Thành công → show mật khẩu
		JOptionPane.showMessageDialog(this, "Mật khẩu của bạn là: " + tempUser.getPassword(), "Khôi phục mật khẩu",
				JOptionPane.INFORMATION_MESSAGE);

		dispose();
	}
}
