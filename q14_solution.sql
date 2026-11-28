SELECT DISTINCT s.SupplierID, s.SupplierName
FROM Suppliers s
JOIN Products p ON p.SupplierID = s.SupplierID
WHERE p.Price > 1000
ORDER BY s.SupplierID;
