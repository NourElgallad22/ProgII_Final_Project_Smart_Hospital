package edu.alexu.smart_hospital.gui;

import edu.alexu.smart_hospital.exception.HospitalException;
import edu.alexu.smart_hospital.pattern.UserAccess;
import edu.alexu.smart_hospital.pharmacy.*;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PharmacyView extends BorderPane {
    private final AppContext context;
    private final UserAccess currentUser;

    private final TextField searchField = new TextField();
    private final TableView<Medication> medTable = new TableView<>();
    private final ObservableList<Medication> medData = FXCollections.observableArrayList();

    private final TableView<Prescription> rxTable = new TableView<>();
    private final ListView<String> rxItemsView = new ListView<>();
    
    public PharmacyView(AppContext context,UserAccess currentUser) {
        this.context=context;
        this.currentUser=currentUser;
        setPadding(new Insets(16));
        setStyle("-fx-background-color: #f4f7fb;");
        
        Label title=new Label("Pharmacy & Inventory");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #0f2942;");
        BorderPane.setMargin(title, new Insets(0,0,12,0));
        setTop(title);
        TabPane tabs=new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.getTabs().addAll(new Tab("Medication Inventory",buildInventoryTab()),new Tab("Pending Prescriptions",buildPrescriptionsTab()));
        setCenter(tabs);
        refreshAll();
    }
    private VBox buildInventoryTab(){
        searchField.setPromptText("Search medication name or category...");
        searchField.textProperty().addListener((obs,oldV,newV)->filterMedications(newV));
        Button addMedBtn=new Button("+ Add Medication");
        addMedBtn.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;");
        addMedBtn.setOnAction(e->handleAddMedication());
        
        Button restockBtn=new Button("+ Restock Selected");
        restockBtn.setOnAction(e->handleRestock());
        
        Button refreshBtn=new Button("Refresh");
        refreshBtn.setOnAction(e->refreshAll());
        
        Region spacer=new Region();
        HBox.setHgrow(spacer,Priority.ALWAYS);
        HBox toolbar=new HBox(10,searchField,spacer,restockBtn,addMedBtn,refreshBtn);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        searchField.setPrefWidth(200);
        TableColumn<Medication,String> idCol=new TableColumn<>("ID");
        idCol.setCellValueFactory(c->new SimpleStringProperty(c.getValue().getMedicationId()));
        TableColumn<Medication,String> nameCol=new TableColumn<>("Medication");
        nameCol.setCellValueFactory(c->new SimpleStringProperty(c.getValue().getName()));
        TableColumn<Medication,String> categCol=new TableColumn<>("Category");
        categCol.setCellValueFactory(c->new SimpleStringProperty(c.getValue().getCategory()));
        TableColumn<Medication,Number> stockCol=new TableColumn<>("Stock");
        stockCol.setCellValueFactory(c->new SimpleIntegerProperty(c.getValue().getStockQty()));
        TableColumn<Medication,Number> reorderCol=new TableColumn<>("Reorder Level");
        reorderCol.setCellValueFactory(c->new SimpleIntegerProperty(c.getValue().getReorderLevel()));
        TableColumn<Medication,Number> priceCol=new TableColumn<>("Unit Price (EGP)");
        priceCol.setCellValueFactory(c->new SimpleDoubleProperty(c.getValue().getUnitPrice()));
        TableColumn<Medication,String> statusCol=new TableColumn<>("Status");
        statusCol.setCellValueFactory(c->new SimpleStringProperty(c.getValue().getStockStatusLabel()));
        
        medTable.getColumns().addAll(idCol,nameCol,categCol,stockCol,reorderCol,priceCol,statusCol);
        medTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        medTable.setItems(medData);
        
        VBox box=new VBox(12,toolbar,medTable);
        box.setPadding(new Insets(12));
        VBox.setVgrow(medTable, Priority.ALWAYS);
        return box;
    }
    private VBox buildPrescriptionsTab(){
        TableColumn<Prescription,String> idCol=new TableColumn<>("Rx ID");
        idCol.setCellValueFactory(c->new SimpleStringProperty(c.getValue().getPrescriptionId()));
        TableColumn<Prescription,String> patCol=new TableColumn<>("Patient ID");
        patCol.setCellValueFactory(c->new SimpleStringProperty(c.getValue().getPatientId()));
        TableColumn<Prescription,String> docCol=new TableColumn<>("Doctor ID");
        docCol.setCellValueFactory(c->new SimpleStringProperty(c.getValue().getDoctorId()));
        TableColumn<Prescription,String> statusCol=new TableColumn<>("Status");
        statusCol.setCellValueFactory(c->new SimpleStringProperty(c.getValue().getStatus().name()));
        
        rxTable.getColumns().addAll(idCol,patCol,docCol,statusCol);
        rxTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        rxTable.setPrefHeight(220);

        rxTable.getSelectionModel().selectedItemProperty().addListener((obs,oldRx,newRx)->showRxItems(newRx));

        Button dispenseBtn=new Button("Dispense / Partial Fulfill");
        dispenseBtn.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;");
        dispenseBtn.setOnAction(e->handleDispense());
        Button rejectBtn=new Button("Reject Prescription");
        rejectBtn.setStyle("-fx-background-color: #dc2626; -fx-text-fill: white; -fx-font-weight: bold;");
        rejectBtn.setOnAction(e->handleReject());
        
        HBox actions=new HBox(10,dispenseBtn,rejectBtn);
        rxItemsView.setPrefHeight(160);
        VBox box=new VBox(12,rxTable,new Label("Prescription Items"),rxItemsView,actions);
        box.setPadding(new Insets(12));
        return box; 
    }
    private void showRxItems(Prescription rx) {
        if (rx==null) {
            rxItemsView.getItems().clear();
            return;
        }
        List<String> lines=new ArrayList<>();
        for (PrescriptionItem i:rx.getItems()) {
            lines.add(i.getMedicationId()+" | "+i.getMedicationName()
                    + " | Prescribed: "+i.getPrescribedQty()
                    + " | Dispensed: "+i.getDispensedQty()
                    + " | Remaining: "+i.getRemainingQty());
        }
        rxItemsView.setItems(FXCollections.observableArrayList(lines));
    }

    private void refreshAll() {
        try {
            medData.setAll(context.pharmacyService.getAllMedications());
            rxTable.setItems(FXCollections.observableArrayList(context.pharmacyService.getPendingPrescriptions()));
            showRxItems(rxTable.getSelectionModel().getSelectedItem());
        } catch(HospitalException e) {
            showAlert(Alert.AlertType.ERROR,"Error",e.getMessage());
        }
    }
    private void filterMedications(String query){
        try {
            String q=(query==null)?"":query.toLowerCase().trim();
            List<Medication> filtered=new ArrayList<>();
            for(Medication m:context.pharmacyService.getAllMedications()) {
                if(m.getName().toLowerCase().contains(q)||m.getCategory().toLowerCase().contains(q))
                    filtered.add(m);
            }
            medData.setAll(filtered);
        } catch(HospitalException e) {
            showAlert(Alert.AlertType.ERROR,"Search Error",e.getMessage());
        }
    }
    private void handleAddMedication() {
        Dialog<ButtonType> dialog=new Dialog<>();
        dialog.setTitle("Add New Medication");
        TextField nameF=new TextField();
        TextField categF=new TextField();
        TextField stockF=new TextField();
        TextField reorderF=new TextField();
        TextField priceF=new TextField();

        GridPane grid=new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.addRow(0,new Label("Name:"),nameF);
        grid.addRow(1,new Label("Category:"),categF);
        grid.addRow(2,new Label("Initial Stock:"),stockF);
        grid.addRow(3,new Label("Reorder Level:"),reorderF);
        grid.addRow(4,new Label("Unit Price (EGP):"),priceF);
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        Optional<ButtonType> res=dialog.showAndWait();
        if(res.isPresent()&&res.get()==ButtonType.OK) {
            try {
                context.pharmacyService.addMedication(
                        currentUser,nameF.getText(),categF.getText(),
                        Integer.parseInt(stockF.getText().trim()),
                        Integer.parseInt(reorderF.getText().trim()),
                        Double.parseDouble(priceF.getText().trim())
                );
                refreshAll();
            } catch(NumberFormatException e) {
                showAlert(Alert.AlertType.ERROR,"Invalid Input","Stock, reorder level, and price must be numbers.");
            } catch(HospitalException e) {
                showAlert(Alert.AlertType.ERROR,"Failed to Add",e.getMessage());
            }
        }
    }
    
    private void handleRestock() {
        Medication selected=medTable.getSelectionModel().getSelectedItem();
        if(selected==null){
            showAlert(Alert.AlertType.WARNING,"No Selection","Select a medication to restock.");
            return;
        }
        TextInputDialog dialog=new  TextInputDialog("10");
        dialog.setTitle("Restock "+selected.getName());
        dialog.setHeaderText("Current stock: "+selected.getStockQty());
        dialog.setContentText("Quantity to add:");
        
        Optional<String> result=dialog.showAndWait();
        if(result.isPresent()) {
            try{
                context.pharmacyService.restockMedication(currentUser,selected.getMedicationId(), Integer.parseInt(result.get().trim()));
                refreshAll();
            } catch(NumberFormatException e){
                showAlert(Alert.AlertType.ERROR,"Invalid Quantity","Enter a whole number.");
            }catch(HospitalException e){
                showAlert(Alert.AlertType.ERROR,"Restock Failed",e.getMessage());
            }
        }
    }
    private void handleDispense(){
        Prescription rx=rxTable.getSelectionModel().getSelectedItem();
        int itemIdx=rxItemsView.getSelectionModel().getSelectedIndex();
        if(rx==null||itemIdx<0){
            showAlert(Alert.AlertType.WARNING,"No Selection","Select a prescription and a medication item to dispense.");
            return;
        }
        PrescriptionItem item=rx.getItems().get(itemIdx);
        TextInputDialog dialog=new TextInputDialog(String.valueOf(item.getRemainingQty()));
        dialog.setTitle("Dispense "+item.getMedicationName());
        dialog.setHeaderText("Remaining to dispense: "+item.getRemainingQty());
        dialog.setContentText("Quantity to dispense:");
        
        Optional<String> result=dialog.showAndWait();
        if(result.isPresent()) {
            try{
                context.clinicalFacade.dispensePrescriptionItem(currentUser,rx.getPrescriptionId(),item.getMedicationId(), Integer.parseInt(result.get().trim()));
                refreshAll();
                showAlert(Alert.AlertType.INFORMATION,"Dispensed","Stock updated successfully.");
            } catch(NumberFormatException e){
                showAlert(Alert.AlertType.ERROR,"Invalid Quantity","Enter a whole number.");
            }catch(HospitalException e){
                showAlert(Alert.AlertType.ERROR,"Dispense Failed",e.getMessage());
            }
        }
    }
    private void handleReject() {
        Prescription rx=rxTable.getSelectionModel().getSelectedItem();
        if (rx==null) {
            showAlert(Alert.AlertType.WARNING,"No Selection","Select a prescription to reject.");
            return;
        }
        TextInputDialog dialog=new TextInputDialog("Out of stock");
        dialog.setTitle("Reject Prescription "+rx.getPrescriptionId());
        dialog.setContentText("Reason for rejection:");

        Optional<String> result=dialog.showAndWait();
        if (result.isPresent()){
            try{
                context.pharmacyService.rejectPrescription(currentUser,rx.getPrescriptionId(),result.get());
                refreshAll();
            } catch(HospitalException e) {
                showAlert(Alert.AlertType.ERROR,"Reject Failed",e.getMessage());
            }
        }
    }
    private void showAlert(Alert.AlertType type,String title,String msg) {
        Alert alert=new Alert(type,msg,ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
