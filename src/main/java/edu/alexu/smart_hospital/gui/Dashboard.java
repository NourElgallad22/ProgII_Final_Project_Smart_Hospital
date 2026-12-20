/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.alexu.smart_hospital.gui;

import edu.alexu.smart_hospital.exception.StorageException;
import edu.alexu.smart_hospital.pattern.UserAccess;
import edu.alexu.smart_hospital.service.DashboardMetrics;
import edu.alexu.smart_hospital.service.DashboardService;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.*;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

public class Dashboard extends BorderPane {

    private static final String[] DAYS = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};

    private final AppContext context;
    private final DashboardService service;
    private final UserAccess user;
    private final Sidebar sidebar;

    private final KpiCard patients = new KpiCard("Registered Patients", "all time", "#2f7a4f");
    private final KpiCard appointments = new KpiCard("Appointments Today", "scheduled today", "#6aa84f");
    private final KpiCard waiting = new KpiCard("Waiting Queue", "in queue now", "#c9a227");
    private final KpiCard revenue = new KpiCard("Revenue Today", "payments received", "#1f4d34");
    private final BarChart<String, Number> chart
            = new BarChart<>(new CategoryAxis(), new NumberAxis());

    private final Node overview;   // built once, reused when returning to Overview

    public Dashboard(AppContext context, UserAccess user) {
        this.context = context;
        this.service = context.dashboardService;
        this.user = user;

        var css = getClass().getResource("/dashboard.css");
        if (css != null) {
            getStylesheets().add(css.toExternalForm());
        }
        getStyleClass().add("dashboard");

        // replace the two strings with your user class's real name/role getters
        sidebar = new Sidebar(user.getUser().getName(), user.getUser().getRole(), this::navigate, this::logout);
        setLeft(sidebar);

        overview = buildOverview();
        navigate("Overview");
    }

    // navigation 
    private void navigate(String key) {
        Node view;
        switch (key) {
            case "Overview":
                refresh();
                view = overview;
                break;
            case "Patients":
                view = new ViewPatients(context, user);
                break;
            case "Doctors":
                view = new DrDepView(context, user);
                break;
            case "Staff":
                view = new StaffView(context, user);
                break;
            case "Billing":
                view = new BillingPage(context, user);
                break;
            case "Reports":
                view = new ReportsPage(context, user);
                break;
            case "Appointments":
                view = new AppointmentsWindow(context, user);
                break;
            case "Queue":
                view = new PatientQueue(context, user);
                break;
            case "Consultations":
                view = new ConsultationView(context, user);
                break;
            case "Pharmacy":
                view = new PharmacyView(context, user);
                break;
            default:
                view = placeholder(key);
        }
        setCenter(view);
        sidebar.setActive(key);
    }

    private void logout() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Logout");
        confirm.setHeaderText("Sign out of KLNS Hospital System?");
        confirm.setContentText("You will be returned to login screen.");

        confirm.showAndWait().ifPresent(response -> {
            if (response == javafx.scene.control.ButtonType.OK) {
                javafx.stage.Stage stage = (javafx.stage.Stage) getScene().getWindow();
                new LoginView(stage, context).show();
            }
        });
    }

    private Node placeholder(String key) {
        Label l = new Label(key + " is coming soon");
        l.getStyleClass().add("empty-state");
        StackPane p = new StackPane(l);
        p.setAlignment(Pos.CENTER);
        return p;
    }

    // overview page
    private Node buildOverview() {
        Label title = new Label("Dashboard");
        title.getStyleClass().add("page-title");
        Label sub = new Label("Hospital operations overview");
        sub.getStyleClass().add("page-sub");
        VBox titleBox = new VBox(2, title, sub);

        Label date = new Label(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy")));
        date.getStyleClass().add("date-label");
        Label online = new Label("● Online");
        online.getStyleClass().add("pill");

        Region grow = new Region();
        HBox.setHgrow(grow, Priority.ALWAYS);
        HBox header = new HBox(14, titleBox, grow, date, online);
        header.setAlignment(Pos.CENTER_LEFT);

        HBox cards = new HBox(16, patients, appointments, waiting, revenue);
        for (Node c : cards.getChildren()) {
            HBox.setHgrow(c, Priority.ALWAYS);
            ((Region) c).setMaxWidth(Double.MAX_VALUE);
        }

        chart.getStyleClass().add("chart");
        chart.setLegendVisible(false);
        chart.setAnimated(false);
        chart.setVerticalGridLinesVisible(false);
        chart.setCategoryGap(24);
        VBox chartPanel = panel("Weekly Revenue", "Payments received per day (EGP)", chart);
        VBox.setVgrow(chart, Priority.ALWAYS);
        HBox.setHgrow(chartPanel, Priority.ALWAYS);

        Label noActivity = new Label("No recent activity yet");
        noActivity.getStyleClass().add("empty-state");
        VBox activityPanel = panel("Recent Activity", null, noActivity);
        activityPanel.setPrefWidth(300);

        HBox middle = new HBox(16, chartPanel, activityPanel);
        VBox.setVgrow(middle, Priority.ALWAYS);

        Label noSchedule = new Label("No appointments scheduled for today");
        noSchedule.getStyleClass().add("empty-state");
        VBox schedulePanel = panel("Today's Schedule", null, noSchedule);

        VBox page = new VBox(16, header, cards, middle, schedulePanel);
        page.setPadding(new Insets(24));
        return page;
    }

    private VBox panel(String titleText, String subText, Node content) {
        Label t = new Label(titleText);
        t.getStyleClass().add("panel-title");
        VBox box = new VBox(8, t);
        if (subText != null) {
            Label s = new Label(subText);
            s.getStyleClass().add("panel-sub");
            box.getChildren().add(s);
        }
        box.getChildren().add(content);
        box.getStyleClass().add("panel");
        return box;
    }

    public final void refresh() {
        try {
            DashboardMetrics m = service.compute();
            patients.setValue(String.valueOf(m.registeredPatients));
            appointments.setValue(String.valueOf(m.appointmentsToday));
            waiting.setValue(String.valueOf(m.waitingCount));
            revenue.setValue(String.format("EGP %,.2f", m.revenueToday));

            XYChart.Series<String, Number> s = new XYChart.Series<>();
            for (int i = 0; i < 7; i++) {
                s.getData().add(new XYChart.Data<>(DAYS[i], m.weeklyRevenue[i]));
            }
            chart.getData().setAll(s);
        } catch (StorageException e) {
            new Alert(Alert.AlertType.ERROR, "Could not load dashboard data: " + e.getMessage()).show();
        }
    }
}
