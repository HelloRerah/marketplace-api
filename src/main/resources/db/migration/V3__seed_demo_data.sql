INSERT INTO categories (name) VALUES
    ('Food & Baking'), ('Beauty & Hair'), ('Handmade & Crafts'), ('Services & Repairs'),
    ('Home & Garden'), ('Fashion & Accessories'), ('Electronics');

-- Demo sellers. Every one logs in with the password: demo1234
SET @pw = '$2a$10$3KOMfdV9DQ/iiQf7NTxlqe1DopX62Z/DveqSrtmcJwyixgJGZAO9O';

INSERT INTO users (full_name, email, phone, password_hash, phone_verified, age_confirmed, city, latitude, longitude) VALUES
    ('Thandi Mokoena', 'thandi.kitchen@demo.test', '+27821110001', @pw, TRUE, TRUE, 'Polokwane', -23.932000, 29.459000),
    ('Kgomo Maphutha', 'kgomo.cuts@demo.test',     '+27821110002', @pw, TRUE, TRUE, 'Polokwane', -23.853000, 29.398000),
    ('Naledi Sebola',   'naledi.beads@demo.test',  '+27821110003', @pw, TRUE, TRUE, 'Polokwane', -23.883000, 29.439000),
    ('Mosa Ledwaba',    'mosa.braai@demo.test',    '+27821110004', @pw, TRUE, TRUE, 'Polokwane', -23.960000, 29.480000),
    ('Lerato Mashego',  'lerato.glam@demo.test',   '+27821110005', @pw, TRUE, TRUE, 'Polokwane', -23.913000, 29.466000),
    ('Tebogo Malatji',  'tebogo.techfix@demo.test','+27821110006', @pw, TRUE, TRUE, 'Polokwane', -23.904000, 29.469000),
    ('Palesa Rakgoale', 'palesa.plants@demo.test', '+27821110007', @pw, TRUE, TRUE, 'Polokwane', -23.942000, 29.423000),
    ('Sipho Mathebula', 'sipho.sneakers@demo.test','+27821110008', @pw, TRUE, TRUE, 'Polokwane', -23.925000, 29.477000);

INSERT INTO stores (owner_id, category_id, name, description, address_text, latitude, longitude, pickup_hours, delivery_radius_km, is_verified, rating_avg, review_count)
SELECT u.id, c.id, 'Thandi''s Kitchen', 'Home baking from Flora Park. Muffins, vetkoek and cakes, made fresh every morning.', 'Flora Park, Polokwane', -23.932000, 29.459000, 'Mon-Sat 07:00-17:00', 8.0, TRUE, 4.8, 32
FROM users u, categories c WHERE u.email = 'thandi.kitchen@demo.test' AND c.name = 'Food & Baking';

INSERT INTO stores (owner_id, category_id, name, description, address_text, latitude, longitude, pickup_hours, delivery_radius_km, is_verified, rating_avg, review_count)
SELECT u.id, c.id, 'Kgomo Cuts', 'Sharp fades and clean beard trims. Walk-ins welcome, bookings preferred.', 'Seshego, Polokwane', -23.853000, 29.398000, 'Tue-Sun 08:00-18:00', 3.0, TRUE, 4.6, 54
FROM users u, categories c WHERE u.email = 'kgomo.cuts@demo.test' AND c.name = 'Beauty & Hair';

INSERT INTO stores (owner_id, category_id, name, description, address_text, latitude, longitude, pickup_hours, delivery_radius_km, is_verified, rating_avg, review_count)
SELECT u.id, c.id, 'Naledi Beads', 'Handmade beaded jewellery. Every piece is made by me in Bendor.', 'Bendor, Polokwane', -23.883000, 29.439000, 'Daily 09:00-16:00', 10.0, FALSE, 4.9, 18
FROM users u, categories c WHERE u.email = 'naledi.beads@demo.test' AND c.name = 'Handmade & Crafts';

