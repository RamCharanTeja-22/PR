INSERT INTO products (sku, name, base_price) VALUES
('PREMIUM-001', 'Premium Widget Pro', 100.00),
('STANDARD-001', 'Standard Widget', 50.00),
('PREMIUM-002', 'Premium Gadget Plus', 200.00),
('STANDARD-002', 'Standard Gadget', 75.00),
('BASIC-001', 'Basic Tool', 25.00)
ON CONFLICT (sku) DO NOTHING;

INSERT INTO customers (name, segment) VALUES
('Acme Corporation', 'VIP'),
('Tech Solutions Inc', 'STANDARD'),
('Global Enterprises', 'VIP'),
('Small Business LLC', 'STANDARD'),
('Startup Innovations', 'BASIC')
ON CONFLICT DO NOTHING;

INSERT INTO pricing_rules (name, description, groovy_code, priority, active) VALUES
('VIP Customer Discount', 'Apply 10% discount for VIP customers', 
'if (customer.segment == "VIP") {
    price = price * 0.90
    breakdown << "VIP customer discount: 10% off"
}', 1, true),

('Bulk Quantity Discount', 'Apply 5% discount for orders over 50 units',
'if (qty > 50) {
    price = price * 0.95
    breakdown << "Bulk quantity discount: 5% off for qty > 50"
}', 2, true),

('Premium SKU Markup', 'Apply 20% markup for premium products',
'if (product.sku.startsWith("PREMIUM")) {
    price = price * 1.20
    breakdown << "Premium product markup: 20%"
}', 0, true),

('Basic Segment Discount', 'Apply 5% discount for basic tier customers',
'if (customer.segment == "BASIC") {
    price = price * 0.95
    breakdown << "Basic tier customer: 5% discount"
}', 3, true)
ON CONFLICT DO NOTHING;
