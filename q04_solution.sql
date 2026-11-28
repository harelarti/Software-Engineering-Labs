SELECT DISTINCT p.ProductName
FROM Products p
JOIN Orders o ON o.ProductID = p.ProductID
WHERE o.Quantity > 4;
