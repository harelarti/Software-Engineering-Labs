SELECT DISTINCT c.CustomerName
FROM Customers c
JOIN Orders o ON o.CustomerID = c.CustomerID
ORDER BY c.CustomerName;
