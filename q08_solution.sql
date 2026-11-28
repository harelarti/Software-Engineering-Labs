SELECT DISTINCT c.CustomerID, c.CustomerName, c.City, c.Email
FROM Customers c
JOIN Orders o    ON o.CustomerID = c.CustomerID
JOIN Products p  ON p.ProductID = o.ProductID
JOIN Suppliers s ON s.SupplierID = p.SupplierID
WHERE c.City = s.City
ORDER BY c.CustomerID;
