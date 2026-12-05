module com.mycompany.smart_hospital {
    requires javafx.controls;
    requires javafx.fxml;

    opens edu.alexu.smart_hospital to javafx.fxml;
    exports edu.alexu.smart_hospital;
    exports edu.alexu.smart_hospital.gui;
    exports edu.alexu.smart_hospital.main;
    exports edu.alexu.smart_hospital.roles;
    exports edu.alexu.smart_hospital.Departments;
    exports edu.alexu.smart_hospital.service;
    exports edu.alexu.smart_hospital.repository;
    exports edu.alexu.smart_hospital.pattern;
    exports edu.alexu.smart_hospital.exception;
}
