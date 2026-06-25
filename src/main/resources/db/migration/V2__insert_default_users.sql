-- Admin: admin@niki.com / admin123
INSERT INTO users (email, username, password_hash, first_name, last_name, role, enabled, created_at)
VALUES (
           'admin@niki.com',
           'admin',
           '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
           'Admin',
           'Niki',
           'ADMIN',
           true,
           CURRENT_TIMESTAMP
       ) ON CONFLICT (email) DO NOTHING;

-- User: user@niki.com / user123
INSERT INTO users (email, username, password_hash, first_name, last_name, role, enabled, created_at)
VALUES (
           'user@niki.com',
           'user',
           '$2a$10$rS7XpQ9KqG9L3sJ8kWvY5u5yP9LjVZpKbHqF7RnXs4DfW2cJm6BeO',
           'User',
           'Niki',
           'USER',
           true,
           CURRENT_TIMESTAMP
       ) ON CONFLICT (email) DO NOTHING;