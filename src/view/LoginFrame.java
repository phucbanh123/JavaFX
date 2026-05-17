package view;

import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import app.MainFrame;
import model.User;
import service.UserService;

public class LoginFrame extends JFrame {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private final UserService userService;
	private JTextField txtUsername;
	private JPasswordField txtPassword;
	private JComboBox<String> cboRole;

	public LoginFrame(UserService userService) {
		this.userService = userService;

		setTitle("Hệ thống AxisTech");
		setSize(500, 400);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		initUI();
	}

	private ImageIcon getScaledIcon(String path, int width, int height) {
		try {
			BufferedImage img = ImageIO.read(new File(path));
			BufferedImage resized = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);

			Graphics2D g2 = resized.createGraphics();
			g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
			g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

			g2.drawImage(img, 0, 0, width, height, null);
			g2.dispose();

			return new ImageIcon(resized);

		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

	private void initUI() {
		JPanel panel = new JPanel(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(8, 8, 8, 8);
		gbc.fill = GridBagConstraints.HORIZONTAL;

		ImageIcon logoIcon = getScaledIcon("images/logo_haui.png", 120, 120);
		JLabel lblLogo = new JLabel(logoIcon);

		gbc.gridx = 0;
		gbc.gridy = 0;
		gbc.gridwidth = 2;
		gbc.anchor = GridBagConstraints.CENTER;
		panel.add(lblLogo, gbc);

		// ===== Tiêu đề =====
		JLabel lblTitle = new JLabel("ĐĂNG NHẬP HỆ THỐNG", SwingConstants.CENTER);
		lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
		gbc.gridy = 1;
		panel.add(lblTitle, gbc);

		// ===== Tên đăng nhập =====
		gbc.gridwidth = 1;
		gbc.gridx = 0;
		gbc.gridy = 2;
		gbc.anchor = GridBagConstraints.WEST;
		panel.add(new JLabel("Tên đăng nhập:"), gbc);

		txtUsername = new JTextField();
		gbc.gridx = 1;
		panel.add(txtUsername, gbc);

		// ===== Mật khẩu =====
		gbc.gridx = 0;
		gbc.gridy = 3;
		panel.add(new JLabel("Mật khẩu:"), gbc);

		txtPassword = new JPasswordField();
		gbc.gridx = 1;
		panel.add(txtPassword, gbc);

		// ===== Vai trò =====
		gbc.gridx = 0;
		gbc.gridy = 4;
		panel.add(new JLabel("Vai trò:"), gbc);

		cboRole = new JComboBox<>(new String[] { "Admin", "Employee", "System" });
		gbc.gridx = 1;
		panel.add(cboRole, gbc);

		// ===== Các nút =====
		JButton btnLogin = new JButton("Đăng nhập");
		JButton btnRegister = new JButton("Đăng ký");
		JButton btnForgot = new JButton("Quên mật khẩu");

		JPanel buttonPanel = new JPanel(new FlowLayout());
		buttonPanel.add(btnLogin);
		buttonPanel.add(btnRegister);
		buttonPanel.add(btnForgot);

		gbc.gridx = 0;
		gbc.gridy = 5;
		gbc.gridwidth = 2;
		panel.add(buttonPanel, gbc);

		add(panel);

		// ===== Xử lý sự kiện =====
		btnLogin.addActionListener(e -> doLogin());
		btnRegister.addActionListener(e -> new RegisterFrame(userService).setVisible(true));
		btnForgot.addActionListener(e -> new ForgotPasswordFrame(userService).setVisible(true));
	}

	// ===== XỬ LÝ ĐĂNG NHẬP =====
	private void doLogin() {
		String username = txtUsername.getText().trim();
		String password = new String(txtPassword.getPassword());
		String selectedRole = (String) cboRole.getSelectedItem(); // Admin / Employee

		if (username.isEmpty() || password.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu.", "Lỗi",
					JOptionPane.ERROR_MESSAGE);
			return;
		}

		User user = userService.login(username, password);
		if (user == null) {
			JOptionPane.showMessageDialog(this, "Sai tên đăng nhập hoặc mật khẩu.", "Lỗi", JOptionPane.ERROR_MESSAGE);
			return;
		}

		// Kiểm tra role trong DB có khớp với role chọn ở combo hay không
		if (!user.getRole().equalsIgnoreCase(selectedRole)) {
			JOptionPane.showMessageDialog(this, "Tài khoản này không thuộc vai trò '" + selectedRole + "'.", "Lỗi",
					JOptionPane.ERROR_MESSAGE);
			return;
		}

		JOptionPane.showMessageDialog(this,
				"Đăng nhập thành công! Xin chào " + user.getUsername() + " (" + user.getRole() + ")", "Thành công",
				JOptionPane.INFORMATION_MESSAGE);

		// 👉 Mở MainFrame, truyền user để phân quyền trong đó
		MainFrame main = new MainFrame(user);
		main.setVisible(true);
		dispose();
	}

	// ===== MAIN – điểm khởi động app =====
	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			try {
				for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
					if ("Nimbus".equals(info.getName())) {
						UIManager.setLookAndFeel(info.getClassName());
						break;
					}
				}
			} catch (Exception ignored) {
			}

			UserService userService = new UserService(); // dùng MySQL
			new LoginFrame(userService).setVisible(true);
		});
	}
}
