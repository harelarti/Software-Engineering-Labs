<div dir="rtl">

# מעבדה 5 – MySQL: מערכת לניהול מלאי ורכש

**מגישים:** הראל טימור 329096721, גיא בלומנפלד 331823377

**קישור ל־repo (ענף lab5):**
<https://github.com/harelarti/Software-Engineering-Labs/tree/lab5>

קובץ ההגשה: `329096721_331823377.zip`, ובו `init.sql` ו־17 קבצי `qXX_solution.sql` (בלי תיקייה בתוך ה־zip).

## מבנה הטבלאות (init.sql)

| טבלה | מפתח ראשי | מפתחות זרים | אילוצים נוספים |
|---|---|---|---|
| `Suppliers` | `SupplierID` | – | `ContactEmail` ייחודי |
| `Products` | `ProductID` | `SupplierID` ← `Suppliers` | מחיר ומלאי ≥ 0 |
| `Customers` | `CustomerID` | – | `Email` ייחודי |
| `Orders` | `OrderID` | `CustomerID` ← `Customers`, `ProductID` ← `Products` | כמות > 0, `OrderDate` מסוג `DATE` |

**נורמליזציה:** כל עובדה נשמרת במקום אחד. פרטי הספק (שם, עיר, אימייל) נמצאים רק ב־`Suppliers`, והמוצר שומר רק את `SupplierID`. הזמנה שומרת רק מזהה לקוח ומזהה מוצר ולא את השם, העיר או המחיר. כך שינוי של עיר ספק או אימייל לקוח נעשה בשורה אחת, והמפתחות הזרים מונעים הזמנה של לקוח או מוצר שלא קיימים. הטבלאות נוצרות לפי סדר התלות: ספקים, מוצרים, לקוחות, הזמנות.

## השאילתות והתוצאות

**1. כל המוצרים ממוינים לפי מחיר בסדר עולה**
```sql
SELECT * FROM Products ORDER BY Price ASC;
```
Mouse 100, Keyboard 150, Headphones 250, Webcam 300, External Hard Drive 400, Desk Chair 700, Printer 800, Monitor 1200, Smartphone 3000, Laptop 5000.

**2. ספקים בתל אביב**
```sql
SELECT * FROM Suppliers WHERE City = 'Tel Aviv' ORDER BY SupplierID;
```
Tech Supplies Ltd (101), Gadget Hub (104).

**3. לקוחות שהזמינו לפחות פעם אחת**
```sql
SELECT DISTINCT c.CustomerName
FROM Customers c
JOIN Orders o ON o.CustomerID = c.CustomerID
ORDER BY c.CustomerName;
```
כל חמשת הלקוחות. `DISTINCT` כדי שלקוח עם שתי הזמנות יופיע פעם אחת.

**4. מוצרים שהוזמנו ביותר מ־4 יחידות**
```sql
SELECT DISTINCT p.ProductName
FROM Products p
JOIN Orders o ON o.ProductID = p.ProductID
WHERE o.Quantity > 4;
```
Keyboard (הזמנה 303, 5 יחידות).

**5. המוצר היקר ביותר במלאי**
```sql
SELECT ProductName, Price
FROM Products
WHERE StockQuantity > 0
ORDER BY Price DESC
LIMIT 1;
```
Laptop, 5000.

**6. סך כל היחידות במלאי**
```sql
SELECT SUM(StockQuantity) AS TotalStock FROM Products;
```
273.

**7. ספקים והמוצרים שלהם, לפי שם ספק ואז שם מוצר**
```sql
SELECT s.SupplierName, p.ProductName
FROM Suppliers s
JOIN Products p ON p.SupplierID = s.SupplierID
ORDER BY s.SupplierName, p.ProductName;
```
Gadget Hub: Desk Chair, Mouse · Mobile World: Headphones, Smartphone, Webcam · Office Essentials: Keyboard, Printer · Tech Supplies Ltd: External Hard Drive, Laptop, Monitor.

**8. לקוחות שגרים באותה עיר כמו ספק של מוצר שהזמינו**
```sql
SELECT DISTINCT c.CustomerID, c.CustomerName, c.City, c.Email
FROM Customers c
JOIN Orders o    ON o.CustomerID = c.CustomerID
JOIN Products p  ON p.ProductID = o.ProductID
JOIN Suppliers s ON s.SupplierID = p.SupplierID
WHERE c.City = s.City
ORDER BY c.CustomerID;
```
Alice Cohen, Bob Levy, Carol Segal, David King. ‏Eve Green (באר שבע) לא מופיעה כי אין ספק בבאר שבע.

**9. מספר המוצרים של כל ספק**
```sql
SELECT s.SupplierID, s.SupplierName, COUNT(p.ProductID) AS ProductCount
FROM Suppliers s
LEFT JOIN Products p ON p.SupplierID = s.SupplierID
GROUP BY s.SupplierID, s.SupplierName
ORDER BY s.SupplierID;
```
Tech Supplies Ltd 3, Mobile World 3, Office Essentials 2, Gadget Hub 2. ‏`LEFT JOIN` כדי שספק בלי מוצרים יופיע עם 0.

**10. הזמנות בין 1 בינואר 2024 ל־28 בפברואר 2024**
```sql
SELECT *
FROM Orders
WHERE OrderDate BETWEEN '2024-01-01' AND '2024-02-28'
ORDER BY OrderDate;
```
7 הזמנות: 301, 304, 306, 309, 302, 307, 305. ‏`BETWEEN` כולל את שני הקצוות.

**11. שם לקוח, שם מוצר ותאריך לכל הזמנה בשנת 2024**
```sql
SELECT c.CustomerName, p.ProductName, o.OrderDate
FROM Orders o
JOIN Customers c ON c.CustomerID = o.CustomerID
JOIN Products p  ON p.ProductID = o.ProductID
WHERE YEAR(o.OrderDate) = 2024
ORDER BY c.CustomerName, o.OrderDate;
```
כל 10 ההזמנות.

