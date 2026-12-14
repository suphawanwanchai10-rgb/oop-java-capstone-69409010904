import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles File I/O operations for menu catalog persistence (CSV) and sales history logging.
 * Uses try-with-resources and try-catch to safely recover from I/O or malformed-data errors.
 */
public class FileStorageService {
    private static final DateTimeFormatter TIMESTAMP_FMT =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Loads menu items from a CSV file. Creates a default catalog if the file does not exist.
     *
     * @param filePath path to the menu CSV file
     * @return list of loaded MenuItem objects
     */
    public List<MenuItem> loadMenu(String filePath) {
        List<MenuItem> menuList = new ArrayList<>();
        Path path = Paths.get(filePath);

        if (!Files.exists(path)) {
            System.out.printf("[File I/O] ไม่พบไฟล์เมนู %s — กำลังสร้างเมนูเริ่มต้น...%n", filePath);
            menuList = createDefaultMenu();
            saveMenu(filePath, menuList);
            return menuList;
        }

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                try {
                    MenuItem item = parseMenuLine(trimmed);
                    if (item != null) {
                        menuList.add(item);
                    }
                } catch (IllegalArgumentException e) {
                    System.out.printf("[Warning] ข้ามบรรทัดที่ %d ในไฟล์เมนู (%s): %s%n",
                        lineNumber, trimmed, e.getMessage());
                }
            }
            System.out.printf("[File I/O] โหลดเมนูจาก %s สำเร็จ (%d รายการ)%n", filePath, menuList.size());
        } catch (IOException e) {
            System.out.println("[File I/O Error] ไม่สามารถอ่านไฟล์เมนูได้: " + e.getMessage());
        }
        return menuList;
    }

    /**
     * Saves the menu catalog to a CSV file.
     *
     * @param filePath path to write
     * @param menuList list of menu items to persist
     */
    public void saveMenu(String filePath, List<MenuItem> menuList) {
        Path path = Paths.get(filePath);
        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                for (MenuItem item : menuList) {
                    writer.write(item.toCsvRow());
                    writer.newLine();
                }
            }
            System.out.printf("[File I/O] บันทึกข้อมูลเมนูลง %s เรียบร้อย (%d รายการ)%n",
                filePath, menuList.size());
        } catch (IOException e) {
            System.out.println("[File I/O Error] ไม่สามารถบันทึกไฟล์เมนูได้: " + e.getMessage());
        }
    }

    /**
     * Appends a completed checkout transaction to the sales history log file.
     *
     * @param filePath path to sales history log
     * @param cart     completed OrderCart
     * @param subtotal total before discount
     * @param netTotal final paid amount after discount
     * @param payment  PaymentMethod used
     */
    public void appendSaleRecord(String filePath, OrderCart cart, double subtotal,
                                 double netTotal, PaymentMethod payment) {
        Path path = Paths.get(filePath);
        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            String timestamp = LocalDateTime.now().format(TIMESTAMP_FMT);
            try (BufferedWriter writer = Files.newBufferedWriter(
                    path, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {

                writer.write(String.format("[%s] Order: %s | Payment: %s (%s)",
                    timestamp, cart.getOrderId(), payment.getMethodName(), payment.getPaymentId()));
                writer.newLine();
                for (MenuItem item : cart.getItems()) {
                    writer.write(String.format("  - [%s] %s (%s) : %.2f บาท",
                        item.getItemId(), item.getItemName(), item.getCategory(), item.calculatePrice()));
                    writer.newLine();
                }
                writer.write(String.format("  Subtotal: %.2f บาท | Paid: %.2f บาท", subtotal, netTotal));
                writer.newLine();
                writer.write("----------------------------------------------------");
                writer.newLine();
            }
            System.out.printf("[File I/O] บันทึกประวัติการขายลงไฟล์ %s เรียบร้อย%n", filePath);
        } catch (IOException e) {
            System.out.println("[File I/O Error] ไม่สามารถบันทึกประวัติการขายได้: " + e.getMessage());
        }
    }

    /**
     * Reads and prints all saved sales history records from the given log file.
     *
     * @param filePath path to sales history log
     */
    public void readSalesHistory(String filePath) {
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            System.out.println("[File I/O] ยังไม่มีประวัติการขายที่บันทึกไว้");
            return;
        }

        System.out.println("=== ประวัติการขาย (อ่านจากไฟล์ " + filePath + ") ===");
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            boolean hasContent = false;
            while ((line = reader.readLine()) != null) {
                hasContent = true;
                System.out.println(line);
            }
            if (!hasContent) {
                System.out.println("  (ไฟล์ประวัติการขายยังว่างอยู่)");
            }
        } catch (IOException e) {
            System.out.println("[File I/O Error] ไม่สามารถอ่านประวัติการขายได้: " + e.getMessage());
        }
    }

    private MenuItem parseMenuLine(String line) {
        String[] parts = line.split(",");
        if (parts.length < 5) {
            throw new IllegalArgumentException("จำนวนคอลัมน์ไม่ครบ");
        }
        String type = parts[0].trim().toUpperCase();
        String id = parts[1].trim();
        String name = parts[2].trim();
        double price = Double.parseDouble(parts[3].trim());
        String category = parts[4].trim();

        if ("BEVERAGE".equals(type) && parts.length >= 7) {
            int sweetness = Integer.parseInt(parts[5].trim());
            boolean isIced = Boolean.parseBoolean(parts[6].trim());
            return new Beverage(id, name, price, category, sweetness, isIced);
        }
        if ("BAKERY".equals(type) && parts.length >= 6) {
            boolean isWarmed = Boolean.parseBoolean(parts[5].trim());
            return new Bakery(id, name, price, category, isWarmed);
        }
        return new MenuItem(id, name, price, category);
    }

    private List<MenuItem> createDefaultMenu() {
        List<MenuItem> defaults = new ArrayList<>();
        defaults.add(new Beverage("B001", "Espresso", 60.0, "Coffee", 100, false));
        defaults.add(new Beverage("B002", "Iced Latte", 65.0, "Coffee", 50, true));
        defaults.add(new Beverage("B003", "Green Tea", 55.0, "Tea", 50, true));
        defaults.add(new Bakery("K001", "Croissant", 75.0, "Bakery", true));
        defaults.add(new Bakery("K002", "Chocolate Brownie", 85.0, "Bakery", false));
        return defaults;
    }
}
