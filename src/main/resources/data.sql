-- insert default roles if they do not exist
INSERT IGNORE INTO Role (id, name, permissions) VALUE (1, 'Guest',    0);
INSERT IGNORE INTO Role (id, name, permissions) VALUE (2, 'Employee', 1);
INSERT IGNORE INTO Role (id, name, permissions) VALUE (3, 'Admin',    2);
