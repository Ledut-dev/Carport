BEGIN;

TRUNCATE customers, orders, order_lines, sheds RESTART IDENTITY CASCADE;

-- =========================================================
-- 1. Customers (ids 1-10)
-- =========================================================
INSERT INTO customers (name, email, address, zip, phone)
VALUES ('Lars Hansen',        'lars.hansen@mail.dk',        'Vestergade 12',   '8000', '20304050'),
       ('Mette Nielsen',      'mette.nielsen@mail.dk',      'Skovvej 5',       '8200', '21314151'),
       ('Peter Jensen',       'peter.jensen@mail.dk',       'Strandvejen 101', '8250', '22324252'),
       ('Sofie Andersen',     'sofie.andersen@mail.dk',     'Birkevænget 7',   '8260', '23334353'),
       ('Henrik Pedersen',    'henrik.pedersen@mail.dk',    'Kirkegade 22',    '8300', '24344454'),
       ('Camilla Larsen',     'camilla.larsen@mail.dk',     'Møllevej 3',      '8310', '25354555'),
       ('Jesper Sørensen',    'jesper.sorensen@mail.dk',    'Ahornvej 18',     '8330', '26364656'),
       ('Louise Christensen', 'louise.christensen@mail.dk', 'Engvej 9',        '8350', '27374757'),
       ('Thomas Rasmussen',   'thomas.rasmussen@mail.dk',   'Havnegade 44',    '8400', '28384858'),
       ('Anja Møller',        'anja.moller@mail.dk',        'Parkvej 14',      '8450', '29394959');

-- =========================================================
-- 2. Orders (ids 1-10)
-- =========================================================
INSERT INTO orders (customer_id, width, height, depth, status, order_date, price, suggested_price)
VALUES (1,  600, 210, 780, 'paid',    '2026-10-02', 24500.00, 23800.00),
       (2,  540, 210, 600, 'offered', '2026-10-09', 21900.00, 21200.00),
       (3,  600, 225, 720, 'shipped', '2026-10-15', 26300.00, 25500.00),
       (4,  480, 200, 540, 'inquiry', '2026-10-21', NULL,     17900.00),
       (5,  600, 210, 600, 'offered', '2026-11-03', 22700.00, 22000.00),
       (6,  510, 210, 660, 'paid',    '2026-11-10', 22100.00, 21400.00),
       (7,  570, 220, 780, 'inquiry', '2026-11-18', NULL,     25100.00),
       (8,  390, 200, 480, 'denied',  '2026-11-24', NULL,     14800.00),
       (9,  600, 210, 720, 'shipped', '2026-12-01', 25400.00, 24700.00),
       (10, 450, 205, 600, 'inquiry', '2026-12-08', NULL,     18900.00);

-- =========================================================
-- 3. Sheds (orders 1, 3, 7 and 9)
-- =========================================================
INSERT INTO sheds (depth, width_factor, order_id)
VALUES (210, 0.50, 1), -- Lars:   600 wide carport -> 300 cm shed
       (240, 1.00, 3), -- Peter:  full width shed
       (300, 0.50, 7), -- Jesper: 570 wide carport -> 285 cm shed
       (210, 0.75, 9); -- Thomas: 600  wide carport -> 450 cm shed

