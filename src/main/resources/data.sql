-- Seed destinations. INSERT IGNORE so restarting does not duplicate rows.
INSERT IGNORE INTO destination (id, name, country, description, price_per_person, capacity)
VALUES
  (1, 'Munnar', 'India', 'Tea plantations and hill station trails in Kerala.', 8500.00, 30),
  (2, 'Ooty', 'India', 'Colonial hill town with botanical gardens and lake boating.', 7200.00, 25),
  (3, 'Goa', 'India', 'Beaches, Portuguese architecture and night markets.', 11000.00, 40),
  (4, 'Jaipur', 'India', 'Forts, palaces and the old pink city bazaars.', 9800.00, 35),
  (5, 'Bali', 'Indonesia', 'Rice terraces, temples and surf beaches.', 46000.00, 20);
