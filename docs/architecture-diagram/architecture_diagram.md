```mermaid
flowchart TB
    
    subgraph APP["app : AppLauncher creates and wires every layer"]
        direction TB
 
        subgraph PRESENTATION["Presentation layer"]
            p_ui["app.ui<br/>LoginFrame, LoginController, HomePageFrame"]
        end
 
        subgraph BUSINESS["Business layer"]
            p_business["app.business<br/>LoginFacade, AuthenticationManager, UserMapper"]
            p_bexception["app.business.exception<br/>AuthenticationException"]
        end
 
        subgraph SECURITY["Security"]
            p_security["app.security<br/>PasswordEncoder, BCryptPasswordEncoder"]
        end
 
        subgraph PERSISTENCE["Persistence layer"]
            p_factory["app.persistence.factory<br/>DAOFactory"]
            p_dao["app.persistence.dao<br/>UserDAO"]
            p_pexception["app.persistence.exception<br/>DataAccessException"]
            p_postgresql["app.persistence.postgresql<br/>PostgreSQLDAOFactory, PostgreSQLUserDAO, ConnectionProvider"]
        end
 
        subgraph SHARED["Shared data classes"]
            p_dto["app.dto<br/>LoginRequest, UserDTO"]
            p_model["app.model<br/>User, Role, Permission"]
        end
    end
 
    db[("PostgreSQL")]
 
    %% Main flow, top to bottom
    p_ui --> p_business
    p_business --> p_security
    p_business --> p_factory
    p_business --> p_dao
 
    %% Persistence internals: the concrete package depends on the abstractions
    p_factory --> p_dao
    p_postgresql --> p_factory
    p_postgresql --> p_dao
    p_dao --> p_pexception
    p_postgresql ==>|"JDBC"| db
 
    %% Exceptions
    p_ui --> p_bexception
    p_business --> p_bexception
 
    %% Shared classes (one arrow per layer instead of one per package)
    p_ui --> p_dto
    p_business --> SHARED
    PERSISTENCE --> p_model
```