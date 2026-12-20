/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.alexu.smart_hospital.gui;

import edu.alexu.smart_hospital.billing.*;
import edu.alexu.smart_hospital.exception.HospitalException;
import edu.alexu.smart_hospital.pattern.UserAccess;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class BillingPage extends BorderPane {

    // ---------- Adapter: Invoice -> table row (JavaFX properties) ----------
    public static class InvoiceRow {
        private final Invoice invoice;
        private final SimpleStringProperty id, patient, status;
        private final SimpleDoubleProperty total, paid, remaining;

        public InvoiceRow(Invoice inv) {
            this.invoice = inv;
            id = new SimpleStringProperty(inv.getId());
            patient = new SimpleStringProperty(inv.getPatientId());
            status = new SimpleStringProperty(pretty(inv.getState()));
            total = new SimpleDoubleProperty(inv.getTotal());
            paid = new SimpleDoubleProperty(inv.getPaid());
            remaining = new SimpleDoubleProperty(inv.getRemaining());
        }
        public Invoice getInvoice()                    { return invoice; }
        public SimpleStringProperty idProperty()       { return id; }
        public SimpleStringProperty patientProperty()  { return patient; }
        public SimpleStringProperty statusProperty()   { return status; }
        public SimpleDoubleProperty totalProperty()    { return total; }
        public SimpleDoubleProperty remainingProperty(){ return remaining; }
    }

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm");

    private final BillingService billing;
    private final PriceCatalog catalog;
    private final UserAccess user;

    // list side
    private final ObservableList<InvoiceRow> rows = FXCollections.observableArrayList();
    private final FilteredList<InvoiceRow> filtered = new FilteredList<>(rows, r -> true);
    private final TableView<InvoiceRow> invoiceTable = new TableView<>();
    private final TextField search = new TextField();
    private final ComboBox<String> statusFilter = new ComboBox<>();
    private final Label notice = new Label("");

    // details side
    private Invoice selected;
    private final Label detailTitle = new Label("Select an invoice");
    private final Label detailMeta = new Label("");
    private final Label badge = new Label("");
    private final TableView<InvoiceItem> itemsTable = new TableView<>();
    private final Label subtotalLbl = new Label(), discountLbl = new Label(), totalLbl = new Label(),
                        paidLbl = new Label(), remainingLbl = new Label(), discountName = new Label();
    private final ListView<String> history = new ListView<>();
    private final ComboBox<String> discountBox = new ComboBox<>();
    private final Button payBtn = new Button("Process Payment");
    private final Button addServiceBtn = new Button("+ Add Service");
    private final Button applyDiscountBtn = new Button("Apply");

    public BillingPage(AppContext context, UserAccess user) {
        this.billing = context.billingService;
        this.catalog = context.priceCatalog;
        this.user = user;

        getStyleClass().add("dashboard");
        setPadding(new Insets(24));
        setTop(buildHeader());

        HBox body = new HBox(16, buildListPanel(), buildDetailPanel());
        body.setPadding(new Insets(16, 0, 0, 0));
        setCenter(body);

        showInvoice(null);
        reload(null);
    }

    //layout

    private Node buildHeader() {
        Label title = new Label("Billing");
        title.getStyleClass().add("page-title");
        Label sub = new Label("Invoices, discounts and payments");
        sub.getStyleClass().add("page-sub");
        VBox titleBox = new VBox(2, title, sub);

        notice.getStyleClass().add("page-sub");

        Button newInvoice = new Button("+ New Invoice");
        newInvoice.getStyleClass().add("primary-button");
        newInvoice.setOnAction(e -> newInvoice());
        Button newService = new Button("+ Catalog Service");
        newService.getStyleClass().add("secondary-button");
        newService.setOnAction(e -> newCatalogService());

        Region grow = new Region();
        HBox.setHgrow(grow, Priority.ALWAYS);
        HBox h = new HBox(12, titleBox, grow, notice, newService, newInvoice);
        h.setAlignment(Pos.CENTER_LEFT);
        return h;
    }

    private Node buildListPanel() {
        Label t = new Label("Invoices");
        t.getStyleClass().add("panel-title");

        search.setPromptText("Search by invoice or patient ID...");
        HBox.setHgrow(search, Priority.ALWAYS);
        statusFilter.setItems(FXCollections.observableArrayList("All", "Unpaid", "Partially paid", "Paid"));
        statusFilter.setValue("All");
        search.textProperty().addListener((o, a, b) -> applyFilter());
        statusFilter.setOnAction(e -> applyFilter());
        HBox filters = new HBox(8, search, statusFilter);

        invoiceTable.getColumns().add(textCol("Invoice", (InvoiceRow r) -> r.idProperty().get(), 120));
        invoiceTable.getColumns().add(textCol("Patient", (InvoiceRow r) -> r.patientProperty().get(), 90));
        invoiceTable.getColumns().add(textCol("Status", (InvoiceRow r) -> r.statusProperty().get(), 110));
        invoiceTable.getColumns().add(moneyCol("Total", r -> r.totalProperty()));
        invoiceTable.getColumns().add(moneyCol("Remaining", r -> r.remainingProperty()));
        invoiceTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        invoiceTable.setPlaceholder(new Label("No invoices yet. Click \"+ New Invoice\"."));

        SortedList<InvoiceRow> sorted = new SortedList<>(filtered);
        sorted.comparatorProperty().bind(invoiceTable.comparatorProperty());
        invoiceTable.setItems(sorted);
        invoiceTable.getSelectionModel().selectedItemProperty().addListener(
                (o, old, row) -> showInvoice(row == null ? null : row.getInvoice()));
        VBox.setVgrow(invoiceTable, Priority.ALWAYS);

        VBox box = new VBox(10, t, filters, invoiceTable);
        box.getStyleClass().add("panel");
        box.setPrefWidth(520);
        HBox.setHgrow(box, Priority.SOMETIMES);
        return box;
    }

    private Node buildDetailPanel() {
        detailTitle.getStyleClass().add("panel-title");
        detailMeta.getStyleClass().add("panel-sub");
        Region grow = new Region();
        HBox.setHgrow(grow, Priority.ALWAYS);
        HBox top = new HBox(10, new VBox(2, detailTitle, detailMeta), grow, badge);
        top.setAlignment(Pos.CENTER_LEFT);

        itemsTable.getColumns().add(textCol("Description", (InvoiceItem i) -> i.getDescription(), 220));
        itemsTable.getColumns().add(textCol("Qty", (InvoiceItem i) -> String.valueOf(i.getQuantity()), 50));
        itemsTable.getColumns().add(textCol("Unit Price", (InvoiceItem i) -> egp(i.getUnitPrice()), 90));
        itemsTable.getColumns().add(textCol("Amount", (InvoiceItem i) -> egp(i.getAmount()), 90));
        itemsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        itemsTable.setPlaceholder(new Label("No items"));
        itemsTable.setPrefHeight(170);

        discountBox.setItems(FXCollections.observableArrayList(
                "No discount", "Senior (20%)", "Emergency (consultation waived)"));
        discountBox.setValue("No discount");
        applyDiscountBtn.getStyleClass().add("secondary-button");
        applyDiscountBtn.setOnAction(e -> applyDiscount());
        addServiceBtn.getStyleClass().add("secondary-button");
        addServiceBtn.setOnAction(e -> addService());
        Label dl = new Label("Discount:");
        dl.getStyleClass().add("panel-sub");
        HBox actions = new HBox(8, addServiceBtn, new Region(), dl, discountBox, applyDiscountBtn);
        HBox.setHgrow(actions.getChildren().get(1), Priority.ALWAYS);
        actions.setAlignment(Pos.CENTER_LEFT);

        totalLbl.getStyleClass().add("summary-total");
        remainingLbl.getStyleClass().add("summary-remaining");
        GridPane sum = new GridPane();
        sum.setHgap(30);
        sum.setVgap(6);
        sum.addRow(0, new Label("Subtotal"), subtotalLbl);
        sum.addRow(1, discountName, discountLbl);
        sum.addRow(2, boldLabel("Total"), totalLbl);
        sum.addRow(3, new Label("Paid"), paidLbl);
        sum.addRow(4, boldLabel("Remaining"), remainingLbl);
        for (Label l : List.of(subtotalLbl, discountLbl, totalLbl, paidLbl, remainingLbl)) {
            GridPane.setHalignment(l, javafx.geometry.HPos.RIGHT);
        }

        payBtn.getStyleClass().add("primary-button");
        payBtn.setMaxWidth(Double.MAX_VALUE);
        payBtn.setOnAction(e -> pay());

        Label hl = new Label("Payment History");
        hl.getStyleClass().add("panel-title");
        history.setPlaceholder(new Label("No payments yet"));
        history.setPrefHeight(110);

        VBox box = new VBox(12, top, itemsTable, actions, new Separator(), sum, payBtn, hl, history);
        box.getStyleClass().add("panel");
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }

    // actions (the page only calls the service)

    private void newInvoice() {
        askFields("New Invoice", "Patient ID", "Doctor name", "Consultation fee (EGP)").ifPresent(v -> {
            double fee;
            try { fee = Double.parseDouble(v.get(2).trim()); }
            catch (NumberFormatException e) { error("Consultation fee must be a number."); return; }
            try {
                Invoice inv = billing.createInvoice(user, v.get(0), "", v.get(1), fee);
                notice.setText("Created " + inv.getId());
                reload(inv.getId());
            } catch (HospitalException e) { error(e.getMessage()); }
        });
    }

    private void newCatalogService() {
        askFields("New Catalog Service", "Name (e.g. ECG)", "Category (e.g. Cardiac Test)", "Price (EGP)").ifPresent(v -> {
            double price;
            try { price = Double.parseDouble(v.get(2).trim()); }
            catch (NumberFormatException e) { error("Price must be a number."); return; }
            try {
                catalog.addService(user, v.get(0), v.get(1), price);
                notice.setText("Service added to catalog");
            } catch (HospitalException e) { error(e.getMessage()); }
        });
    }

    private void addService() {
        if (selected == null) return;
        try {
            List<PriceCatalogEntry> active = new ArrayList<>();
            for (PriceCatalogEntry e : catalog.getAllServices()) if (e.isActive()) active.add(e);
            if (active.isEmpty()) { error("The catalog has no services yet. Use \"+ Catalog Service\" first."); return; }

            Map<String, PriceCatalogEntry> byLabel = new LinkedHashMap<>();
            for (PriceCatalogEntry e : active) byLabel.put(e.getName() + "  (" + egp(e.getPrice()) + ")", e);
            ChoiceDialog<String> d = new ChoiceDialog<>(byLabel.keySet().iterator().next(), byLabel.keySet());
            d.setTitle("Add Service");
            d.setHeaderText("Choose a service to add to " + selected.getId());
            d.showAndWait().ifPresent(label -> {
                try {
                    billing.addService(user, selected.getId(), byLabel.get(label));
                    notice.setText("Service added");
                    reload(selected.getId());
                } catch (HospitalException ex) { error(ex.getMessage()); }
            });
        } catch (HospitalException e) { error(e.getMessage()); }
    }

    private void applyDiscount() {
        if (selected == null) return;
        int i = discountBox.getSelectionModel().getSelectedIndex();
        String type = i == 1 ? "SENIOR" : i == 2 ? "EMERGENCY" : "NONE";
        try {
            billing.applyDiscount(user, selected.getId(), type);
            notice.setText("Discount updated");
            reload(selected.getId());
        } catch (HospitalException e) { error(e.getMessage()); }
    }

    private void pay() {
        if (selected == null) return;
        String paymentId = UUID.randomUUID().toString();   // created when the dialog opens: a double-click can't charge twice

        TextField amount = new TextField(String.format(Locale.US, "%.2f", selected.getRemaining()));
        ComboBox<PaymentMethod> method = new ComboBox<>(FXCollections.observableArrayList(PaymentMethod.values()));
        method.setValue(PaymentMethod.CASH);

        GridPane g = new GridPane();
        g.setHgap(10); g.setVgap(10); g.setPadding(new Insets(16));
        g.addRow(0, new Label("Remaining"), new Label(egp(selected.getRemaining())));
        g.addRow(1, new Label("Amount (EGP)"), amount);
        g.addRow(2, new Label("Method"), method);

        Dialog<ButtonType> d = new Dialog<>();
        d.setTitle("Process Payment");
        d.setHeaderText("Invoice " + selected.getId());
        d.getDialogPane().setContent(g);
        d.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        if (d.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        double amt;
        try { amt = Double.parseDouble(amount.getText().trim()); }
        catch (NumberFormatException e) { error("Amount must be a number."); return; }
        try {
            billing.recordPayment(user, selected.getId(), paymentId, amt, method.getValue());
            notice.setText("Payment of " + egp(amt) + " recorded");
            reload(selected.getId());
        } catch (HospitalException e) { error(e.getMessage()); }
    }

    // data + display 

    private void reload(String keepId) {
        try {
            rows.setAll(billing.getAllInvoices().stream().map(InvoiceRow::new)
        .collect(java.util.stream.Collectors.toList()));
        } catch (HospitalException e) {
            error("Could not load invoices: " + e.getMessage());
            return;
        }
        if (keepId != null) {
            for (InvoiceRow r : invoiceTable.getItems())
                if (r.idProperty().get().equals(keepId)) {
                    invoiceTable.getSelectionModel().select(r);
                    showInvoice(r.getInvoice());   // refresh even when the selection did not change
                    return;
                }
        }
        showInvoice(null);
    }

    private void applyFilter() {
        String q = search.getText() == null ? "" : search.getText().trim().toLowerCase();
        String st = statusFilter.getValue();
        filtered.setPredicate(r -> {
            boolean text = q.isEmpty()
                    || r.idProperty().get().toLowerCase().contains(q)
                    || r.patientProperty().get().toLowerCase().contains(q);
            boolean status = st == null || st.equals("All") || r.statusProperty().get().equals(st);
            return text && status;
        });
    }

    private void showInvoice(Invoice inv) {
        selected = inv;
        boolean has = inv != null;
        boolean open = has && inv.getState() != InvoiceState.PAID;
        payBtn.setDisable(!open);
        addServiceBtn.setDisable(!open);
        applyDiscountBtn.setDisable(!has);
        discountBox.setDisable(!has);

        badge.getStyleClass().removeAll("badge-unpaid", "badge-partial", "badge-paid");
        if (!has) {
            detailTitle.setText("Select an invoice");
            detailMeta.setText("Choose an invoice from the list to see its details");
            badge.setText("");
            itemsTable.getItems().clear();
            history.getItems().clear();
            for (Label l : List.of(subtotalLbl, discountLbl, totalLbl, paidLbl, remainingLbl)) l.setText("-");
            discountName.setText("Discount");
            return;
        }
        detailTitle.setText("Invoice " + inv.getId());
        detailMeta.setText("Patient " + inv.getPatientId() + "  •  " + inv.getCreatedAt().format(FMT));
        badge.setText(pretty(inv.getState()));
        String badgeClass;
        switch (inv.getState()) {
            case UNPAID:         badgeClass = "badge-unpaid";  break;
            case PARTIALLY_PAID: badgeClass = "badge-partial"; break;
            default:             badgeClass = "badge-paid";
        }
        badge.getStyleClass().add(badgeClass);

        itemsTable.getItems().setAll(inv.getItems());
        subtotalLbl.setText(egp(inv.getSubtotal()));
        discountName.setText("Discount (" + inv.getDiscountStrategy().describe() + ")");
        discountLbl.setText("- " + egp(inv.getDiscount()));
        totalLbl.setText(egp(inv.getTotal()));
        paidLbl.setText(egp(inv.getPaid()));
        remainingLbl.setText(egp(inv.getRemaining()));

        List<String> lines = new ArrayList<>();
        for (Payment p : inv.getPayments())
            lines.add(p.getTimestamp().format(FMT) + "  •  " + egp(p.getAmount()) + "  •  " + p.getMethod());
        history.getItems().setAll(lines);
    }

    // ================= small helpers =================

    private static String egp(double v) { return String.format("EGP %,.2f", v); }

    private static String pretty(InvoiceState s) {
    switch (s) {
        case UNPAID:         return "Unpaid";
        case PARTIALLY_PAID: return "Partially paid";
        default:             return "Paid";
    }
    }

    private static Label boldLabel(String s) {
        Label l = new Label(s);
        l.setStyle("-fx-font-weight: bold;");
        return l;
    }

    private static <T> TableColumn<T, String> textCol(String title, Function<T, String> f, double width) {
        TableColumn<T, String> c = new TableColumn<>(title);
        c.setCellValueFactory(cd -> new SimpleStringProperty(f.apply(cd.getValue())));
        c.setPrefWidth(width);
        return c;
    }

    private static TableColumn<InvoiceRow, Number> moneyCol(String title,
            Function<InvoiceRow, ObservableValue<Number>> f) {
        TableColumn<InvoiceRow, Number> c = new TableColumn<>(title);
        c.setCellValueFactory(cd -> f.apply(cd.getValue()));
        c.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Number v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : egp(v.doubleValue()));
            }
        });
        c.setPrefWidth(110);
        return c;
    }

    private Optional<List<String>> askFields(String title, String... labels) {
        Dialog<List<String>> d = new Dialog<>();
        d.setTitle(title);
        d.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        GridPane g = new GridPane();
        g.setHgap(10); g.setVgap(10); g.setPadding(new Insets(16));
        List<TextField> fields = new ArrayList<>();
        for (int i = 0; i < labels.length; i++) {
            TextField f = new TextField();
            fields.add(f);
            g.addRow(i, new Label(labels[i]), f);
        }
        d.getDialogPane().setContent(g);
        d.setResultConverter(bt -> bt == ButtonType.OK
        ? fields.stream().map(TextField::getText).collect(java.util.stream.Collectors.toList())
        : null);
        return d.showAndWait();
    }

    private void error(String msg) {
        new Alert(Alert.AlertType.ERROR, msg).showAndWait();
    }
}