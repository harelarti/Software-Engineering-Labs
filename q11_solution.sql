SELECT c.CustomerName, p.ProductName, o.OrderDate
FROM Orders o
JOIN Customers c ON c.CustomerID = o.CustomerID
JOIN Products p  ON p.ProductID = o.ProductID
WHERE YEAR(o.OrderDate) = 2024
ORDER BY c.CustomerName, o.OrderDate;
