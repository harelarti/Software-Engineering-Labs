SELECT c.CustomerID, c.CustomerName, p.ProductName, COUNT(*) AS TimesOrdered
FROM Orders o
JOIN Customers c ON c.CustomerID = o.CustomerID
JOIN Products p  ON p.ProductID = o.ProductID
GROUP BY c.CustomerID, c.CustomerName, p.ProductID, p.ProductName
HAVING COUNT(*) >= 2;
