# Sequence diagrams: user persistence

## findByUsername

```mermaid
sequenceDiagram
    autonumber
    actor Caller as Business layer
    participant Factory as PostgreSQLDAOFactory
    participant DAO as UserDAOPostgreSQL
    participant CP as ConnectionProvider
    participant DB as PostgreSQL

    Caller->>Factory: getUserDAO()
    Factory-->>Caller: UserDAO (same instance on every call)

    Caller->>DAO: findByUsername(username)
    DAO->>CP: getConnection()
    CP->>DB: DriverManager.getConnection(url, user, password)
    DB-->>CP: Connection
    CP-->>DAO: Connection

    DAO->>DB: SELECT id, username, password_hash, full_name<br/>FROM users WHERE username = ?
    DB-->>DAO: ResultSet

    alt no row
        DAO->>DB: close connection
        DAO-->>Caller: Optional.empty()
    else user found
        DAO->>DAO: build User
        DAO->>DB: SELECT r.id, r.name, rp.permission<br/>FROM user_roles JOIN roles LEFT JOIN role_permissions<br/>WHERE ur.user_id = ?
        DB-->>DAO: ResultSet (one row per role/permission)
        DAO->>DAO: build Roles with Permission[]<br/>user.setRoles(roles)
        DAO->>DB: close connection
        DAO-->>Caller: Optional.of(user)
    end

    Note over DAO,DB: Any SQLException is wrapped in a DataAccessException
```

## save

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
