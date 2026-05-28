package model;

import java.io.Serializable;

public class DeviceStatus implements Serializable {
	private static final long serialVersionUID = 1L;

	private String id;
	private String name;
	private String note;

	public DeviceStatus() {
	}

	public DeviceStatus(String id, String name, String note) {
		this.id = id;
		this.name = name;
		this.note = note;
	}

	// Nếu bạn dùng constructor không có id khi thêm mới:
	public DeviceStatus(String name, String note) {
		this.name = name;
		this.note = note;
	}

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

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}

	@Override
	public String toString() {
		return name;
	}
}
