package service;

import dao.ReportDAO;
import model.ReportSummary;
import model.StatisticItem;
import java.util.List;

public class ReportService {

	private final ReportDAO reportDAO = new ReportDAO();

	public ReportSummary getSummary() {
		return reportDAO.getSummary();
	}

	public List<StatisticItem> getByType() {
		return reportDAO.getByType();
	}

	public List<StatisticItem> getByStatus() {
		return reportDAO.getByStatus();
	}
}