/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.alexu.smart_hospital.gui;

import edu.alexu.smart_hospital.billing.Invoice;
import edu.alexu.smart_hospital.billing.InvoiceState;
import edu.alexu.smart_hospital.exception.StorageException;
import edu.alexu.smart_hospital.pattern.UserAccess;
import edu.alexu.smart_hospital.service.ReportService;
import edu.alexu.smart_hospital.service.ReportSortStrategy;
import java.time.format.DateTimeFormatter;
import java.util.function.Function;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

public class ReportsPage extends BorderPane {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("d MMM yyyy");

    private final ReportService service;
    private final UserAccess user;

    private final DatePicker from = new DatePicker();
    private final DatePicker to = new DatePicker();
    private final ComboBox<String> status = new ComboBox<>();
    private final ComboBox<ReportSortStrategy> sortBox = new ComboBox<>();
    private final TableView<Invoice> table = new TableView<>();

    private final KpiCard countCard    = new KpiCard("Invoices",    "in this report",   "#2f7a4f");
    private final KpiCard billedCard   = new KpiCard("Total Billed", "after discounts",  "#6aa84f");
    private final KpiCard collectedCard= new KpiCard("Collected",   "payments received","#1f4d34");
    private final KpiCard outstandingCard = new KpiCard("Outstanding", "still owed",     "#c9a227");

    public ReportsPage(AppContext context, UserAccess user) {
        this.service = context.reportService;
        this.user = user;

        getStyleClass().add("dashboard");
        setPadding(new Insets(24));

        Label title = new Label("Reports");
        title.getStyleClass().add("page-title");
        Label sub = new Label("Filter, sort and review billing activity");
        sub.getStyleClass().add("page-sub");
        VBox header = new VBox(2, title, sub);
        header.setPadding(new Insets(0, 0, 16, 0));

        HBox cards = new HBox(16, countCard, billedCard, collectedCard, outstandingCard);
        for (javafx.scene.Node c : cards.getChildren()) {
            HBox.setHgrow(c, Priority.ALWAYS);
            ((Region) c).setMaxWidth(Double.MAX_VALUE);
        }

        VBox body = new VBox(16, cards, buildTablePanel());
        VBox.setVgrow(body.getChildren().get(1), Priority.ALWAYS);

        VBox top = new VBox(header);
        setTop(top);
        setCenter(body);

        generate();
    }

    private VBox buildTablePanel() {
        from.setPromptText("From date");
        to.setPromptText("To date");

        status.setItems(FXCollections.observableArrayList("All", "Unpaid", "Partially paid", "Paid"));
        status.setValue("All");

        sortBox.setItems(FXCollections.observableArrayList(
                new ReportSortStrategy.SortByDate(),
                new ReportSortStrategy.SortByAmount(),
                new ReportSortStrategy.SortByStatus(),
                new ReportSortStrategy.SortByPatient()));
        sortBox.setConverter(new StringConverter<ReportSortStrategy>() {
            @Override public String toString(ReportSortStrategy s) { return s == null ? "" : s.getLabel(); }
            @Override public ReportSortStrategy fromString(String s) { return null; }
        });
        sortBox.setValue(sortBox.getItems().get(0));

        Button apply = new Button("Generate");
        apply.getStyleClass().add("primary-button");
        apply.setOnAction(e -> generate());
        Button clear = new Button("Clear");
        clear.getStyleClass().add("secondary-button");
        clear.setOnAction(e -> {
            from.setValue(null);
            to.setValue(null);
            status.setValue("All");
            sortBox.setValue(sortBox.getItems().get(0));
            generate();
        });

        HBox filters = new HBox(10, labeled("From", from), labeled("To", to),
                labeled("Status", status), labeled("Sort by", sortBox), apply, clear);
        filters.setAlignment(Pos.BOTTOM_LEFT);

        table.getColumns().add(col("Invoice", i -> i.getId(), 130));
        table.getColumns().add(col("Date", i -> i.getCreatedAt().format(FMT), 110));
        table.getColumns().add(col("Patient", i -> i.getPatientId(), 90));
        table.getColumns().add(col("Status", i -> pretty(i.getState()), 110));
        table.getColumns().add(col("Total", i -> egp(i.getTotal()), 110));
        table.getColumns().add(col("Paid", i -> egp(i.getPaid()), 110));
        table.getColumns().add(col("Remaining", i -> egp(i.getRemaining()), 110));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("No invoices match these filters"));
        VBox.setVgrow(table, Priority.ALWAYS);

        Label t = new Label("Invoice Report");
        t.getStyleClass().add("panel-title");
        VBox box = new VBox(12, t, filters, table);
        box.getStyleClass().add("panel");
        return box;
    }

    private void generate() {
        if (from.getValue() != null && to.getValue() != null && to.getValue().isBefore(from.getValue())) {
            new Alert(Alert.AlertType.WARNING, "The end date must not be before the start date.").showAndWait();
            return;
        }
        try {
            java.util.List<Invoice> result = service.generate(
                    from.getValue(), to.getValue(), toState(status.getValue()), sortBox.getValue());
            table.setItems(FXCollections.observableArrayList(result));

            ReportService.Summary s = service.summarize(result);
            countCard.setValue(String.valueOf(s.count));
            billedCard.setValue(egp(s.billed));
            collectedCard.setValue(egp(s.collected));
            outstandingCard.setValue(egp(s.outstanding));
        } catch (StorageException e) {
            new Alert(Alert.AlertType.ERROR, "Could not load report data: " + e.getMessage()).showAndWait();
        }
    }

    // helpers

    private static InvoiceState toState(String label) {
        if ("Unpaid".equals(label)) return InvoiceState.UNPAID;
        if ("Partially paid".equals(label)) return InvoiceState.PARTIALLY_PAID;
        if ("Paid".equals(label)) return InvoiceState.PAID;
        return null;   // "All"
    }

    private static String pretty(InvoiceState s) {
        switch (s) {
            case UNPAID:         return "Unpaid";
            case PARTIALLY_PAID: return "Partially paid";
            default:             return "Paid";
        }
    }

    private static String egp(double v) { return String.format("EGP %,.2f", v); }

    private static VBox labeled(String text, javafx.scene.Node field) {
        Label l = new Label(text);
        l.getStyleClass().add("panel-sub");
        return new VBox(3, l, field);
    }

    private static TableColumn<Invoice, String> col(String title, Function<Invoice, String> f, double width) {
        TableColumn<Invoice, String> c = new TableColumn<>(title);
        c.setCellValueFactory(cd -> new SimpleStringProperty(f.apply(cd.getValue())));
        c.setPrefWidth(width);
        return c;
    }
}