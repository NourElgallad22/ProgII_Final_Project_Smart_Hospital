
package edu.alexu.smart_hospital.gui;
import edu.alexu.smart_hospital.Appointment.*;
import edu.alexu.smart_hospital.Departments.*;
import edu.alexu.smart_hospital.Queue.*;
import edu.alexu.smart_hospital.exception.*;
import edu.alexu.smart_hospital.pattern.UserAccess;
import edu.alexu.smart_hospital.roles.Doctor;
import java.time.*;
import java.util.Map;
import java.util.HashMap;
import javafx.beans.property.SimpleStringProperty; 
import javafx.collections.FXCollections; 
import javafx.collections.ObservableList;
import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;


public class PatientQueue extends VBox {
    private static final String BLACK_CSS = "-fx-text-fill: #000000;";
    private static final String PRIMARY_BTN =
            "-fx-background-color: #0F4C5C; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 16; -fx-background-radius: 6; -fx-cursor: hand;";
    private static final String SECONDARY_BTN =
            "-fx-background-color: #E2E8F0; -fx-text-fill: #0F172A; -fx-font-weight: bold; -fx-padding: 8 14; -fx-background-radius: 6; -fx-cursor: hand;";

    private final AppContext context;
    private final UserAccess userAccess;

    private final HBox kpiStrip = new HBox(14);
    
    private final Label waitingCountLbl = blackLabel("0"); 
    private final Label calledCountLbl = blackLabel("0"); 
    private final Label consultCountLbl = blackLabel("0"); 
    private final Label otherCountLbl = blackLabel("0"); 
    
    private final Button callNextBtn = new Button("Call Next Patient");
    private final Button refreshBtn = new Button("Refresh");
   private final Button startConsultBtn = new Button("Start Consultation"); 
    private final Button noShowBtn = new Button("No-Show"); 
    private final Button completeBtn = new Button("Complete Visit");
    
    private final TableView<QueueEntry> queueTable = new TableView<>();
    private final ObservableList<QueueEntry> queueData = FXCollections.observableArrayList(); 
    private final Map<String, String> doctorNames = new HashMap<>();
    
    public PatientQueue(AppContext context, UserAccess userAccess){
        this.context = context;
        this.userAccess = userAccess;
        
        setPadding(new Insets(25));
        setSpacing(18);
        setStyle("-fx-background-color: #F8FAFC;");
        
        callNextBtn.setStyle(PRIMARY_BTN);
        refreshBtn.setStyle(SECONDARY_BTN);
        callNextBtn.setOnAction(e -> handleCallNext());
        refreshBtn.setOnAction(e -> refreshQueue());
        startConsultBtn.setStyle(SECONDARY_BTN);
        noShowBtn.setStyle(SECONDARY_BTN);
        completeBtn.setStyle(SECONDARY_BTN);

        startConsultBtn.setOnAction(e -> handleStartConsultation());
        noShowBtn.setOnAction(e -> handleNoShow());
        completeBtn.setOnAction(e -> handleCompleteVisit());
        buildKpiStrip(); 
        setupQueueTable(); 
        
        VBox tableCard = buildTableCard();
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        getChildren().addAll(buildHeader(), kpiStrip, tableCard);
        updateActionButtons(null);
        refreshQueue();
}
   private HBox buildHeader() {
        Label title = blackLabel("Patient Queue");
        title.setFont(Font.font("System", FontWeight.BOLD, 24));

        Label subtitle = blackLabel("Live waiting room  •  Priority order & token calls");
        subtitle.setFont(Font.font("System", 12));

        VBox titleBox = new VBox(2, title, subtitle);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox bar = new HBox(15, titleBox, spacer);
        bar.setAlignment(Pos.CENTER_LEFT);
        return bar;
    }
    private void buildKpiStrip() { 
        kpiStrip.getChildren().clear(); 

        VBox waitingCard = createKpiCard("Waiting", waitingCountLbl, "#E0F2FE", "#0284C7"); 
        VBox calledCard = createKpiCard("Called", calledCountLbl, "#E0F2FE", "#0284C7"); 
        VBox consultCard = createKpiCard("In Consultation", consultCountLbl, "#E0F2FE", "#0284C7");
        VBox otherCard = createKpiCard("No-Show / Done", otherCountLbl, "#E0F2FE", "#0284C7"); 

        HBox.setHgrow(waitingCard, Priority.ALWAYS); 
        HBox.setHgrow(calledCard, Priority.ALWAYS); 
        HBox.setHgrow(consultCard, Priority.ALWAYS); 
        HBox.setHgrow(otherCard, Priority.ALWAYS); 

        kpiStrip.getChildren().addAll(waitingCard, calledCard, consultCard, otherCard); 
    } 

