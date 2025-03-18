-- ---------------------------------
-- Initialize all database tables
-- ---------------------------------
-- Item
CREATE TABLE IF NOT EXISTS Category (
    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) UNIQUE NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS ItemCollection (
    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    category_id INT UNSIGNED,
    name VARCHAR(255) UNIQUE NOT NULL,
    type INT UNSIGNED NOT NULL,
    total_quantity INT UNSIGNED NOT NULL DEFAULT 0,
    available_quantity INT UNSIGNED NOT NULL DEFAULT 0,
    description TEXT,
    vendor VARCHAR(255),
    room VARCHAR(255),
    position VARCHAR(255),
    CONSTRAINT fk_collection_category FOREIGN KEY (category_id) REFERENCES Category(id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS Item (
    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    item_collection_id INT UNSIGNED NOT NULL,
    state INT UNSIGNED NOT NULL, -- condition is reserved, and I don't want to bother with `quotes`, so now its state
    status INT UNSIGNED NOT NULL,
    CONSTRAINT fk_item_collection FOREIGN KEY (item_collection_id) REFERENCES ItemCollection(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Item Category Variables
CREATE TABLE IF NOT EXISTS Variable(
    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    category_id INT UNSIGNED NOT NULL,
    name VARCHAR(255) NOT NULL,
    type INT UNSIGNED NOT NULL,
    UNIQUE (category_id, name),
    CONSTRAINT fk_variable_category FOREIGN KEY (category_id) REFERENCES Category(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS StringVar(
    item_id INT UNSIGNED NOT NULL,
    variable_id INT UNSIGNED NOT NULL,
    `value` TEXT NOT NULL,
    PRIMARY KEY (item_id, variable_id),
    CONSTRAINT fk_stringvar_item FOREIGN KEY (item_id) REFERENCES ItemCollection(id) ON DELETE CASCADE,
    CONSTRAINT fk_stringvar_variable FOREIGN KEY (variable_id) REFERENCES Variable(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS IntVar(
    item_id INT UNSIGNED NOT NULL,
    variable_id INT UNSIGNED NOT NULL,
    `value` INT UNSIGNED NOT NULL,
    PRIMARY KEY (item_id, variable_id),
    CONSTRAINT fk_intvar_item FOREIGN KEY (item_id) REFERENCES ItemCollection(id) ON DELETE CASCADE,
    CONSTRAINT fk_intvar_variable FOREIGN KEY (variable_id) REFERENCES Variable(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS DoubleVar(
    item_id INT UNSIGNED NOT NULL,
    variable_id INT UNSIGNED NOT NULL,
    `value` DOUBLE NOT NULL,
    PRIMARY KEY (item_id, variable_id),
    CONSTRAINT fk_doublevar_item FOREIGN KEY (item_id) REFERENCES ItemCollection(id) ON DELETE CASCADE,
    CONSTRAINT fk_doublevar_variable FOREIGN KEY (variable_id) REFERENCES Variable(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS BoolVar(
    item_id INT UNSIGNED NOT NULL,
    variable_id INT UNSIGNED NOT NULL,
    `value` BOOL NOT NULL,
    PRIMARY KEY (item_id, variable_id),
    CONSTRAINT fk_boolvar_item FOREIGN KEY (item_id) REFERENCES ItemCollection(id) ON DELETE CASCADE,
    CONSTRAINT fk_boolvar_variable FOREIGN KEY (variable_id) REFERENCES Variable(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- User
CREATE TABLE IF NOT EXISTS Role (
    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    permissions INT UNSIGNED NOT NULL DEFAULT 0
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS `User` (
    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    role_id INT UNSIGNED,
    first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    university_id VARCHAR(255),
    CONSTRAINT fk_user_role FOREIGN KEY (role_id) REFERENCES Role(id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS Supervisor(
    user_id INT UNSIGNED NOT NULL REFERENCES `User`(id),
    supervisor_id INT UNSIGNED NOT NULL REFERENCES `User`(id),
    status INT UNSIGNED NOT NULL,
    response_date INT,
    PRIMARY KEY (user_id, supervisor_id),
    CONSTRAINT fk_supervisor_user FOREIGN KEY (user_id) REFERENCES `User`(id) ON DELETE CASCADE,
    CONSTRAINT fk_supervisor_supervisor FOREIGN KEY (supervisor_id) REFERENCES `User`(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Borrow
CREATE TABLE IF NOT EXISTS BorrowRequest (
    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    user_id INT UNSIGNED NOT NULL,
    supervisor_id INT UNSIGNED,
    status INT UNSIGNED NOT NULL,
    request_date INT UNSIGNED NOT NULL,
    response_date INT,
    CONSTRAINT fk_request_user FOREIGN KEY (user_id) REFERENCES `User`(id) ON DELETE CASCADE,
    CONSTRAINT fk_request_supervisor FOREIGN KEY (supervisor_id) REFERENCES `User`(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS BorrowItem (
    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    user_id INT UNSIGNED NOT NULL,
    item_collection_id INT UNSIGNED NOT NULL,
    item_id INT UNSIGNED,
    request_id INT UNSIGNED,
    quantity INT UNSIGNED NOT NULL,
    borrow_date INT,
    borrow_duration INT,
    return_date INT,
    CONSTRAINT fk_borrow_user FOREIGN KEY (user_id) REFERENCES `User`(id) ON DELETE CASCADE,
    CONSTRAINT fk_borrow_collection FOREIGN KEY (item_collection_id) REFERENCES ItemCollection(id) ON DELETE CASCADE ,
    CONSTRAINT fk_borrow_item FOREIGN KEY (item_id) REFERENCES Item(id) ON DELETE SET NULL,
    CONSTRAINT fk_borrow_request FOREIGN KEY (request_id) REFERENCES BorrowRequest(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- Damages
CREATE TABLE IF NOT EXISTS ItemDamage (
    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    borrow_id INT UNSIGNED NOT NULL,
    description TEXT NOT NULL,
    state INT UNSIGNED NOT NULL,
    reported_date INT UNSIGNED NOT NULL,
    quantity INT,
    CONSTRAINT fk_damage_borrow FOREIGN KEY (borrow_id) REFERENCES BorrowItem(id) ON DELETE CASCADE
) ENGINE=InnoDB;