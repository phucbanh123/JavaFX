package app;

import java.util.List;
import java.util.Random;

import model.Device;
import model.DeviceStatus;
import model.DeviceType;
import service.DeviceService;
import service.DeviceStatusService;
import service.DeviceTypeService;

public class DataInitializer {
	/**
	 * Hàm tự động tạo dữ liệu mẫu: 5 Loại, 2 Tình trạng và 100 Thiết bị
	 */
	/**
	 * Hàm tự động tạo dữ liệu mẫu: 5 Loại, 2 Tình trạng và 100 Thiết bị thực tế
	 */
	public static void generateSampleData() {
		DeviceTypeService typeService = new DeviceTypeService();
		DeviceStatusService statusService = new DeviceStatusService();
		DeviceService deviceService = new DeviceService();

		// 1. Tạo 5 Loại thiết bị
		String[] typeNames = { "Chuột", "Điện thoại", "Máy tính", "Màn hình", "Bàn phím" };
		for (String name : typeNames) {
			if (!typeService.existsByName(name)) {
				DeviceType dt = new DeviceType();
				dt.setName(name);
				dt.setNote("Tự động tạo");
				typeService.add(dt);
			}
		}
		List<DeviceType> types = typeService.getAll();

		// 2. Tạo 2 Tình trạng
		String[] statusNames = { "Mới", "Cũ" };
		List<DeviceStatus> existingStatuses = statusService.getAll();
		for (String name : statusNames) {
			boolean exists = existingStatuses.stream().anyMatch(s -> s.getName().equalsIgnoreCase(name));
			if (!exists) {
				DeviceStatus ds = new DeviceStatus();
				ds.setName(name);
				ds.setNote("Tự động tạo");
				statusService.add(ds);
			}
		}
		List<DeviceStatus> statuses = statusService.getAll();

		// Danh sách tên thiết bị thật để random
		String[] dienThoaiList = {
				// 6 thiết bị gốc
				"Samsung Galaxy S23 FE", "iPhone 15 Pro Max", "Xiaomi 14", "Oppo Find X7", "Samsung Galaxy S24 Ultra",
				"iPhone 13",
				// 20 thiết bị thêm mới
				"iPhone 15", "iPhone 15 Pro", "iPhone 14 Pro Max", "iPhone 14", "Samsung Galaxy Z Fold 5",
				"Samsung Galaxy Z Flip 5", "Samsung Galaxy S23 Ultra", "Samsung Galaxy A54 5G", "Xiaomi 14 Pro",
				"Xiaomi 13T Pro", "Redmi Note 13 Pro+", "Poco F5 Pro", "Oppo Reno 11 Pro", "Oppo Find N3",
				"Google Pixel 8 Pro", "Google Pixel 8", "Google Pixel 7a", "Vivo X100 Pro", "OnePlus 12",
				"Realme GT 5 Pro" };

		String[] mayTinhList = {
				// 6 thiết bị gốc
				"Lenovo Xiaoxin 14c", "MacBook Pro M3", "Dell XPS 15", "ASUS ROG Zephyrus G14", "HP Spectre x360",
				"ThinkPad X1 Carbon",
				// 20 thiết bị thêm mới
				"MacBook Air M3", "MacBook Air M2", "MacBook Pro 16 inch M3 Max", "Dell XPS 13 Plus",
				"Dell Alienware m16", "Dell Inspiron 16", "ASUS ZenBook 14 OLED", "ASUS TUF Gaming A15",
				"ASUS ROG Strix Scar 16", "HP Envy x360", "HP Omen 16", "HP Victus 15", "Lenovo Legion 5 Pro",
				"Lenovo Legion Slim 5", "Lenovo IdeaPad 5 Pro", "Acer Predator Helios Neo 16", "Acer Nitro 5",
				"Acer Swift X 14", "MSI Stealth 16 Studio", "MSI Katana 15" };

		String[] chuotList = {
				// 5 thiết bị gốc
				"Logitech MX Master 3S", "Razer DeathAdder V3", "Corsair Dark Core", "SteelSeries Rival 3",
				"Apple Magic Mouse",
				// 20 thiết bị thêm mới
				"Logitech G Pro X Superlight 2", "Logitech G502 X Plus", "Logitech G304", "Logitech MX Anywhere 3S",
				"Razer Viper V3 Pro", "Razer Basilisk V3 Pro", "Razer Orochi V2", "Razer Cobra Pro",
				"Corsair Harpoon RGB Wireless", "Corsair Katar Pro", "SteelSeries Aerox 3 Wireless",
				"SteelSeries Prime Mini", "Glorious Model O Wireless", "Glorious Model D", "Zowie EC2-CW",
				"Zowie FK1-C", "Endgame Gear XM2we", "Pulsar X2V2", "Lamzu Atlantis Mini", "HyperX Pulsefire Haste 2" };

		String[] banPhimList = {
				// 5 thiết bị gốc
				"AULA F75 Mechanical", "Keychron Q1", "Logitech MX Keys", "Razer BlackWidow V4", "Corsair K95 RGB",
				// 20 thiết bị thêm mới
				"Keychron K2 Pro", "Keychron V1", "Keychron Q2 Pro", "Logitech G915 TKL", "Logitech G Pro X Keyboard",
				"Logitech MX Mechanical Mini", "Razer Huntsman V3 Pro", "Razer DeathStalker V2 Pro", "Corsair K70 MAX",
				"Corsair K65 RGB Mini", "Akko 3098B", "Akko 5075B Plus", "Wooting 60HE", "SteelSeries Apex Pro TKL",
				"Ducky One 3 Mini", "Leopold FC980M", "Filco Majestouch 2", "Epomaker TH80 Pro", "NuPhy Air75 V2",
				"Royal Kludge RK84" };

		String[] manHinhList = {
				// 5 thiết bị gốc
				"LG UltraGear 27 inch", "Samsung Odyssey G7", "Dell UltraSharp 4K", "ASUS TUF Gaming", "BenQ PD2700U",
				// 20 thiết bị thêm mới
				"LG UltraGear 27GR95QE-B OLED", "LG 27UP850N-W", "LG 24GN650-B", "Samsung Odyssey G9 OLED",
				"Samsung Odyssey G5", "Samsung ViewFinity S8", "Dell Alienware AW3423DWF", "Dell UltraSharp U2723QE",
				"Dell S2722QC", "ASUS ROG Swift OLED PG27AQDM", "ASUS ProArt Display PA279CV", "ASUS ROG Strix XG27AQM",
				"BenQ Zowie XL2546K", "BenQ Zowie XL2411K", "BenQ Mobiuz EX2710S", "Gigabyte M27Q", "Gigabyte G24F 2",
				"MSI Optix MAG274QRF-QD", "MSI G2412", "AOC 24G2SP" };

		// 3. Tạo 100 thiết bị
		List<Device> currentDevices = deviceService.getAll();
		if (currentDevices.size() < 100) {
			Random random = new Random();
			int needed = 100 - currentDevices.size();

			for (int i = 0; i < needed; i++) {
				DeviceType randomType = types.get(random.nextInt(types.size()));
				DeviceStatus randomStatus = statuses.get(random.nextInt(statuses.size()));

				// Chọn tên thật dựa theo loại thiết bị
				String baseName = "";
				String typeName = randomType.getName();
				if (typeName.equalsIgnoreCase("Điện thoại")) {
					baseName = dienThoaiList[random.nextInt(dienThoaiList.length)];
				} else if (typeName.equalsIgnoreCase("Máy tính")) {
					baseName = mayTinhList[random.nextInt(mayTinhList.length)];
				} else if (typeName.equalsIgnoreCase("Chuột")) {
					baseName = chuotList[random.nextInt(chuotList.length)];
				} else if (typeName.equalsIgnoreCase("Bàn phím")) {
					baseName = banPhimList[random.nextInt(banPhimList.length)];
				} else if (typeName.equalsIgnoreCase("Màn hình")) {
					baseName = manHinhList[random.nextInt(manHinhList.length)];
				} else {
					baseName = "Thiết bị " + typeName;
				}

				Device d = new Device();
				// Ghép tên thật với mã SKU để không bao giờ bị trùng tên hoàn toàn
				String skuCode = String.format("SKU-%03d", currentDevices.size() + i + 1);
				d.setName(baseName + " (" + skuCode + ")");

				d.setTypeId(randomType.getId());
				d.setStatusId(randomStatus.getId());

				// Random giá từ 1 triệu đến 30 triệu
				double price = 1000000 + random.nextInt(29000000);
				price = Math.round(price / 10000) * 10000;
				d.setPrice(price);

				// Random số lượng từ 1 đến 50
				d.setQuantity(1 + random.nextInt(50));
				d.setNote("Hàng nhập lô tháng " + (1 + random.nextInt(12)));

				deviceService.add(d);
			}
			System.out.println("Đã tạo thành công " + needed + " thiết bị thật vào file nhị phân!");
		}
	}
}
