// model/DeviceType.java
package model;

public class DeviceType {
	private int id;
	private String name;
	private String note;

	public DeviceType() {
	}

	public DeviceType(int id, String name, String note) {
		this.id = id;
		this.name = name;
		this.note = note;
	}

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

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}
}
