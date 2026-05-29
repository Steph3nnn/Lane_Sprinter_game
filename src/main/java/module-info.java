module com.example.subwaysprinter {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;
    requires javafx.media;


    opens com.example.subwaysprinter to javafx.fxml;
    exports com.example.subwaysprinter;
}