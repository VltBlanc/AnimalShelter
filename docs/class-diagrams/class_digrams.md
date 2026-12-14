# Class diagram 1/2: UI, business and security

Les classes `User`, `Role`, `UserDAO`, `DataAccessException`, `PostgreSQLDAOFactory` et `ConnectionProvider` sont réduites à leur nom ici. Leur détail est dans le diagramme 2/2.

```mermaid
classDiagram
    direction TB

    namespace javafx {
        class Application {
            <<JavaFX>>
            +start(Stage stage)* void
            +launch(Class, String[])$ void
        }
    }

    namespace ui {
        class AppLauncher {
            +main(String[] args)$ void
            +start(Stage stage) void
        }
        class LoginFrame {
            +start(Stage stage) void
            -envOrDefault(String name, String defaultValue)$ String
        }
        class LoginController {
            -TextField usernameField
            -PasswordField passwordField
            -Label errorLabel
            -LoginFacade loginFacade
            +setLoginFacade(LoginFacade facade) void
            -onLoginClicked() void
            -showError(String message) void
            -showWelcome(UserDTO user) void
        }
    }

    namespace business {
        class LoginFacade {
            -AuthenticationManager manager
            -UserMapper mapper
            +LoginFacade(AuthenticationManager manager, UserMapper mapper)
            +login(LoginRequest request) UserDTO
        }
        class AuthenticationManager {
            -String LOGIN_FAILED$
            -UserDAO userDAO
            -PasswordEncoder passwordEncoder
            +AuthenticationManager(UserDAO userDAO, PasswordEncoder passwordEncoder)
            +authenticate(String username, String password) User
        }
        class UserMapper {
            +toDTO(User user) UserDTO
        }
    }

    namespace dto {
        class LoginRequest {
            <<record>>
            +username() String
            +password() String
        }
        class UserDTO {
            <<record>>
            +id() int
            +username() String
            +fullname() String
            +roles() Set~Role~
        }
    }

    namespace exception {
        class AuthenticationException {
            +AuthenticationException(String message)
        }
    }

    namespace security {
        class PasswordEncoder {
            <<interface>>
            +hash(String rawPassword) String
            +matches(String rawPassword, String hash) boolean
        }
        class BCryptPasswordEncoder {
            -org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder delegate
            +hash(String rawPassword) String
            +matches(String rawPassword, String hash) boolean
        }
    }

    namespace model {
        class User {
            see diagram 2
        }
        class Role {
            see diagram 2
        }
    }

    namespace persistence {
        class UserDAO {
            see diagram 2
        }
        class DataAccessException {
            see diagram 2
        }
        class PostgreSQLDAOFactory {
            see diagram 2
        }
        class ConnectionProvider {
            see diagram 2
        }
    }

    %% ---------- Heritage / realisation ----------
    Application <|-- AppLauncher
    Application <|-- LoginFrame
    Exception <|-- AuthenticationException
    PasswordEncoder <|.. BCryptPasswordEncoder

    %% ---------- UI ----------
    AppLauncher ..> LoginFrame : launch(LoginFrame.class)
    LoginFrame ..> LoginController : loads via FXMLLoader (login.fxml)
    LoginFrame ..> LoginFacade : builds and injects
    LoginFrame ..> AuthenticationManager : builds
    LoginFrame ..> UserMapper : builds
    LoginFrame ..> PostgreSQLDAOFactory : builds
    LoginFrame ..> ConnectionProvider : builds
    LoginFrame ..> BCryptPasswordEncoder : builds
    LoginController --> LoginFacade : loginFacade
    LoginController ..> LoginRequest : creates
    LoginController ..> UserDTO : receives
    LoginController ..> AuthenticationException : catches
    LoginController ..> DataAccessException : catches

    %% ---------- Business ----------
    LoginFacade --> AuthenticationManager : uses
    LoginFacade --> UserMapper : uses
    LoginFacade ..> LoginRequest : receives
    LoginFacade ..> UserDTO : returns
    LoginFacade ..> AuthenticationException : propagates
    LoginFacade ..> DataAccessException : propagates
    AuthenticationManager --> UserDAO : uses
    AuthenticationManager --> PasswordEncoder : uses
    AuthenticationManager ..> User : returns
    AuthenticationManager ..> AuthenticationException : throws
    UserMapper ..> User : reads
    UserMapper ..> UserDTO : creates
    UserDTO ..> Role
```

# Class diagram 2/2: user model and persistence

`AuthenticationManager` est réduit à son nom ici. Son détail est dans le diagramme 1/2.

```mermaid
classDiagram
    direction LR

    namespace business {
        class AuthenticationManager {
            see diagram 1
        }
    }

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

    AuthenticationManager --> UserDAO : uses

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