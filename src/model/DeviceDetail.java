package model;

import java.io.Serializable;
import java.util.List;

public class DeviceDetail implements Serializable {
	private static final long serialVersionUID = 1L;

	private String description;
	private String spec;
	private List<String> images;

	public String getDescription() {
		return description;
	}

	public String getSpec() {
		return spec;
	}

	public List<String> getImages() {
		return images;
	}

	@Override
	public String toString() {
		return "DeviceDetail{" + "description='" + description + '\'' + ", spec='" + spec + '\'' + ", images=" + images
				+ '}';
	}
}
