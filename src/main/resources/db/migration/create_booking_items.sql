CREATE TABLE IF NOT EXISTS booking_items (
                                             id BIGSERIAL PRIMARY KEY,
                                             name VARCHAR(255) NOT NULL UNIQUE,
    booked BOOLEAN NOT NULL DEFAULT FALSE,
    booked_at TIMESTAMP
    );
INSERT INTO booking_items(name, booked) VALUES ('Тестовое желание...', false);