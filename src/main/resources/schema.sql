-- ---------------------------------
-- Initialize all database tables
-- ---------------------------------
-- Item
CREATE TABLE IF NOT EXISTS Category (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) UNIQUE NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS ItemCollection (
    id INT AUTO_INCREMENT PRIMARY KEY,
    category_id INT,
    name VARCHAR(255) UNIQUE NOT NULL,
    type INT NOT NULL,
    total_quantity INT NOT NULL DEFAULT 0,
    available_quantity INT NOT NULL DEFAULT 0,
    description TEXT,
    vendor VARCHAR(255),
    room VARCHAR(255),
    position VARCHAR(255),
    CONSTRAINT fk_collection_category FOREIGN KEY (category_id) REFERENCES Category(id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS Item (
    id INT AUTO_INCREMENT PRIMARY KEY,
    item_collection_id INT NOT NULL,
    state INT NOT NULL, -- condition is reserved, and I don't want to bother with `quotes`, so now its state
    status INT NOT NULL,
    owner VARCHAR(255),
    CONSTRAINT fk_item_collection FOREIGN KEY (item_collection_id) REFERENCES ItemCollection(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Item Category Variables
CREATE TABLE IF NOT EXISTS Variable(
    id INT AUTO_INCREMENT PRIMARY KEY,
    category_id INT NOT NULL,
    name VARCHAR(255) NOT NULL,
    type INT NOT NULL,
    UNIQUE (category_id, name),
    CONSTRAINT fk_variable_category FOREIGN KEY (category_id) REFERENCES Category(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS StringVar(
    item_id INT NOT NULL,
    variable_id INT NOT NULL,
    var_value TEXT NOT NULL,
    PRIMARY KEY (item_id, variable_id),
    CONSTRAINT fk_stringvar_item FOREIGN KEY (item_id) REFERENCES ItemCollection(id) ON DELETE CASCADE,
    CONSTRAINT fk_stringvar_variable FOREIGN KEY (variable_id) REFERENCES Variable(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS IntVar(
    item_id INT NOT NULL,
    variable_id INT NOT NULL,
    var_value INT NOT NULL,
    PRIMARY KEY (item_id, variable_id),
    CONSTRAINT fk_intvar_item FOREIGN KEY (item_id) REFERENCES ItemCollection(id) ON DELETE CASCADE,
    CONSTRAINT fk_intvar_variable FOREIGN KEY (variable_id) REFERENCES Variable(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS DoubleVar(
    item_id INT NOT NULL,
    variable_id INT NOT NULL,
    var_value DOUBLE NOT NULL,
    PRIMARY KEY (item_id, variable_id),
    CONSTRAINT fk_doublevar_item FOREIGN KEY (item_id) REFERENCES ItemCollection(id) ON DELETE CASCADE,
    CONSTRAINT fk_doublevar_variable FOREIGN KEY (variable_id) REFERENCES Variable(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS BoolVar(
    item_id INT NOT NULL,
    variable_id INT NOT NULL,
    var_value BOOL NOT NULL,
    PRIMARY KEY (item_id, variable_id),
    CONSTRAINT fk_boolvar_item FOREIGN KEY (item_id) REFERENCES ItemCollection(id) ON DELETE CASCADE,
    CONSTRAINT fk_boolvar_variable FOREIGN KEY (variable_id) REFERENCES Variable(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS Users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    role_id INT NOT NULL DEFAULT 0,
    first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    university_id VARCHAR(255)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS Supervisor(
    guest_id INT NOT NULL,
    employee_id INT NOT NULL,
    status INT NOT NULL,
    response_date BIGINT,
    PRIMARY KEY (guest_id, employee_id),
    CONSTRAINT fk_supervisor_user FOREIGN KEY (guest_id) REFERENCES Users(id) ON DELETE CASCADE,
    CONSTRAINT fk_supervisor_supervisor FOREIGN KEY (employee_id) REFERENCES Users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Borrow
CREATE TABLE IF NOT EXISTS BorrowRequest (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    supervisor_id INT,
    status INT NOT NULL,
    request_date BIGINT NOT NULL,
    response_date BIGINT,
    CONSTRAINT fk_request_user FOREIGN KEY (user_id) REFERENCES Users(id) ON DELETE CASCADE,
    CONSTRAINT fk_request_supervisor FOREIGN KEY (supervisor_id) REFERENCES Users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS BorrowItem (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    item_collection_id INT NOT NULL,
    item_id INT,
    request_id INT,
    quantity INT NOT NULL,
    borrow_date BIGINT,
    borrowed_until BIGINT, -- date
    return_date BIGINT,
    CONSTRAINT fk_borrow_user FOREIGN KEY (user_id) REFERENCES Users(id) ON DELETE CASCADE,
    CONSTRAINT fk_borrow_collection FOREIGN KEY (item_collection_id) REFERENCES ItemCollection(id) ON DELETE CASCADE ,
    CONSTRAINT fk_borrow_item FOREIGN KEY (item_id) REFERENCES Item(id) ON DELETE SET NULL,
    CONSTRAINT fk_borrow_request FOREIGN KEY (request_id) REFERENCES BorrowRequest(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- Damages
CREATE TABLE IF NOT EXISTS ItemDamage (
    id INT AUTO_INCREMENT PRIMARY KEY,
    borrow_id INT NOT NULL,
    description TEXT NOT NULL,
    state INT NOT NULL,
    reported_date BIGINT,
    quantity INT,
    CONSTRAINT fk_damage_borrow FOREIGN KEY (borrow_id) REFERENCES BorrowItem(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Orders
CREATE TABLE IF NOT EXISTS ItemOrder (
    id INT AUTO_INCREMENT PRIMARY KEY,
    userId INT,
    item_collection_id INT,
    quantity INT NOT NULL,
    CONSTRAINT fk_order_user FOREIGN KEY (userId) REFERENCES Users(id) ON DELETE SET NULL,
    CONSTRAINT fk_order_collection FOREIGN KEY (item_collection_id) REFERENCES ItemCollection(id) ON DELETE SET NULL
) ENGINE=InnoDB;