-- ============================================================
-- Airline Reservation System — PostgreSQL Database Schema
-- ============================================================

-- Drop existing tables (in dependency order)
DROP TABLE IF EXISTS bookings CASCADE;
DROP TABLE IF EXISTS passengers CASCADE;
DROP TABLE IF EXISTS flights CASCADE;

-- ============================================================
-- FLIGHTS TABLE
-- ============================================================
CREATE TABLE flights (
    flight_id       VARCHAR(20) PRIMARY KEY,
    flight_number   VARCHAR(10) NOT NULL,
    source          VARCHAR(50) NOT NULL,
    destination     VARCHAR(50) NOT NULL,
    departure_time  TIMESTAMP NOT NULL,
    arrival_time    TIMESTAMP NOT NULL,
    price           DECIMAL(10,2) NOT NULL,
    total_seats     INT NOT NULL,
    available_seats INT NOT NULL,
    status          VARCHAR(20) DEFAULT 'ACTIVE'
);

-- ============================================================
-- PASSENGERS TABLE
-- ============================================================
CREATE TABLE passengers (
    passenger_id    VARCHAR(20) PRIMARY KEY,
    name            VARCHAR(100) NOT NULL,
    email           VARCHAR(100) UNIQUE NOT NULL,
    phone           VARCHAR(15),
    registered_at   TIMESTAMP DEFAULT NOW()
);

-- ============================================================
-- BOOKINGS TABLE
-- ============================================================
CREATE TABLE bookings (
    booking_id      VARCHAR(30) PRIMARY KEY,
    flight_id       VARCHAR(20) REFERENCES flights(flight_id),
    passenger_id    VARCHAR(20) REFERENCES passengers(passenger_id),
    seat_number     VARCHAR(5),
    booking_status  VARCHAR(20) DEFAULT 'CONFIRMED',
    booking_date    TIMESTAMP DEFAULT NOW(),
    total_price     DECIMAL(10,2)
);

-- ============================================================
-- INDEXES FOR PERFORMANCE
-- ============================================================
CREATE INDEX idx_bookings_passenger ON bookings(passenger_id);
CREATE INDEX idx_bookings_flight ON bookings(flight_id);
CREATE INDEX idx_flights_route ON flights(source, destination);

-- ============================================================
-- SEED DATA: 10 FLIGHTS ACROSS 6 INDIAN METRO ROUTES
-- ============================================================
INSERT INTO flights (flight_id, flight_number, source, destination, departure_time, arrival_time, price, total_seats, available_seats, status) VALUES
('FL001', 'AI-101', 'Delhi',     'Mumbai',     '2026-04-01 06:00:00', '2026-04-01 08:15:00', 5500.00,  180, 180, 'ACTIVE'),
('FL002', 'AI-202', 'Mumbai',    'Bangalore',  '2026-04-01 09:30:00', '2026-04-01 11:00:00', 4800.00,  180, 180, 'ACTIVE'),
('FL003', 'AI-303', 'Bangalore', 'Chennai',    '2026-04-01 12:00:00', '2026-04-01 13:00:00', 3200.00,  150, 150, 'ACTIVE'),
('FL004', 'AI-404', 'Chennai',   'Kolkata',    '2026-04-01 14:30:00', '2026-04-01 17:00:00', 6200.00,  160, 160, 'ACTIVE'),
('FL005', 'AI-505', 'Kolkata',   'Delhi',      '2026-04-01 18:00:00', '2026-04-01 20:30:00', 5800.00,  170, 170, 'ACTIVE'),
('FL006', 'AI-606', 'Delhi',     'Bangalore',  '2026-04-02 07:00:00', '2026-04-02 09:45:00', 6500.00,  200, 200, 'ACTIVE'),
('FL007', 'AI-707', 'Mumbai',    'Delhi',      '2026-04-02 10:00:00', '2026-04-02 12:15:00', 5200.00,  180, 180, 'ACTIVE'),
('FL008', 'AI-808', 'Bangalore', 'Mumbai',     '2026-04-02 13:00:00', '2026-04-02 14:30:00', 4500.00,  150, 150, 'ACTIVE'),
('FL009', 'AI-909', 'Chennai',   'Delhi',      '2026-04-02 15:00:00', '2026-04-02 17:45:00', 7100.00,  190, 190, 'ACTIVE'),
('FL010', 'AI-010', 'Kolkata',   'Bangalore',  '2026-04-02 19:00:00', '2026-04-02 21:30:00', 6800.00,  175, 175, 'ACTIVE');
