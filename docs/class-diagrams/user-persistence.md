# Class diagram: user model and persistence

Covers `app.model.User`, `Role`, `Permission` and the `app.persistence` packages.

```mermaid
classDiagram
    direction LR

    namespace model {
        class User {
            -int id
            -String username
            -String passwordHash
            -String fullName
            -String email
            -Set~Role~ roles
            +getId() int
            +setId(int id) void
            +getUsername() String
            +setUsername(String username) void
            +getPasswordHash() String
            +setPasswordHash(String passwordHash) void
            +getFullName() String
            +setFullName(String fullName) void
            +getEmail() String
            +setEmail(String email) void
            +getRoles() Set~Role~
            +setRoles(Set~Role~ roles) void
        }
        class Role {
            -int id
            -String name
            -Permission[] permissions
            +getId() int
            +setId(int id) void
            +getName() String
            +setName(String name) void
            +getPermissions() Permission[]
            +setPermissions(Permission[] permissions) void
        }
        class Permission {
            <<enumeration>>
            VIEW
            ADD
            UPDATE
            DELETE
        }
    }

    namespace persistence {
        class DataAccessException {
            +DataAccessException(String message)
            +DataAccessException(String message, Throwable cause)
        }
        class UserDAO {
            <<interface>>
            +findByUsername(String username) Optional~User~
            +save(User user) void
        }
        class DAOFactory {
            <<abstract>>
            -UserDAO userDAO
            +getUserDAO() UserDAO
            #createUserDAO()* UserDAO
        }
        class ConnectionProvider {
            -String url
            -String user
            -String password
            +ConnectionProvider(String url, String user, String password)
            +getConnection() Connection
        }
        class UserDAOPostgreSQL {
            -ConnectionProvider connectionProvider
            +UserDAOPostgreSQL(ConnectionProvider connectionProvider)
            +findByUsername(String username) Optional~User~
            +save(User user) void
        }
        class PostgreSQLDAOFactory {
            -ConnectionProvider connectionProvider
            +PostgreSQLDAOFactory(ConnectionProvider connectionProvider)
            #createUserDAO() UserDAO
        }
    }

    User "*" --> "*" Role : roles
    Role "*" --> "*" Permission : permissions

    RuntimeException <|-- DataAccessException
    UserDAO <|.. UserDAOPostgreSQL
    DAOFactory <|-- PostgreSQLDAOFactory
    DAOFactory --> "0..1" UserDAO : singleton
    PostgreSQLDAOFactory ..> UserDAOPostgreSQL : creates
    PostgreSQLDAOFactory --> ConnectionProvider
    UserDAOPostgreSQL --> ConnectionProvider
    UserDAO ..> User
    UserDAO ..> DataAccessException : throws
    ConnectionProvider ..> DataAccessException : throws
```
