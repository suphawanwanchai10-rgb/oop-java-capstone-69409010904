# oop-java-capstone-69409010904 — Coffee Shop POS System

**Module 5: OOP Capstone Mini-Project**  
รหัสนักศึกษา: `69409010904`

ระบบขายหน้าร้านกาแฟ (**Coffee Shop POS**) ที่บูรณาการแนวคิด **4 เสาหลักของ OOP** จากงานที่ 1–4 ร่วมกับ **Exception Handling (`try-catch` + Custom Exceptions)** และ **File I/O (อ่าน/เขียนไฟล์ CSV และ Log ประวัติการขาย)**

## สถาปัตยกรรมระบบ (UML Architecture)

![Coffee Shop POS UML Architecture](assets/class-diagram.png)

## การบูรณาการ 4 เสาหลัก OOP + Exception Handling + File I/O

1. **Encapsulation (การห่อหุ้มข้อมูล)**:
   - ซ่อนข้อมูลด้วย `private` / `protected` ใน `MenuItem`, `Beverage`, `Bakery`, `OrderCart`, `PaymentMethod`
   - ตรวจสอบความถูกต้องใน Setter เช่น `setPrice(double)` ป้องกันราคาติดลบ/ศูนย์, `setSweetnessLevel(int)` จำกัด `0–100%`, `getItems()` คืนค่าสำเนา `ArrayList`
2. **Inheritance (การสืบทอดคุณสมบัติ)**:
   - `Beverage` และ `Bakery` สืบทอดจาก `MenuItem` และเรียก `super(...)` ใน Constructor
   - `CashPayment` และ `PromptPayPayment` สืบทอดจาก `PaymentMethod`
   - `InvalidOrderException` และ `InsufficientPaymentException` สืบทอดจาก `Exception`
3. **Abstraction (นามธรรม)**:
   - Interface `Discountable` กำหนดสัญญา `applyDiscount(double totalAmount)`
   - Abstract Class `PaymentMethod` กำหนด `getMethodName()` และ `processPayment()`
4. **Polymorphism (พหุสัณฐาน & Open-Closed Principle)**:
   - `OrderCart` เก็บ `ArrayList<MenuItem>` รองรับ `Beverage` และ `Bakery` ร่วมกัน และเรียก `calculatePrice()`, `displayInfo()`, `toCsvRow()` ตามชนิดจริงขณะรัน
   - `CheckoutService.checkout(...)` รับพารามิเตอร์เป็น `Discountable` และ `PaymentMethod` จึงเพิ่มโปรโมชันหรือช่องทางชำระเงินใหม่ได้โดยไม่ต้องแก้ไข `CheckoutService`
5. **Exception Handling (`try-catch`)**:
   - ใช้ Custom Exceptions `InvalidOrderException` (ตะกร้าว่าง, ไม่พบรหัสสินค้า) และ `InsufficientPaymentException` (เงินสดไม่พอ, ยอดโอน QR ไม่ครบ)
   - ดักจับ `NumberFormatException` และ `IOException` ใน `Main` และ `FileStorageService`
6. **File I/O (`FileStorageService`)**:
   - โหลดและบันทึกเมนูร้านกาแฟจากไฟล์ `data/menu.csv`
   - บันทึกประวัติใบเสร็จที่ชำระเงินสำเร็จลงไฟล์ `data/sales_history.txt` และอ่านกลับมาแสดงผลได้

## โครงสร้างโปรเจกต์

```text
oop-java-capstone-69409010904/
├── .gitignore
├── README.md
├── assets/
│   ├── class-diagram.png
│   └── output.png
├── data/
│   ├── menu.csv
│   └── sales_history.txt
└── src/
    ├── MenuItem.java
    ├── Beverage.java
    ├── Bakery.java
    ├── Discountable.java
    ├── MemberDiscount.java
    ├── CouponDiscount.java
    ├── PaymentMethod.java
    ├── CashPayment.java
    ├── PromptPayPayment.java
    ├── InvalidOrderException.java
    ├── InsufficientPaymentException.java
    ├── OrderCart.java
    ├── FileStorageService.java
    ├── CheckoutService.java
    └── Main.java
```

## วิธีคอมไพล์และรันโปรแกรม

### 1. คอมไพล์
```bash
javac -encoding UTF-8 -d out src/*.java
```

### 2. รันโหมดโต้ตอบ (Interactive Console POS)
```bash
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp out Main
```

### 3. รันโหมดสาธิตอัตโนมัติ (Demo Mode)
```bash
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp out Main --demo
```

## ภาพผลลัพธ์การรันโปรแกรม (`--demo`)

![Capstone Demo Output](assets/output.png)
