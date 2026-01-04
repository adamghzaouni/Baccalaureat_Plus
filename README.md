# Baccalauréat+ (Scattergories Game)

Final Year Project - Modern JavaFX Implementation

## Project Overview

**Baccalauréat+** is a desktop game application built with JavaFX that implements the classic Scattergories word game. Players select a letter and type words for various categories (Country, Animal, Profession, etc.). The application features automatic word validation using both a local database and external web APIs.

## Technologies

- **Language**: Java 17+
- **GUI Framework**: JavaFX 21
- **Build Tool**: Maven
- **Database**: MySQL 8.0+
- **Architecture**: MVC (Model-View-Controller) with Service Layer and DAO Pattern
- **Networking**: TCP Sockets (for multiplayer mode)
- **JSON Parsing**: Gson 2.10
- **Logging**: SLF4J 2.0

## Project Structure

```
Baccalaureat_Plus/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   ├── module-info.java
│   │   │   └── com/bacc/
│   │   │       ├── Main.java
│   │   │       ├── model/           # Domain models
│   │   │       │   ├── Category.java
│   │   │       │   └── Word.java
│   │   │       ├── view/            # JavaFX views (FXML)
│   │   │       ├── controller/      # JavaFX controllers
│   │   │       ├── service/         # Business logic layer
│   │   │       ├── dao/             # Data Access Objects
│   │   │       │   ├── DatabaseConnection.java
│   │   │       │   ├── CategoryDAO.java
│   │   │       │   └── WordDAO.java
│   │   │       ├── network/         # TCP socket communication
│   │   │       └── util/            # Utility classes
│   │   │           └── ConfigurationManager.java
│   │   └── resources/
│   │       ├── application.properties
│   │       └── database/
│   │           └── schema.sql
│   └── test/
│       └── java/
└── pom.xml
```

## Database Setup

### Prerequisites

1. Install MySQL Server 8.0 or higher
2. Start MySQL service

### Configuration

1. **Update database credentials** in `src/main/resources/application.properties`:
   ```properties
   db.url=jdbc:mysql://localhost:3306/baccalaureat_db?useSSL=false&serverTimezone=UTC
   db.username=root
   db.password=YOUR_PASSWORD_HERE
   ```

2. **Create the database** by running the SQL script:
   ```bash
   mysql -u root -p < src/main/resources/database/schema.sql
   ```

   Or manually execute:
   ```sql
   SOURCE src/main/resources/database/schema.sql;
   ```

### Database Schema

- **categories**: Stores game categories (Pays, Animal, Prénom, etc.)
- **words**: Stores validated words with category references and validation status

## Building and Running

### Prerequisites

- JDK 17 or higher
- Maven 3.6+
- MySQL 8.0+

### Build

```bash
mvn clean compile
```

### Run

```bash
mvn javafx:run
```

### Package

```bash
mvn clean package
```

## Word Validation Flow

The application implements a two-tier validation system:

1. **Local Database Check**: First checks if the word exists in the `words` table
2. **External API Check**: If not found locally, queries the external dictionary API
3. **Cache Result**: If the API validates the word, it's inserted into the local database

This approach ensures:
- Fast validation for previously checked words
- Growing vocabulary database over time
- Offline capability for cached words

## Configuration

All configuration is managed through `application.properties`:

- Database connection settings
- API endpoint URLs
- Connection pool parameters
- Application metadata

## Architecture

### MVC Pattern

- **Model**: POJO classes (`Category`, `Word`) representing domain entities
- **View**: FXML files defining the UI layout
- **Controller**: JavaFX controllers handling user interactions

### Service Layer

Business logic separated from controllers for better testability and maintainability.

### DAO Pattern

Database access abstracted through DAO classes:
- `CategoryDAO`: CRUD operations for categories
- `WordDAO`: Word validation and persistence

### Singleton Pattern

- `DatabaseConnection`: Manages database connectivity
- `ConfigurationManager`: Centralized configuration access

## Logging

The application uses SLF4J with Simple implementation. Logs include:
- Database connection events
- Word validation attempts
- Error tracking
- Application lifecycle events

## Future Development (Not Yet Implemented)

- UI/UX implementation (FXML views and controllers)
- Service layer for business logic
- Word validation service with API integration
- Multiplayer networking (TCP sockets)
- Game logic and timer
- User profiles and statistics

## Authors

**Baccalauréat+ Team**

## License

Academic Project - Final Year