    private VBox createKpiCard(String title, Label valueLabel, String bgHex, String accentHex) { 
        Label titleLbl = blackLabel(title);
        titleLbl.setFont(Font.font("System", FontWeight.BOLD, 12)); 

        valueLabel.setFont(Font.font("System", FontWeight.BOLD, 24)); 

        VBox card = new VBox(4, titleLbl, valueLabel); 
        card.setPadding(new Insets(14, 16, 14, 16)); 
        card.setMaxWidth(Double.MAX_VALUE); 
        card.setStyle( 
                "-fx-background-color: " + bgHex + ";" + 
                "-fx-border-color: " + accentHex + ";" + 
                "-fx-border-width: 0 0 0 1;" + 
                "-fx-border-radius: 8;" + 
                "-fx-background-radius: 8;" 
        ); 
        return card; 
    } 

    public void updateKpiCounts(List<QueueEntry> entries) {
        int waiting = 0;
        int called = 0;
        int inConsult = 0;
        int other = 0;

        if (entries != null) {
            for (QueueEntry entry : entries) {
                if (entry == null || entry.getStatus() == null) {
                    continue;
                }
                QueueStatus status = entry.getStatus(); 
                if (status == QueueStatus.WAITING) { // UPDATED
                    waiting++;
                } else if (status == QueueStatus.CALLED) { 
                    called++;
                } else if ("IN_CONSULTATION".equals(status.name())) {
                    inConsult++;
                } else {
                    other++;
                }
            }
        }

        waitingCountLbl.setText(String.valueOf(waiting));
        calledCountLbl.setText(String.valueOf(called));
        consultCountLbl.setText(String.valueOf(inConsult));
        otherCountLbl.setText(String.valueOf(other));
    }
    //table
    private void setupQueueTable() { 
        queueTable.setItems(queueData); 
        queueTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY); 
        queueTable.setPlaceholder(blackLabel("No patients currently in the queue.")); 

        TableColumn<QueueEntry, String> token = new TableColumn<>("Token"); 
        token.setCellValueFactory(c -> new SimpleStringProperty(safe(c.getValue().getToken()))); 

        TableColumn<QueueEntry, String> patient = new TableColumn<>("Patient"); 
        patient.setCellValueFactory(c -> new SimpleStringProperty(safe(c.getValue().getPatientId()))); 

        TableColumn<QueueEntry, String> doctor = new TableColumn<>("Doctor"); 
        doctor.setCellValueFactory(c -> new SimpleStringProperty(doctorName(c.getValue().getDoctorId()))); 

        TableColumn<QueueEntry, String> priority = new TableColumn<>("Priority"); 
        priority.setCellValueFactory(c -> new SimpleStringProperty( 
                c.getValue().getPriority() != null ? c.getValue().getPriority().name() : "-")); 

        TableColumn<QueueEntry, String> wait = new TableColumn<>("Wait"); 
        wait.setCellValueFactory(c -> new SimpleStringProperty(waitText(c.getValue().getCheckedInAt()))); 

