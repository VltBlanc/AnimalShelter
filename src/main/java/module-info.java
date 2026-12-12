module login.app {

    // ---- Dépendances ----
    requires javafx.controls;      // composants JavaFX
    requires javafx.fxml;          // chargement de login.fxml
    requires java.sql;             // API JDBC (standard Java)
    requires org.postgresql.jdbc;  // driver JDBC PostgreSQL (module automatique)
    requires jbcrypt;              // BCrypt (module automatique)

    // ---- Packages exportés (nécessaire aussi pour la Javadoc) ----
    exports app;

    // Un package vide fait échouer la compilation :
    // décommenter chaque ligne dès que le package contient une première classe.
    // exports app.ui;                     // Emie
    // exports app.dto;                    // Emie
    // exports app.business;               // Valentin
    // exports app.business.exception;     // Valentin
    // exports app.security;               // Valentin
    // exports app.model;                  // Hugo
    // exports app.persistence;            // Hugo
    // exports app.persistence.dao;        // Hugo
    // exports app.persistence.factory;    // Hugo
    // exports app.persistence.postgresql;       // Hugo

    // ---- Accès par réflexion ----
    opens app.ui to javafx.fxml;   // LoginController et champs @FXML
    opens app to javafx.graphics;  // lancement de AppLauncher
}