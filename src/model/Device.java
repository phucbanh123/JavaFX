package model;

import java.io.Serializable;

public class Device implements Serializable {
	private static final long serialVersionUID = 1L;
	private String id; // Đổi từ int sang String
	private String name;
	private String typeId; // Đổi khóa ngoại sang String
	private String statusId; // Đổi khóa ngoại sang String
	private double price;
	private int quantity;
	private String note;

	public Device() {
	}

	public Device(String id, String name, String typeId, String statusId, double price, int quantity, String note) {
		this.id = id;
		this.name = name;
		this.typeId = typeId;
		this.statusId = statusId;
		this.price = price;
		this.quantity = quantity;
		this.note = note;
	}

	// Đổi toàn bộ Getter / Setter của id, typeId, statusId sang String
	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getTypeId() {
		return typeId;
	}

	public void setTypeId(String typeId) {
		this.typeId = typeId;
	}

	public String getStatusId() {
		return statusId;
	}

	public void setStatusId(String statusId) {
		this.statusId = statusId;
	}

	public double getPrice() {
		return price;
	}

	public void setPrice(double price) {
		this.price = price;
	}

	public int getQuantity() {
		return quantity;
	}

	public void setQuantity(int quantity) {
		this.quantity = quantity;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}

}
