```mermaid
classDiagram
    direction LR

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

    class Application {
        <<JavaFX>>
        +start(Stage stage)* void
        +launch(Class, String[])$ void
    }

    class LoginFacade {
        <<business>>
        +login(LoginRequest request) UserDTO
    }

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

    class AuthenticationException {
        <<exception>>
    }

    class DataAccessException {
        <<exception>>
    }

    class AuthenticationManager {
        <<business>>
    }
    class UserMapper {
        <<business>>
    }
    class PostgreSQLDAOFactory {
        <<persistence>>
    }
    class ConnectionProvider {
        <<persistence>>
    }
    class BCryptPasswordEncoder {
        <<security>>
    }

    Application <|-- AppLauncher
    Application <|-- LoginFrame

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
```