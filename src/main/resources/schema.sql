-- ---------------------------------
-- Initialize all database tables
-- ---------------------------------
-- Users
CREATE TABLE IF NOT EXISTS Users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    role_id INT NOT NULL DEFAULT 0,
    first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    university_id VARCHAR(255),
    FULLTEXT (first_name, last_name, email, university_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS Supervisor(
    guest_id INT NOT NULL,
    employee_id INT NOT NULL,
    status INT NOT NULL,
    request_date BIGINT NOT NULL,
    response_date BIGINT,
    PRIMARY KEY (guest_id, employee_id),
    CONSTRAINT ck_supervisor_response_date CHECK ( response_date is NULL or response_date >= request_date ),
    CONSTRAINT fk_supervisor_user FOREIGN KEY (guest_id) REFERENCES Users(id) ON DELETE CASCADE,
    CONSTRAINT fk_supervisor_supervisor FOREIGN KEY (employee_id) REFERENCES Users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Project
CREATE TABLE IF NOT EXISTS Project (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) UNIQUE NOT NULL,
    start_date BIGINT NOT NULL,
    end_date BIGINT,
    contact_person INT,
    FULLTEXT (name),
    CONSTRAINT ck_project_end_date CHECK ( end_date is NULL or end_date >= start_date ),
    CONSTRAINT fk_project_contact FOREIGN KEY (contact_person) REFERENCES Users(id) ON DELETE SET NULL
);

-- Item
CREATE TABLE IF NOT EXISTS Category (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) UNIQUE NOT NULL,
    FULLTEXT (name)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS ItemCollection (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) UNIQUE NOT NULL,
    category_id INT,
    type INT NOT NULL,
    total_quantity INT NOT NULL DEFAULT 0,
    available_quantity INT NOT NULL DEFAULT 0,
    description TEXT,
    vendor VARCHAR(255),
    room VARCHAR(255),
    position VARCHAR(255),
    project_id INT,
    FULLTEXT (name, description, vendor),
    CONSTRAINT ck_collection_quantity CHECK ( total_quantity >= 0 and available_quantity >= 0 ),
    CONSTRAINT fk_collection_category FOREIGN KEY (category_id) REFERENCES Category(id) ON DELETE SET NULL,
    CONSTRAINT fk_collection_project FOREIGN KEY (project_id) REFERENCES Project(id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS Item (
    id INT AUTO_INCREMENT PRIMARY KEY,
    item_collection_id INT NOT NULL,
    state INT NOT NULL, -- condition is reserved, and I don't want to bother with `quotes`, so now its state
    status INT NOT NULL,
    project_id INT,
    CONSTRAINT fk_item_collection FOREIGN KEY (item_collection_id) REFERENCES ItemCollection(id) ON DELETE CASCADE,
    CONSTRAINT fk_item_project FOREIGN KEY (project_id) REFERENCES Project(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- Item Category Variables
CREATE TABLE IF NOT EXISTS Variable(
    id INT AUTO_INCREMENT PRIMARY KEY,
    category_id INT NOT NULL,
    name VARCHAR(255) NOT NULL,
    type INT NOT NULL,
    UNIQUE (category_id, name),
    FULLTEXT (name),
    CONSTRAINT fk_variable_category FOREIGN KEY (category_id) REFERENCES Category(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS StringVar(
    item_id INT NOT NULL,
    variable_id INT NOT NULL,
    var_value TEXT,
    PRIMARY KEY (item_id, variable_id),
    CONSTRAINT fk_stringvar_item FOREIGN KEY (item_id) REFERENCES ItemCollection(id) ON DELETE CASCADE,
    CONSTRAINT fk_stringvar_variable FOREIGN KEY (variable_id) REFERENCES Variable(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS IntVar(
    item_id INT NOT NULL,
    variable_id INT NOT NULL,
    var_value INT,
    PRIMARY KEY (item_id, variable_id),
    CONSTRAINT fk_intvar_item FOREIGN KEY (item_id) REFERENCES ItemCollection(id) ON DELETE CASCADE,
    CONSTRAINT fk_intvar_variable FOREIGN KEY (variable_id) REFERENCES Variable(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS DoubleVar(
    item_id INT NOT NULL,
    variable_id INT NOT NULL,
    var_value DOUBLE,
    PRIMARY KEY (item_id, variable_id),
    CONSTRAINT fk_doublevar_item FOREIGN KEY (item_id) REFERENCES ItemCollection(id) ON DELETE CASCADE,
    CONSTRAINT fk_doublevar_variable FOREIGN KEY (variable_id) REFERENCES Variable(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS BoolVar(
    item_id INT NOT NULL,
    variable_id INT NOT NULL,
    var_value BOOL,
    PRIMARY KEY (item_id, variable_id),
    CONSTRAINT fk_boolvar_item FOREIGN KEY (item_id) REFERENCES ItemCollection(id) ON DELETE CASCADE,
    CONSTRAINT fk_boolvar_variable FOREIGN KEY (variable_id) REFERENCES Variable(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Borrow
CREATE TABLE IF NOT EXISTS BorrowRequest (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    supervisor_id INT,
    status INT NOT NULL,
    request_date BIGINT NOT NULL,
    response_date BIGINT,
    CONSTRAINT ck_request_response_date CHECK ( response_date is NULL or response_date >= request_date ),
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
    borrow_date BIGINT NOT NULL,
    borrowed_until BIGINT NOT NULL, -- date
    return_date BIGINT,
    CONSTRAINT ck_borrow_until_date CHECK ( borrowed_until >= borrow_date ),
    CONSTRAINT ck_borrow_return_date CHECK ( return_date >= borrow_date ),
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
    user_id INT,
    project_id INT,
    item_collection_id INT NOT NULL,
    quantity INT NOT NULL,
    order_date BIGINT NOT NULL,
    CONSTRAINT fk_order_user FOREIGN KEY (user_id) REFERENCES Users(id) ON DELETE SET NULL,
    CONSTRAINT fk_order_project FOREIGN KEY (project_id) REFERENCES Project(id) ON DELETE SET NULL,
    CONSTRAINT fk_order_collection FOREIGN KEY (item_collection_id) REFERENCES ItemCollection(id) ON DELETE CASCADE
) ENGINE=InnoDB;