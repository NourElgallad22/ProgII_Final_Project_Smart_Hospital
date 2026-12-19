package edu.alexu.smart_hospital.gui;

import edu.alexu.smart_hospital.Departments.Department;
import edu.alexu.smart_hospital.exception.*;
import edu.alexu.smart_hospital.pattern.UserAccess;
import edu.alexu.smart_hospital.roles.Doctor;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.StringConverter;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import javafx.geometry.Insets;

public class DrDepView extends VBox {
    
    private final AppContext context;
    private final UserAccess userAccess;
    private final TableView<Doctor> docTable = new TableView<>();
    private final ObservableList<Doctor> docData = FXCollections.observableArrayList();
    private final FlowPane deptChipPane = new FlowPane(10,10);

    public DrDepView(AppContext context, UserAccess userAccess) {
        this.context = context;
        this.userAccess = userAccess;
        
        UITheme.apply(this);
        setPadding(new Insets(24));
        setSpacing(18);
        
        Button addDep = new Button("+ Add Department");
        addDep.setOnAction(e -> showAddDepDialog());
        
        Button addDoc = new Button("+ Add Doctor");
        addDoc.setOnAction(e -> showDrDialog(null));
        
        HBox headerActions = new HBox(10,addDep,addDoc);
        headerActions.setAlignment(Pos.CENTER_RIGHT);
        HBox banner = UITheme.buildHeader(
                "Doctors & Departments",
                "Manage hospital departments, working hours, consultation fees & active status",
                headerActions
        );
        
        Label deptLabel = new Label("Active Departments");
        deptLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1f4d34;");
        
        VBox deptCard = new VBox(10, deptLabel, deptChipPane);
        deptCard.getStyleClass().add("panel");
        deptCard.setPadding(new Insets(14, 18, 14, 18));
        deptCard.setStyle("-fx-background-color: white; -fx-background-radius: 4; -fx-border-color: #b9ccbd; -fx-border-radius: 4;");
        
        setupDrTable();
        UITheme.styleTable(docTable);
        VBox tableCard = new VBox(docTable);
        tableCard.getStyleClass().add("panel");
        VBox.setVgrow(docTable, Priority.ALWAYS);
        VBox.setVgrow(tableCard, Priority.ALWAYS);
        
        getChildren().addAll(banner,deptCard,tableCard);
        refreshAll();
    }
    
