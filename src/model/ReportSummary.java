package model;

import java.io.Serializable;

public class ReportSummary implements Serializable {
	private static final long serialVersionUID = 1L;
	private long totalDevices; // tổng số thiết bị (số dòng)
	private long totalQuantity; // tổng số lượng (sum quantity)
	private double totalValue; // tổng giá trị (sum price * quantity)

	public long getTotalDevices() {
		return totalDevices;
	}

	public void setTotalDevices(long totalDevices) {
		this.totalDevices = totalDevices;
	}

	public long getTotalQuantity() {
		return totalQuantity;
	}

	public void setTotalQuantity(long totalQuantity) {
		this.totalQuantity = totalQuantity;
	}

	public double getTotalValue() {
		return totalValue;
	}

	public void setTotalValue(double totalValue) {
		this.totalValue = totalValue;
	}
}
