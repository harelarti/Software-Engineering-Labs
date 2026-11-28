SELECT c.CustomerID, c.CustomerName, COUNT(*) AS OrderCount
FROM Customers c
JOIN Orders o ON o.CustomerID = c.CustomerID
GROUP BY c.CustomerID, c.CustomerName
ORDER BY OrderCount DESC, c.CustomerID
LIMIT 1;
