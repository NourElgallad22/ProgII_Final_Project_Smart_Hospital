package edu.alexu.smart_hospital.gui;

import edu.alexu.smart_hospital.exception.HospitalException;
import edu.alexu.smart_hospital.exception.StorageException;
import edu.alexu.smart_hospital.pattern.UserAccess;
import edu.alexu.smart_hospital.roles.Roles;
import edu.alexu.smart_hospital.roles.Users;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.util.stream.Collectors;

public class StaffView extends VBox{
    private final AppContext context;
    private final UserAccess userAccess;
    private final TableView<Users> staffTable = new TableView<>();
    private final ObservableList<Users> staffData = FXCollections.observableArrayList();

    public StaffView(AppContext context, UserAccess userAccess) {
        this.context = context;
        this.userAccess = userAccess;
        
        UITheme.apply(this);
        setPadding(new Insets(24));
        setSpacing(18);
        
        Button addStaffBtn = UITheme.primaryButton("+ Add Staff Member");
        addStaffBtn.setOnAction(e -> showAddStaffDialog());
        
        HBox banner = UITheme.buildHeader(
            "Staff Management",
            "Register and manage Admin, Receptionist, Pharmacist, and Accountant accounts",
            addStaffBtn
        );
        
        setupTable();
        UITheme.styleTable(staffTable);
        VBox tableCard = new VBox(staffTable);
        tableCard.getStyleClass().add("panel");
        VBox.setVgrow(staffTable, Priority.ALWAYS);
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        getChildren().addAll(banner, tableCard);
        refreshTable();
    }
    
     private void setupTable() {
        staffTable.setItems(staffData);
        staffTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        staffTable.setPlaceholder(new Label("No staff accounts found. Click '+ Add Staff Member' to create one."));

        TableColumn<Users, String> idCol = new TableColumn<>("Staff ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getId()));

        TableColumn<Users, String> nameCol = new TableColumn<>("Full Name");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));

        TableColumn<Users, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRole().name()));

        TableColumn<Users, String> phoneCol = new TableColumn<>("Phone");
        phoneCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getPhone() != null ? c.getValue().getPhone() : "-"
        ));

        TableColumn<Users, String> userCol = new TableColumn<>("Username");
        userCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUsername()));

        TableColumn<Users, String> passCol = new TableColumn<>("Password");
        passCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPassword()));

        staffTable.getColumns().addAll(idCol, nameCol, roleCol, phoneCol, userCol, passCol);
     }
    
    private void refreshTable() {
        try {
            List<Users> staffOnly = context.authService.getAllUsers().stream()
                    .filter(u -> u.getRole() != Roles.DOCTOR && u.getRole() != Roles.PATIENT)
                    .collect(Collectors.toList());
            staffData.setAll(staffOnly);
        } catch (StorageException e) {
            showAlert(Alert.AlertType.ERROR, "Storage Error", e.getMessage());
        }
    }
    
    private void showAddStaffDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Register Staff Member");
        dialog.setHeaderText("Create a new hospital staff account");

        ButtonType save = new ButtonType("Create Account", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        ComboBox<Roles> roleBox = new ComboBox<>();
        roleBox.getItems().addAll(Roles.ADMIN, Roles.RECEPTIONIST, Roles.PHARMACIST, Roles.ACCOUNTANT);
        roleBox.getSelectionModel().select(Roles.RECEPTIONIST);

        TextField name = new TextField();
        name.setPromptText("Full Name");

        TextField phone = new TextField();
        phone.setPromptText("Phone Number (e.g. 01012345678)");

        TextField username = new TextField();
        username.setPromptText("Login Username");

        TextField password = new TextField();
        password.setPromptText("Login Password");

        int row = 0;
        grid.addRow(row++, new Label("Role:*"), roleBox);
        grid.addRow(row++, new Label("Full Name:*"), name);
        grid.addRow(row++, new Label("Phone:"), phone);
        grid.addRow(row++, new Label("Username:*"), username);
        grid.addRow(row++, new Label("Password:*"), password);

        dialog.getDialogPane().setContent(grid);
        dialog.showAndWait().ifPresent(response -> {
            if (response == save) {
                try {
                    Users created = context.authService.registerStaff(
                            userAccess,
                            roleBox.getValue(),
                            name.getText(),
                            phone.getText(),
                            username.getText(),
                            password.getText()
                    );
                    showAlert(Alert.AlertType.INFORMATION, "Success",
                            created.getRole() + " created with ID: " + created.getId());
                    refreshTable();
                } catch (HospitalException ex) {
                    showAlert(Alert.AlertType.ERROR, "Registration Error", ex.getMessage());
                }
            }
        });
    }
    
    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
