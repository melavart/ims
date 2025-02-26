-- ---------------------------------
-- Initialize all database tables
-- ---------------------------------
-- Item
CREATE TABLE IF NOT EXISTS Category (
    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS ItemCollection (
    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    categoryId INT UNSIGNED NOT NULL,
    name VARCHAR(255) UNIQUE NOT NULL,
    type TINYINT UNSIGNED NOT NULL,
    totalQuantity INT UNSIGNED NOT NULL DEFAULT 0,
    availableQuantity INT UNSIGNED NOT NULL DEFAULT 0,
    description TEXT,
    vendor VARCHAR(255),
    room VARCHAR(255),
    position VARCHAR(255),
    CONSTRAINT fk_collection_category FOREIGN KEY (categoryId) REFERENCES Category(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS Item (
    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    collectionId INT UNSIGNED NOT NULL,
    state TINYINT UNSIGNED NOT NULL, -- condition is reserved, and I don't want to bother with `quotes`, so now its state
    status TINYINT UNSIGNED NOT NULL,
    CONSTRAINT fk_item_collection FOREIGN KEY (collectionId) REFERENCES ItemCollection(id)
) ENGINE=InnoDB;

-- Item Category Variables
CREATE TABLE IF NOT EXISTS Variable(
    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    categoryId INT UNSIGNED NOT NULL,
    name VARCHAR(255) NOT NULL,
    type TINYINT UNSIGNED NOT NULL,
    CONSTRAINT fk_variable_category FOREIGN KEY (categoryId) REFERENCES Category(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS StringVar(
    itemId INT UNSIGNED NOT NULL,
    variableId INT UNSIGNED NOT NULL,
    value TEXT NOT NULL,
    PRIMARY KEY (itemId, variableId),
    CONSTRAINT fk_stringvar_item FOREIGN KEY (itemId) REFERENCES ItemCollection(id),
    CONSTRAINT fk_stringvar_variable FOREIGN KEY (variableId) REFERENCES Variable(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS IntVar(
    itemId INT UNSIGNED NOT NULL,
    variableId INT UNSIGNED NOT NULL,
    value INT UNSIGNED NOT NULL,
    PRIMARY KEY (itemId, variableId),
    CONSTRAINT fk_intvar_item FOREIGN KEY (itemId) REFERENCES ItemCollection(id),
    CONSTRAINT fk_intvar_variable FOREIGN KEY (variableId) REFERENCES Variable(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS DoubleVar(
    itemId INT UNSIGNED NOT NULL,
    variableId INT UNSIGNED NOT NULL,
    value DOUBLE NOT NULL,
    PRIMARY KEY (itemId, variableId),
    CONSTRAINT fk_doublevar_item FOREIGN KEY (itemId) REFERENCES ItemCollection(id),
    CONSTRAINT fk_doublevar_variable FOREIGN KEY (variableId) REFERENCES Variable(id)
) ENGINE=InnoDB;

-- User
CREATE TABLE IF NOT EXISTS Role (
    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    permissions INT UNSIGNED NOT NULL DEFAULT 0
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS User (
    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    roleId INT UNSIGNED NOT NULL,
    firstName VARCHAR(255) NOT NULL,
    lastName VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    universityId VARCHAR(255),
    CONSTRAINT fk_user_role FOREIGN KEY (roleId) REFERENCES Role(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS Supervisor(
    userId INT UNSIGNED NOT NULL REFERENCES User(id),
    supervisorId INT UNSIGNED NOT NULL REFERENCES User(id),
    status TINYINT UNSIGNED NOT NULL,
    responseDate INT,
    PRIMARY KEY (userId, supervisorId),
    CONSTRAINT fk_supervisor_user FOREIGN KEY (userId) REFERENCES User(id),
    CONSTRAINT fk_supervisor_supervisor FOREIGN KEY (supervisorId) REFERENCES User(id)
) ENGINE=InnoDB;

-- Borrow
CREATE TABLE IF NOT EXISTS BorrowRequest (
    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    userId INT UNSIGNED NOT NULL,
    supervisorId INT UNSIGNED,
    status TINYINT UNSIGNED NOT NULL,
    requestDate INT UNSIGNED NOT NULL,
    responseDate INT,
    CONSTRAINT fk_request_user FOREIGN KEY (userId) REFERENCES User(id),
    CONSTRAINT fk_request_supervisor FOREIGN KEY (supervisorId) REFERENCES User(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS BorrowItem (
    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    userId INT UNSIGNED NOT NULL,
    itemCollectionId INT UNSIGNED NOT NULL,
    itemId INT UNSIGNED,
    requestId INT UNSIGNED,
    quantity INT UNSIGNED NOT NULL,
    borrowDate INT,
    borrowDuration INT,
    returnDate INT,
    CONSTRAINT fk_borrow_user FOREIGN KEY (userId) REFERENCES User(id),
    CONSTRAINT fk_borrow_collection FOREIGN KEY (itemCollectionId) REFERENCES ItemCollection(id),
    CONSTRAINT fk_borrow_item FOREIGN KEY (itemId) REFERENCES Item(id),
    CONSTRAINT fk_borrow_request FOREIGN KEY (requestId) REFERENCES BorrowRequest(id)
) ENGINE=InnoDB;

-- Damages
CREATE TABLE IF NOT EXISTS ItemDamage (
    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    borrowId INT UNSIGNED NOT NULL,
    description TEXT NOT NULL,
    state TINYINT UNSIGNED NOT NULL,
    reportedDate INT UNSIGNED NOT NULL,
    quantity INT,
    CONSTRAINT fk_damage_borrow FOREIGN KEY (borrowId) REFERENCES BorrowItem(id)
) ENGINE=InnoDB;