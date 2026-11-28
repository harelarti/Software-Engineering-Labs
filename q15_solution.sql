SELECT cities.City,
       (SELECT COUNT(*) FROM Customers c WHERE c.City = cities.City) AS CustomerCount,
       (SELECT COUNT(*) FROM Suppliers s WHERE s.City = cities.City) AS SupplierCount
FROM (SELECT City FROM Customers UNION SELECT City FROM Suppliers) AS cities
ORDER BY cities.City;
