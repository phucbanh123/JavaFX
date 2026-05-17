
package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;

import model.ReportSummary;
import model.StatisticItem;
import service.ReportService;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartMouseEvent;
import org.jfree.chart.ChartMouseListener;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.CategoryLabelPositions;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.entity.ChartEntity;
import org.jfree.chart.entity.PieSectionEntity;
import org.jfree.chart.labels.StandardCategoryItemLabelGenerator;
import org.jfree.chart.labels.StandardPieSectionLabelGenerator;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

public class ReportPanel extends JPanel {

	private static final long serialVersionUID = 1L;
	private final ReportService reportService = new ReportService();
	private final service.DeviceService deviceService = new service.DeviceService();

	// UI Components
	private JLabel lblTotalDevicesValue;
	private JLabel lblTotalQuantityValue;
	private JLabel lblTotalValueValue;

	// Bảng 1: Thống kê tổng
	private DefaultTableModel typeModel;
	private JTable tblByType;
	private TableRowSorter<DefaultTableModel> rowSorter;

	// Bảng 2: Chi tiết thiết bị
	private DefaultTableModel detailModel;
	private JTable tblDetails;

	private ChartPanel pieChartPanel;
	private ChartPanel barChartPanel;

	// Formatters
	private final DecimalFormat numberFormat = new DecimalFormat("#,##0");
	private final DecimalFormat moneyFormat = new DecimalFormat("#,##0 VNĐ");

	// Fonts & Colors
	private final Font fontCardValue = new Font("Segoe UI", Font.BOLD, 24);
	private final Font fontCardLabel = new Font("Segoe UI", Font.PLAIN, 14);
	private final Font fontHeader = new Font("Segoe UI", Font.BOLD, 15);
	private final Font fontChartAxis = new Font("Segoe UI", Font.BOLD, 13);
	private final Font fontChartLabel = new Font("Segoe UI", Font.PLAIN, 11);
	private final Font fontTable = new Font("Segoe UI", Font.PLAIN, 13);

	private final Color colorBlue = new Color(0, 120, 215);
	private final Color colorGreen = new Color(16, 124, 16);
	private final Color colorOrange = new Color(255, 140, 0);
	private final Color colorDarkText = new Color(50, 50, 50);

	public ReportPanel() {
		setLayout(new BorderLayout(10, 10));
		setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		setBackground(new Color(240, 240, 240));
		initUI();
		loadData();
	}