**12. מספר היחידות שהזמין כל לקוח, בסדר יורד**
```sql
SELECT c.CustomerID, c.CustomerName, COALESCE(SUM(o.Quantity), 0) AS TotalQuantity
FROM Customers c
LEFT JOIN Orders o ON o.CustomerID = c.CustomerID
GROUP BY c.CustomerID, c.CustomerName
ORDER BY TotalQuantity DESC, c.CustomerName;
```
Eve Green 7, Carol Segal 6, Alice Cohen 3, Bob Levy 3, David King 2.

**13. הלקוח עם הכי הרבה הזמנות**
```sql
SELECT c.CustomerID, c.CustomerName, COUNT(*) AS OrderCount
FROM Customers c
JOIN Orders o ON o.CustomerID = c.CustomerID
GROUP BY c.CustomerID, c.CustomerName
ORDER BY OrderCount DESC, c.CustomerID
LIMIT 1;
```
Alice Cohen, 2 הזמנות. בנתונים לכל הלקוחות יש בדיוק 2 הזמנות, אז שובר השוויון הוא המזהה הנמוך ביותר.

**14. ספקים שסיפקו מוצר שמחירו מעל 1000 ש"ח**
```sql
SELECT DISTINCT s.SupplierID, s.SupplierName
FROM Suppliers s
JOIN Products p ON p.SupplierID = s.SupplierID
WHERE p.Price > 1000
ORDER BY s.SupplierID;
```
Tech Supplies Ltd (Laptop, Monitor), Mobile World (Smartphone).

**15. ערים ומספר הלקוחות והספקים בכל עיר, לפי שם העיר**
```sql
SELECT cities.City,
       (SELECT COUNT(*) FROM Customers c WHERE c.City = cities.City) AS CustomerCount,
       (SELECT COUNT(*) FROM Suppliers s WHERE s.City = cities.City) AS SupplierCount
FROM (SELECT City FROM Customers UNION SELECT City FROM Suppliers) AS cities
ORDER BY cities.City;
```

| City | CustomerCount | SupplierCount |
|---|---|---|
| Be'er Sheva | 1 | 0 |
| Haifa | 1 | 1 |
| Jerusalem | 1 | 1 |
| Tel Aviv | 2 | 2 |

ה־`UNION` אוסף כל עיר שיש בה לקוח או ספק, כך שגם באר שבע (רק לקוח) מופיעה.

**16. לקוחות שהזמינו את אותו מוצר פעמיים או יותר**
```sql
SELECT c.CustomerID, c.CustomerName, p.ProductName, COUNT(*) AS TimesOrdered
FROM Orders o
JOIN Customers c ON c.CustomerID = o.CustomerID
JOIN Products p  ON p.ProductID = o.ProductID
GROUP BY c.CustomerID, c.CustomerName, p.ProductID, p.ProductName
HAVING COUNT(*) >= 2;
```
התוצאה ריקה: אף לקוח לא הזמין את אותו מוצר פעמיים (וזה מה שהטסטר מצפה לו).

**17. שמות המוצרים של ספקים ששמם מכיל את האות s**
```sql
SELECT DISTINCT p.ProductName
FROM Products p
JOIN Suppliers s ON s.SupplierID = p.SupplierID
WHERE LOWER(s.SupplierName) LIKE '%s%'
ORDER BY p.ProductName;
```
External Hard Drive, Keyboard, Laptop, Monitor, Printer (מ־Tech Supplies Ltd ו־Office Essentials).

## תוצאת הטסטר

הקובץ `329096721_331823377.zip` נבדק מול MySQL 8.4 עם קוד הבדיקה של `MySQLTester.jar`:

</div>

```
 1  The four tables are present in the database   PASS
 2  The products table is initialized correctly   PASS
 3  The suppliers table is initialized correctly  PASS
 4  The customers table is initialized correctly  PASS
 5  Query 1                                       PASS
 6  Query 2                                       PASS
 7  Query 3                                       PASS
 8  Query 4                                       PASS
 9  Query 5                                       PASS
10  Query 6                                       PASS
11  Query 7                                       PASS
12  Query 8                                       PASS
13  Query 9                                       PASS
14  Query 10                                      PASS
15  Query 11                                      PASS
16  Query 12                                      PASS
17  Query 13                                      PASS
18  Query 14                                      PASS
19  Query 15                                      PASS
20  Query 16                                      PASS
21  Query 17                                      PASS
Passed: 21/21 (Grade: 100.00). IDs: 329096721, 331823377
```

<div dir="rtl">

## צילומי מסך

ההרצה נעשתה ב־Windows מול שרת MySQL 8.4.9 חדש שהוקם למעבדה (שירות `MySQL84`, פורט 3306).

(א) טופס ההתחברות של הטסטר מלא, הסיסמה מוסתרת:

![tester login](screenshots/a-tester-login.png)

(ב) התחברות מוצלחת – "Logged in and ready to test":

![tester connected](screenshots/b-tester-connected.png)

(ג) תוצאות הטסטר אחרי גרירת ה־zip, בראש הטבלה:

![tester results top](screenshots/c-tester-results-top.png)

(ד) תחתית הטבלה – כל 21 הבדיקות עברו, `Passed: 21/21 (Grade: 100.00). IDs: 329096721, 331823377`:

![tester results bottom](screenshots/d-tester-results-bottom.png)

(ה) MySQL Workbench מחובר לשרת: ארבע הטבלאות של `lab5` ותוצאת שאילתה 15:

![workbench](screenshots/e-workbench-tables.png)

</div>
