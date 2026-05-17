package view;

import java.awt.*;
import java.util.List;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

import model.Device;
import model.DeviceType;
import model.DeviceStatus;
import service.DeviceService;
import service.DeviceTypeService;
import service.DeviceStatusService;
import service.DeviceDetailLoader;
import model.DeviceDetail;

public class DeviceManagementPanel extends JPanel {

	private static final long serialVersionUID = 1L;

	private final DeviceService deviceService = new DeviceService();
	private final DeviceTypeService deviceTypeService = new DeviceTypeService();
	private final DeviceStatusService deviceStatusService = new DeviceStatusService();

	private DefaultTableModel tableModel;
	private JTable tblDevice;
	private JTextField txtId, txtName, txtPrice, txtQuantity, txtNote;
	private JComboBox<ComboItem> cboType, cboStatus;

	private JButton btnAdd;
	private JButton btnUpdate;
	private JButton btnDelete;
	private JButton btnClear;

	// ===== ComboItem hiển thị tên nhưng lưu id =====
	private static class ComboItem {
		int id;
		String label;

		ComboItem(int id, String label) {
			this.id = id;
			this.label = label;
		}

		@Override
		public String toString() {
			return label;
		}
	}

	public DeviceManagementPanel() {
		setLayout(new BorderLayout(10, 10));
		setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		initUI();
		loadTypeAndStatusToCombo();
		loadDevicesToTable();
	}

	// ====== LOAD DATA ======
	private void loadTypeAndStatusToCombo() {
		cboType.removeAllItems();
		List<DeviceType> types = deviceTypeService.getAll();
		for (DeviceType t : types) {
			cboType.addItem(new ComboItem(t.getId(), t.getName()));
		}

		cboStatus.removeAllItems();
		List<DeviceStatus> statuses = deviceStatusService.getAll();
		for (DeviceStatus s : statuses) {
			cboStatus.addItem(new ComboItem(s.getId(), s.getName()));
		}
	}

	private void loadDevicesToTable() {
		tableModel.setRowCount(0);
		var list = deviceService.getAll();
		if (list == null)
			return;

		for (Device d : list) {
			String typeName = findTypeNameById(d.getTypeId());
			String statusName = findStatusNameById(d.getStatusId());

			tableModel.addRow(new Object[] { d.getId(), d.getName(), typeName, statusName, d.getPrice(),
					d.getQuantity(), d.getNote() });
		}
	}

	private String findTypeNameById(int id) {
		for (int i = 0; i < cboType.getItemCount(); i++) {
			ComboItem item = cboType.getItemAt(i);
			if (item.id == id)
				return item.label;
		}
		return "";
	}

	private String findStatusNameById(int id) {
		for (int i = 0; i < cboStatus.getItemCount(); i++) {
			ComboItem item = cboStatus.getItemAt(i);
			if (item.id == id)
				return item.label;
		}
		return "";
	}

	private String formatNumber(double number) {
		return String.format("%,.0f", number); // format không hiển thị .0 và có dấu phẩy
	}

