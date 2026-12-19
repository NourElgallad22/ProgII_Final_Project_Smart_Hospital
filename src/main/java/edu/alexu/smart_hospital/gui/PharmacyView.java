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
    
    
    
    
}
