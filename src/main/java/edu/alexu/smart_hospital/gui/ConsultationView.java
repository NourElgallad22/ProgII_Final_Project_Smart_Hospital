//package edu.alexu.smart_hospital.gui;
//
//
//import edu.alexu.smart_hospital.exception.HospitalException;
//import edu.alexu.smart_hospital.medical.*;
//import edu.alexu.smart_hospital.pattern.UserAccess;
//import edu.alexu.smart_hospital.pharmacy.Medication;
//import edu.alexu.smart_hospital.pharmacy.PrescriptionItem;
//import edu.alexu.smart_hospital.roles.Patient;
//import javafx.collections.FXCollections;
//import javafx.collections.ObservableList;
//import javafx.geometry.Insets;
//import javafx.scene.control.*;
//import javafx.scene.layout.*;
//import java.time.format.DateTimeFormatter;
//import java.util.ArrayList;
//import java.util.List;
//
//public class ConsultationView extends BorderPane {
//    private final AppContext context;
//    private final UserAccess currentUser;
//
//    private Patient selectedPatient;
//    private Consultation activeConsultation;
//
//    //left panel widget
//    private final ComboBox<Patient> patientSelector=new ComboBox<>();
//    private final ListView<String> allergiesList=new ListView<>();
//    private final ListView<String> historyList=new ListView<>();
//    private final TextField allergyField=new TextField();
//
//    //right panel header
//    private final Label patientHeaderLabel=new Label("Select a patient to begin");
//    private final Label statusBadge=new Label("No Active Visit");
//    private final Button startVisitBtn=new Button("Start Visit");
//    private final Button completeVisitBtn=new Button("Complete Visit");
//
//    //clinical fields
//    private final TextField bpField=new TextField();
//    private final TextField hrField=new TextField();
//    private final TextField tempField=new TextField();
//    private final TextField spo2Field=new TextField();
//    private final TextArea symptomsArea=new TextArea();
//    private final TextField diagnosisField=new TextField();
//    private final TextArea notesArea=new TextArea();
//    private final TextField testField=new TextField();
//    private final ListView<String> testsList=new ListView<>();
//
//    //prescription builder
//    private final ComboBox<Medication> medSelector=new ComboBox<>();
//    private final TextField dosageField=new TextField();
//    private final TextField freqField=new TextField();
//    private final TextField durationField=new TextField();
//    private final TextField instructionsField=new TextField();
//    private final TextField qtyField=new TextField();
//    private final ObservableList<PrescriptionItem> draftMxItems=FXCollections.observableArrayList();
//    private final ListView<String> xxPreviewList=new ListView<>();
//    
//    public ConsultationView(AppContext context,UserAccess currentUser) {
//        this.context=context;
//        this.currentUser=currentUser;
//        setPadding(new Insets(16));
//        setStyle("-fx-background-color: #f4f7fb;");
//        setTop(buildHeader());
//        setLeft(buildPatientSummaryPanel());
//        setCenter(buildWorkspacePanel());
//        loadPatientsAndMedication();
//        setWorkspaceEnabled(false);
//    }
//    private HBox buildHeader() {
//        patientHeaderLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #0f2942;");
//        statusBadge.setStyle("-fx-background-color: #e2e8f0; -fx-padding: 4 10; -fx-background-radius: 12;");
//        startVisitBtn.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;");
//        completeVisitBtn.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;");
//        completeVisitBtn.setDisable(true);
//        startVisitBtn.setOnAction(e->handleStartVisit());
//        completeVisitBtn.setOnAction(e->handleCompleteVisit());
//        Region spacer=new Region();
//        HBox.setHgrow(spacer, Priority.ALWAYS);
//        
//        HBox header=new HBox(12,patientHeaderLabel,statusBadge,spacer,startVisitBtn,completeVisitBtn);
//        header.setAlignment(Pos.CENTER_LEFT);
//        header.setPadding(new Insets(12,16,12,16));
//        header.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-border-color: #e2e8f0; -fx-border-radius: 10;");
//        BorderPane.setMargin(header,new Insets(0,0,14,0));
//        return header;
//    }
//    public HBox buildPatientSummaryPanel(){
//        Label selectLbl=new Label("Patient");
//        selectLbl.setStyle("-fx-font-weight: bold;");
//        patientSelector.setMaxWidth(Double.MIN_VALUE);
//        patientSelector.setPromptText("Choose patient...");
//        patientSelector.setOnAction(e->{
//            selectedPatient=patientSelector.getValue();
//            if(selectedPatient!=null){
//                patientHeaderLabel.setText("Patient: "+selectedPatient.getName()+" ("+selectedPatient.getId()+")");
//                refreshPatientSummary();
//            }
//        });
//        Label allergyLbl=new Label("Allergies");
//        allergyLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #b91c1c;");
//        allergiesList.setPrefHeight(100);
//        allergyField.setPromptText("Add allergy...");
//        Button addAllergyBtn=new Button("Add");
//        addAllergyBtn.setOnAction(e->handleAddAllergy());
//        HBox allergyInput=new HBox(6,allergyField,addAllergyBtn);
//        HBox.setHgrow(allergyField,Priority.ALWAYS);
//        Label historyLbl=new Label("Previous Visits");
//        historyLbl.setStyle("-fx-font-weight: bold;");
//        historyList.setPrefHeight(220);
//        VBox panel=new VBox(10,selectLbl,patientSelector,new Separator(),allergyLbl,allergiesList,allergyInput,new Separator(),historyLbl,historyList);
//        panel.setPrefWidth(270);
//        panel.setPadding(new Insets(14));
//        panel.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-border-color: #e2e8f0; -fx-border-radius: 10;");
//        BorderPane.setMargin(panel,new Insets(0,14,0,0));
//        return panel;
//    }
//    
//    
//}
