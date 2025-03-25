-- insert default roles if they do not exist
INSERT IGNORE INTO Role (id, name, permissions) VALUE (1, 'Guest',    0);
INSERT IGNORE INTO Role (id, name, permissions) VALUE (2, 'Employee', 1);
INSERT IGNORE INTO Role (id, name, permissions) VALUE (3, 'Admin',    2);

INSERT INTO BorrowRequest(id, user_id, supervisor_id, status, request_date, response_date)
VALUES (1,1,1,1,1742770800, null);

INSERT INTO BorrowItem(id, user_id, item_collection_id, item_id, request_id, quantity, borrow_date, borrow_duration, return_date)
VALUES (1,1,1,1,1,1,1743976800,14,1745186400);



