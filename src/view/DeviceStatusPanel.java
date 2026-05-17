package view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import model.Device;
import model.DeviceStatus;
import model.DeviceType;
import service.DeviceService;
import service.DeviceStatusService;
import service.DeviceTypeService;

public class DeviceStatusPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final DeviceService deviceService = new DeviceService();
    private final DeviceTypeService deviceTypeService = new DeviceTypeService();
    private final DeviceStatusService deviceStatusService = new DeviceStatusService();

    private JComboBox<String> cboFilterPrice;
    private JComboBox<ComboItem> cboFilterType;
    private JComboBox<ComboItem> cboFilterStatus;
    private JTextField txtSearchKeyword;

    private JButton btnSearch;
    private JButton btnRefresh;
    private JButton btnUpdateStatus;

    private DefaultTableModel tableModel;
    private JTable tblDevice;

    // chỉ giữ lại id (ẩn), tình trạng, ghi chú
    private JTextField txtDeviceId;
    private JTextField txtNote;
    private JComboBox<ComboItem> cboEditStatus;

    // Helper Class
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

    public DeviceStatusPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        initUI();
        loadDataToCombos();
        loadDevicesToTable(null);
    }

    private String formatNumber(double number) {
        return String.format("%,.0f", number); // format có dấu phẩy
    }

    private void loadDataToCombos() {
        List<DeviceType> types = deviceTypeService.getAll();
        List<DeviceStatus> statuses = deviceStatusService.getAll();

        cboFilterType.removeAllItems();
        cboFilterType.addItem(new ComboItem(0, "--- Tất cả loại ---"));
        for (DeviceType t : types)
            cboFilterType.addItem(new ComboItem(t.getId(), t.getName()));

        cboFilterStatus.removeAllItems();
        cboFilterStatus.addItem(new ComboItem(0, "--- Tất cả tình trạng ---"));
        for (DeviceStatus s : statuses)
            cboFilterStatus.addItem(new ComboItem(s.getId(), s.getName()));

        cboEditStatus.removeAllItems();
        for (DeviceStatus s : statuses)
            cboEditStatus.addItem(new ComboItem(s.getId(), s.getName()));
    }

    private void loadDevicesToTable(List<Device> list) {
        tableModel.setRowCount(0);
        if (list == null)
            list = deviceService.getAll();
        for (Device d : list) {
            String typeName = findTypeName(d.getTypeId());
            String statusName = findStatusName(d.getStatusId());
            tableModel.addRow(new Object[] {
                    d.getId(),
                    d.getName(),
                    typeName,
                    statusName,
                    formatNumber(d.getPrice()),
                    d.getNote()
            });
        }
    }

    private String findTypeName(int id) {
        for (int i = 0; i < cboFilterType.getItemCount(); i++)
            if (cboFilterType.getItemAt(i).id == id)
                return cboFilterType.getItemAt(i).label;
        return "N/A";
    }

    private String findStatusName(int id) {
        for (int i = 0; i < cboEditStatus.getItemCount(); i++)
            if (cboEditStatus.getItemAt(i).id == id)
                return cboEditStatus.getItemAt(i).label;
        return "N/A";
    }

    private void initUI() {
        // ====== Panel filter phía trên ======
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        filterPanel.setBorder(
                BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(), "Tìm kiếm & Lọc"));

        String[] priceRanges = { "Tất cả mức giá", "< 1 triệu", "1 - 5 triệu", "5 - 20 triệu", "> 20 triệu" };
        cboFilterPrice = new JComboBox<>(priceRanges);
        cboFilterType = new JComboBox<>();
        cboFilterStatus = new JComboBox<>();
        txtSearchKeyword = new JTextField(15);

        btnSearch = new JButton("Tìm kiếm");
        btnRefresh = new JButton("Làm mới");

        filterPanel.add(new JLabel("Giá:"));
        filterPanel.add(cboFilterPrice);
        filterPanel.add(new JLabel("Loại:"));
        filterPanel.add(cboFilterType);
        filterPanel.add(new JLabel("Trạng thái:"));
        filterPanel.add(cboFilterStatus);
        filterPanel.add(new JLabel("Tên:"));
        filterPanel.add(txtSearchKeyword);
        filterPanel.add(btnSearch);
        filterPanel.add(btnRefresh);

        add(filterPanel, BorderLayout.NORTH);

        // ====== Trung tâm: bảng + khu vực cập nhật ======
        JPanel centerPanel = new JPanel(new BorderLayout(0, 10));

        tableModel = new DefaultTableModel(
                new String[] { "Mã", "Tên thiết bị", "Loại", "Tình trạng", "Giá nhập", "Ghi chú" }, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        tblDevice = new JTable(tableModel);
        tblDevice.setRowHeight(22);

        JScrollPane scrollPane = new JScrollPane(tblDevice);
        scrollPane.setBorder(
                BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(), "Danh sách thiết bị"));

        // ====== Panel "Thông tin chi tiết & Cập nhật" – CHỈ CÒN 2 MỤC ======
        JPanel updatePanelWrapper = new JPanel(new BorderLayout());
        JPanel updatePanel = new JPanel(new GridBagLayout());
        updatePanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(),
                "Thông tin chi tiết & Cập nhật"));

        // txtDeviceId dùng ẩn để lấy mã khi cập nhật
        txtDeviceId = new JTextField(10);
        txtDeviceId.setVisible(false); // không add vào layout

        txtNote = new JTextField(25);
        cboEditStatus = new JComboBox<>();

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.anchor = GridBagConstraints.WEST;

        // Dòng 0: Tình trạng
        gbc.gridx = 0;
        gbc.gridy = 0;
        updatePanel.add(new JLabel("Tình trạng:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        updatePanel.add(cboEditStatus, gbc);

        // Dòng 1: Ghi chú
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        updatePanel.add(new JLabel("Ghi chú:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        updatePanel.add(txtNote, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnUpdateStatus = new JButton("Cập nhật Trạng thái");
        btnPanel.add(btnUpdateStatus);

        updatePanelWrapper.add(updatePanel, BorderLayout.CENTER);
        updatePanelWrapper.add(btnPanel, BorderLayout.SOUTH);

        centerPanel.add(scrollPane, BorderLayout.CENTER);
        centerPanel.add(updatePanelWrapper, BorderLayout.SOUTH);

        add(centerPanel, BorderLayout.CENTER);

        setupActions();
    }

    private void setupActions() {
        // Tìm kiếm
        btnSearch.addActionListener(e -> {
            Double min = null, max = null;
            int priceIdx = cboFilterPrice.getSelectedIndex();
            if (priceIdx == 1)
                max = 1000000.0;
            else if (priceIdx == 2) {
                min = 1000000.0;
                max = 5000000.0;
            } else if (priceIdx == 3) {
                min = 5000000.0;
                max = 20000000.0;
            } else if (priceIdx == 4)
                min = 20000000.0;

            int typeId = ((ComboItem) cboFilterType.getSelectedItem()).id;
            int statusId = ((ComboItem) cboFilterStatus.getSelectedItem()).id;
            String key = txtSearchKeyword.getText().trim();

            List<Device> result = deviceService.search(min, max, typeId, statusId, key);

            if (result.isEmpty()) {
                loadDevicesToTable(result);
                if (typeId > 0 && !key.isEmpty()) {
                    JOptionPane.showMessageDialog(this,
                            key + " không nằm trong mục " + ((ComboItem) cboFilterType.getSelectedItem()).label,
                            "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Không tìm thấy thiết bị nào!", "Thông báo",
                            JOptionPane.INFORMATION_MESSAGE);
                }
            } else {
                loadDevicesToTable(result);
            }
        });

        // Click chọn dòng trong bảng
        tblDevice.getSelectionModel().addListSelectionListener(e -> {
            int row = tblDevice.getSelectedRow();
            if (row >= 0) {
                // lưu id ẩn
                txtDeviceId.setText(tableModel.getValueAt(row, 0).toString());

                // chọn tình trạng tương ứng
                String statusName = tableModel.getValueAt(row, 3).toString();
                selectComboByLabel(cboEditStatus, statusName);

                // ghi chú
                Object noteObj = tableModel.getValueAt(row, 5);
                txtNote.setText(noteObj != null ? noteObj.toString() : "");
            }
        });

        // Cập nhật trạng thái + ghi chú
        btnUpdateStatus.addActionListener(e -> {
            try {
                String idStr = txtDeviceId.getText().trim();
                if (idStr.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Chưa chọn thiết bị!", "Lỗi",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }
                int id = Integer.parseInt(idStr);
                int statusId = ((ComboItem) cboEditStatus.getSelectedItem()).id;
                String note = txtNote.getText().trim();
                if (deviceService.updateStatusAndNote(id, statusId, note)) {
                    JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
                    btnSearch.doClick(); // reload theo filter hiện tại
                } else
                    JOptionPane.showMessageDialog(this, "Lỗi cập nhật!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage());
            }
        });

        // Làm mới
        btnRefresh.addActionListener(e -> {
            cboFilterPrice.setSelectedIndex(0);
            cboFilterType.setSelectedIndex(0);
            cboFilterStatus.setSelectedIndex(0);
            txtSearchKeyword.setText("");

            txtDeviceId.setText("");
            txtNote.setText("");
            if (cboEditStatus.getItemCount() > 0) {
                cboEditStatus.setSelectedIndex(0);
            }

            tblDevice.clearSelection();
            loadDevicesToTable(null);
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
}
