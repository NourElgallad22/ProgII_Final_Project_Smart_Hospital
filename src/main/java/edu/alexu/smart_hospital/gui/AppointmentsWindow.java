package edu.alexu.smart_hospital.gui;

import edu.alexu.smart_hospital.Appointment.*;
import edu.alexu.smart_hospital.Departments.*;
import edu.alexu.smart_hospital.Queue.*;
import edu.alexu.smart_hospital.exception.StorageException;
import edu.alexu.smart_hospital.exception.ValidationException;
import edu.alexu.smart_hospital.pattern.UserAccess;
import edu.alexu.smart_hospital.roles.Doctor;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Insets;
import java.util.Optional;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.StringConverter;
import java.util.UUID;

public class AppointmentsWindow extends VBox {
    private final AppContext context;
    private final UserAccess userAccess;

    private final Label DateRangeLabel;
    private final Label Status;//online
    private final Label selectedSlotLabel;//down

    private final ToggleButton dayBtn;
    private final ToggleButton weekBtn;
    private final ToggleButton monthBtn;
    private final ToggleGroup modeGroup;

    private final Button prevBtn;
    private final Button nextBtn;
    private final Button bookBtn;
    private final Button checkInBtn;
    private final Button rescheduleBtn;
    private final Button cancelBtn;
    private final Button removeBtn;
    
    private final VBox scheduleBody;

    private LocalDate selectedDate;
    private String selectedAppointmentId;

    private static final int DEFAULT_DURATION_MINS = 30; //NEW
    private static final String PRIMARY_BTN_STYLE = "-fx-background-color: #0F4C5C; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 14; -fx-background-radius: 6; -fx-cursor: hand;"; 
    private static final String SECONDARY_BTN_STYLE = "-fx-background-color: #E2E8F0; -fx-text-fill: #0F172A; -fx-font-weight: bold; -fx-padding: 7 12; -fx-background-radius: 6; -fx-cursor: hand;"; 
    
