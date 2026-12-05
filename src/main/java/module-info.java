module com.mycompany.smart_hospital {
    requires javafx.controls;
    requires javafx.fxml;

    opens edu.alexu.smart_hospital to javafx.fxml;
    exports edu.alexu.smart_hospital;
}
