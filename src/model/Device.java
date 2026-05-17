package model;

public class Device {
	private int id;
	private String name;
	private int typeId; // khóa ngoại sang device_types.id
	private int statusId; // khóa ngoại sang device_statuses.id
	private double price;
	private int quantity;
	private String note;

	public Device() {
	}

	public Device(int id, String name, int typeId, int statusId, double price, int quantity, String note) {
		this.id = id;
		this.name = name;
		this.typeId = typeId;
		this.statusId = statusId;
		this.price = price;
		this.quantity = quantity;
		this.note = note;
	}

	// getter / setter
	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public int getTypeId() {
		return typeId;
	}

	public void setTypeId(int typeId) {
		this.typeId = typeId;
	}

	public int getStatusId() {
		return statusId;
	}

	public void setStatusId(int statusId) {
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
