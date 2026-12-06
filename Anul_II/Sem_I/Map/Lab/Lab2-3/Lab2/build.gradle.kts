plugins {
    id("java")
    // * application = task-ul run, javafxplugin = JavaFX
    id("application")
    id("org.openjfx.javafxplugin") version "0.1.0"
}

repositories {
    mavenCentral()
}

// * controls = butoane, tabele; fxml = fisierele .fxml
javafx {
    version = "21.0.5"
    modules = listOf("javafx.controls", "javafx.fxml")
}

// * clasa cu main si numele modulului
application {
    mainModule.set("socialnetwork")
    mainClass.set("ui.StartApplication")
}

dependencies {
    // driverul JDBC pentru PostgreSQL
    implementation("org.postgresql:postgresql:42.7.7")
}
