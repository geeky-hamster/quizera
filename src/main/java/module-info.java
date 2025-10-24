module com.tcet {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;

    opens com.tcet.quizera to javafx.fxml;
    opens com.tcet.quizera.controller to javafx.fxml;
    opens com.tcet.quizera.main to javafx.graphics;
    
    exports com.tcet.quizera;
    exports com.tcet.quizera.controller;
    exports com.tcet.quizera.main;
    exports com.tcet.quizera.modal;
    exports com.tcet.quizera.util;
    exports com.tcet.quizera.test;
}