INSERT INTO stores (owner_id, category_id, name, description, address_text, latitude, longitude, pickup_hours, delivery_radius_km, is_verified, rating_avg, review_count)
SELECT u.id, c.id, 'Mosa''s Braai Stand', 'Hot braai plates and rolls on the corner of Nirvana. Open every afternoon.', 'Nirvana, Polokwane', -23.960000, 29.480000, 'Daily 12:00-21:00', 6.0, TRUE, 4.5, 77
FROM users u, categories c WHERE u.email = 'mosa.braai@demo.test' AND c.name = 'Food & Baking';

INSERT INTO stores (owner_id, category_id, name, description, address_text, latitude, longitude, pickup_hours, delivery_radius_km, is_verified, rating_avg, review_count)
SELECT u.id, c.id, 'Lerato Glam Studio', 'Braids, nails and event makeup from my home studio in Ivy Park.', 'Ivy Park, Polokwane', -23.913000, 29.466000, 'By appointment', 5.0, TRUE, 4.7, 41
FROM users u, categories c WHERE u.email = 'lerato.glam@demo.test' AND c.name = 'Beauty & Hair';

INSERT INTO stores (owner_id, category_id, name, description, address_text, latitude, longitude, pickup_hours, delivery_radius_km, is_verified, rating_avg, review_count)
SELECT u.id, c.id, 'Tech Fix Polokwane', 'Phone and laptop repairs, same day for most jobs.', 'CBD, Polokwane', -23.904000, 29.469000, 'Mon-Sat 08:00-17:30', 12.0, TRUE, 4.4, 63
FROM users u, categories c WHERE u.email = 'tebogo.techfix@demo.test' AND c.name = 'Services & Repairs';

INSERT INTO stores (owner_id, category_id, name, description, address_text, latitude, longitude, pickup_hours, delivery_radius_km, is_verified, rating_avg, review_count)
SELECT u.id, c.id, 'Green Thumb Nursery', 'Indoor plants, herbs and succulents grown in Fauna Park.', 'Fauna Park, Polokwane', -23.942000, 29.423000, 'Wed-Sun 08:00-16:00', 8.0, FALSE, 4.7, 22
FROM users u, categories c WHERE u.email = 'palesa.plants@demo.test' AND c.name = 'Home & Garden';

INSERT INTO stores (owner_id, category_id, name, description, address_text, latitude, longitude, pickup_hours, delivery_radius_km, is_verified, rating_avg, review_count)
SELECT u.id, c.id, 'Sipho Sneakers', 'Clean pre-owned sneakers and fresh caps and bags.', 'Annadale, Polokwane', -23.925000, 29.477000, 'Mon-Sat 10:00-18:00', 10.0, FALSE, 4.3, 15
FROM users u, categories c WHERE u.email = 'sipho.sneakers@demo.test' AND c.name = 'Fashion & Accessories';

-- Listings: category and coordinates are copied from the store
INSERT INTO listings (store_id, category_id, type, title, description, price, item_condition, quantity, badge, latitude, longitude)
SELECT s.id, s.category_id, 'PRODUCT', 'Blueberry muffins, box of 6', 'Soft, warm and baked this morning.', 85.00, 'NEW', 20, 'Baked today', s.latitude, s.longitude FROM stores s WHERE s.name = 'Thandi''s Kitchen';
INSERT INTO listings (store_id, category_id, type, title, description, price, item_condition, quantity, badge, latitude, longitude)
SELECT s.id, s.category_id, 'PRODUCT', 'Vetkoek and mince, 4 pack', 'Fluffy vetkoek filled with spiced mince.', 60.00, 'NEW', 15, NULL, s.latitude, s.longitude FROM stores s WHERE s.name = 'Thandi''s Kitchen';
INSERT INTO listings (store_id, category_id, type, title, description, price, item_condition, quantity, badge, latitude, longitude)
SELECT s.id, s.category_id, 'PRODUCT', 'Chocolate birthday cake (medium)', 'Rich chocolate sponge, custom message on top.', 350.00, 'NEW', 5, 'Order 2 days ahead', s.latitude, s.longitude FROM stores s WHERE s.name = 'Thandi''s Kitchen';

