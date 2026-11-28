SELECT ProductName, Price
FROM Products
WHERE StockQuantity > 0
ORDER BY Price DESC
LIMIT 1;
