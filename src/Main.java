import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;

/**
 * Entry point for the Coffee Shop POS Capstone application.
 * Integrates Encapsulation, Inheritance, Abstraction, Polymorphism, Exception Handling, and File I/O.
 * Run without arguments for interactive POS mode, or pass --demo for automated showcase.
 */
public class Main {
    private static final String MENU_FILE = "data/menu.csv";
    private static final String SALES_FILE = "data/sales_history.txt";

    private static int orderSequence = 1;
    private static int paymentSequence = 1;

    public static void main(String[] args) {
        FileStorageService storage = new FileStorageService();
        CheckoutService checkoutService = new CheckoutService();
        List<MenuItem> menuCatalog = storage.loadMenu(MENU_FILE);

        if (args.length > 0 && "--demo".equalsIgnoreCase(args[0])) {
            runDemoMode(menuCatalog, storage, checkoutService);
            return;
        }

        runInteractivePos(menuCatalog, storage, checkoutService);
    }

    private static void runInteractivePos(List<MenuItem> menuCatalog,
                                          FileStorageService storage,
                                          CheckoutService checkoutService) {
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        OrderCart cart = new OrderCart(nextOrderId());

        boolean running = true;
        while (running) {
            printMainMenu(cart);
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    displayCatalog(menuCatalog);
                    break;
                case "2":
                    handleAddToCart(scanner, menuCatalog, cart);
                    break;
                case "3":
                    handleRemoveFromCart(scanner, cart);
                    break;
                case "4":
                    cart.printReceipt();
                    break;
                case "5":
                    if (handleCheckout(scanner, cart, checkoutService, storage)) {
                        cart = new OrderCart(nextOrderId());
                    }
                    break;
                case "6":
                    storage.readSalesHistory(SALES_FILE);
                    break;
                case "7":
                    handleAddNewMenuItem(scanner, menuCatalog, storage);
                    break;
                case "0":
                    running = false;
                    System.out.println("ขอบคุณที่ใช้บริการ Coffee Shop POS!");
                    break;
                default:
                    System.out.println("[Warning] กรุณาเลือกเมนู 0 - 7 เท่านั้น");
            }
        }
    }

    private static void runDemoMode(List<MenuItem> menuCatalog,
                                    FileStorageService storage,
                                    CheckoutService checkoutService) {
        System.out.println("====================================================");
        System.out.println("   COFFEE SHOP POS - CAPSTONE AUTOMATED DEMO");
        System.out.println("====================================================");
        displayCatalog(menuCatalog);

        // 1. Test Exception Handling on empty cart & invalid removal
        System.out.println();
        System.out.println("=== 1. ทดสอบ Exception Handling (try-catch) ===");
        OrderCart cart = new OrderCart(nextOrderId());
        try {
            checkoutService.checkout(cart, new MemberDiscount(),
                new CashPayment(nextPaymentId(), 100.0), storage, SALES_FILE);
        } catch (InvalidOrderException | InsufficientPaymentException e) {
            System.out.println("[Caught Exception] " + e.getMessage());
        }

        try {
            cart.removeItem("X999");
        } catch (InvalidOrderException e) {
            System.out.println("[Caught Exception] " + e.getMessage());
        }

        // 2. Add Beverage & Bakery items into the same OrderCart (Polymorphism)
        System.out.println();
        System.out.println("=== 2. เพิ่ม Beverage และ Bakery ลงตะกร้า + ลบ 1 รายการ ===");
        try {
            cart.addItem(new Beverage("B002", "Iced Latte", 65.0, "Coffee", 50, true));
            cart.addItem(new Beverage("B004", "Hot Matcha", 60.0, "Tea", 0, false));
            cart.addItem(new Bakery("K001", "Croissant", 75.0, "Bakery", true));
            cart.addItem(new Bakery("K002", "Chocolate Brownie", 85.0, "Bakery", false));
            cart.removeItem("K002");
        } catch (InvalidOrderException e) {
            System.out.println("[Caught Exception] " + e.getMessage());
        }

        // 3. Test InsufficientPaymentException before succeeding
        System.out.println();
        System.out.println("=== 3. ทดสอบ InsufficientPaymentException (เงินสดไม่พอ) ===");
        Discountable memberDiscount = new MemberDiscount("Gold", 0.10);
        try {
            checkoutService.checkout(cart, memberDiscount,
                new CashPayment(nextPaymentId(), 100.0), storage, SALES_FILE);
        } catch (InvalidOrderException | InsufficientPaymentException e) {
            System.out.println("[Caught Exception] " + e.getMessage());
        }

        // 4. Successful checkout #1: MemberDiscount + CashPayment -> saved to File I/O
        System.out.println();
        System.out.println("=== 4. ชำระเงินสำเร็จ #1 (MemberDiscount + CashPayment) ===");
        try {
            checkoutService.checkout(cart, memberDiscount,
                new CashPayment(nextPaymentId(), 500.0), storage, SALES_FILE);
        } catch (InvalidOrderException | InsufficientPaymentException e) {
            System.out.println("[Caught Exception] " + e.getMessage());
        }

        // 5. Successful checkout #2: CouponDiscount + PromptPayPayment -> saved to File I/O
        System.out.println();
        System.out.println("=== 5. ชำระเงินสำเร็จ #2 (CouponDiscount + PromptPayPayment) ===");
        OrderCart cart2 = new OrderCart(nextOrderId());
        try {
            cart2.addItem(new Beverage("B001", "Espresso", 60.0, "Coffee", 100, false));
            cart2.addItem(new Bakery("K003", "Blueberry Muffin", 70.0, "Bakery", true));
            checkoutService.checkout(cart2, new CouponDiscount("COFFEE20", 20.0, 100.0),
                new PromptPayPayment(nextPaymentId(), "089-xxx-1234", 110.0), storage, SALES_FILE);
        } catch (InvalidOrderException | InsufficientPaymentException e) {
            System.out.println("[Caught Exception] " + e.getMessage());
        }

        // 6. Read back persisted sales history from file
        System.out.println();
        System.out.println("=== 6. อ่านประวัติการขายย้อนหลังจากไฟล์ (File I/O) ===");
        storage.readSalesHistory(SALES_FILE);
    }

    private static void printMainMenu(OrderCart cart) {
        System.out.println();
        System.out.printf("===== COFFEE SHOP POS (%s | %d รายการ | %.2f บาท) =====%n",
            cart.getOrderId(), cart.getItems().size(), cart.getGrandTotal());
        System.out.println("1. แสดงเมนูร้านกาแฟ");
        System.out.println("2. เพิ่มสินค้าลงตะกร้า");
        System.out.println("3. ลบสินค้าออกจากตะกร้า");
        System.out.println("4. ดูตะกร้า / พิมพ์ใบเสร็จชั่วคราว");
        System.out.println("5. ชำระเงินและบันทึกใบเสร็จ");
        System.out.println("6. ดูประวัติการขาย (File I/O)");
        System.out.println("7. เพิ่มเมนูใหม่ลงไฟล์เมนู");
        System.out.println("0. ออกจากโปรแกรม");
        System.out.print("เลือกทำรายการ: ");
    }

    private static void displayCatalog(List<MenuItem> menuCatalog) {
        System.out.println("=== เมนูร้านกาแฟ (โหลดจาก " + MENU_FILE + ") ===");
        for (MenuItem item : menuCatalog) {
            item.displayInfo();
        }
    }

    private static void handleAddToCart(Scanner scanner, List<MenuItem> menuCatalog, OrderCart cart) {
        System.out.print("กรอกรหัสเมนูที่ต้องการสั่ง (เช่น B001, K001): ");
        String targetId = scanner.nextLine().trim();

        try {
            MenuItem template = findById(menuCatalog, targetId);
            if (template == null) {
                throw new InvalidOrderException("ไม่พบรหัสเมนู \"" + targetId + "\" ในรายการ");
            }

            if (template instanceof Beverage) {
                System.out.print("ระดับความหวาน (0 / 50 / 100): ");
                int sweetness = Integer.parseInt(scanner.nextLine().trim());
                System.out.print("สั่งแบบเย็น (+5 บาท) หรือไม่? (y/n): ");
                boolean isIced = scanner.nextLine().trim().equalsIgnoreCase("y");
                cart.addItem(new Beverage(template.getItemId(), template.getItemName(),
                    template.getPrice(), template.getCategory(), sweetness, isIced));
            } else if (template instanceof Bakery) {
                System.out.print("ต้องการอุ่นร้อนหรือไม่? (y/n): ");
                boolean isWarmed = scanner.nextLine().trim().equalsIgnoreCase("y");
                cart.addItem(new Bakery(template.getItemId(), template.getItemName(),
                    template.getPrice(), template.getCategory(), isWarmed));
            } else {
                cart.addItem(new MenuItem(template.getItemId(), template.getItemName(),
                    template.getPrice(), template.getCategory()));
            }
        } catch (NumberFormatException e) {
            System.out.println("[Error] กรุณากรอกระดับความหวานเป็นตัวเลขเท่านั้น");
        } catch (InvalidOrderException e) {
            System.out.println("[Error] " + e.getMessage());
        }
    }

    private static void handleRemoveFromCart(Scanner scanner, OrderCart cart) {
        System.out.print("กรอกรหัสสินค้าที่ต้องการลบออกจากตะกร้า: ");
        String targetId = scanner.nextLine().trim();
        try {
            cart.removeItem(targetId);
        } catch (InvalidOrderException e) {
            System.out.println("[Error] " + e.getMessage());
        }
    }

    private static boolean handleCheckout(Scanner scanner, OrderCart cart,
                                          CheckoutService checkoutService,
                                          FileStorageService storage) {
        try {
            if (cart.isEmpty()) {
                throw new InvalidOrderException("ตะกร้าสินค้าว่างเปล่า กรุณาเพิ่มสินค้าก่อนชำระเงิน");
            }

            System.out.println("เลือกโปรโมชันส่วนลด: 1) Member 10%  2) Coupon ลด 20 (ครบ 100)  0) ไม่ใช้ส่วนลด");
            System.out.print("เลือก: ");
            String dChoice = scanner.nextLine().trim();
            Discountable discount = null;
            if ("1".equals(dChoice)) {
                discount = new MemberDiscount();
            } else if ("2".equals(dChoice)) {
                discount = new CouponDiscount("COFFEE20", 20.0, 100.0);
            }

            System.out.println("เลือกช่องทางชำระเงิน: 1) เงินสด (Cash)  2) PromptPay QR");
            System.out.print("เลือก: ");
            String pChoice = scanner.nextLine().trim();
            PaymentMethod payment;
            if ("1".equals(pChoice)) {
                System.out.print("กรอกจำนวนเงินสดที่รับมา (บาท): ");
                double cash = Double.parseDouble(scanner.nextLine().trim());
                payment = new CashPayment(nextPaymentId(), cash);
            } else if ("2".equals(pChoice)) {
                System.out.print("กรอกหมายเลข PromptPay: ");
                String ppId = scanner.nextLine().trim();
                System.out.print("กรอกยอดโอนที่ตรวจสอบได้ (บาท): ");
                double transferred = Double.parseDouble(scanner.nextLine().trim());
                payment = new PromptPayPayment(nextPaymentId(), ppId, transferred);
            } else {
                throw new InvalidOrderException("กรุณาเลือกช่องทางชำระเงิน 1 หรือ 2");
            }

            checkoutService.checkout(cart, discount, payment, storage, SALES_FILE);
            return true;
        } catch (NumberFormatException e) {
            System.out.println("[Error] รูปแบบตัวเลขไม่ถูกต้อง กรุณาลองใหม่อีกครั้ง");
        } catch (InvalidOrderException | InsufficientPaymentException e) {
            System.out.println("[Payment Failed] " + e.getMessage());
        }
        return false;
    }

    private static void handleAddNewMenuItem(Scanner scanner, List<MenuItem> menuCatalog,
                                             FileStorageService storage) {
        try {
            System.out.print("ประเภทเมนู (1 = Beverage, 2 = Bakery): ");
            String type = scanner.nextLine().trim();
            System.out.print("รหัสเมนู (เช่น B005): ");
            String id = scanner.nextLine().trim();
            System.out.print("ชื่อเมนู: ");
            String name = scanner.nextLine().trim();
            System.out.print("ราคา (บาท): ");
            double price = Double.parseDouble(scanner.nextLine().trim());
            System.out.print("หมวดหมู่: ");
            String category = scanner.nextLine().trim();

            if (id.isEmpty() || name.isEmpty() || category.isEmpty()) {
                throw new InvalidOrderException("รหัส ชื่อ และหมวดหมู่ต้องไม่เป็นค่าว่าง");
            }

            if ("1".equals(type)) {
                System.out.print("ระดับความหวานเริ่มต้น (0-100): ");
                int sweet = Integer.parseInt(scanner.nextLine().trim());
                System.out.print("เป็นเมนูเย็นหรือไม่? (y/n): ");
                boolean iced = scanner.nextLine().trim().equalsIgnoreCase("y");
                menuCatalog.add(new Beverage(id, name, price, category, sweet, iced));
            } else if ("2".equals(type)) {
                System.out.print("อุ่นร้อนเป็นค่าเริ่มต้นหรือไม่? (y/n): ");
                boolean warmed = scanner.nextLine().trim().equalsIgnoreCase("y");
                menuCatalog.add(new Bakery(id, name, price, category, warmed));
            } else {
                throw new InvalidOrderException("ประเภทเมนูไม่ถูกต้อง");
            }

            storage.saveMenu(MENU_FILE, menuCatalog);
        } catch (NumberFormatException e) {
            System.out.println("[Error] กรุณากรอกราคาหรือตัวเลขให้ถูกต้อง");
        } catch (InvalidOrderException e) {
            System.out.println("[Error] " + e.getMessage());
        }
    }

    private static MenuItem findById(List<MenuItem> catalog, String id) {
        for (MenuItem item : catalog) {
            if (item.getItemId().equalsIgnoreCase(id)) {
                return item;
            }
        }
        return null;
    }

    private static String nextOrderId() {
        return String.format("ORD-2026-%03d", orderSequence++);
    }

    private static String nextPaymentId() {
        return String.format("PAY-%03d", paymentSequence++);
    }
}
