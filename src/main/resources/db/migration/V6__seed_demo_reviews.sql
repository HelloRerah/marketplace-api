SET @pw = '$2a$10$3KOMfdV9DQ/iiQf7NTxlqe1DopX62Z/DveqSrtmcJwyixgJGZAO9O';

INSERT INTO users (full_name, email, phone, password_hash, phone_verified, age_confirmed, city, latitude, longitude) VALUES
    ('Ayanda Dlamini', 'ayanda@demo.test', '+27821110101', @pw, TRUE, TRUE, 'Polokwane', -23.9045, 29.4689),
    ('Karabo Molefe',  'karabo@demo.test', '+27821110102', @pw, TRUE, TRUE, 'Polokwane', -23.9045, 29.4689),
    ('Zanele Khumalo', 'zanele@demo.test', '+27821110103', @pw, TRUE, TRUE, 'Polokwane', -23.9045, 29.4689),
    ('Pieter Venter',  'pieter@demo.test', '+27821110104', @pw, TRUE, TRUE, 'Polokwane', -23.9045, 29.4689);

INSERT INTO reviews (buyer_id, store_id, rating, tags, comment, seller_reply, seller_replied_at, created_at)
SELECT b.id, s.id, v.rating, v.tags, v.body, v.reply_text,
       IF(v.reply_text IS NULL, NULL, DATE_ADD(v.created, INTERVAL 3 HOUR)), v.created
FROM (
    SELECT 'ayanda@demo.test' AS email, 'Thandi''s Kitchen' AS store, 5 AS rating, 'On time,Tasted great' AS tags,
           'Muffins were still warm when they arrived. Will order again!' AS body,
           'Thank you Ayanda! See you next week.' AS reply_text, DATE_SUB(NOW(6), INTERVAL 2 DAY) AS created
    UNION ALL SELECT 'karabo@demo.test', 'Thandi''s Kitchen', 5, 'Tasted great,Good value',
           'The vetkoek is the best in Polokwane.', NULL, DATE_SUB(NOW(6), INTERVAL 6 DAY)
    UNION ALL SELECT 'zanele@demo.test', 'Thandi''s Kitchen', 4, 'Friendly seller',
           'Lovely cake. I collected late but she was very patient.', 'Thank you Zanele, happy birthday again!', DATE_SUB(NOW(6), INTERVAL 12 DAY)
    UNION ALL SELECT 'karabo@demo.test', 'Kgomo Cuts', 5, 'On time,Friendly seller',
           'Sharpest fade I have had. Booking again next month.', NULL, DATE_SUB(NOW(6), INTERVAL 3 DAY)
    UNION ALL SELECT 'pieter@demo.test', 'Kgomo Cuts', 4, 'Good value',
           'Good cut, small wait on a Saturday.', NULL, DATE_SUB(NOW(6), INTERVAL 9 DAY)
    UNION ALL SELECT 'zanele@demo.test', 'Naledi Beads', 5, 'Well packed,Friendly seller',
           'My necklace came wrapped in a little pouch. Beautiful work.', 'Thank you Zanele!', DATE_SUB(NOW(6), INTERVAL 5 DAY)
    UNION ALL SELECT 'pieter@demo.test', 'Mosa''s Braai Stand', 5, 'Tasted great,Good value',
           'The family platter fed all five of us. Proper flame-grilled flavour.', NULL, DATE_SUB(NOW(6), INTERVAL 1 DAY)
    UNION ALL SELECT 'ayanda@demo.test', 'Mosa''s Braai Stand', 4, 'On time',
           'Hot when it arrived, the pap was a bit dry.', 'Thanks for the feedback Ayanda, the pap is fixed now!', DATE_SUB(NOW(6), INTERVAL 8 DAY)
    UNION ALL SELECT 'zanele@demo.test', 'Lerato Glam Studio', 5, 'Friendly seller,Good value',
           'Box braids done in under four hours and they look amazing.', NULL, DATE_SUB(NOW(6), INTERVAL 4 DAY)
    UNION ALL SELECT 'ayanda@demo.test', 'Lerato Glam Studio', 5, 'On time',
           'My gel nails lasted three weeks without chipping.', NULL, DATE_SUB(NOW(6), INTERVAL 11 DAY)
    UNION ALL SELECT 'pieter@demo.test', 'Tech Fix Polokwane', 5, 'On time,Good value',
           'Screen replaced while I waited. The phone feels brand new.', 'Thanks Pieter, enjoy the new screen!', DATE_SUB(NOW(6), INTERVAL 2 DAY)
    UNION ALL SELECT 'karabo@demo.test', 'Tech Fix Polokwane', 4, 'Good value',
           'Fair price, took a little longer than quoted.', NULL, DATE_SUB(NOW(6), INTERVAL 7 DAY)
    UNION ALL SELECT 'ayanda@demo.test', 'Green Thumb Nursery', 5, 'Well packed',
           'The aloe arrived healthy with care instructions.', NULL, DATE_SUB(NOW(6), INTERVAL 6 DAY)
    UNION ALL SELECT 'pieter@demo.test', 'Sipho Sneakers', 4, 'Good value',
           'The sneakers were cleaner than the photos. Happy with them.', NULL, DATE_SUB(NOW(6), INTERVAL 10 DAY)
) v
JOIN users b ON b.email = v.email
JOIN stores s ON s.name = v.store;
