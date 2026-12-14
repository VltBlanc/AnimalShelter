# Login sequence

```mermaid
sequenceDiagram
    autonumber
    actor U as User
    participant S as Stage (JavaFX)
    participant C as LoginController
    participant R as LoginRequest
    participant F as LoginFacade
    participant M as AuthenticationManager
    participant DAO as UserDAOPostgreSQL
    participant CP as ConnectionProvider
    participant DB as PostgreSQL
    participant PE as BCryptPasswordEncoder
    participant UM as UserMapper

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
        F->>M: authenticate(request.username(), request.password())
        M->>DAO: findByUsername(username)
        DAO->>CP: getConnection()
        CP->>DB: DriverManager.getConnection(url, user, password)
        DB-->>CP: Connection
        CP-->>DAO: Connection
        DAO->>DB: SELECT id, username, password_hash, full_name<br/>FROM users WHERE username = ?
        DB-->>DAO: ResultSet
        Note over DAO,DB: Any SQLException is wrapped in a DataAccessException

        alt database access failure
            DAO-->>M: DataAccessException
            M-->>F: DataAccessException
            F-->>C: DataAccessException
            C->>C: showError(e.getMessage())
            C-->>U: error message displayed
        else user not found
            DAO->>DB: close connection
            DAO-->>M: Optional.empty()
            M-->>F: AuthenticationException("Connexion refusée.")
            F-->>C: AuthenticationException("Connexion refusée.")
            C->>C: showError(e.getMessage())
            C-->>U: error message displayed
        else user found
            DAO->>DAO: build User
            DAO->>DB: SELECT r.id, r.name, rp.permission<br/>FROM user_roles JOIN roles LEFT JOIN role_permissions<br/>WHERE ur.user_id = ?
            DB-->>DAO: ResultSet (one row per role/permission)
            DAO->>DAO: build Roles with Permission[]<br/>user.setRoles(roles)
            DAO->>DB: close connection
            DAO-->>M: Optional.of(user)
            M->>PE: matches(password, user.getPasswordHash())
            PE-->>M: boolean

            alt incorrect password
                M-->>F: AuthenticationException("Connexion refusée.")
                F-->>C: AuthenticationException("Connexion refusée.")
                C->>C: showError(e.getMessage())
                C-->>U: error message displayed
            else correct password
                M->>M: check user.getRoles().isEmpty()

                alt user has no role
                    M-->>F: AuthenticationException("Connexion refusée.")
                    F-->>C: AuthenticationException("Connexion refusée.")
                    C->>C: showError(e.getMessage())
                    C-->>U: error message displayed
                else user has at least one role
                    M-->>F: User
                    F->>UM: toDTO(user)
                    UM-->>F: UserDTO
                    F-->>C: UserDTO
                    C->>C: showWelcome(user)
                    C->>S: setTitle("Animal Shelter – Welcome " + username)
                    C->>S: setScene(welcome.fxml, 400x300)
                    Note over C,S: if loading fails, IOException then showError(e.getMessage())
                    S-->>U: welcome window displayed
                end
            end
        end
    end
```

# Save user sequence

```mermaid
sequenceDiagram
    autonumber
    actor Caller as Business layer
    participant DAO as UserDAOPostgreSQL
    participant CP as ConnectionProvider
    participant DB as PostgreSQL

    Caller->>DAO: save(user)
    DAO->>DAO: check every role has an id<br/>(otherwise DataAccessException, nothing written)
    DAO->>CP: getConnection()
    CP-->>DAO: Connection
    DAO->>DB: setAutoCommit(false)

    DAO->>DB: INSERT INTO users (username, password_hash, full_name)<br/>VALUES (?, ?, ?) RETURNING id
    DB-->>DAO: generated id
    DAO->>DB: INSERT INTO user_roles (user_id, role_id) VALUES (?, ?)<br/>(batch, one per role)

    alt success
        DAO->>DB: COMMIT
        DAO->>DAO: user.setId(id)
        DAO->>DB: close connection
        DAO-->>Caller: return
    else SQLException (duplicate username, unknown role...)
        DAO->>DB: ROLLBACK
        DAO->>DB: close connection
        DAO-->>Caller: throw DataAccessException
    end
```