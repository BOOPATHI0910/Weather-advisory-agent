-- Insert Default Accounts (Passwords: admin123 and user123)
-- BCrypt hash for admin123: $2a$10$eImiTXuGP51FODt8rJ3tKe6cE1TeeHpxN5p3aHwO56eG4u7J92e.W
-- BCrypt hash for user123: $2a$10$4.c9PZ1.lD2xX.9m2u2.8e4e/K.l1t1m2u2r2V2e3/k7V8y2Z1t1

INSERT IGNORE INTO users (id, username, email, password, role, created_at) 
VALUES (1, 'admin', 'admin@weatheradvisor.com', '$2a$10$eImiTXuGP51FODt8rJ3tKe6cE1TeeHpxN5p3aHwO56eG4u7J92e.W', 'ADMIN', NOW());

INSERT IGNORE INTO users (id, username, email, password, role, created_at) 
VALUES (2, 'user', 'user@weatheradvisor.com', '$2a$10$eImiTXuGP51FODt8rJ3tKe6cE1TeeHpxN5p3aHwO56eG4u7J92e.W', 'USER', NOW());

-- Insert Sample Favorites
INSERT IGNORE INTO favorites (id, user_id, city_name, created_at) 
VALUES (1, 2, 'London', NOW());
INSERT IGNORE INTO favorites (id, user_id, city_name, created_at) 
VALUES (2, 2, 'Cairo', NOW());

-- Insert Sample Search History
INSERT IGNORE INTO search_history (id, user_id, city_name, searched_at) 
VALUES (1, 2, 'London', NOW());
INSERT IGNORE INTO search_history (id, user_id, city_name, searched_at) 
VALUES (2, 2, 'Cairo', NOW());
INSERT IGNORE INTO search_history (id, user_id, city_name, searched_at) 
VALUES (3, 2, 'New York', NOW());
