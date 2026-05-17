package view;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

import model.DeviceType;
import service.DeviceTypeService;

public class DeviceTypePanel extends JPanel {
	private static final long serialVersionUID = 1L;

	private final DeviceTypeService deviceTypeService = new DeviceTypeService();

	private JTextField txtId;
	private JTextField txtName;
	private JTextField txtNote;

	private DefaultTableModel tableModel;
	private JTable tblDeviceType;

	private JButton btnAdd;
	private JButton btnUpdate;
	private JButton btnDelete;
	private JButton btnClear;

	public DeviceTypePanel() {
		setLayout(new BorderLayout(10, 10));
		setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		initUI();
		loadDataToTable();
	}

	private void initUI() {
		JPanel topPanel = new JPanel(new BorderLayout(15, 0));
		topPanel.setOpaque(false);

		// ---------- FORM ----------
		JPanel formPanel = new JPanel(new GridBagLayout());
		formPanel.setOpaque(false);
		formPanel.setBorder(BorderFactory.createTitledBorder(
				BorderFactory.createLineBorder(new Color(180, 180, 180)),
				"Thông tin loại thiết bị", TitledBorder.LEFT, TitledBorder.TOP));

		txtId   = new JTextField(10);
		txtName = new JTextField(20);
		txtNote = new JTextField(25);
		txtId.setEditable(false);

		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets  = new Insets(4, 8, 4, 8);
		gbc.anchor  = GridBagConstraints.WEST;

		// Row 0: Mã
		gbc.gridx = 0; gbc.gridy = 0;
		gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
		formPanel.add(new JLabel("Mã loại:"), gbc);
		gbc.gridx = 1;
		gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
		formPanel.add(txtId, gbc);

		// Row 1: Tên
		gbc.gridx = 0; gbc.gridy = 1;
		gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
		formPanel.add(new JLabel("Tên loại:"), gbc);
		gbc.gridx = 1;
		gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
		formPanel.add(txtName, gbc);

		// Row 2: Ghi chú
		gbc.gridx = 0; gbc.gridy = 2;
		gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
		formPanel.add(new JLabel("Ghi chú:"), gbc);
		gbc.gridx = 1;
		gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
		formPanel.add(txtNote, gbc);

		topPanel.add(formPanel, BorderLayout.CENTER);

		// ---------- BUTTON PANEL ----------
		JPanel buttonPanel = new JPanel(new GridBagLayout());
		buttonPanel.setOpaque(false);
		buttonPanel.setBorder(BorderFactory.createTitledBorder(
				BorderFactory.createLineBorder(new Color(180, 180, 180)),
				"Chức năng", TitledBorder.LEFT, TitledBorder.TOP));
		buttonPanel.setPreferredSize(new Dimension(200, 0));

		btnAdd    = createButton("Thêm",     new Color(52,  152, 219), Color.WHITE);
		btnUpdate = createButton("Sửa",      new Color(41,  128, 185), Color.WHITE);
		btnDelete = createButton("Xóa",      new Color(231,  76,  60), Color.WHITE);
		btnClear  = createButton("Làm mới",  new Color(236, 240, 241), Color.BLACK);

		GridBagConstraints gbcBtn = new GridBagConstraints();
		gbcBtn.insets = new Insets(5, 8, 5, 8);
		gbcBtn.gridx  = 0;
		gbcBtn.fill   = GridBagConstraints.HORIZONTAL;

		gbcBtn.gridy = 0; buttonPanel.add(btnAdd,    gbcBtn);
		gbcBtn.gridy = 1; buttonPanel.add(btnUpdate,  gbcBtn);
		gbcBtn.gridy = 2; buttonPanel.add(btnDelete,  gbcBtn);
		gbcBtn.gridy = 3; buttonPanel.add(btnClear,   gbcBtn);

		topPanel.add(buttonPanel, BorderLayout.EAST);
		add(topPanel, BorderLayout.NORTH);

		// ---------- TABLE ----------
		tableModel = new DefaultTableModel(new String[]{"Mã", "Tên loại", "Ghi chú"}, 0) {
			@Override
			public boolean isCellEditable(int row, int col) { return false; }
		};
		tblDeviceType = new JTable(tableModel);
		tblDeviceType.setRowHeight(24);

		JScrollPane scrollPane = new JScrollPane(tblDeviceType);
		scrollPane.setPreferredSize(new Dimension(600, 300));
		scrollPane.setBorder(BorderFactory.createTitledBorder(
				BorderFactory.createLineBorder(new Color(180, 180, 180)),
				"Danh sách loại thiết bị", TitledBorder.LEFT, TitledBorder.TOP));

		add(scrollPane, BorderLayout.CENTER);

		// ---------- EVENTS ----------

		// Thêm
		btnAdd.addActionListener(e -> {
			String name = txtName.getText().trim();
			String note = txtNote.getText().trim();

			if (name.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Tên loại không được để trống!", "Lỗi", JOptionPane.WARNING_MESSAGE);
				return;
			}
			if (deviceTypeService.existsByName(name)) {
				JOptionPane.showMessageDialog(this, "Tên loại đã tồn tại!", "Lỗi", JOptionPane.WARNING_MESSAGE);
				return;
			}

			DeviceType dt = new DeviceType();
			dt.setName(name);
			dt.setNote(note);

			if (deviceTypeService.add(dt)) {
				JOptionPane.showMessageDialog(this, "Thêm loại thiết bị thành công!");
				loadDataToTable();
				clearForm();
			} else {
				JOptionPane.showMessageDialog(this, "Thêm thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
			}
		});

		// Sửa
		btnUpdate.addActionListener(e -> {
			int row = tblDeviceType.getSelectedRow();
			if (row < 0) {
				JOptionPane.showMessageDialog(this, "Hãy chọn 1 dòng để sửa!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
				return;
			}

			String idStr = txtId.getText().trim();
			String name  = txtName.getText().trim();
			String note  = txtNote.getText().trim();

			if (idStr.isEmpty() || name.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Mã và tên loại không được để trống!", "Lỗi", JOptionPane.WARNING_MESSAGE);
				return;
			}

			int id = Integer.parseInt(idStr);
			if (deviceTypeService.existsByNameExceptId(name, id)) {
				JOptionPane.showMessageDialog(this, "Tên loại đã tồn tại!", "Lỗi", JOptionPane.WARNING_MESSAGE);
				return;
			}

			DeviceType dt = new DeviceType(id, name, note);
			if (deviceTypeService.update(dt)) {
				JOptionPane.showMessageDialog(this, "Cập nhật thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
				loadDataToTable();
				clearForm();
			} else {
				JOptionPane.showMessageDialog(this, "Cập nhật thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
			}
		});

		// Xóa
		btnDelete.addActionListener(e -> {
			int row = tblDeviceType.getSelectedRow();
			if (row < 0) {
				JOptionPane.showMessageDialog(this, "Hãy chọn 1 dòng để xóa!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
				return;
			}

			String idStr = txtId.getText().trim();
			if (idStr.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Không xác định được mã loại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
				return;
			}

			int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn xóa loại thiết bị này?",
					"Xác nhận xóa", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
			if (confirm != JOptionPane.YES_OPTION) return;

			int id = Integer.parseInt(idStr);
			if (deviceTypeService.delete(id)) {
				JOptionPane.showMessageDialog(this, "Xóa thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
				loadDataToTable();
				clearForm();
			} else {
				JOptionPane.showMessageDialog(this, "Xóa thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
			}
		});

		btnClear.addActionListener(e -> clearForm());

		// Click bảng -> đổ form
		tblDeviceType.getSelectionModel().addListSelectionListener(e -> {
			int row = tblDeviceType.getSelectedRow();
			if (row >= 0) {
				txtId  .setText(tableModel.getValueAt(row, 0).toString());
				txtName.setText(tableModel.getValueAt(row, 1).toString());
				txtNote.setText(tableModel.getValueAt(row, 2) == null ? "" : tableModel.getValueAt(row, 2).toString());
			}
		});
	}

	private void loadDataToTable() {
		tableModel.setRowCount(0);
		List<DeviceType> list = deviceTypeService.getAll();
		if (list == null) return;
		for (DeviceType dt : list) {
			tableModel.addRow(new Object[]{dt.getId(), dt.getName(), dt.getNote()});
		}
	}

	private void clearForm() {
		txtId  .setText("");
		txtName.setText("");
		txtNote.setText("");
		tblDeviceType.clearSelection();
	}

	private JButton createButton(String text, Color bg, Color fg) {
		JButton btn = new JButton(text);
		btn.setFocusPainted(false);
		btn.setBackground(bg);
		btn.setForeground(fg);
		btn.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
		return btn;
	}

	public void setAdminMode(boolean canManage) {
		btnAdd   .setEnabled(canManage);
		btnUpdate.setEnabled(canManage);
		btnDelete.setEnabled(canManage);
	}
}