    private void setupDrTable() {
        docTable.setItems(docData);
        docTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        docTable.setPlaceholder(new Label("No Doctors found. Click '+ Add Doctor' to add one."));
        
        TableColumn<Doctor,String> id = new TableColumn<>("ID");
        id.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getId()));
    
        TableColumn<Doctor,String> name = new TableColumn<>("Name");
        name.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
    
        TableColumn<Doctor,String> dept = new TableColumn<>("Department");
        dept.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDepartment() != null ? c.getValue().getDepartment().getName() : "N/A"));
    
        TableColumn<Doctor,String> specialty = new TableColumn<>("Speciality");
        specialty.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSpecialty()));
        
        TableColumn<Doctor,String> hours = new TableColumn<>("Working Hours");
        hours.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStartTime()+" - "+c.getValue().getEndTime()));
        
        TableColumn<Doctor,String> fees = new TableColumn<>("Fee (EGP)");
        fees.setCellValueFactory(c -> new SimpleStringProperty(String.format("%.0f (%d min)",c.getValue().getConsultationFee(), c.getValue().getAppointmentDuration())));
        
        TableColumn<Doctor,String> status = new TableColumn<>("Status");
        status.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isActive() ? "Active" : "Inactive"));
        
        TableColumn<Doctor,Void> action = new TableColumn<>("Actions");
        action.setCellFactory(col -> new TableCell<>() {
            private final Button edit = UITheme.secondaryButton("Edit");
            private final Button toggle = UITheme.secondaryButton("Toggle");
            private final HBox box = new HBox(6,edit,toggle);
            {
                edit.setOnAction(e -> showDrDialog(getTableView().getItems().get(getIndex())));
                toggle.setOnAction(e -> {
                    Doctor d = getTableView().getItems().get(getIndex());
                    try {
                        context.docService.setDrStatus(userAccess,d.getId(),!d.isActive());
                        refreshAll();
                    } catch (HospitalException ex) {
                        showAlert(Alert.AlertType.ERROR,"Error",ex.getMessage());
                    }
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if(empty) {
                    setGraphic(null);
                } else {
                    Doctor d = getTableView().getItems().get(getIndex());
                    toggle.setText(d.isActive() ? "Deactivate" : "Activate");
                    setGraphic(box);
               }
            }
        });
        docTable.getColumns().addAll(id,name,dept,specialty,hours,fees,status,action);
    }
    
    private void refreshAll() {
        try {
            deptChipPane.getChildren().clear();
            for(Department dep : context.deptService.getAllDep()) {
                Label chip = new Label(dep.getName()+" ("+dep.getId()+")");
                chip.getStyleClass().add("badge-paid");
                deptChipPane.getChildren().add(chip);
            }
            docData.setAll(context.docService.getAllDr());
        } catch (StorageException e) {
            showAlert(Alert.AlertType.ERROR,"Storage Error",e.getMessage());
        }
    }
    
    private void showAddDepDialog() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Add New Department");
        dialog.setHeaderText("Create a new Hospital Department");
        dialog.setContentText("Department Name:");
        
        dialog.showAndWait().ifPresent(name -> {
            try {
                Department created = context.deptService.addDep(userAccess, name);
                showAlert(Alert.AlertType.INFORMATION,"Success","Added Department: "+created.getName());
                refreshAll();
            } catch(HospitalException ex) {
                showAlert(Alert.AlertType.ERROR,"Validation Error",ex.getMessage());
            }
        });
    }
    
    private void showDrDialog(Doctor existing) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Add New Doctor" : "Edit Doctor - "+existing.getId());
        
        ButtonType save = new ButtonType("Save Doctor",ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(save,ButtonType.CANCEL);
        
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        
        TextField name = new TextField(existing != null ? existing.getName() : "");
        TextField phone = new TextField(existing != null ? existing.getPhone() : "");
        TextField user = new TextField(existing != null ? existing.getUsername(): "");
        PasswordField pass = new PasswordField();
        pass.setPromptText(existing != null ? "(Unchanged)" : "Password");
        ComboBox<Department> dept = new ComboBox<>();
        try {
            dept.getItems().addAll(context.deptService.getAllDep());
        } catch(StorageException ignored) {}
        dept.setConverter(new StringConverter<>() {
            @Override public String toString(Department d) { return d != null ? d.getName() : "";}
            @Override public Department fromString(String s) { return null; }
        });
        if(existing != null && existing.getDepartment() != null) {
            dept.setValue(existing.getDepartment());
        } else if(!dept.getItems().isEmpty()) {
            dept.getSelectionModel().selectFirst();
        }
        
        TextField specialty = new TextField(existing != null ? existing.getSpecialty(): "");
        TextField fees = new TextField(existing != null ? String.valueOf(existing.getConsultationFee()): "300");
        TextField duration = new TextField(existing != null ? String.valueOf(existing.getAppointmentDuration()): "30");
        TextField start = new TextField(existing != null ? String.valueOf(existing.getStartTime()): "09:00");
        TextField end = new TextField(existing != null ? String.valueOf(existing.getEndTime()): "17:00");
        
        int row =0;
        grid.addRow(row++,new Label("Full Name:"),name);
        grid.addRow(row++,new Label("Phone:"),phone);
        if(existing == null) {
            grid.addRow(row++,new Label("Login Username:"),user);
            grid.addRow(row++,new Label("Login Password:"),pass);
        }
        grid.addRow(row++,new Label("Department:"),dept);
        grid.addRow(row++,new Label("Speciality:"),specialty);
        grid.addRow(row++,new Label("Consultation Fees (EGP):"),fees);
        grid.addRow(row++,new Label("Slot Duration (mins):"),duration);
        grid.addRow(row++,new Label("Start Time (HH:mm):"),start);
        grid.addRow(row++,new Label("End Time (HH:mm):"),end);

        dialog.getDialogPane().setContent(grid);
        dialog.showAndWait().ifPresent(response -> {
            if(response == save) {
                try {
                    double fee = Double.parseDouble(fees.getText().trim());
                    int dur = Integer.parseInt(duration.getText().trim());
                    LocalTime strt = LocalTime.parse(start.getText().trim());
                    LocalTime ending = LocalTime.parse(end.getText().trim());
                    if(existing == null) {
                        Doctor created = context.docService.addDoc(userAccess,name.getText(),phone.getText(),user.getText(),pass.getText(),dept.getValue(),specialty.getText(),fee,dur,strt,ending);
                        showAlert(Alert.AlertType.INFORMATION,"Success","Doctor added with ID: "+created.getId());
                    } else {
                        context.docService.updateDoc(userAccess,existing.getId(),name.getText(),phone.getText(),dept.getValue(),specialty.getText(),fee,dur,strt,ending);
                        showAlert(Alert.AlertType.INFORMATION,"Updated","Doctor updated successfully!");
                    }
                    refreshAll();
                } catch (NumberFormatException | DateTimeParseException ex) {
                    showAlert(Alert.AlertType.ERROR,"Format Error","Check numbers for Fee/Duration and HH:mm format (eg. 09:00) for times.");
                } catch(HospitalException ex) {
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
