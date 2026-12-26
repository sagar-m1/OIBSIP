
USE online_reservation;

-- Sample trains
INSERT INTO trains
(train_number, train_name, source, destination,
 departure_time, arrival_time)
VALUES
('12009', 'Shatabdi Express', 'Mumbai', 'Pune', '06:25:00', '09:40:00'),
('12123', 'Deccan Queen', 'Mumbai', 'Pune', '17:10:00', '20:25:00'),
('11007', 'Deccan Express', 'Mumbai', 'Pune', '07:00:00', '11:05:00'),
('12951', 'Mumbai Rajdhani', 'Mumbai', 'Delhi', '16:35:00', '08:35:00'),
('12137', 'Punjab Mail', 'Mumbai', 'Delhi', '19:35:00', '07:30:00');

-- Create schedules for 30 days from today.
INSERT INTO train_schedules
(train_id, journey_date, schedule_status)
SELECT
    t.id,
    dates.journey_date,
    'ACTIVE'
FROM trains t
CROSS JOIN (
    SELECT CURDATE() + INTERVAL 1 DAY AS journey_date
    UNION ALL SELECT CURDATE() + INTERVAL 2 DAY
    UNION ALL SELECT CURDATE() + INTERVAL 3 DAY
    UNION ALL SELECT CURDATE() + INTERVAL 4 DAY
    UNION ALL SELECT CURDATE() + INTERVAL 5 DAY
    UNION ALL SELECT CURDATE() + INTERVAL 6 DAY
    UNION ALL SELECT CURDATE() + INTERVAL 7 DAY
    UNION ALL SELECT CURDATE() + INTERVAL 8 DAY
    UNION ALL SELECT CURDATE() + INTERVAL 9 DAY
    UNION ALL SELECT CURDATE() + INTERVAL 10 DAY
    UNION ALL SELECT CURDATE() + INTERVAL 11 DAY
    UNION ALL SELECT CURDATE() + INTERVAL 12 DAY
    UNION ALL SELECT CURDATE() + INTERVAL 13 DAY
    UNION ALL SELECT CURDATE() + INTERVAL 14 DAY
    UNION ALL SELECT CURDATE() + INTERVAL 15 DAY
    UNION ALL SELECT CURDATE() + INTERVAL 16 DAY
    UNION ALL SELECT CURDATE() + INTERVAL 17 DAY
    UNION ALL SELECT CURDATE() + INTERVAL 18 DAY
    UNION ALL SELECT CURDATE() + INTERVAL 19 DAY
    UNION ALL SELECT CURDATE() + INTERVAL 20 DAY
    UNION ALL SELECT CURDATE() + INTERVAL 21 DAY
    UNION ALL SELECT CURDATE() + INTERVAL 22 DAY
    UNION ALL SELECT CURDATE() + INTERVAL 23 DAY
    UNION ALL SELECT CURDATE() + INTERVAL 24 DAY
    UNION ALL SELECT CURDATE() + INTERVAL 25 DAY
    UNION ALL SELECT CURDATE() + INTERVAL 26 DAY
    UNION ALL SELECT CURDATE() + INTERVAL 27 DAY
    UNION ALL SELECT CURDATE() + INTERVAL 28 DAY
    UNION ALL SELECT CURDATE() + INTERVAL 29 DAY
    UNION ALL SELECT CURDATE() + INTERVAL 30 DAY
) dates;

-- Add all six travel classes to each schedule.
INSERT INTO train_class_inventory
(schedule_id, travel_class, total_seats, available_seats)
SELECT
    ts.id,
    classes.travel_class,
    classes.total_seats,
    classes.total_seats
FROM train_schedules ts
CROSS JOIN (
    SELECT 'SL' AS travel_class, 72 AS total_seats
    UNION ALL SELECT '3A', 64
    UNION ALL SELECT '2A', 46
    UNION ALL SELECT '1A', 24
    UNION ALL SELECT 'CC', 78
    UNION ALL SELECT '2S', 100
) classes;

-- Verify inserted data.
SELECT COUNT(*) AS total_trains FROM trains;
SELECT COUNT(*) AS total_schedules FROM train_schedules;
SELECT COUNT(*) AS total_inventory_records
FROM train_class_inventory;