        TableColumn<QueueEntry, String> status = new TableColumn<>("Status"); 
        status.setCellValueFactory(c -> new SimpleStringProperty( 
                c.getValue().getStatus() != null ? c.getValue().getStatus().name() : "-")); 

        queueTable.getColumns().addAll(token, patient, doctor, priority, wait, status); 
    }
    
    
    private VBox buildTableCard() { // UPDATED
        Label heading = blackLabel("Active Queue");
        heading.setFont(Font.font("System", FontWeight.BOLD, 17));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

    HBox toolbar = new HBox(10, heading, spacer, refreshBtn, startConsultBtn, noShowBtn, completeBtn, callNextBtn);
    toolbar.setAlignment(Pos.CENTER_LEFT);

        VBox.setVgrow(queueTable, Priority.ALWAYS); 

        VBox card = new VBox(14, toolbar, queueTable);
        card.setPadding(new Insets(18));
        card.setStyle("-fx-background-color: white; -fx-border-color: #E2E8F0; -fx-border-radius: 12; -fx-background-radius: 12;");
        return card;
    }
    //linking backend w. buttons
    private void handleCallNext() {
    String departmentId = resolveSelectedDepartmentId();
    if (departmentId == null || departmentId.isBlank()) {
        showAlert(Alert.AlertType.WARNING, "Department Required",
                "Select a queue row (or department) before calling the next patient.");
        return;
    }

    try {
        QueueEntry called = context.queueManager.callNext(departmentId);
        refreshQueue();
        if (called == null) {
            showAlert(Alert.AlertType.INFORMATION, "Queue Empty",
                    "No waiting patients to call in department: " + departmentId);
        } else {
            showAlert(Alert.AlertType.INFORMATION, "Patient Called",
                    "Token: " + called.getToken() + "  •  Patient: " + called.getPatientId());
        }
    } catch (HospitalException | IllegalStateException ex) {
        showAlert(Alert.AlertType.ERROR, "Call Next Error", ex.getMessage());
    }
}
    private void handleStartConsultation() { // NEW
        QueueEntry selected = queueTable.getSelectionModel().getSelectedItem(); // NEW
        if (selected == null || selected.getStatus() != QueueStatus.CALLED) { // NEW
            showAlert(Alert.AlertType.WARNING, "Invalid Selection", "Select a CALLED patient first."); // NEW
            return; // NEW
        } // NEW
        try { // NEW
            context.checkInFacade.startConsultation(selected.getAppointmentId()); // NEW
            refreshQueue(); // NEW
        } catch (HospitalException | IllegalStateException ex) { // NEW
            showAlert(Alert.AlertType.ERROR, "Consultation Error", ex.getMessage()); // NEW
        } // NEW
    } // NEW

    private void handleNoShow() { // NEW
        QueueEntry selected = queueTable.getSelectionModel().getSelectedItem(); // NEW
        if (selected == null || selected.getStatus() != QueueStatus.CALLED) { // NEW
            showAlert(Alert.AlertType.WARNING, "Invalid Selection", "Select a CALLED patient first."); // NEW
            return; // NEW
        } // NEW
        try { // NEW
            context.checkInFacade.markNoShow(selected.getAppointmentId()); // NEW
            refreshQueue(); // NEW
        } catch (HospitalException | IllegalStateException ex) { // NEW
            showAlert(Alert.AlertType.ERROR, "No-Show Error", ex.getMessage()); // NEW
        } // NEW
    } // NEW

    private void handleCompleteVisit() { // NEW
        QueueEntry selected = queueTable.getSelectionModel().getSelectedItem(); // NEW
        if (selected == null || selected.getStatus() != QueueStatus.IN_CONSULTATION) { // NEW
            showAlert(Alert.AlertType.WARNING, "Invalid Selection", "Select a patient IN_CONSULTATION first."); // NEW
            return; // NEW
        } // NEW
        try { // NEW
            context.checkInFacade.completeVisit(selected.getAppointmentId()); // NEW
            refreshQueue(); // NEW
        } catch (HospitalException | IllegalStateException ex) { // NEW
            showAlert(Alert.AlertType.ERROR, "Complete Visit Error", ex.getMessage()); // NEW
        } // NEW
    } // NEW

    private void updateActionButtons(QueueEntry selected) { // NEW
        QueueStatus status = (selected != null) ? selected.getStatus() : null; // NEW
        startConsultBtn.setDisable(status != QueueStatus.CALLED); // NEW
        noShowBtn.setDisable(status != QueueStatus.CALLED); // NEW
        completeBtn.setDisable(status != QueueStatus.IN_CONSULTATION); // NEW
    } // NEW