INSERT INTO listings (store_id, category_id, type, title, description, price, item_condition, quantity, badge, latitude, longitude)
SELECT s.id, s.category_id, 'SERVICE', 'Fade haircut', 'Skin, low or mid fade with a clean line-up.', 70.00, NULL, NULL, NULL, s.latitude, s.longitude FROM stores s WHERE s.name = 'Kgomo Cuts';
INSERT INTO listings (store_id, category_id, type, title, description, price, item_condition, quantity, badge, latitude, longitude)
SELECT s.id, s.category_id, 'SERVICE', 'Haircut and beard trim', 'Full cut plus beard shaping and hot towel.', 110.00, NULL, NULL, 'Most booked', s.latitude, s.longitude FROM stores s WHERE s.name = 'Kgomo Cuts';
INSERT INTO listings (store_id, category_id, type, title, description, price, item_condition, quantity, badge, latitude, longitude)
SELECT s.id, s.category_id, 'SERVICE', 'Kids haircut', 'Patient, friendly cuts for kids under 12.', 50.00, NULL, NULL, NULL, s.latitude, s.longitude FROM stores s WHERE s.name = 'Kgomo Cuts';

INSERT INTO listings (store_id, category_id, type, title, description, price, item_condition, quantity, badge, latitude, longitude)
SELECT s.id, s.category_id, 'PRODUCT', 'Beaded necklace: Sunrise', 'Orange, gold and cream glass beads on strong thread.', 120.00, 'HANDMADE', 6, NULL, s.latitude, s.longitude FROM stores s WHERE s.name = 'Naledi Beads';
INSERT INTO listings (store_id, category_id, type, title, description, price, item_condition, quantity, badge, latitude, longitude)
SELECT s.id, s.category_id, 'PRODUCT', 'Beaded bracelet set of 3', 'Stackable bracelets in matching colours.', 90.00, 'HANDMADE', 10, NULL, s.latitude, s.longitude FROM stores s WHERE s.name = 'Naledi Beads';
INSERT INTO listings (store_id, category_id, type, title, description, price, item_condition, quantity, badge, latitude, longitude)
SELECT s.id, s.category_id, 'PRODUCT', 'Custom name necklace', 'Your name spelled in beads, any colour combination.', 150.00, 'HANDMADE', 8, 'Made to order', s.latitude, s.longitude FROM stores s WHERE s.name = 'Naledi Beads';

INSERT INTO listings (store_id, category_id, type, title, description, price, item_condition, quantity, badge, latitude, longitude)
SELECT s.id, s.category_id, 'PRODUCT', 'Braai plate: chicken and pap', 'Flame-grilled chicken, pap and chakalaka.', 75.00, 'NEW', 40, 'Hot now', s.latitude, s.longitude FROM stores s WHERE s.name = 'Mosa''s Braai Stand';
INSERT INTO listings (store_id, category_id, type, title, description, price, item_condition, quantity, badge, latitude, longitude)
SELECT s.id, s.category_id, 'PRODUCT', 'Boerewors roll', 'Juicy boerewors in a fresh roll with onion relish.', 35.00, 'NEW', 50, NULL, s.latitude, s.longitude FROM stores s WHERE s.name = 'Mosa''s Braai Stand';
INSERT INTO listings (store_id, category_id, type, title, description, price, item_condition, quantity, badge, latitude, longitude)
SELECT s.id, s.category_id, 'PRODUCT', 'Family platter (4 people)', 'Chicken, wors, pap, salads and sauces.', 280.00, 'NEW', 10, NULL, s.latitude, s.longitude FROM stores s WHERE s.name = 'Mosa''s Braai Stand';

INSERT INTO listings (store_id, category_id, type, title, description, price, item_condition, quantity, badge, latitude, longitude)
SELECT s.id, s.category_id, 'SERVICE', 'Box braids', 'Medium box braids, hair included. Takes about 4 hours.', 450.00, NULL, NULL, NULL, s.latitude, s.longitude FROM stores s WHERE s.name = 'Lerato Glam Studio';
INSERT INTO listings (store_id, category_id, type, title, description, price, item_condition, quantity, badge, latitude, longitude)
SELECT s.id, s.category_id, 'SERVICE', 'Gel nails, full set', 'Gel overlay with your choice of colour and simple art.', 220.00, NULL, NULL, 'Popular', s.latitude, s.longitude FROM stores s WHERE s.name = 'Lerato Glam Studio';
INSERT INTO listings (store_id, category_id, type, title, description, price, item_condition, quantity, badge, latitude, longitude)
SELECT s.id, s.category_id, 'SERVICE', 'Makeup for events', 'Full-face makeup for weddings, matric dances and shoots.', 300.00, NULL, NULL, NULL, s.latitude, s.longitude FROM stores s WHERE s.name = 'Lerato Glam Studio';

