
CREATE DATABASE IF NOT EXISTS online_reservation;

USE online_reservation;

-- ==========================================
-- 1. USERS
-- ==========================================

CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


-- ==========================================
-- 2. TRAINS
-- ==========================================

CREATE TABLE trains (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    train_number VARCHAR(20) NOT NULL UNIQUE,
    train_name VARCHAR(100) NOT NULL,
    source VARCHAR(100) NOT NULL,
    destination VARCHAR(100) NOT NULL,
    departure_time TIME NOT NULL,
    arrival_time TIME NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


-- ==========================================
-- 3. TRAIN SCHEDULES
-- ==========================================

CREATE TABLE train_schedules (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    train_id BIGINT NOT NULL,
    journey_date DATE NOT NULL,
    schedule_status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

    CONSTRAINT fk_schedule_train
        FOREIGN KEY (train_id)
        REFERENCES trains(id),

    CONSTRAINT uq_train_journey
        UNIQUE (train_id, journey_date),

    CONSTRAINT chk_schedule_status
        CHECK (schedule_status IN ('ACTIVE', 'CANCELLED'))
);


-- ==========================================
-- 4. TRAIN CLASS INVENTORY
-- ==========================================

CREATE TABLE train_class_inventory (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    schedule_id BIGINT NOT NULL,
    travel_class VARCHAR(10) NOT NULL,
    total_seats INT NOT NULL,
    available_seats INT NOT NULL,

    CONSTRAINT fk_inventory_schedule
        FOREIGN KEY (schedule_id)
        REFERENCES train_schedules(id),

    CONSTRAINT uq_schedule_class
        UNIQUE (schedule_id, travel_class),

    CONSTRAINT chk_travel_class
        CHECK (travel_class IN ('SL', '3A', '2A', '1A', 'CC', '2S')),

    CONSTRAINT chk_inventory_seats
        CHECK (
            total_seats > 0
            AND available_seats >= 0
            AND available_seats <= total_seats
        )
);


-- ==========================================
-- 5. RESERVATIONS
-- ==========================================

CREATE TABLE reservations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    pnr VARCHAR(20) NOT NULL UNIQUE,

    user_id BIGINT NOT NULL,
    inventory_id BIGINT NOT NULL,

    passenger_name VARCHAR(100) NOT NULL,
    age INT NOT NULL,

    booking_status VARCHAR(20) NOT NULL DEFAULT 'CONFIRMED',

    booking_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_reservation_user
        FOREIGN KEY (user_id)
        REFERENCES users(id),

    CONSTRAINT fk_reservation_inventory
        FOREIGN KEY (inventory_id)
        REFERENCES train_class_inventory(id),

    CONSTRAINT chk_reservation_age
        CHECK (age BETWEEN 1 AND 120),

    CONSTRAINT chk_booking_status
        CHECK (booking_status IN ('CONFIRMED', 'CANCELLED'))
);


-- ==========================================
-- INDEXES
-- ==========================================

CREATE INDEX idx_schedule_date
ON train_schedules(journey_date);

CREATE INDEX idx_inventory_class
ON train_class_inventory(travel_class);

CREATE INDEX idx_reservation_user
ON reservations(user_id);

CREATE INDEX idx_reservation_status
ON reservations(booking_status);
