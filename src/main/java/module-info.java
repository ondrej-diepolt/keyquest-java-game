module cz.cvut.fel.pjv.keyquest_gameengine {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.json;
    requires java.desktop;
    requires java.logging;


    opens cz.cvut.fel.pjv.keyquest_gameengine to javafx.fxml;
    exports cz.cvut.fel.pjv.keyquest_gameengine;
}