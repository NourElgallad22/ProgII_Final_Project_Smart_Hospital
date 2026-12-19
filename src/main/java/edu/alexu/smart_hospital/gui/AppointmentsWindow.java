package edu.alexu.smart_hospital.gui;

import edu.alexu.smart_hospital.Appointment.*;
import edu.alexu.smart_hospital.exception.StorageException;
import edu.alexu.smart_hospital.pattern.UserAccess;
import edu.alexu.smart_hospital.roles.Doctor;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class AppointmentsWindow extends VBox {
    private final AppContext context;
    private final UserAccess userAccess;

    private final Label DateRangeLabel = new Label();
    private final Label Status = new Label("Online");
    private final Label selectedSlotLabel = new Label("Select a slot to view, reschedule, cancel, or check in.");

    private final ToggleButton dayBtn = new ToggleButton("Day");
    private final ToggleButton weekBtn = new ToggleButton("Week");
    private final ToggleButton monthBtn = new ToggleButton("Month");

    private final Button checkInBtn = new Button("Check In");
    private final Button rescheduleBtn = new Button("Reschedule");
    private final Button cancelBtn = new Button("Cancel");

    private final VBox scheduleBody = new VBox(8);

    private LocalDate selectedDate = LocalDate.now();
    private String selectedAppointmentId = null;

    public AppointmentsWindow(AppContext context, UserAccess userAccess) {
        this.context = context;
        this.userAccess = userAccess;

        setPadding(new Insets(25));
        setSpacing(18);
        setStyle("-fx-background-color: #F8FAFC;");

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
        title.setTextFill(Color.web("#0F172A"));

        Label subtitle = new Label("Hospital operations  •  Doctor schedules & check-in");
        subtitle.setTextFill(Color.web("#64748B"));
        titleBox.getChildren().addAll(title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Status.setStyle(
                "-fx-background-color: #DCFCE7;" +
                "-fx-text-fill: #166534;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 6 14;" +
                "-fx-background-radius: 999;"
        );

        HBox bar = new HBox(15, titleBox, spacer, Status);
        bar.setAlignment(Pos.CENTER_LEFT);
        return bar;
    }

    private VBox buildScheduleCard() {
        VBox card = new VBox(16);
        card.setPadding(new Insets(18));
        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-border-color: #E2E8F0;" +
                "-fx-border-radius: 12;" +
                "-fx-background-radius: 12;"
        );

        VBox headingBox = new VBox(2);
        Label heading = new Label("Doctor Schedule");
        heading.setFont(Font.font("System", FontWeight.BOLD, 17));
        heading.setTextFill(Color.web("#0F172A"));
        DateRangeLabel.setTextFill(Color.web("#64748B"));
        headingBox.getChildren().addAll(heading, DateRangeLabel);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        ToggleGroup modeGroup = new ToggleGroup();
        dayBtn.setToggleGroup(modeGroup);
        weekBtn.setToggleGroup(modeGroup);
        monthBtn.setToggleGroup(modeGroup);
        weekBtn.setSelected(true);
        styleToggleGroup(dayBtn, weekBtn, monthBtn);

        modeGroup.selectedToggleProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null && oldVal != null) {
                oldVal.setSelected(true);
                return;
            }
            updateDateLabel();
            refreshSchedule();
        });

        HBox headerRow = new HBox(12, headingBox, headerSpacer, dayBtn, weekBtn, monthBtn);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        // Toolbar row: date stepping on left, + Book Appointment on right
        Button prevBtn = new Button("<");
        Button nextBtn = new Button(">");
        styleSecondaryButton(prevBtn, nextBtn);

        prevBtn.setOnAction(e -> stepDate(-1));
        nextBtn.setOnAction(e -> stepDate(1));

        Region toolbarSpacer = new Region();
        HBox.setHgrow(toolbarSpacer, Priority.ALWAYS);

        Button bookBtn = new Button("+ Book Appointment");
        bookBtn.setStyle(
                "-fx-background-color: #0F4C5C;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 8 14;" +
                "-fx-background-radius: 6;" +
                "-fx-cursor: hand;"
        );
        bookBtn.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Book Appointment");
            alert.setHeaderText(null);
            alert.setContentText("Booking dialog will hook into AppointmentService in the next step.");
            alert.showAndWait();
        });

        HBox toolbarRow = new HBox(10, prevBtn, nextBtn, toolbarSpacer, bookBtn);
        toolbarRow.setAlignment(Pos.CENTER_LEFT);

        ScrollPane scrollPane = new ScrollPane(scheduleBody);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        card.getChildren().addAll(headerRow, toolbarRow, scrollPane);
        return card;
    }

    private HBox buildActionBar() {
        selectedSlotLabel.setTextFill(Color.web("#475569"));
        checkInBtn.setDisable(true);
        rescheduleBtn.setDisable(true);
        cancelBtn.setDisable(true);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox bar = new HBox(10, selectedSlotLabel, spacer, checkInBtn, rescheduleBtn, cancelBtn);
        bar.setAlignment(Pos.CENTER_LEFT);
        return bar;
    }

    private void updateDateLabel() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM d, yyyy");
        if (dayBtn.isSelected()) {
            DateRangeLabel.setText(selectedDate.format(fmt));
        } else if (monthBtn.isSelected()) {
            DateRangeLabel.setText(selectedDate.format(DateTimeFormatter.ofPattern("MMMM yyyy")));
        } else {
            LocalDate start = currentRangeStart();
            LocalDate end = currentRangeEnd();
            DateRangeLabel.setText(start.format(fmt) + " – " + end.format(fmt));
        }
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
            return selectedDate.with(TemporalAdjusters.lastDayOfMonth());
        }
        return currentRangeStart().plusDays(6);
    }

    public void refreshSchedule() {
        scheduleBody.getChildren().clear();
        clearSelection();

        try {
            List<Doctor> doctors = context.docService.getAllDr();
            if (doctors.isEmpty()) {
                scheduleBody.getChildren().add(new Label("No doctors found."));
                return;
            }

            List<Appointment> allAppointments = context.appointmentService.findAll();
            LocalDate start = currentRangeStart();
            LocalDate end = currentRangeEnd();

            HBox columns = new HBox(12);
            for (Doctor doc : doctors) {
                VBox col = new VBox(8);
                col.setPadding(new Insets(12));
                col.setPrefWidth(250);
                col.setStyle(
                        "-fx-background-color: #F8FAFC;" +
                        "-fx-border-color: #E2E8F0;" +
                        "-fx-border-radius: 8;" +
                        "-fx-background-radius: 8;"
                );

                Label docName = new Label(doc.getName());
                docName.setFont(Font.font("System", FontWeight.BOLD, 14));
                docName.setTextFill(Color.web("#0F172A"));

                Label docMeta = new Label(doc.getSpecialty() + " • " + doc.getStartTime() + "–" + doc.getEndTime());
                docMeta.setTextFill(Color.web("#64748B"));

                col.getChildren().addAll(docName, docMeta);

                List<Appointment> docSlots = new ArrayList<>();
                for (Appointment appt : allAppointments) {
                    if (!doc.getId().equals(appt.getDoctorId())) {
                        continue;
                    }
                    LocalDate apptDate = appt.getCreatedAt().toLocalDate();
                    if (!apptDate.isBefore(start) && !apptDate.isAfter(end)) {
                        docSlots.add(appt);
                    }
                }

                if (docSlots.isEmpty()) {
                    Label empty = new Label("No appointments in range.");
                    empty.setTextFill(Color.web("#94A3B8"));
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

    private VBox buildAppointmentCard(Appointment appt) {
        VBox card = new VBox(4);
        card.setPadding(new Insets(10));
        card.setStyle(cardStyle(appt.getAppointmentId().equals(selectedAppointmentId), appt.getStatus()));

        String timeText = appt.getCreatedAt().format(DateTimeFormatter.ofPattern("MMM d  HH:mm"));
        Label timeLbl = new Label(timeText + "  •  " + appt.getStatus());
        timeLbl.setFont(Font.font("System", FontWeight.BOLD, 12));
        timeLbl.setTextFill(Color.web("#0F172A"));

        Label patientLbl = new Label("Patient: " + appt.getPatientId());
        patientLbl.setTextFill(Color.web("#475569"));

        card.getChildren().addAll(timeLbl, patientLbl);
        card.setOnMouseClicked(e -> selectAppointment(appt));
        return card;
    }

    private String cardStyle(boolean selected, AppointmentStatus status) {
        String border = selected ? "#0F4C5C" : "#CBD5E1";
        String bg = "#FFFFFF";
        if (status == AppointmentStatus.CHECKED_IN) {
            bg = "#ECFDF5";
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

    private void selectAppointment(Appointment appt) {
        selectedAppointmentId = appt.getAppointmentId();
        selectedSlotLabel.setText(
                appt.getCreatedAt().format(DateTimeFormatter.ofPattern("MMM d HH:mm")) +
                "  |  Patient " + appt.getPatientId() +
                "  |  " + appt.getStatus()
        );
        boolean isBooked = appt.getStatus() == AppointmentStatus.BOOKED;
        boolean isCancelled = appt.getStatus() == AppointmentStatus.CANCELLED;
        checkInBtn.setDisable(!isBooked);
        rescheduleBtn.setDisable(isCancelled);
        cancelBtn.setDisable(isCancelled);
        refreshSchedule();
    }

    private void clearSelection() {
        selectedAppointmentId = null;
        selectedSlotLabel.setText("Select a slot to view, reschedule, cancel, or check in.");
        checkInBtn.setDisable(true);
        rescheduleBtn.setDisable(true);
        cancelBtn.setDisable(true);
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void stepDate(int delta) {
        if (dayBtn.isSelected()) {
            selectedDate = selectedDate.plusDays(delta);
        } else if (monthBtn.isSelected()) {
            selectedDate = selectedDate.plusMonths(delta);
        } else {
            selectedDate = selectedDate.plusWeeks(delta);
        }
        updateDateLabel();
        refreshSchedule();
    }

    private void styleSecondaryButton(Button... buttons) {
        for (Button b : buttons) {
            b.setStyle(
                    "-fx-background-color: #E2E8F0;" +
                    "-fx-text-fill: #0F172A;" +
                    "-fx-font-weight: bold;" +
                    "-fx-padding: 7 12;" +
                    "-fx-background-radius: 6;" +
                    "-fx-cursor: hand;"
            );
        }
    }

    private void styleToggleGroup(ToggleButton... buttons) {
        for (ToggleButton b : buttons) {
            b.selectedProperty().addListener((obs, wasSelected, isSelected) -> {
                if (isSelected) {
                    b.setStyle(
                            "-fx-background-color: #0F4C5C;" +
                            "-fx-text-fill: white;" +
                            "-fx-font-weight: bold;" +
                            "-fx-padding: 6 14;" +
                            "-fx-background-radius: 6;" +
                            "-fx-cursor: hand;"
                    );
                } else {
                    b.setStyle(
                            "-fx-background-color: #F1F5F9;" +
                            "-fx-text-fill: #334155;" +
                            "-fx-padding: 6 14;" +
                            "-fx-background-radius: 6;" +
                            "-fx-cursor: hand;"
                    );
                }
            });
            b.setSelected(b.isSelected());
        }
    }
}