	// ====== UI ======
	private void initUI() {
		JPanel topPanel = new JPanel(new BorderLayout(15, 0));
		topPanel.setOpaque(false);

		// -------- FORM --------
		JPanel formPanel = new JPanel(new GridBagLayout());
		formPanel.setOpaque(false);
		formPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(180, 180, 180)),
				"Thông tin thiết bị", TitledBorder.LEFT, TitledBorder.TOP));

		txtId = new JTextField(10);
		txtName = new JTextField(20);
		txtPrice = new JTextField(10);
		txtQuantity = new JTextField(10);
		txtNote = new JTextField(25);
		txtId.setEditable(false);

		cboType = new JComboBox<>();
		cboStatus = new JComboBox<>();

		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(4, 8, 4, 8);
		gbc.anchor = GridBagConstraints.WEST;

		// Row 0: Mã thiết bị
		gbc.gridx = 0;
		gbc.gridy = 0;
		gbc.fill = GridBagConstraints.NONE;
		gbc.weightx = 0;
		formPanel.add(new JLabel("Mã thiết bị:"), gbc);

		gbc.gridx = 1;
		gbc.gridy = 0;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.weightx = 1.0;
		formPanel.add(txtId, gbc);

		// Row 1: Tên thiết bị
		gbc.gridx = 0;
		gbc.gridy = 1;
		gbc.fill = GridBagConstraints.NONE;
		gbc.weightx = 0;
		formPanel.add(new JLabel("Tên thiết bị:"), gbc);

		gbc.gridx = 1;
		gbc.gridy = 1;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.weightx = 1.0;
		formPanel.add(txtName, gbc);

		// Row 2: Loại thiết bị
		gbc.gridx = 0;
		gbc.gridy = 2;
		gbc.fill = GridBagConstraints.NONE;
		gbc.weightx = 0;
		formPanel.add(new JLabel("Loại thiết bị:"), gbc);

		gbc.gridx = 1;
		gbc.gridy = 2;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.weightx = 1.0;
		formPanel.add(cboType, gbc);

		// Row 3: Tình trạng
		gbc.gridx = 0;
		gbc.gridy = 3;
		gbc.fill = GridBagConstraints.NONE;
		gbc.weightx = 0;
		formPanel.add(new JLabel("Tình trạng:"), gbc);

		gbc.gridx = 1;
		gbc.gridy = 3;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.weightx = 1.0;
		formPanel.add(cboStatus, gbc);

		// Row 4: Giá
		gbc.gridx = 0;
		gbc.gridy = 4;
		gbc.fill = GridBagConstraints.NONE;
		gbc.weightx = 0;
		formPanel.add(new JLabel("Giá:"), gbc);

		gbc.gridx = 1;
		gbc.gridy = 4;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.weightx = 1.0;
		formPanel.add(txtPrice, gbc);

		// Row 5: Số lượng
		gbc.gridx = 0;
		gbc.gridy = 5;
		gbc.fill = GridBagConstraints.NONE;
		gbc.weightx = 0;
		formPanel.add(new JLabel("Số lượng:"), gbc);

		gbc.gridx = 1;
		gbc.gridy = 5;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.weightx = 1.0;
		formPanel.add(txtQuantity, gbc);

		// Row 6: Ghi chú
		gbc.gridx = 0;
		gbc.gridy = 6;
		gbc.fill = GridBagConstraints.NONE;
		gbc.weightx = 0;
		formPanel.add(new JLabel("Ghi chú:"), gbc);

		gbc.gridx = 1;
		gbc.gridy = 6;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.weightx = 1.0;
		formPanel.add(txtNote, gbc);

		topPanel.add(formPanel, BorderLayout.CENTER);

		// -------- BUTTON PANEL --------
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
		gbcBtn.insets = new Insets(5, 8, 5, 8);
		gbcBtn.gridx = 0;
		gbcBtn.fill = GridBagConstraints.HORIZONTAL;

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

		// -------- TABLE --------
		tableModel = new DefaultTableModel(
				new String[] { "Mã", "Tên", "Loại", "Tình trạng", "Giá", "Số lượng", "Ghi chú" }, 0);
		tblDevice = new JTable(tableModel);

		tblDevice.setRowHeight(24);

		tblDevice.addMouseListener(new java.awt.event.MouseAdapter() {
			@Override
			public void mouseClicked(java.awt.event.MouseEvent e) {

				// Lấy đúng dòng theo vị trí chuột (không phụ thuộc selectedRow)
				int row = tblDevice.rowAtPoint(e.getPoint());

				// Chỉ mở khi CLICK
				if (row < 0 || e.getClickCount() < 1) {
					return;
				}
				// ===== Lấy dữ liệu từ bảng =====
				int id = Integer.parseInt(tblDevice.getValueAt(row, 0).toString());
				String name = tblDevice.getValueAt(row, 1).toString();
				String typeName = tblDevice.getValueAt(row, 2).toString();
				String statusName = tblDevice.getValueAt(row, 3).toString();
				double price = Double.parseDouble(tblDevice.getValueAt(row, 4).toString());
				int quantity = Integer.parseInt(tblDevice.getValueAt(row, 5).toString());
				String note = tblDevice.getValueAt(row, 6) != null ? tblDevice.getValueAt(row, 6).toString() : "";

				// Lấy chi tiết từ JSON
				DeviceDetail detail = DeviceDetailLoader.getDetail(id);

				// Lấy Frame cha
				java.awt.Window parent = javax.swing.SwingUtilities.getWindowAncestor(DeviceManagementPanel.this);

				DeviceDetailDialog dialog = new DeviceDetailDialog((java.awt.Frame) parent, id, name, typeName,
						statusName, price, quantity, note, detail);

				dialog.setVisible(true);
			}
		});

		JScrollPane scrollPane = new JScrollPane(tblDevice);
		scrollPane.setPreferredSize(new Dimension(800, 300));
		scrollPane.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(180, 180, 180)),
				"Danh sách thiết bị", TitledBorder.LEFT, TitledBorder.TOP));

		add(scrollPane, BorderLayout.CENTER);