	private void initUI() {
		// === TOOLBAR ===
		JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		toolbar.setOpaque(false);
		JButton btnReload = createButtonStyle("Làm mới", new Color(100, 100, 100));
		btnReload.addActionListener(e -> resetFilter());
		JButton btnExport = createButtonStyle("Xuất Excel", new Color(0, 153, 51));
		btnExport.addActionListener(this::exportToExcel);
		toolbar.add(btnReload);
		toolbar.add(btnExport);
		add(toolbar, BorderLayout.PAGE_START);

		// === MAIN CONTENT ===
		JPanel mainContent = new JPanel(new BorderLayout(10, 10));
		mainContent.setOpaque(false);
		add(mainContent, BorderLayout.CENTER);

		// === CARDS ===
		JPanel cardPanel = new JPanel();
		cardPanel.setOpaque(false);
		cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.X_AXIS));
		cardPanel.add(createStatCard("TỔNG SỐ THIẾT BỊ", colorBlue));
		cardPanel.add(Box.createRigidArea(new Dimension(10, 0)));
		cardPanel.add(createStatCard("TỔNG SỐ LƯỢNG", colorGreen));
		cardPanel.add(Box.createRigidArea(new Dimension(10, 0)));
		cardPanel.add(createStatCard("TỔNG GIÁ TRỊ", colorOrange));
		mainContent.add(cardPanel, BorderLayout.NORTH);

		// === LEFT: CHARTS ===
		pieChartPanel = new ChartPanel(null);
		barChartPanel = new ChartPanel(null);

		pieChartPanel.addChartMouseListener(new ChartMouseListener() {
			@Override
			public void chartMouseClicked(ChartMouseEvent event) {
				ChartEntity entity = event.getEntity();
				if (entity instanceof PieSectionEntity) {
					PieSectionEntity pieEnt = (PieSectionEntity) entity;
					String typeName = pieEnt.getSectionKey().toString();
					filterTable(typeName);
					loadDetailData(typeName);
				}
			}

			@Override
			public void chartMouseMoved(ChartMouseEvent event) {
			}
		});

		JPanel chartsPanel = new JPanel();
		chartsPanel.setLayout(new BoxLayout(chartsPanel, BoxLayout.Y_AXIS));
		chartsPanel.setOpaque(false);
		chartsPanel.add(createWrapperPanel("Cơ cấu loại thiết bị", pieChartPanel));
		chartsPanel.add(Box.createRigidArea(new Dimension(0, 10)));
		chartsPanel.add(createWrapperPanel("Thống kê theo tình trạng", barChartPanel));

		// === RIGHT: TABLES ===

		// 1. Bảng Tổng
		typeModel = new DefaultTableModel(new String[] { "Loại thiết bị", "Số lượng" }, 0) {
			@Override
			public boolean isCellEditable(int row, int col) {
				return false;
			}
		};
		tblByType = new JTable(typeModel);
		styleTable(tblByType); // Bảng này có 2 cột, cột 1 (Số lượng) sẽ được căn giữa bởi hàm styleTable

		rowSorter = new TableRowSorter<>(typeModel);
		tblByType.setRowSorter(rowSorter);
		JScrollPane scrollSummary = new JScrollPane(tblByType);
		scrollSummary.getViewport().setBackground(Color.WHITE);
		scrollSummary.setBorder(BorderFactory.createEmptyBorder());

		// 2. Bảng Chi tiết
		detailModel = new DefaultTableModel(new String[] { "Tên thiết bị", "Tình trạng", "Số lượng", "Giá tiền" }, 0) {
			@Override
			public boolean isCellEditable(int row, int col) {
				return false;
			}
		};
		tblDetails = new JTable(detailModel);
		styleTable(tblDetails); // Hàm này mặc định căn giữa từ cột 1 trở đi

		// --- CẤU HÌNH CĂN LỀ RIÊNG CHO BẢNG CHI TIẾT ---

		// Cột 0 (Tên): Mặc định là Trái (Left) -> OK

		// Cột 1 (Tình trạng): Chuyển về TRÁI (LEFT) cho đẹp
		DefaultTableCellRenderer leftRenderer = new DefaultTableCellRenderer();
		leftRenderer.setHorizontalAlignment(JLabel.LEFT);
		tblDetails.getColumnModel().getColumn(1).setCellRenderer(leftRenderer);

		// Cột 2 (Số lượng): Giữ nguyên GIỮA (CENTER) (Do hàm styleTable đã set)
		DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
		centerRenderer.setHorizontalAlignment(JLabel.CENTER);
		tblDetails.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);

		// Cột 3 (Giá tiền): Chuyển về PHẢI (RIGHT)
		DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
		rightRenderer.setHorizontalAlignment(JLabel.RIGHT);
		tblDetails.getColumnModel().getColumn(3).setCellRenderer(rightRenderer);

		JScrollPane scrollDetail = new JScrollPane(tblDetails);
		scrollDetail.getViewport().setBackground(Color.WHITE);
		scrollDetail.setBorder(BorderFactory.createEmptyBorder());

		JSplitPane rightSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
				createWrapperPanel("Thống kê tổng", scrollSummary),
				createWrapperPanel("Danh sách chi tiết", scrollDetail));
		rightSplit.setResizeWeight(0.3);
		rightSplit.setDividerSize(5);
		rightSplit.setOpaque(false);
		rightSplit.setBorder(null);

		JSplitPane mainSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, chartsPanel, rightSplit);
		mainSplit.setResizeWeight(0.55);
		mainSplit.setDividerSize(5);
		mainSplit.setOpaque(false);
		mainSplit.setBorder(null);

		mainContent.add(mainSplit, BorderLayout.CENTER);
	}

	// --- LOGIC LOAD DỮ LIỆU ---
	private void filterTable(String keyword) {
		if (keyword == null || keyword.isEmpty()) {
			rowSorter.setRowFilter(null);
		} else {
			try {
				rowSorter.setRowFilter(RowFilter.regexFilter("(?i)" + keyword, 0));
			} catch (Exception e) {
			}
		}
	}

	private void loadDetailData(String type) {
		detailModel.setRowCount(0);
		List<Object[]> list = deviceService.getDevicesByTypeName(type);

		for (Object[] row : list) {
			String name = (String) row[0];
			String status = (String) row[1];
			Integer qty = (Integer) row[2];
			Double price = (Double) row[3];

			detailModel.addRow(new Object[] { name, status, numberFormat.format(qty), moneyFormat.format(price) });
		}
		if (list.isEmpty()) {
			System.out.println("Không tìm thấy thiết bị nào loại: " + type);
		}
	}
	
	private void loadAllDetailData() {
	    detailModel.setRowCount(0);

	    // Lấy toàn bộ thiết bị để hiển thị
	    List<Object[]> list = deviceService.getAllDevicesForReport(); 
	    // (hàm này sẽ viết ở DeviceService / DAO, ở bước 3)

	    for (Object[] row : list) {
	        String name   = (String)  row[0];
	        String status = (String)  row[1];
	        Integer qty   = (Integer) row[2];
	        Double price  = (Double) row[3];

	        detailModel.addRow(new Object[] {
	                name,
	                status,
	                numberFormat.format(qty),
	                moneyFormat.format(price)
	        });
	    }
	}
	
	private void resetFilter() {
		rowSorter.setRowFilter(null);

		loadData();
	}

	private void exportToExcel(ActionEvent e) {
	    String defaultName = "BaoCaoThongKe";

	    JFileChooser fileChooser = new JFileChooser();
	    fileChooser.setDialogTitle("Xuất Excel (" + defaultName + ")");
	    fileChooser.setSelectedFile(new File(defaultName + ".csv")); // dùng .csv
	    fileChooser.setFileFilter(new FileNameExtensionFilter("CSV (Excel)", "csv"));

	    if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
	        File file = fileChooser.getSelectedFile();
	        if (!file.getName().toLowerCase().endsWith(".csv")) {
	            file = new File(file.getParentFile(), file.getName() + ".csv");
	        }

	        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
	            // BOM UTF-8 để Excel đọc được tiếng Việt
	            bw.write("\ufeff");

	            // ================= PHẦN 1: THỐNG KÊ TỔNG =================
	            bw.write("Thống kê tổng");
	            bw.newLine();

	            // Header bảng Thống kê tổng
	            for (int col = 0; col < tblByType.getColumnCount(); col++) {
	                if (col > 0) bw.write(',');
	                String header = tblByType.getColumnName(col);
	                bw.write(header.replace(",", " "));
	            }
	            bw.newLine();

	            // Dữ liệu bảng Thống kê tổng
	            for (int row = 0; row < tblByType.getRowCount(); row++) {
	                for (int col = 0; col < tblByType.getColumnCount(); col++) {
	                    if (col > 0) bw.write(',');
	                    Object val = tblByType.getValueAt(row, col);
	                    String str = (val == null ? "" : val.toString());
	                    bw.write(str.replace(",", " "));
	                }
	                bw.newLine();
	            }

	            // Dòng trống ngăn cách 2 phần
	            bw.newLine();

	            // ================= PHẦN 2: DANH SÁCH CHI TIẾT =================
	            bw.write("Danh sách chi tiết");
	            bw.newLine();

	            // Header bảng Danh sách chi tiết
	            for (int col = 0; col < tblDetails.getColumnCount(); col++) {
	                if (col > 0) bw.write(',');
	                String header = tblDetails.getColumnName(col);
	                bw.write(header.replace(",", " "));
	            }
	            bw.newLine();

	            // Dữ liệu bảng Danh sách chi tiết
	            for (int row = 0; row < tblDetails.getRowCount(); row++) {
	                for (int col = 0; col < tblDetails.getColumnCount(); col++) {
	                    if (col > 0) bw.write(',');
	                    Object val = tblDetails.getValueAt(row, col);
	                    String str = (val == null ? "" : val.toString());
	                    bw.write(str.replace(",", " "));
	                }
	                bw.newLine();
	            }

	            bw.flush();
	            JOptionPane.showMessageDialog(this, "Đã xuất file: " + file.getName());
	        } catch (IOException ex) {
	            ex.printStackTrace();
	            JOptionPane.showMessageDialog(this,
	                    "Lỗi khi xuất file!\n" + ex.getMessage(),
	                    "Lỗi",
	                    JOptionPane.ERROR_MESSAGE);
	        }
	    }
	}




	// --- HELPER UI ---
	private JButton createButtonStyle(String text, Color bg) {
		JButton btn = new JButton(text);
		btn.setBackground(bg);
		btn.setForeground(Color.WHITE);
		btn.setFocusPainted(false);
		btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
		btn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
		btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
		return btn;
	}

	private JPanel createWrapperPanel(String title, Component content) {
		JPanel p = new JPanel(new BorderLayout());
		p.setBackground(Color.WHITE);
		p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
				BorderFactory.createEmptyBorder(5, 5, 5, 5)));
		JLabel lblTitle = new JLabel(title);
		lblTitle.setFont(fontHeader);
		lblTitle.setForeground(colorDarkText);
		lblTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0));
		p.add(lblTitle, BorderLayout.NORTH);
		p.add(content, BorderLayout.CENTER);
		return p;
	}

	private JPanel createStatCard(String label, Color bgColor) {
		JPanel card = new JPanel();
		card.setBackground(bgColor);
		card.setPreferredSize(new Dimension(200, 90));
		card.setMaximumSize(new Dimension(Short.MAX_VALUE, 90));
		card.setLayout(new BorderLayout());
		card.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
		JLabel lbl = new JLabel(label);
		lbl.setForeground(new Color(255, 255, 255, 220));
		lbl.setFont(fontCardLabel);
		JLabel val = new JLabel("0");
		val.setForeground(Color.WHITE);
		val.setFont(fontCardValue);
		val.setHorizontalAlignment(SwingConstants.RIGHT);
		card.add(lbl, BorderLayout.NORTH);
		card.add(val, BorderLayout.CENTER);
		if (label.contains("THIẾT BỊ"))
			lblTotalDevicesValue = val;
		else if (label.contains("SỐ LƯỢNG"))
			lblTotalQuantityValue = val;
		else if (label.contains("GIÁ TRỊ"))
			lblTotalValueValue = val;
		return card;
	}

	private void styleTable(JTable table) {
		table.setRowHeight(28);
		table.setFont(fontTable);
		table.setGridColor(new Color(230, 230, 230));
		table.setShowVerticalLines(false);
		table.setIntercellSpacing(new Dimension(0, 0));
		JTableHeader header = table.getTableHeader();
		header.setFont(fontHeader);
		header.setBackground(new Color(245, 245, 245));
		header.setForeground(Color.BLACK);
		header.setPreferredSize(new Dimension(0, 30));

		// Mặc định căn giữa cho các cột từ index 1 trở đi
		// Tuy nhiên sẽ được ghi đè (override) cụ thể trong initUI
		DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
		centerRenderer.setHorizontalAlignment(JLabel.CENTER);
		for (int i = 1; i < table.getColumnCount(); i++) {
			table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
		}
	}

	private void loadData() {
		ReportSummary summary = reportService.getSummary();
		if (summary != null) {
			lblTotalDevicesValue.setText(numberFormat.format(summary.getTotalDevices()));
			lblTotalQuantityValue.setText(numberFormat.format(summary.getTotalQuantity()));
			lblTotalValueValue.setText(moneyFormat.format(summary.getTotalValue()));
		}

		List<StatisticItem> byType = reportService.getByType();
		DefaultPieDataset<String> pieDataset = new DefaultPieDataset<>();
		if (byType != null) {
			typeModel.setRowCount(0);
			for (StatisticItem item : byType) {
				pieDataset.setValue(item.getName(), item.getCount());
				typeModel.addRow(new Object[] { item.getName(), item.getCount() });
			}
		}
		JFreeChart pieChart = ChartFactory.createPieChart("", pieDataset, true, true, false);
		customizePieChart(pieChart);
		pieChartPanel.setChart(pieChart);

		List<StatisticItem> byStatus = reportService.getByStatus();
		DefaultCategoryDataset barDataset = new DefaultCategoryDataset();
		if (byStatus != null) {
			for (StatisticItem item : byStatus) {
				barDataset.addValue(item.getCount(), "Số lượng", item.getName());
			}
		}
		JFreeChart barChart = ChartFactory.createBarChart("", "", "", barDataset, PlotOrientation.VERTICAL, false, true,
				false);
		customizeBarChart(barChart);
		barChartPanel.setChart(barChart);
		loadAllDetailData();
	}

	private void customizePieChart(JFreeChart chart) {
		chart.setTextAntiAlias(true);
		chart.setAntiAlias(true);
		@SuppressWarnings("unchecked")
		PiePlot<String> plot = (PiePlot<String>) chart.getPlot();
		plot.setBackgroundPaint(Color.WHITE);
		plot.setOutlineVisible(false);
		plot.setLabelGenerator(new StandardPieSectionLabelGenerator("{0}: {1}", NumberFormat.getNumberInstance(),
				NumberFormat.getPercentInstance()));
		plot.setLabelFont(fontChartLabel);
		plot.setLabelBackgroundPaint(null);
		plot.setLabelOutlinePaint(null);
		plot.setLabelShadowPaint(null);
		chart.setBorderVisible(false);
		chart.getLegend().setItemFont(fontTable);
		chart.getLegend().setBorder(0.0, 0.0, 0.0, 0.0);
	}

	private void customizeBarChart(JFreeChart chart) {
		chart.setTextAntiAlias(true);
		chart.setAntiAlias(true);
		CategoryPlot plot = chart.getCategoryPlot();
		plot.setBackgroundPaint(Color.WHITE);
		plot.setRangeGridlinePaint(new Color(230, 230, 230));
		plot.setOutlineVisible(false);
		CategoryAxis domainAxis = plot.getDomainAxis();
		domainAxis.setTickLabelFont(fontChartAxis);
		domainAxis.setTickLabelPaint(colorDarkText);
		domainAxis.setCategoryLabelPositions(CategoryLabelPositions.UP_45);
		NumberAxis rangeAxis = (NumberAxis) plot.getRangeAxis();
		rangeAxis.setStandardTickUnits(NumberAxis.createIntegerTickUnits());
		rangeAxis.setUpperMargin(0.20);
		rangeAxis.setTickLabelFont(fontChartAxis);
		BarRenderer renderer = (BarRenderer) plot.getRenderer();
		try {
			renderer.setBarPainter(new StandardBarPainter());
			renderer.setShadowVisible(false);
		} catch (Exception e) {
		}
		renderer.setSeriesPaint(0, new Color(51, 153, 255));
		renderer.setSeriesItemLabelGenerator(0, new StandardCategoryItemLabelGenerator());
		renderer.setSeriesItemLabelsVisible(0, true);
		renderer.setSeriesItemLabelFont(0, fontChartAxis);
		renderer.setSeriesItemLabelPaint(0, Color.BLACK);
		chart.setBorderVisible(false);
	}
}