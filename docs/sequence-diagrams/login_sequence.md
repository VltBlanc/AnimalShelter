```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant C as LoginController
    participant R as LoginRequest
    participant F as LoginFacade
    participant S as Stage (JavaFX)

    U->>C: click on "Log in" (onLoginClicked)
    C->>C: errorLabel.setText("") and setVisible(false)
    C->>R: new LoginRequest(username, password)

    alt empty or null field
        R-->>C: IllegalArgumentException
        C->>C: showError("Veuillez remplir tous les champs.")
        C-->>U: error message displayed
    else valid request
        R-->>C: loginReq
        C->>F: login(loginReq)

        alt invalid credentials or no role
            F-->>C: AuthenticationException("Connexion refusée.")
            C->>C: showError(e.getMessage())
            C-->>U: error message displayed
        else data access error
            F-->>C: DataAccessException
            C->>C: showError(e.getMessage())
            C-->>U: error message displayed
        else authentication successful
            F-->>C: UserDTO
            C->>C: showWelcome(user)
            C->>S: setTitle("Animal Shelter – Welcome " + username)
            C->>S: setScene(welcome.fxml, 400x300)
            Note over C,S: if loading fails, IOException then showError(e.getMessage())
            S-->>U: welcome window displayed
        end
    end
```