//        
		btnAdd.addActionListener(e -> {
			String name = txtName.getText().trim();
			String note = txtNote.getText().trim();
			String sPrice = txtPrice.getText().trim();
			String sQty = txtQuantity.getText().trim();

			// 1. validate tên
			if (name.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Tên thiết bị không được để trống!", "Lỗi",
						JOptionPane.WARNING_MESSAGE);
				return;
			}

			// 2. kiểm tra TRÙNG TÊN
			if (deviceService.existsByName(name)) {
				JOptionPane.showMessageDialog(this, "Tên thiết bị đã tồn tại, vui lòng nhập tên khác!", "Lỗi",
						JOptionPane.WARNING_MESSAGE);
				return;
			}

			// 3. validate số (giá, số lượng)
			double price = 0;
			int qty = 0;
			try {
				if (!sPrice.isEmpty()) {
					price = Double.parseDouble(sPrice);
				}
				if (!sQty.isEmpty()) {
					qty = Integer.parseInt(sQty);
				}
			} catch (NumberFormatException ex) {
				JOptionPane.showMessageDialog(this, "Giá hoặc số lượng không hợp lệ!", "Lỗi",
						JOptionPane.ERROR_MESSAGE);
				return;
			}

			ComboItem typeItem = (ComboItem) cboType.getSelectedItem();
			ComboItem statusItem = (ComboItem) cboStatus.getSelectedItem();

			Device d = new Device();
			d.setName(name);
			d.setNote(note);
			d.setPrice(price);
			d.setQuantity(qty);
			d.setTypeId(typeItem != null ? typeItem.id : 0);
			d.setStatusId(statusItem != null ? statusItem.id : 0);

			if (deviceService.add(d)) {
				JOptionPane.showMessageDialog(this, "Thêm thiết bị thành công!");
				loadDevicesToTable();
				clearForm();
			} else {
				JOptionPane.showMessageDialog(this, "Thêm thiết bị thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
			}
		});

		// Sửa
		btnUpdate.addActionListener(e -> {
			int row = tblDevice.getSelectedRow();
			if (row < 0) {
				JOptionPane.showMessageDialog(this, "Hãy chọn 1 dòng để sửa!", "Thông báo",
						JOptionPane.INFORMATION_MESSAGE);
				return;
			}

			String idStr = txtId.getText().trim();
			String name = txtName.getText().trim();
			String note = txtNote.getText().trim();
			String sPrice = txtPrice.getText().trim();
			String sQty = txtQuantity.getText().trim();

			if (idStr.isEmpty() || name.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Mã và tên thiết bị không được để trống!", "Lỗi",
						JOptionPane.WARNING_MESSAGE);
				return;
			}

			int id;
			double price = 0;
			int qty = 0;

			try {
				id = Integer.parseInt(idStr);
				if (!sPrice.isEmpty()) {
					price = Double.parseDouble(sPrice);
				}
				if (!sQty.isEmpty()) {
					qty = Integer.parseInt(sQty);
				}
			} catch (NumberFormatException ex) {
				JOptionPane.showMessageDialog(this, "Giá hoặc số lượng không hợp lệ!", "Lỗi",
						JOptionPane.ERROR_MESSAGE);
				return;
			}

			// ❗ KIỂM TRA TRÙNG TÊN (ngoại trừ chính nó)
			if (deviceService.existsByNameExceptId(name, id)) {
				JOptionPane.showMessageDialog(this, "Tên thiết bị đã tồn tại, vui lòng nhập tên khác!", "Lỗi",
						JOptionPane.WARNING_MESSAGE);
				return;
			}

			ComboItem typeItem = (ComboItem) cboType.getSelectedItem();
			ComboItem statusItem = (ComboItem) cboStatus.getSelectedItem();

			Device d = new Device();
			d.setId(id);
			d.setName(name);
			d.setNote(note);
			d.setPrice(price);
			d.setQuantity(qty);
			d.setTypeId(typeItem != null ? typeItem.id : 0);
			d.setStatusId(statusItem != null ? statusItem.id : 0);

			if (deviceService.update(d)) {
				JOptionPane.showMessageDialog(this, "Cập nhật thiết bị thành công!");
				loadDevicesToTable();
				clearForm();
			} else {
				JOptionPane.showMessageDialog(this, "Cập nhật thiết bị thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
			}
		});

		// Xóa
		btnDelete.addActionListener(e -> {
			int row = tblDevice.getSelectedRow();
			if (row < 0) {
				JOptionPane.showMessageDialog(this, "Hãy chọn 1 dòng để xóa!", "Thông báo",
						JOptionPane.INFORMATION_MESSAGE);
				return;
			}

			int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn xóa thiết bị này?", "Xác nhận xóa",
					JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

			if (confirm == JOptionPane.YES_OPTION) {
				int id = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
				if (deviceService.delete(id)) {
					JOptionPane.showMessageDialog(this, "Xóa thiết bị thành công!");
					loadDevicesToTable();
					clearForm();
				} else {
					JOptionPane.showMessageDialog(this, "Xóa thiết bị thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
				}
			}
		});

		// Làm mới
		btnClear.addActionListener(e -> clearForm());

		// Click bảng -> đổ form
		tblDevice.getSelectionModel().addListSelectionListener(e -> {
			int row = tblDevice.getSelectedRow();
			if (row >= 0) {
				txtId.setText(tableModel.getValueAt(row, 0).toString());
				txtName.setText(tableModel.getValueAt(row, 1).toString());
				txtPrice.setText(tableModel.getValueAt(row, 4).toString());
				txtQuantity.setText(tableModel.getValueAt(row, 5).toString());
				txtNote.setText(tableModel.getValueAt(row, 6) == null ? "" : tableModel.getValueAt(row, 6).toString());

				String typeName = tableModel.getValueAt(row, 2).toString();
				String statusName = tableModel.getValueAt(row, 3).toString();
				selectComboByLabel(cboType, typeName);
				selectComboByLabel(cboStatus, statusName);
			}
		});
	}

	private void selectComboByLabel(JComboBox<ComboItem> combo, String label) {
		for (int i = 0; i < combo.getItemCount(); i++) {
			ComboItem item = combo.getItemAt(i);
			if (item.label.equals(label)) {
				combo.setSelectedIndex(i);
				break;
			}
		}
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
		txtId.setText("");
		txtName.setText("");
		txtPrice.setText("");
		txtQuantity.setText("");
		txtNote.setText("");
		tblDevice.clearSelection();
	}

	public void setAdminMode(boolean canManage) {
		btnAdd.setEnabled(canManage);
		btnUpdate.setEnabled(canManage);
		btnDelete.setEnabled(canManage);
	}

	public void loadDeviceTypeToComboBox() {
		loadTypeAndStatusToCombo(); // reload cả type & status cho chắc
	}

	public void reloadDevices() {
		tableModel.setRowCount(0);
		for (Device d : deviceService.getAll()) {
			String typeName = findTypeNameById(d.getTypeId());
			String statusName = findStatusNameById(d.getStatusId());

			tableModel.addRow(new Object[] { d.getId(), d.getName(), typeName, statusName, formatNumber(d.getPrice()),
					d.getQuantity(), d.getNote() });
		}
	}
}