INSERT INTO listings (store_id, category_id, type, title, description, price, item_condition, quantity, badge, latitude, longitude)
SELECT s.id, s.category_id, 'SERVICE', 'Phone screen repair (most models)', 'Quality replacement screens, fitted while you wait.', 450.00, NULL, NULL, 'Same day', s.latitude, s.longitude FROM stores s WHERE s.name = 'Tech Fix Polokwane';
INSERT INTO listings (store_id, category_id, type, title, description, price, item_condition, quantity, badge, latitude, longitude)
SELECT s.id, s.category_id, 'SERVICE', 'Laptop service and clean', 'Dust clean, fresh thermal paste and a software tune-up.', 350.00, NULL, NULL, NULL, s.latitude, s.longitude FROM stores s WHERE s.name = 'Tech Fix Polokwane';
INSERT INTO listings (store_id, category_id, type, title, description, price, item_condition, quantity, badge, latitude, longitude)
SELECT s.id, s.category_id, 'SERVICE', 'Phone battery replacement', 'New battery with a 3-month warranty.', 280.00, NULL, NULL, NULL, s.latitude, s.longitude FROM stores s WHERE s.name = 'Tech Fix Polokwane';

INSERT INTO listings (store_id, category_id, type, title, description, price, item_condition, quantity, badge, latitude, longitude)
SELECT s.id, s.category_id, 'PRODUCT', 'Aloe vera plant, 20cm', 'Healthy, easy-care aloe in a clay pot.', 45.00, 'NEW', 25, NULL, s.latitude, s.longitude FROM stores s WHERE s.name = 'Green Thumb Nursery';
INSERT INTO listings (store_id, category_id, type, title, description, price, item_condition, quantity, badge, latitude, longitude)
SELECT s.id, s.category_id, 'PRODUCT', 'Herb starter box', 'Basil, mint, parsley and coriander in a window box.', 120.00, 'NEW', 12, 'New in', s.latitude, s.longitude FROM stores s WHERE s.name = 'Green Thumb Nursery';
INSERT INTO listings (store_id, category_id, type, title, description, price, item_condition, quantity, badge, latitude, longitude)
SELECT s.id, s.category_id, 'PRODUCT', 'Succulent trio in pots', 'Three small succulents in hand-painted pots.', 95.00, 'NEW', 18, NULL, s.latitude, s.longitude FROM stores s WHERE s.name = 'Green Thumb Nursery';

INSERT INTO listings (store_id, category_id, type, title, description, price, item_condition, quantity, badge, latitude, longitude)
SELECT s.id, s.category_id, 'PRODUCT', 'Retro sneakers, size 8 (pre-owned)', 'Cleaned and restored, light wear only.', 400.00, 'USED', 1, 'Only 1', s.latitude, s.longitude FROM stores s WHERE s.name = 'Sipho Sneakers';
INSERT INTO listings (store_id, category_id, type, title, description, price, item_condition, quantity, badge, latitude, longitude)
SELECT s.id, s.category_id, 'PRODUCT', 'Snapback cap', 'Adjustable cap in black, white or khaki.', 80.00, 'NEW', 30, NULL, s.latitude, s.longitude FROM stores s WHERE s.name = 'Sipho Sneakers';
INSERT INTO listings (store_id, category_id, type, title, description, price, item_condition, quantity, badge, latitude, longitude)
SELECT s.id, s.category_id, 'PRODUCT', 'Crossbody bag', 'Compact bag with two zip pockets.', 160.00, 'NEW', 14, NULL, s.latitude, s.longitude FROM stores s WHERE s.name = 'Sipho Sneakers';