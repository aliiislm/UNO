module com.example.uno {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.net.http;

    opens com.example.uno to javafx.fxml;
    opens com.example.uno.View to javafx.fxml;

    exports com.example.uno;
    exports com.example.uno.Controller;
    exports com.example.uno.Model;
    exports com.example.uno.Model.DataStructures;
    exports com.example.uno.View;
}