    public AppointmentsWindow(AppContext context, UserAccess userAccess) {
        this.context = context;
        this.userAccess = userAccess;

        setPadding(new Insets(25));
        setSpacing(18);
        setStyle("-fx-background-color: #F8FAFC;");

        this.selectedDate = LocalDate.now();
        this.selectedAppointmentId = null;
        //controls
        this.DateRangeLabel = new Label();
        
        this.Status = new Label("Online");
        this.selectedSlotLabel = new Label("Select a slot to view, reschedule, cancel, or check in.");
        //buttons
        this.dayBtn = new ToggleButton("Day");
        this.weekBtn = new ToggleButton("Week");
        this.monthBtn = new ToggleButton("Month");
        this.modeGroup = new ToggleGroup();
        
        this.prevBtn = new Button("<");
        this.nextBtn = new Button(">");
        this.bookBtn = new Button("+ Book Appointment");
        this.checkInBtn = new Button("Check In");
        this.rescheduleBtn = new Button("Reschedule");
        this.cancelBtn = new Button("Cancel");
        this.removeBtn = new Button("Remove");
        
        this.scheduleBody = new VBox(8);
        this.DateRangeLabel.setFont(Font.font("System", 12));
        this.DateRangeLabel.setTextFill(Color.BLACK);
        this.DateRangeLabel.setStyle("-fx-text-fill: #000000;");

        this.Status.setFont(Font.font("System", FontWeight.BOLD, 12));
        this.Status.setStyle("-fx-background-color: #E0F2FE; -fx-text-fill: #0369A1; -fx-padding: 6 14; -fx-background-radius: 999;"); 

        this.selectedSlotLabel.setFont(Font.font("System", 13));
        this.selectedSlotLabel.setTextFill(Color.BLACK);
        this.selectedSlotLabel.setStyle("-fx-text-fill: #000000;"); 
        
        this.dayBtn.setToggleGroup(this.modeGroup);
        this.weekBtn.setToggleGroup(this.modeGroup);
        this.monthBtn.setToggleGroup(this.modeGroup);
        this.weekBtn.setSelected(true);
        styleToggleGroup(this.dayBtn, this.weekBtn, this.monthBtn);

        styleSecondaryButton(this.prevBtn, this.nextBtn);

        this.bookBtn.setFont(Font.font("System", FontWeight.BOLD, 13));
        this.bookBtn.setStyle(PRIMARY_BTN_STYLE); 

        styleSecondaryButton(this.checkInBtn, this.rescheduleBtn, this.cancelBtn, this.removeBtn);
        this.checkInBtn.setDisable(true);
        this.rescheduleBtn.setDisable(true);
        this.cancelBtn.setDisable(true);
        this.removeBtn.setDisable(true);

        // 4. Wire events
        this.modeGroup.selectedToggleProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null && oldVal != null) {
                oldVal.setSelected(true);
                return;
            }
            updateDateLabel();
            refreshSchedule();
        });

        this.prevBtn.setOnAction(e -> stepDate(-1));
        this.nextBtn.setOnAction(e -> stepDate(1));
        this.bookBtn.setOnAction(e -> handleBookAppointment());
       this.checkInBtn.setOnAction(e -> handleCheckIn());
        this.rescheduleBtn.setOnAction(e-> handleReschedule());
        this.cancelBtn.setOnAction(e -> handleCancelAppointment());
        this.removeBtn.setOnAction(e -> handleRemoveAppointment());

        HBox topBar = buildTopBar();
        VBox scheduleCard = buildScheduleCard();
        HBox actionBar = buildActionBar();

        VBox.setVgrow(scheduleCard, Priority.ALWAYS);
        getChildren().addAll(topBar, scheduleCard, actionBar);

        updateDateLabel();
        refreshSchedule();
    }

    private HBox buildTopBar() {
        VBox titleBox = new VBox(2);
        Label title = new Label("Appointments");
        title.setFont(Font.font("System", FontWeight.BOLD, 24));
        title.setTextFill(Color.BLACK);
        title.setStyle("-fx-text-fill: #000000;"); 
        
        Label subtitle = new Label("Hospital operations  •  Doctor schedules & check-in");
        subtitle.setTextFill(Color.BLACK); // UPDATED
        subtitle.setStyle("-fx-text-fill: #000000;");
        titleBox.getChildren().addAll(title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Status.setStyle("-fx-background-color: #E0F2FE; -fx-text-fill: #0369A1; -fx-font-weight: bold; -fx-padding: 6 14; -fx-background-radius: 999;"); 
        HBox bar = new HBox(15, titleBox, spacer, Status);
        bar.setAlignment(Pos.CENTER_LEFT);
        return bar;
    }

    private VBox buildScheduleCard() {
        VBox card = new VBox(16);
        card.setPadding(new Insets(18));
        card.setStyle("-fx-background-color: white; -fx-border-color: #E2E8F0; -fx-border-radius: 12; -fx-background-radius: 12;"); 

        VBox headingBox = new VBox(2);
        Label heading = new Label("Doctor Schedule");
        heading.setFont(Font.font("System", FontWeight.BOLD, 17));
        heading.setTextFill(Color.BLACK);
        heading.setStyle("-fx-text-fill: #000000;"); 
        
        DateRangeLabel.setTextFill(Color.BLACK);
        DateRangeLabel.setStyle("-fx-text-fill: #000000;"); 
        headingBox.getChildren().addAll(heading, DateRangeLabel);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        HBox headerRow = new HBox(12, headingBox, headerSpacer, dayBtn, weekBtn, monthBtn);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Region toolbarSpacer = new Region();
        HBox.setHgrow(toolbarSpacer, Priority.ALWAYS);

        HBox toolbarRow = new HBox(10, prevBtn, nextBtn, toolbarSpacer, bookBtn);
        toolbarRow.setAlignment(Pos.CENTER_LEFT);
        //table ;
        ScrollPane scrollPane = new ScrollPane(scheduleBody);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        card.getChildren().addAll(headerRow, toolbarRow, scrollPane);
        return card;
    }

    private HBox buildActionBar() {
        selectedSlotLabel.setTextFill(Color.BLACK);
        selectedSlotLabel.setStyle("-fx-text-fill: #000000;");
        checkInBtn.setDisable(true);
        rescheduleBtn.setDisable(true);
        cancelBtn.setDisable(true);
        removeBtn.setDisable(true);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox bar = new HBox(10, selectedSlotLabel, spacer, checkInBtn, rescheduleBtn, cancelBtn, removeBtn);
        bar.setAlignment(Pos.CENTER_LEFT);
        return bar;
    }
    private StringConverter<Doctor> doctorStringConverter() { // NEW
        return new StringConverter<Doctor>() {
            @Override
            public String toString(Doctor d) {
                if (d == null) {
                    return "";
                }
                String deptName = d.getDepartment() != null ? " - " + d.getDepartment().getName() : "";
                return d.getName() + " (" + d.getId() + ")" + deptName;
            }

            @Override
            public Doctor fromString(String s) {
                return null;
            }
        };
    }

    private void configureDoctorComboBox(ComboBox<Doctor> doctorBox) { // NEW
        doctorBox.setConverter(doctorStringConverter());
        doctorBox.setCellFactory(lv -> new ListCell<Doctor>() {
            @Override
            protected void updateItem(Doctor d, boolean empty) {
                super.updateItem(d, empty);
                setText(empty || d == null ? null : doctorStringConverter().toString(d));
                setStyle("-fx-text-fill: #000000;");
            }
        });
    }
    
    private Appointment findSelectedAppointment() throws StorageException { 
        if (selectedAppointmentId == null) { 
            return null; 
        } 
        for (Appointment appt : context.appointmentService.findAll()) { 
            if (selectedAppointmentId.equals(appt.getAppointmentId())) { 
                return appt; 
            } 
        } 
        return null; 
    } 
    private void handleCancelAppointment(){
        try { 
            Appointment appt = findSelectedAppointment(); 
            if (appt == null) {
                showError("No Selection", "Select an appointment first."); 
                return; 
            } 
            if (appt.getStatus() == AppointmentStatus.CANCELLED) { 
                showError("Already Cancelled", "This appointment is already CANCELLED."); 
                return; 
            } 

            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION); 
            confirm.setTitle("Cancel Appointment"); 
            confirm.setHeaderText("Cancel " + appt.getAppointmentId() + "?"); 
            confirm.setContentText("Patient: " + appt.getPatientId()); 

            Optional<ButtonType> result = confirm.showAndWait(); 
            if (!result.isPresent() || result.get() != ButtonType.OK){ 
                return; 
            } 

            context.checkInFacade.cancelAppointment(appt.getAppointmentId()); 
            refreshSchedule(); 
            showInfo("Cancelled", "Appointment cancelled successfully."); 
        } catch (ValidationException | StorageException | IllegalArgumentException | IllegalStateException ex) { 
            showError("Cancel Error", ex.getMessage()); 
        } 
    }
    private void handleRemoveAppointment(){
        try {
            Appointment appt = findSelectedAppointment();
            if (appt == null) {
                showError("No Selection", "Select an appointment first.");
                return;
            }
            if (appt.getStatus() != AppointmentStatus.CANCELLED && appt.getStatus() != AppointmentStatus.NO_SHOW && appt.getStatus() != AppointmentStatus.COMPLETED) {
                showError("Cannot Remove", "Only CANCELLED/NO_SHOW/COMPLETED appointments can be removed.");
                return;
            }
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Remove Appointment");
            confirm.setHeaderText("Permanently remove " + appt.getAppointmentId() + "?");
            confirm.setContentText("Patient: " + appt.getPatientId());
            Optional<ButtonType> result = confirm.showAndWait();
            if (!result.isPresent() || result.get() != ButtonType.OK) {
                return;
            }
            String removedId = appt.getAppointmentId();
            selectedAppointmentId = null;
            context.checkInFacade.removeCancelledAppointment(removedId);
            refreshSchedule();
            showInfo("Removed", "Appointment removed successfully.");
        } catch (ValidationException | StorageException | IllegalArgumentException | IllegalStateException ex) {
            showError("Remove Error", ex.getMessage());
        }
    }
    private void handleReschedule(){
        try { 
            Appointment appt = findSelectedAppointment(); 
            if (appt == null) { 
                showError("No Selection", "Select an appointment first."); 
                return;
            } 
            if (appt.getStatus() == AppointmentStatus.CANCELLED) { 
                showError("Invalid Status", "Cannot reschedule a CANCELLED appointment."); 
                return; 
            }
            List<Doctor> doctors = context.docService.getAllDr(); 
            if (doctors.isEmpty()) { 
                showError("No Doctors", "No doctors available for rescheduling."); 
                return;
            } 
            
            Dialog<ButtonType> dialog = new Dialog<>(); 
            dialog.setTitle("Reschedule Appointment"); 
            dialog.setHeaderText("Reschedule " + appt.getAppointmentId()); 

            ButtonType saveType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE); 
            dialog.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL); 

            ComboBox<Doctor> doctorBox = new ComboBox<>(); 
            doctorBox.getItems().addAll(doctors); 
            configureDoctorComboBox(doctorBox); 
            doctorBox.getSelectionModel().selectFirst(); 
            for (Doctor doc : doctors) { 
                if (doc.getId().equals(appt.getDoctorId())) { 
                    doctorBox.getSelectionModel().select(doc); 
                    break; 
                } 
            } 
            
            DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd"); 
            DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("HH:mm"); 

            LocalDate initialDate = appt.getDate() != null ? appt.getDate() : selectedDate; 
            LocalTime initialTime = appt.getStartTime() != null ? appt.getStartTime() : LocalTime.of(9, 0);
            
            TextField dateField = new TextField(initialDate.format(dateFmt)); //UPDATED            
            dateField.setPromptText("yyyy-MM-dd"); 

            TextField startTimeField = new TextField(initialTime.format(timeFmt));          
            startTimeField.setPromptText("HH:mm"); 

            TextField durationField = new TextField(String.valueOf(DEFAULT_DURATION_MINS)); 
            durationField.setPromptText("Duration (minutes)"); 

            TextField notesField = new TextField(); 
            notesField.setPromptText("Updated notes");
            
            Label lblDoctor = new Label("Doctor:"); 
            Label lblDate = new Label("New Date:"); 
            Label lblTime = new Label("New Start Time:");
            Label lblDuration = new Label("Duration (mins):");
            Label lblNotes = new Label("Notes:"); 
            lblDoctor.setStyle("-fx-text-fill: #000000;"); 
            lblDate.setStyle("-fx-text-fill: #000000;"); 
            lblTime.setStyle("-fx-text-fill: #000000;"); 
            lblDuration.setStyle("-fx-text-fill: #000000;"); 
            lblNotes.setStyle("-fx-text-fill: #000000;"); 
            
            GridPane grid = new GridPane();
            grid.setHgap(12); 
            grid.setVgap(10);
            grid.setPadding(new Insets(20)); 
            grid.addRow(0, lblDoctor, doctorBox); 
            grid.addRow(1, lblDate, dateField); 
            grid.addRow(2, lblTime, startTimeField); 
            grid.addRow(3, lblDuration, durationField); 
            grid.addRow(4, lblNotes, notesField); 
            dialog.getDialogPane().setContent(grid);

            Optional<ButtonType> choice = dialog.showAndWait(); 
            if (choice.isPresent() && choice.get() == saveType) { 
                Doctor newDoc = doctorBox.getValue(); 
                String dateText = dateField.getText().trim(); 
                String timeText = startTimeField.getText().trim(); 
                String durationText = durationField.getText().trim(); 
                String newNotes = notesField.getText().trim(); 
                
                if (newDoc == null || dateText.isEmpty() || timeText.isEmpty() || durationText.isEmpty()) { 
                    showError("Validation Error", "Doctor, Date, Start Time, and Duration are required."); 
                    return;
                }

                LocalDate newDate = LocalDate.parse(dateText, dateFmt); 
                LocalTime newStartTime = LocalTime.parse(timeText, timeFmt); 
                int newDurationMins = Integer.parseInt(durationText); 

                context.appointmentService.rescheduleAppointment(
                        appt.getAppointmentId(),
                        newDate,
                        newStartTime,
                        newDurationMins,
                        newDoc.getId(), 
                        newNotes 
                );
                selectedDate = newDate; 
                updateDateLabel(); 
                refreshSchedule(); 
                showInfo("Rescheduled", "Appointment rescheduled to " + newDate + " " + newStartTime + "."); //NEW
            } 
        } catch (DateTimeParseException ex) { //NEW
            showError("Validation Error", "Use Date yyyy-MM-dd and Start Time HH:mm (example: 2026-12-20 and 09:00)."); //NEW
        } catch (NumberFormatException ex) { //NEW
            showError("Validation Error", "Duration must be a valid integer."); //NEW
        } catch (ValidationException | StorageException | IllegalArgumentException | IllegalStateException ex) { //NEW
            showError("Reschedule Error", ex.getMessage()); //NEW
        } //NEW
    }
    private void handleCheckIn(){
        try { 
            Appointment appt = findSelectedAppointment(); 
            if (appt == null) {
                showError("No Selection", "Select an appointment first."); 
                return; 
            } 
            if (appt.getStatus() != AppointmentStatus.BOOKED) { 
                showError("Invalid Status", "Only BOOKED appointments can be checked in."); 
                return; 
            } 
            ChoiceDialog<PriorityLevel> priorityDialog = new ChoiceDialog<>(PriorityLevel.NORMAL, PriorityLevel.values()); 
            priorityDialog.setTitle("Check In Patient"); 
            priorityDialog.setHeaderText("Select queue priority for " + appt.getAppointmentId()); 
            priorityDialog.setContentText("Priority:"); 

            Optional<PriorityLevel> chosenPriority = priorityDialog.showAndWait(); 
            if (!chosenPriority.isPresent()) { 
                return; 
            } 

            QueueEntry entry = context.checkInFacade.checkInPatient( 
                    appt.getAppointmentId(), 
                    chosenPriority.get(), 
                    LocalDateTime.now() 
            ); 
            refreshSchedule(); 
            showInfo("Checked In", "Token assigned: " + entry.getToken() + " (" + entry.getPriority() + ")"); //generate token auto
        } catch (ValidationException | StorageException | IllegalArgumentException | IllegalStateException ex) { 
            showError("Check-In Error", ex.getMessage()); 
        } 
    }
   
    private void handleBookAppointment(){
        try{
            List<Doctor> doctors = context.docService.getAllDr();
            if(doctors.isEmpty()){
                showError("No doctors" ,"Add a doctor before booking an appointment.");
                return;
            }
            List<Department> departments = context.deptService.getAllDep();
            if (departments.isEmpty()) { //NEW
                showError("No Departments", "Add a department before booking an appointment."); //NEW
                return; //NEW
            }
            
            Dialog<ButtonType> dialog = new Dialog<>(); 
            dialog.setTitle("Book Appointment"); 
            dialog.setHeaderText("Create a new appointment"); 

            ButtonType bookType = new ButtonType("Book", ButtonBar.ButtonData.OK_DONE); 
            dialog.getDialogPane().getButtonTypes().addAll(bookType, ButtonType.CANCEL); 

            ComboBox<Doctor> doctorBox = new ComboBox<>(); 
            doctorBox.getItems().addAll(doctors);
            configureDoctorComboBox(doctorBox); 
            doctorBox.setConverter(new StringConverter<Doctor>() {
    @Override
    public String toString(Doctor d) {
        if (d == null) {
            return "";
        }
        String deptName = d.getDepartment() != null ? " - " + d.getDepartment().getName() : "";
        return d.getName() + " (" + d.getId() + ")" + deptName;
    }

    @Override
    public Doctor fromString(String s) {
        return null;
    }
});
            doctorBox.getSelectionModel().selectFirst(); //NEW
            
            ComboBox<Department> departmentBox = new ComboBox<>(); 
            departmentBox.getItems().addAll(departments);
            departmentBox.getSelectionModel().selectFirst(); //NEW
            
            departmentBox.setConverter(new StringConverter<Department>() { 
                @Override 
                public String toString(Department dept) { 
                    return dept == null ? "" : dept.getName() + " (" + dept.getId() + ")"; 
                }

                @Override 
                public Department fromString(String string) { 
                    return null; 
                } 
            });
            
            departmentBox.setDisable(true);
            ////////PART I ADDED -khadiga
            Runnable syncDept=()->{
                Doctor selectedDoc=doctorBox.getValue();
                if (selectedDoc!=null&&selectedDoc.getDepartment()!=null) {
                    String docDeptId=selectedDoc.getDepartment().getId();
                    for (Department dept:departmentBox.getItems()) {
                        if (dept.getId().equals(docDeptId)) {
                            departmentBox.setValue(dept);
                            break;
                        }
                    }
                }
            };
            
            syncDept.run();
            doctorBox.setOnAction(e->syncDept.run());
            //////END OF PART I ADDED

            TextField patientIdField = new TextField(); 
            patientIdField.setPromptText("Patient ID"); 
            
            DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd"); 
            DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("HH:mm");

            TextField dateField = new TextField(selectedDate.format(dateFmt));
            dateField.setPromptText("yyyy-MM-dd");
            
            TextField startTimeField = new TextField("09:00");
            startTimeField.setPromptText("HH:mm");
            
            Label durationLabel = new Label(DEFAULT_DURATION_MINS + " mins (fixed)"); //NEW
            durationLabel.setTextFill(Color.BLACK); //NEW

            TextField notesField = new TextField();
            notesField.setPromptText("Optional notes"); 
            
            Label lblDoctor = new Label("Doctor:"); 
            Label lblDept = new Label("Department:"); 
            Label lblPatient = new Label("Patient ID:");
            Label lblDate = new Label("Date:"); 
            Label lblTime = new Label("Start Time:"); 
            Label lblDuration = new Label("Duration:"); 
            Label lblNotes = new Label("Notes:"); 
            lblDoctor.setStyle("-fx-text-fill: #000000;"); 
            lblDept.setStyle("-fx-text-fill: #000000;"); 
            lblPatient.setStyle("-fx-text-fill: #000000;"); 
            lblDate.setStyle("-fx-text-fill: #000000;"); 
            lblTime.setStyle("-fx-text-fill: #000000;"); 
            lblDuration.setStyle("-fx-text-fill: #000000;"); 
            lblNotes.setStyle("-fx-text-fill: #000000;"); 
            
            GridPane grid = new GridPane();
            grid.setHgap(12); 
            grid.setVgap(10);
            grid.setPadding(new Insets(20)); 
            grid.addRow(0, lblDoctor, doctorBox); // UPDATED
            grid.addRow(1, lblDept, departmentBox); // UPDATED
            grid.addRow(2, lblPatient, patientIdField); // UPDATED
            grid.addRow(3, lblDate, dateField); // UPDATED
            grid.addRow(4, lblTime, startTimeField); // UPDATED
            grid.addRow(5, lblDuration, durationLabel); // UPDATED
            grid.addRow(6, lblNotes, notesField); // UPDATED
            dialog.getDialogPane().setContent(grid);

            Optional<ButtonType> choice = dialog.showAndWait(); 
            if (choice.isPresent() && choice.get() == bookType) { 
                Doctor doc = doctorBox.getValue();
                Department dept = departmentBox.getValue(); 
                String patientId = patientIdField.getText().trim();
                String dateText = dateField.getText().trim();
                String timeText = startTimeField.getText().trim();
                String notes = notesField.getText().trim();

                if (doc == null || dept == null || patientId.isEmpty() || dateText.isEmpty() || timeText.isEmpty()) { 
                    showError("Validation Error", "Doctor, Department, Patient ID, Date, and Start Time are required."); 
                    return;
                }
                LocalDate date = LocalDate.parse(dateText, dateFmt);
                LocalTime startTime = LocalTime.parse(timeText, timeFmt);
                String departmentId = String.valueOf(dept.getId()); //NEW
                String appointmentId = "APT-" + UUID.randomUUID().toString().substring(0, 8);
                LocalDateTime createdAt = LocalDateTime.now();

                context.appointmentService.bookAppointment(
                        appointmentId,
                        patientId,
                        doc.getId(),
                        departmentId,
                        date,
                        startTime,
                        DEFAULT_DURATION_MINS, 
                        notes,
                        createdAt
                );    
                selectedDate = date; 
                updateDateLabel();
                refreshSchedule();
                showInfo("Booked", "Appointment booked successfully ");
            }
        } catch (DateTimeParseException ex) {
    showError("Validation Error", "Use Date yyyy-MM-dd and Start Time HH:mm (example: 2026-12-20 and 09:00).");
} catch (ValidationException | StorageException | IllegalArgumentException | IllegalStateException ex) {
    showError("Booking Error", ex.getMessage());
}
    }
    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    private LocalDate currentRangeStart() {
        if (dayBtn.isSelected()) {
            return selectedDate;
        }
        if (monthBtn.isSelected()) {
            return selectedDate.withDayOfMonth(1);
        }
        return selectedDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    private LocalDate currentRangeEnd() {
        if (dayBtn.isSelected()) {
            return selectedDate;
        }
        if (monthBtn.isSelected()) {
        return selectedDate.withDayOfMonth(1).with(TemporalAdjusters.lastDayOfMonth()); //UPDATED       
        }
        return currentRangeStart().plusDays(6);
    }
    
    private void updateDateLabel() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM d, yyyy");
        if (dayBtn.isSelected()) {
            DateRangeLabel.setText(selectedDate.format(fmt));
        } else if (monthBtn.isSelected()) {
            DateRangeLabel.setText(selectedDate.format(DateTimeFormatter.ofPattern("MMMM yyyy")));
        } else {//week
            LocalDate start = currentRangeStart();
            LocalDate end = currentRangeEnd();
            DateRangeLabel.setText(start.format(fmt) + " – " + end.format(fmt));
        }
    }

    public void refreshSchedule() {
        String previousSelection = selectedAppointmentId;
        scheduleBody.getChildren().clear();
        clearSelection();

        try {
            List<Doctor> doctors = context.docService.getAllDr();
            if (doctors.isEmpty()) {
                Label noDocs = new Label("No doctors found."); 
                noDocs.setStyle("-fx-text-fill: #000000;"); 
                scheduleBody.getChildren().add(noDocs); 
                return;
            }
            List<Appointment> allAppointments = context.appointmentService.findAll();
            LocalDate start = currentRangeStart();
            LocalDate end = currentRangeEnd();
            
            if (previousSelection != null) { // NEW
                for (Appointment appt : allAppointments) {
                    if (previousSelection.equals(appt.getAppointmentId())) {
                        applySelectionState(appt);
                        break;
                    }
                }
            }
            HBox columns = new HBox(12);
            for (Doctor doc : doctors) {
                VBox col = new VBox(8);
                col.setPadding(new Insets(12));
                col.setPrefWidth(250);
                col.setStyle("-fx-background-color: #F8FAFC; -fx-border-color: #E2E8F0; -fx-border-radius: 8; -fx-background-radius: 8;"); 

                Label docName = new Label(doc.getName());
                docName.setFont(Font.font("System", FontWeight.BOLD, 14));
                docName.setTextFill(Color.BLACK);
                docName.setStyle("-fx-text-fill: #000000;");
                
                Label docMeta = new Label(doc.getSpecialty() + " • " + doc.getStartTime() + "–" + doc.getEndTime());
                docMeta.setTextFill(Color.BLACK); // NEW
                docMeta.setStyle("-fx-text-fill: #000000;");
                
                col.getChildren().addAll(docName, docMeta);

                List<Appointment> docSlots = new ArrayList<>();
                for (Appointment appt : allAppointments) {
                    if (!doc.getId().equals(appt.getDoctorId())) {
                        continue;
                    }
                    LocalDate apptDate = appt.getDate();
                    if (apptDate == null) { 
                        continue; 
                    }
                    if (!apptDate.isBefore(start) && !apptDate.isAfter(end)) {
                        docSlots.add(appt);
                    }
                }

                if (docSlots.isEmpty()) {
                    Label empty = new Label("No appointments in range.");
                    empty.setStyle("-fx-text-fill: #000000;");
                    col.getChildren().add(empty);
                } else {
                    for (Appointment appt : docSlots) {
                        col.getChildren().add(buildAppointmentCard(appt));
                    }
                }

                columns.getChildren().add(col);
            }
            scheduleBody.getChildren().add(columns);
        } catch (StorageException e) {
            showError("Storage Error", e.getMessage());
        }
    }
    private String formatAppointmentSlot(Appointment appt) { 
        DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("MMM d"); //NEW
        if (appt.getDate() != null && appt.getStartTime() != null) { //NEW
            return appt.getDate().format(dateFmt) + "  " + appt.getStartTime().format(DateTimeFormatter.ofPattern("HH:mm")); //NEW
        } //NEW
        if (appt.getDate() != null) { //NEW
            return appt.getDate().format(dateFmt); //NEW
        } //NEW
        if (appt.getCreatedAt() != null) { //NEW
            return appt.getCreatedAt().format(DateTimeFormatter.ofPattern("MMM d  HH:mm")); //NEW
        } //NEW
        return appt.getAppointmentId(); //NEW
    }

    private VBox buildAppointmentCard(Appointment appt) {
        VBox card = new VBox(4);
        card.setPadding(new Insets(10));
        card.setPickOnBounds(true); 
        card.setStyle(cardStyle(appt.getAppointmentId().equals(selectedAppointmentId), appt.getStatus()));

        String timeText = formatAppointmentSlot(appt);
        Label timeLbl = new Label(timeText + "  •  " + appt.getStatus());
        timeLbl.setFont(Font.font("System", FontWeight.BOLD, 12));
        timeLbl.setTextFill(Color.BLACK);

        Label patientLbl = new Label("Patient: " + appt.getPatientId());
        patientLbl.setTextFill(Color.BLACK);
        //color
        timeLbl.setStyle("-fx-text-fill: #000000;");
        patientLbl.setStyle("-fx-text-fill: #000000;");
        card.getChildren().addAll(timeLbl, patientLbl);
        card.setOnMouseClicked(e -> selectAppointment(appt));
        return card;
    }

    private String cardStyle(boolean selected, AppointmentStatus status) {//aesth
        String border = selected ? "#0F4C5C" : "#CBD5E1";
        String bg = "#FFFFFF";
        if (status == AppointmentStatus.CHECKED_IN) {
            bg = "#E0F2FE";
        } else if (status == AppointmentStatus.CANCELLED) {
            bg = "#FEF2F2";
        }
        return "-fx-background-color: " + bg + ";" +
               "-fx-border-color: " + border + ";" +
               "-fx-border-width: " + (selected ? "2" : "1") + ";" +
               "-fx-border-radius: 6;" +
               "-fx-background-radius: 6;" +
               "-fx-cursor: hand;";
    }

    private void applySelectionState(Appointment appt) { // NEW
        selectedAppointmentId = appt.getAppointmentId();
        selectedSlotLabel.setText(
                formatAppointmentSlot(appt) +
                "  |  Patient " + appt.getPatientId() +
                "  |  " + appt.getStatus()
        );
        selectedSlotLabel.setStyle("-fx-text-fill: #000000;");
        boolean isBooked = appt.getStatus() == AppointmentStatus.BOOKED;
        boolean isCancelled = appt.getStatus() == AppointmentStatus.CANCELLED;
        boolean isNoShow = appt.getStatus() == AppointmentStatus.NO_SHOW;
        boolean isClosed = isCancelled || isNoShow;
        boolean isCompleted = appt.getStatus() == AppointmentStatus.COMPLETED;
        checkInBtn.setDisable(!isBooked);
        rescheduleBtn.setDisable(isCancelled);
        cancelBtn.setDisable(isClosed);
        removeBtn.setDisable(!isClosed && !isCompleted);
    }

    private void selectAppointment(Appointment appt) {
        applySelectionState(appt); 
        refreshSchedule();
    }
    private void clearSelection() {//nothing selected
        selectedAppointmentId = null;
        selectedSlotLabel.setText("Select a slot to view, reschedule, cancel, or check in.");
        checkInBtn.setDisable(true);
        rescheduleBtn.setDisable(true);
        cancelBtn.setDisable(true);
        removeBtn.setDisable(true);
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void stepDate(int delta) {// moves selectedDate -1 / +1 d/m/y depending on which toggle is active
        if (dayBtn.isSelected()) {
            selectedDate = selectedDate.plusDays(delta);
        } else if (monthBtn.isSelected()) {
            selectedDate = selectedDate.plusMonths(delta);
        } else {
            selectedDate = selectedDate.plusWeeks(delta);
        }
        //update
        updateDateLabel();
        refreshSchedule();
    }

    private void styleSecondaryButton(Button... buttons) {
        for (Button b : buttons) {
            b.setStyle(SECONDARY_BTN_STYLE); 
        }
    }

    private void styleToggleGroup(ToggleButton... buttons) {
        for (ToggleButton b : buttons) {
            b.selectedProperty().addListener((obs, wasSelected, isSelected) -> {
                if (isSelected) {
                    b.setStyle("-fx-background-color: #0F4C5C; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 6 14; -fx-background-radius: 6; -fx-cursor: hand;"); //UPDATED
                } else {
                    b.setStyle("-fx-background-color: #F1F5F9; -fx-text-fill: #334155; -fx-padding: 6 14; -fx-background-radius: 6; -fx-cursor: hand;"); //UPDATED
                }
            });
            b.setSelected(b.isSelected());
        }
    }
}