-- =========================================================
-- 4. Order lines: (purpose, order_id, material_id, intended_length, quantity, help_text)
--    Material ids: 1-4 stolpe, 5-15 rem/spær, 16-26 stern, 27-28 tagplade, 29-32 beklædning
--    Beklædning (29-32) only appears on orders with a shed (1, 3, 7, 9)
-- =========================================================
INSERT INTO order_lines (purpose, order_id, material_id, intended_length, quantity, help_text)
VALUES
    -- Order 1 (Lars, with shed)
    ('Stolper',    1,  2,  300, 8,  'Stolper nedgraves 90 cm i jord'          ),
    ('Rem',        1,  15, 600, 2,  'Remme i sider, sadles ned i stolper'     ),
    ('Spær',       1,  15, 600, 14, 'Spær monteres på rem'                    ),
    ('Stern',      1,  24, 540, 4,  'Understernbrædder til forside og bagside'),
    ('Tag',        1,  27, 600, 12, 'Tagplader monteres på spær'              ),
    ('Beklædning', 1,  30, 210, 24, 'Beklædning på skur'                      ),
    -- Order 2 (Mette)
    ('Stolper',    2,  2,  300, 6,  'Stolper nedgraves 90 cm i jord'          ),
    ('Rem',        2,  15, 600, 2,  'Remme i sider, sadles ned i stolper'     ),
    ('Spær',       2,  14, 540, 11, 'Spær monteres på rem'                    ),
    ('Stern',      2,  24, 540, 4,  'Understernbrædder til forside og bagside'),
    ('Tag',        2,  27, 600, 10, 'Tagplader monteres på spær'              ),
    -- Order 3 (Peter, with shed)
    ('Stolper',    3,  3,  330, 8,  'Stolper nedgraves 90 cm i jord'          ),
    ('Rem',        3,  15, 600, 2,  'Remme i sider, sadles ned i stolper'     ),
    ('Spær',       3,  15, 600, 13, 'Spær monteres på rem'                    ),
    ('Stern',      3,  26, 600, 4,  'Understernbrædder til forside og bagside'),
    ('Tag',        3,  27, 600, 12, 'Tagplader monteres på spær'              ),
    ('Beklædning', 3,  31, 240, 30, 'Beklædning på skur'                      ),
    -- Order 4 (Sofie)
    ('Stolper',    4,  1,  270, 6,  'Stolper nedgraves 90 cm i jord'          ),
    ('Rem',        4,  13, 540, 2,  'Remme i sider, sadles ned i stolper'     ),
    ('Spær',       4,  11, 480, 10, 'Spær monteres på rem'                    ),
    ('Stern',      4,  22, 480, 4,  'Understernbrædder til forside og bagside'),
    ('Tag',        4,  28, 360, 14, 'Tagplader monteres på spær'              ),
    -- Order 5 (Henrik)
    ('Stolper',    5,  2,  300, 6,  'Stolper nedgraves 90 cm i jord'          ),
    ('Rem',        5,  15, 600, 2,  'Remme i sider, sadles ned i stolper'     ),
    ('Spær',       5,  15, 600, 11, 'Spær monteres på rem'                    ),
    ('Stern',      5,  26, 600, 4,  'Understernbrædder til forside og bagside'),
    ('Tag',        5,  27, 600, 10, 'Tagplader monteres på spær'              ),
    -- Order 6 (Camilla)
    ('Stolper',    6,  2,  300, 6,  'Stolper nedgraves 90 cm i jord'          ),
    ('Rem',        6,  15, 660, 2,  'Remme i sider, sadles ned i stolper'     ),
    ('Spær',       6,  12, 510, 12, 'Spær monteres på rem'                    ),
    ('Stern',      6,  23, 510, 4,  'Understernbrædder til forside og bagside'),
    ('Tag',        6,  27, 600, 11, 'Tagplader monteres på spær'              ),
    -- Order 7 (Jesper, with shed)
    ('Stolper',    7,  4,  360, 8,  'Stolper nedgraves 90 cm i jord'          ),
    ('Rem',        7,  15, 600, 2,  'Remme i sider, sadles ned i stolper'     ),
    ('Spær',       7,  14, 570, 14, 'Spær monteres på rem'                    ),
    ('Stern',      7,  25, 570, 4,  'Understernbrædder til forside og bagside'),
    ('Tag',        7,  27, 600, 13, 'Tagplader monteres på spær'              ),
    ('Beklædning', 7,  30, 210, 24, 'Beklædning på skur'                      ),
    -- Order 8 (Louise)
    ('Stolper',    8,  1,  270, 4,  'Stolper nedgraves 90 cm i jord'          ),
    ('Rem',        8,  11, 480, 2,  'Remme i sider, sadles ned i stolper'     ),
    ('Spær',       8,  8,  390, 9,  'Spær monteres på rem'                    ),
    ('Stern',      8,  19, 390, 4,  'Understernbrædder til forside og bagside'),
    ('Tag',        8,  28, 360, 9,  'Tagplader monteres på spær'              ),
    -- Order 9 (Thomas, with shed)
    ('Stolper',    9,  2,  300, 8,  'Stolper nedgraves 90 cm i jord'          ),
    ('Rem',        9,  15, 600, 2,  'Remme i sider, sadles ned i stolper'     ),
    ('Spær',       9,  15, 600, 13, 'Spær monteres på rem'                    ),
    ('Stern',      9,  26, 600, 4,  'Understernbrædder til forside og bagside'),
    ('Tag',        9,  27, 600, 12, 'Tagplader monteres på spær'              ),
    ('Beklædning', 9,  30, 210, 36, 'Beklædning på skur'                      ),
    -- Order 10 (Anja)
    ('Stolper',    10, 2,  300, 6,  'Stolper nedgraves 90 cm i jord'          ),
    ('Rem',        10, 15, 600, 2,  'Remme i sider, sadles ned i stolper'     ),
    ('Spær',       10, 10, 450, 11, 'Spær monteres på rem'                    ),
    ('Stern',      10, 21, 450, 4,  'Understernbrædder til forside og bagside'),
    ('Tag',        10, 27, 600, 10, 'Tagplader monteres på spær'              );

COMMIT;