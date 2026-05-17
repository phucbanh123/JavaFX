package view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.Image;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;

import model.DeviceDetail;

public class DeviceDetailDialog extends JDialog {

	private static final long serialVersionUID = 1L;
	private JLabel lblImage;

	public DeviceDetailDialog(Frame owner, int id, String name, String typeName, String statusName, double price,
			int quantity, String note, DeviceDetail detail) {
		super(owner, "Chi tiết thiết bị", true);
		setLayout(new BorderLayout(10, 10));
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);

		// ===== Panel thông tin =====
		JPanel infoPanel = new JPanel(new java.awt.GridLayout(0, 2, 5, 5));

		infoPanel.add(new JLabel("Mã thiết bị:"));
		infoPanel.add(new JLabel(String.valueOf(id)));

		infoPanel.add(new JLabel("Tên thiết bị:"));
		infoPanel.add(new JLabel(name));

		infoPanel.add(new JLabel("Loại thiết bị:"));
		infoPanel.add(new JLabel(typeName));

		infoPanel.add(new JLabel("Tình trạng:"));
		infoPanel.add(new JLabel(statusName));

		infoPanel.add(new JLabel("Giá:"));
		infoPanel.add(new JLabel(String.valueOf(price)));

		infoPanel.add(new JLabel("Số lượng:"));
		infoPanel.add(new JLabel(String.valueOf(quantity)));

		infoPanel.add(new JLabel("Ghi chú:"));
		infoPanel.add(new JLabel(note != null ? note : ""));

		// ===== Thông tin chi tiết từ JSON =====
		String desc = (detail != null && detail.getDescription() != null) ? detail.getDescription()
				: "Chưa có mô tả chi tiết.";

		String spec = (detail != null && detail.getSpec() != null) ? detail.getSpec() : "Chưa có thông số kỹ thuật.";

		infoPanel.add(new JLabel("Mô tả chi tiết:"));
		infoPanel.add(new JLabel("<html>" + desc + "</html>"));

		infoPanel.add(new JLabel("Thông số kỹ thuật:"));
		infoPanel.add(new JLabel("<html>" + spec + "</html>"));

		// ===== Panel hình ảnh =====
		lblImage = new JLabel("", SwingConstants.CENTER);
		lblImage.setPreferredSize(new Dimension(250, 250));
		lblImage.setBorder(BorderFactory.createTitledBorder("Hình ảnh"));

		if (detail != null && detail.getImages() != null && !detail.getImages().isEmpty()) {
			String imgPath = detail.getImages().get(0); // tạm dùng ảnh đầu tiên
			try {
				ImageIcon icon = new ImageIcon(imgPath);
				Image img = icon.getImage().getScaledInstance(230, 230, Image.SCALE_SMOOTH);
				lblImage.setIcon(new ImageIcon(img));
			} catch (Exception e) {
				lblImage.setText("Lỗi khi tải ảnh");
			}
		} else {
			lblImage.setText("Chưa có hình ảnh");
		}

		// ===== Nút Đóng =====
		JButton btnClose = new JButton("Đóng");
		btnClose.addActionListener(e -> dispose());
		JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		bottomPanel.add(btnClose);

		// ===== Add vào dialog =====
		add(infoPanel, BorderLayout.CENTER);
		add(lblImage, BorderLayout.EAST);
		add(bottomPanel, BorderLayout.SOUTH);

		pack();
		setLocationRelativeTo(owner);
	}
}
