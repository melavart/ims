# PS Inventory Management System 

## Introduction

The Inventory Management System (IMS) was developed as a Bachelor Design project in 2025 for the Pervasive Systems research group (PS) at the University of Twente.

It is a web-based application built using **Java Spring Boot** that helps organize and keep track of hardware inventory and borrowing activities.

---

## Technologies Used

### Client
- Built with **React (JavaScript)**
- Uses **Bootstrap** for styling

### Server
- Developed using **Java 23** and **Spring Boot**
- Integrates **Hibernate** for ORM
- Utilizes DTOs, services, and REST controllers

### Email
- Email templates rendered with **ThymeLeaf**
- Sent using **JavaMail**

---

## Getting Started

### Prerequisites

- **Java 23 JDK** (tested with OpenJDK 23)
- **Node.js & NPM**: [Installation Guide](https://docs.npmjs.com/downloading-and-installing-node-js-and-npm/)
- **MariaDB** (default) or **MySQL**
- **Apache Maven**: [Install Maven](https://maven.apache.org/install.html)
- **SMTP Email Server** credentials (Gmail, Microsoft, etc.)

#### Using MySQL instead of MariaDB

Add this to `config/application-default.properties`:

```properties
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
```

---

## Running the JAR

Run the pre-built JAR with:

```bash
java -jar InventorySystem.jar
```

### First-Time Setup

On first run:
- Server will exit and generate `config/application-default.properties`
- Update DB and SMTP credentials in that file
- Restart the server

### Accessing the App

- Default: `http://localhost:8080/`
- To change port: edit `server.port` in the config file

### Enabling HTTPS

Add the following to `config/application-default.properties` (with your own paths and password):

```properties
# Use HTTPS
security.require-ssl=true 
server.ssl.key-store=/path/to/your/key.p12
server.ssl.key-store-password=certificatepassword
server.ssl.keyStoreType=PKCS12
server.port=443
```

---

## Manual Installation

### 1. Clone the Project

Clone from GitLab or download and extract the ZIP.

### 2. Open in IDE

Recommended: IntelliJ (includes predefined run configurations)

### 3. Install Dependencies

#### IntelliJ:
Run the `Install` configuration.

#### Other IDEs:

```bash
# Maven
mvn install

# Client
cd src/main/client
npm install --include=dev

# Email Templates
cd src/main/email
npm install
```

### 4. Build Frontend & Email

```bash
# Client
cd src/main/client
npm run build

# Email Templates
cd src/main/email
npm run build
```

### 5. Build Maven Project

```bash
mvn clean package
```

### 6. Run the JAR

See the [Running the JAR](#running-the-jar) section above.

---

## IntelliJ Run Configurations

| Configuration                 | Description                                                            |
|------------------------------|------------------------------------------------------------------------|
| Install                      | Install all Maven and NPM packages                                     |
| Backend with Integrated Frontend | Build and run full backend including frontend and email templates   |
| Backend                      | Build backend and email, then run                                      |
| Backend only                 | Run backend only                                                       |
| Frontend Only                | Serve frontend only at `http://localhost:5173/`                        |
| Email Build Only             | Build email templates only                                             |
| Backend Test                 | Run backend JUnit tests                                                |

> Note: Running backend without building frontend/email uses old builds.

---

## Docker Deployment

### Option 1: Using Dockerfile

```bash
docker build -t inventory-system .
```

### Option 2: Custom Container

- Use `openjdk:23-jdk-slim`
- Copy your JAR to the image
- Set up entrypoint to run:

```bash
java -jar InventorySystem.jar
```

---

## License

This system was developed as an academic project for the University of Twente. For educational and internal use only.

---