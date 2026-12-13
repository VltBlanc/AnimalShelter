module login.app {

    // ---- Dépendances ----
    requires javafx.controls;      // composants JavaFX
    requires javafx.fxml;          // chargement de login.fxml
    requires java.sql;             // API JDBC (standard Java)
    requires org.postgresql.jdbc;  // driver JDBC PostgreSQL (module automatique)
    requires spring.security.crypto;

    // ---- Packages exportés (nécessaire aussi pour la Javadoc) ----
    exports app;

    // Un package vide fait échouer la compilation :
    // décommenter chaque ligne dès que le package contient une première classe.
    exports app.ui;
    exports app.dto;
    exports app.business;
    exports app.business.exception;
    exports app.security;
    exports app.model;
    exports app.persistence.dao;
    exports app.persistence.factory;
    exports app.persistence.postgresql;

    // ---- Accès par réflexion ----
    opens app.ui to javafx.fxml;   // LoginController et champs @FXML
    opens app to javafx.graphics;  // lancement de AppLauncher
}