private String resolveSelectedDepartmentId() {
    QueueEntry selected = queueTable.getSelectionModel().getSelectedItem();
    if (selected != null && selected.getDepartmentId() != null && !selected.getDepartmentId().isBlank()) {
        return selected.getDepartmentId();
    }
    if (!queueData.isEmpty() && queueData.get(0).getDepartmentId() != null) {
        return queueData.get(0).getDepartmentId();
    }
    return null;
}
    public void refreshQueue() {
        String previousSelectionId = queueTable.getSelectionModel().getSelectedItem() != null // NEW
                ? queueTable.getSelectionModel().getSelectedItem().getAppointmentId() // NEW
                : null; // NEW
        try {
            loadDoctorNames();
            List<QueueEntry> entries = new java.util.ArrayList<>();
            for (QueueEntry entry : context.queueRepo.findAll()) {
                java.util.Optional<Appointment> appt = context.appointmentRepo.findByID(entry.getAppointmentId());
                if (!appt.isPresent() || appt.get().getStatus() == AppointmentStatus.CANCELLED) {
                    context.queueRepo.delete(entry.getAppointmentId());
                    continue;
                }
                entries.add(entry);
            }
            queueData.setAll(entries);
            updateKpiCounts(entries);
            callNextBtn.setDisable(entries.isEmpty());
            if (previousSelectionId != null) { // NEW
                for (QueueEntry entry : entries) { // NEW
                    if (previousSelectionId.equals(entry.getAppointmentId())) { // NEW
                        queueTable.getSelectionModel().select(entry); // NEW
                        break; // NEW
                    } // NEW
                } // NEW
            } // NEW
            updateActionButtons(queueTable.getSelectionModel().getSelectedItem()); // NEW
        } catch (StorageException ex) {
            showAlert(Alert.AlertType.ERROR, "Queue Error", ex.getMessage());
        }
    }
    private void loadDoctorNames() { // NEW
        doctorNames.clear(); // NEW
        try { // NEW
            for (Doctor d : context.docService.getAllDr()) { // NEW
                doctorNames.put(d.getId(), d.getName()); // NEW
            } // NEW
        } catch (StorageException ignored) {} // NEW
    } // NEW

    private String doctorName(String doctorId) { // NEW
        return (doctorId == null || doctorId.isBlank()) ? "-" : doctorNames.getOrDefault(doctorId, doctorId); // NEW
    } // NEW

    private String waitText(LocalDateTime checkedInAt) { // UPDATED
        if (checkedInAt == null) return "-"; // UPDATED
        long mins = Math.max(0L, Duration.between(checkedInAt, LocalDateTime.now()).toMinutes()); // UPDATED
        return mins < 60 ? mins + " min" : (mins / 60) + "h " + (mins % 60) + "m"; // NEW
    } // NEW

    private String safe(String v) { 
        return (v == null || v.isBlank()) ? "-" : v; 
    } 
    
    private Label blackLabel(String text) {
        Label lbl = new Label(text);
        lbl.setStyle(BLACK_CSS);
        return lbl;
    } 
   private void showAlert(Alert.AlertType type, String title, String message) { 
        Alert alert = new Alert(type); 
        alert.setTitle(title); 
        alert.setHeaderText(null); 
        alert.setContentText(message); 
        alert.showAndWait(); 
    } 
    
    
}