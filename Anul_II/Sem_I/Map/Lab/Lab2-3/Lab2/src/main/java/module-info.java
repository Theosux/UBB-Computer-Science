// * modulul aplicatiei: ce module foloseste si ce pachete deschide
module socialnetwork {
    // * JavaFX
    requires javafx.controls;
    requires javafx.fxml;
    // * JDBC
    requires java.sql;

    // * FXMLLoader are nevoie de reflexie pe controllere
    opens controller to javafx.fxml;
    // * PropertyValueFactory citeste getterii prin reflexie
    opens domain to javafx.base;
    opens dto to javafx.base;

    // * JavaFX creeaza obiectul StartApplication
    exports ui;
}
