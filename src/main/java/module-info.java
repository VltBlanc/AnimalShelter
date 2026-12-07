module login.app {

    // ---- Dépendances ----
    requires javafx.controls;      // composants JavaFX
    requires javafx.fxml;          // chargement de login.fxml
    requires java.sql;             // JDBC
    requires org.postgresql.jdbc;  // driver PostgreSQL (module automatique)
    requires jbcrypt;              // BCrypt (module automatique)

    // ---- Packages exportés (nécessaire aussi pour la Javadoc) ----
    exports app;
    exports app.ui;
    exports app.dto;
    exports app.business;
    exports app.business.exception;
    exports app.security;
    exports app.model;
    exports app.persistence;
    exports app.persistence.dao;
    exports app.persistence.factory;
    exports app.persistence.postgresql;

    // ---- Accès par réflexion ----
    opens app.ui to javafx.fxml;   // LoginController et champs @FXML
    opens app to javafx.graphics;  // lancement de AppLauncher
}