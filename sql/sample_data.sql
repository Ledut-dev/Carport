-- Sample data for the schema. Safe to re-run: it empties the tables first
-- and restarts the serial counters, so the hardcoded ids below always match.
BEGIN;

TRUNCATE public.order_lines, public.orders, public.materials,
         public.types_variants, public.types, public.variants,
         public.customers, public.admins, public.sheds
    RESTART IDENTITY CASCADE;

-- admins (replace the passwords with real hashes if your app hashes them)
INSERT INTO public.admins (name, email, password) VALUES
    ('Admin One', 'admin1@example.com', 'password1'),
    ('Admin Two', 'admin2@example.com', 'password2');

-- customers
INSERT INTO public.customers (name, email, address, zip, phone) VALUES
    ('Anna Jensen',   'anna@example.com',  'Nørrebrogade 12', '2200', '12345678'),
    ('Mads Hansen',   'mads@example.com',  'Vesterbrogade 5', '1620', '23456789'),
    ('Sofie Nielsen', 'sofie@example.com', 'Amagerbrogade 77', '2300', '34567890'),
    ('Jørgen Mortensen', 'jørgen@example.com', 'Østerbrogade 77', '2100', '45678901');

-- types (ids 1-4)
INSERT INTO public.types (description) VALUES
    ('Trykimprægneret brædt'),
    ('Ubehandlet spærtræ'),
    ('Tagplade'),
    ('Beklædning til skur');


-- variants (ids 1-4), width x height in mm
INSERT INTO public.variants (width, height) VALUES
    (97, 97),  -- 1: Stolpe 97x97
    (195, 45),  -- 2: Rem og spær 45x195
    (200, 25),  -- 3: Stern 25x200
    (1090, 19),  -- 4: Tagplade 19x1090
    (120, 21);

-- types_variants (ids 1-5): which variants exist for which type
INSERT INTO public.types_variants (type_id, variant_id) VALUES
    (1, 1),  -- 1: Stolpe 97x97
    (2, 2),  -- 2: Rem og spær 45x195
    (1, 3),  -- 3: Stern 25x200
    (3, 4),  -- 4: Tagplade 19x1090
    (4, 5);  -- 5: beklædning 1020x21

-- materials (ids 1-7), length in cm
INSERT INTO public.materials (type_variant_id, length, cost) VALUES
    (1, 300, 389.00),
    (1, 360, 459.00),
    (2, 480, 629.00),
    (2, 600, 789.00),
    (2, 480, 649.00),
    (3, 360, 249.00),
    (4, 600, 329.00),
    (5, 300, 84.00);


-- sheds
INSERT INTO public.sheds (depth, width_factor) VALUES
    (200, 1),
    (250, 0.5);

-- orders (ids 1-3), dimensions in cm
INSERT INTO public.orders (customer_id, width, height, depth, illustration, status, order_date, price, suggested_price, shed_id) VALUES
    (1, 600, 210, 780, 'drawing_order1.svg', 'offered',  '2026-11-20', 20000.0, 23748.0, null),
    (2, 540, 230, 600, NULL,                 'paid',     '2026-11-28', 17000.0, 20867.0, null),
    (3, 480, 210, 720, 'drawing_order3.svg', 'shipped',  '2026-12-01', 16000.0, 19738.0, 1),
    (4, 480, 210, 720, 'drawing_order4.svg', 'inquiry',  '2026-12-01', 16000.0, 19738.0, null),
    (4, 480, 210, 720, 'drawing_order5.svg', 'inquiry',  '2026-12-01', 16000.0, 19738.0, null),
    (4, 480, 210, 720, 'drawing_order6.svg', 'inquiry',  '2026-12-01', 16000.0, 19738.0, 2);

-- order_lines
INSERT INTO public.order_lines (purpose, order_id, material_id, intended_length, quantity, help_text) VALUES
    ('Stolper',1, 2, 360, 6,  'Stolper nedgraves 90 cm i jord'),
    ('Remme', 1, 4, 600, 2,'Remme monteres i toppen af stolper'  ),
    ('Spær',1, 5, 480, 14,'Spær monteres på rem' ),
    ('Tagplader',1, 7, 600, 10,'Tagplader til taget' ),

    ('Stolper',2, 1, 300, 6,  'Stolper nedgraves 90 cm i jord'),
    ('Remme',2, 3, 480, 2, 'Remme monteres i toppen af stolper'  ),
    ('Spær', 2, 6, 360, 10,'Spær monteres på rem' ),
    ('Tagplader',2, 7, 600, 10,'Tagplader til taget' ),

    ('Stolper',3, 2, 360, 6,  'Stolper nedgraves 90 cm i jord'),
    ('Remme', 3, 4, 600, 2,'Remme monteres i toppen af stolper'  ),
    ('Spær',3, 5, 480, 14,'Spær monteres på rem' ),
    ('Tagplader',3, 7, 600, 10,'Tagplader til taget' ),

    ('Stolper',4, 2, 360, 6,  'Stolper nedgraves 90 cm i jord'),
    ('Remme', 4, 4, 600, 2,'Remme monteres i toppen af stolper'  ),
    ('Spær',4, 5, 480, 14,'Spær monteres på rem' ),
    ('Tagplader',4, 7, 600, 10,'Tagplader til taget' ),

    ('Stolper',5, 2, 360, 6,  'Stolper nedgraves 90 cm i jord'),
    ('Remme', 5, 4, 600, 2,'Remme monteres i toppen af stolper'  ),
    ('Spær',5, 5, 480, 14,'Spær monteres på rem' ),
    ('Tagplader',5, 7, 600, 10,'Tagplader til taget' ),

    ('Stolper',6, 2, 360, 6,  'Stolper nedgraves 90 cm i jord'),
    ('Remme', 6, 4, 600, 2,'Remme monteres i toppen af stolper'  ),
    ('Spær',6, 5, 480, 14,'Spær monteres på rem' ),
    ('Tagplader',6, 7, 600, 10,'Tagplader til taget' );

COMMIT;