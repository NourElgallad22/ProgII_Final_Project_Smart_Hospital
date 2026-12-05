package edu.alexu.smart_hospital.gui;

import edu.alexu.smart_hospital.exception.*;
import edu.alexu.smart_hospital.pattern.UserAccess;
import edu.alexu.smart_hospital.roles.Patient;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;

public class ViewPatients extends VBox {
    private final AppContext context;
    private final UserAccess userAccess;
    private final TableView<Patient> table = new TableView();
    private final ObservableList<Patient> patientData = FXCollections.observableArrayList();
    private final TextField search = new TextField();

    public ViewPatients(AppContext context, UserAccess userAccess) {
        this.context = context;
        this.userAccess = userAccess;
        
        setPadding(new Insets(25));
        setSpacing(18);
        setStyle("-fx-background-color: #F8FAFC"); //CSS colouring
        
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);
        
        VBox titleBox = new VBox(4);
        Label title = new Label("Patient Directory");
        title.setFont(Font.font("System",FontWeight.BOLD,22));
        title.setTextFill(Color.BLACK);
        
        Label subtitle = new Label("Search, Register & Update Hospital Patient Records");
        subtitle.setTextFill(Color.BLACK);
        
        titleBox.getChildren().addAll(title,subtitle);
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Button add = new Button("+ Add Patient");
        add.setStyle("-fx-background-color: #0F4C5C; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand;");
        add.setOnAction(e -> showPatientDialog(null));
        
        header.getChildren().addAll(titleBox,spacer,add);
        
        search.setPromptText("Search by Patient ID, Name or Phone Number");
        search.setPrefHeight(38);
        search.setMaxWidth(420);
        search.textProperty().addListener((obs,oldVal,newVal) -> refreshTable(newVal));
        
        setupTable();
        VBox.setVgrow(table, Priority.ALWAYS);
        getChildren().addAll(header,search,table);
        refreshTable("");
    }
    
    private void setupTable() {
        table.setItems(patientData);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPlaceholder(new Label("No Patients found. Click '+ Add Patient' to register one."));
        
        TableColumn<Patient,String> id = new TableColumn<>("Patient ID");
        id.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getId()));
    
        TableColumn<Patient,String> name = new TableColumn<>("Patient Name");
        name.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
    
        TableColumn<Patient,String> phone = new TableColumn<>("Patient Phone Number");
        phone.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPhone()));
    
        TableColumn<Patient,String> age = new TableColumn<>("Patient Age");
        age.setCellValueFactory(c -> {
            LocalDate dob = c.getValue().getDOB();
            int calcAge = (dob != null) ? Period.between(dob,LocalDate.now()).getYears() : 0;
            return new SimpleStringProperty(String.valueOf(calcAge));
        });
        
        TableColumn<Patient,String> address = new TableColumn<>("Address");
        address.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAddress()));
        
        TableColumn<Patient,String> emergency = new TableColumn<>("Emergency Contact");
        emergency.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmergencyContact()));
        
        TableColumn<Patient,Void> action = new TableColumn<>("Actions");
        action.setCellFactory(col -> new TableCell<>() {
            private final Button edit = new Button("Edit");
            {
                edit.setStyle("-fx-background-color: #E2E8F0; -fx-text-fill: #0F172A; -fx-font-weight: bold; -fx-cursor: hand;");
                edit.setOnAction(e -> {
                    Patient p = getTableView().getItems().get(getIndex());
                    showPatientDialog(p);
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : edit);
            }
        });
        table.getColumns().addAll(id,name,phone,age,address,emergency,action);
    }
    
    private void refreshTable(String key) {
        try {
            List<Patient> results = context.patientService.search(key);
            patientData.setAll(results);
        } catch(StorageException e) {
            showAlert(Alert.AlertType.ERROR,"Storage Error",e.getMessage());
        }
    }
    
    private void showPatientDialog(Patient existing) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Register New Patient" : "Edit Patient - "+existing.getId());
        
        ButtonType save = new ButtonType("Save Patient",ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(save,ButtonType.CANCEL);
        
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(20));
        
        TextField name = new TextField(existing != null ? existing.getName() : "");
        TextField phone = new TextField(existing != null ? existing.getPhone() : "");
        TextField address = new TextField(existing != null ? existing.getAddress() : "");
        DatePicker DOB = new DatePicker(existing != null ? existing.getDOB() : LocalDate.of(2000,1,1));
        TextField emergency = new TextField(existing != null ? existing.getEmergencyContact() : "");
    
        grid.addRow(0,new Label("Full Name:*"),name);
        grid.addRow(1,new Label("Phone Number (10-15 digits):*"),phone);
        grid.addRow(2,new Label("Address:*"),address);
        grid.addRow(3,new Label("Date of Birth:*"),DOB);
        grid.addRow(4,new Label("Emergency Contact:*"),emergency);
    
        dialog.getDialogPane().setContent(grid);
        dialog.showAndWait().ifPresent(response -> {
            if(response == save) {
                try {
                    if(existing == null) {
                        Patient created = context.patientService.register(userAccess,name.getText(),phone.getText(),address.getText(),DOB.getValue(),emergency.getText());
                        showAlert(Alert.AlertType.INFORMATION,"Success","Patient registered with ID: "+created.getId());
                    } else {
                        context.patientService.updatePatient(userAccess,existing.getId(),name.getText(),phone.getText(),address.getText(),DOB.getValue(),emergency.getText());
                        showAlert(Alert.AlertType.INFORMATION,"Updated","Patient record updated successfully!");
                    }
                    refreshTable(search.getText());
                } catch (HospitalException ex) {
                    showAlert(Alert.AlertType.ERROR,"Validation Error",ex.getMessage());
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
