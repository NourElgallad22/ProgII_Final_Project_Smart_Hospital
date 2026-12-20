package edu.alexu.smart_hospital.gui;


import edu.alexu.smart_hospital.exception.HospitalException;
import edu.alexu.smart_hospital.medical.*;
import edu.alexu.smart_hospital.pattern.UserAccess;
import edu.alexu.smart_hospital.pharmacy.Medication;
import edu.alexu.smart_hospital.pharmacy.PrescriptionItem;
import edu.alexu.smart_hospital.Queue.QueueEntry;
import edu.alexu.smart_hospital.roles.Patient;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Pos;
import java.util.Optional;

public class ConsultationView extends BorderPane {
    private final AppContext context;
    private final UserAccess currentUser;

    private Patient selectedPatient;
    private Consultation activeConsultation;
    private String activeAppointmentId;

    //left panel widget
    private final ComboBox<Patient> patientSelector=new ComboBox<>();
    private final ListView<String> allergiesList=new ListView<>();
    private final ListView<String> historyList=new ListView<>();
    private final TextField allergyField=new TextField();

    //right panel header
    private final Label patientHeaderLabel=new Label("Select a patient to begin");
    private final Label statusBadge=new Label("No Active Visit");
    private final Button startVisitBtn=new Button("Start Visit");
    private final Button completeVisitBtn=new Button("Complete Visit");

    //clinical fields
    private final TextField bpField=new TextField();
    private final TextField hrField=new TextField();
    private final TextField tempField=new TextField();
    private final TextField spo2Field=new TextField();
    private final TextArea symptomsArea=new TextArea();
    private final TextField diagnosisField=new TextField();
    private final TextArea notesArea=new TextArea();
    private final TextField testField=new TextField();
    private final ListView<String> testsList=new ListView<>();
    private final TextField appointmentIdField = new TextField();

    //prescription builder
    private final ComboBox<Medication> medSelector=new ComboBox<>();
    private final TextField dosageField=new TextField();
    private final TextField freqField=new TextField();
    private final TextField durationField=new TextField();
    private final TextField instructionsField=new TextField();
    private final TextField qtyField=new TextField();
    private final ObservableList<PrescriptionItem> draftRxItems=FXCollections.observableArrayList();
    private final ListView<String> rxPreviewList=new ListView<>();
    
    public ConsultationView(AppContext context,UserAccess currentUser) {
        this.context=context;
        this.currentUser=currentUser;
        setPadding(new Insets(16));
        setStyle("-fx-background-color: #f4f7fb;");
        setTop(buildHeader());
        setLeft(buildPatientSummaryPanel());
        setCenter(buildWorkspacePanel());
        loadPatientsAndMedications();
        setWorkspaceEnabled(false);
    }
    private HBox buildHeader() {
        patientHeaderLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #0f2942;");
        statusBadge.setStyle("-fx-background-color: #e2e8f0; -fx-padding: 4 10; -fx-background-radius: 12;");
        startVisitBtn.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;");
        completeVisitBtn.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;");
        completeVisitBtn.setDisable(true);
        startVisitBtn.setOnAction(e->handleStartVisit());
        completeVisitBtn.setOnAction(e->handleCompleteVisit());
        Region spacer=new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        HBox header=new HBox(12,patientHeaderLabel,statusBadge,spacer,startVisitBtn,completeVisitBtn);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(12,16,12,16));
        header.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-border-color: #e2e8f0; -fx-border-radius: 10;");
        BorderPane.setMargin(header,new Insets(0,0,14,0));
        return header;
    }
    private VBox buildPatientSummaryPanel(){
        Label selectLbl=new Label("Patient");
        selectLbl.setStyle("-fx-font-weight: bold;");
        patientSelector.setMaxWidth(Double.MAX_VALUE);
        patientSelector.setPromptText("Choose patient...");
        patientSelector.setOnAction(e->{
            selectedPatient=patientSelector.getValue();
            if(selectedPatient!=null){
                patientHeaderLabel.setText("Patient: "+selectedPatient.getName()+" ("+selectedPatient.getId()+")");
                refreshPatientSummary();
            }
        });
        Label allergyLbl=new Label("Allergies");
        allergyLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #b91c1c;");
        allergiesList.setPrefHeight(100);
        allergyField.setPromptText("Add allergy...");
        Button addAllergyBtn=new Button("Add");
        addAllergyBtn.setOnAction(e->handleAddAllergy());
        Button loadFromQueueBtn = new Button("Load from Queue");
        loadFromQueueBtn.setMaxWidth(Double.MAX_VALUE);
        loadFromQueueBtn.setOnAction(e -> handleLoadFromQueue());
        HBox allergyInput=new HBox(6,allergyField,addAllergyBtn);
        HBox.setHgrow(allergyField,Priority.ALWAYS);
        Label historyLbl=new Label("Previous Visits");
        historyLbl.setStyle("-fx-font-weight: bold;");
        historyList.setPrefHeight(220);
        VBox panel=new VBox(10,selectLbl,patientSelector,appointmentIdField, loadFromQueueBtn,new Separator(),allergyLbl,allergiesList,allergyInput,new Separator(),historyLbl,historyList);
        panel.setPrefWidth(270);
        panel.setPadding(new Insets(14));
        panel.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-border-color: #e2e8f0; -fx-border-radius: 10;");
        BorderPane.setMargin(panel,new Insets(0,14,0,0));
        appointmentIdField.setPromptText("Appointment ID (optional)");

        return panel;
    }
    private TabPane buildWorkspacePanel(){
	TabPane tabs=new TabPane();
	//vitals
	GridPane vitalsGrid=new GridPane();
	vitalsGrid.setHgap(12);
	vitalsGrid.setVgap(12);
	vitalsGrid.setPadding(new Insets(16));
        bpField.setPromptText("eg. 120/80 mmHg");
        hrField.setPromptText("eg. 76 bpm");
        tempField.setPromptText("eg. 37.0 °C");
        spo2Field.setPromptText("eg. 98");
        vitalsGrid.addRow(0,new Label("Blood Pressure (mmHg):"),bpField);
        vitalsGrid.addRow(1,new Label("Heart Rate (bpm):"),hrField);
        vitalsGrid.addRow(2,new Label("Temp (°C):"),tempField);
        vitalsGrid.addRow(3,new Label("Oxygen Saturation (%):"),spo2Field);
        symptomsArea.setPromptText("Record patient symptoms...");
        symptomsArea.setPrefRowCount(3);
        VBox vitalsTabContent=new VBox(10,vitalsGrid,new Label("Symptoms"),symptomsArea);
        vitalsTabContent.setPadding(new Insets(12));
        
        //diagnosis and notes
        diagnosisField.setPromptText("Enter diagnosis...");
        notesArea.setPromptText("Add clinical notes...");
        notesArea.setPrefRowCount(6);
        Button saveDetailsBtn=new Button("Save Clinical Details");
        saveDetailsBtn.setOnAction(e->handleSaveDetails());
        testField.setPromptText("Required medical test...");
        Button addTestBtn=new Button("Request Test");
        addTestBtn.setOnAction(e->handleRequestTest());
        HBox testBox=new HBox(8,testField,addTestBtn);
        HBox.setHgrow(testField,Priority.ALWAYS);
        testsList.setPrefHeight(100);
        VBox diagnosisTabContent=new VBox(10,new Label("Diagnosis"),diagnosisField,new Label ("Clinical Notes"),notesArea,saveDetailsBtn,new Separator(),new Label("Requested Tests"),testBox,testsList);
        diagnosisTabContent.setPadding(new Insets(16));
        //prescription
        GridPane rxGrid=new GridPane();
        rxGrid.setHgap(10);
        rxGrid.setVgap(8);
        medSelector.setPromptText("Select medication...");
        dosageField.setPromptText("eg. 500mg");
        freqField.setPromptText("eg. Twice daily");
        durationField.setPromptText("eg. 5 days");
        instructionsField.setPromptText("eg. On an empty stomach");
        qtyField.setPromptText("eg. 10");
        rxGrid.addRow(0, new Label("Medication:"),medSelector,new Label("Dosage:"),dosageField);
        rxGrid.addRow(1, new Label("Frequency:"),freqField,new Label("Duration:"),durationField);
        rxGrid.addRow(2, new Label("Instructions:"),instructionsField,new Label("Quantity:"),qtyField);
        Button addRxItemBtn=new Button("+ Add to Prescription");
        addRxItemBtn.setOnAction(e->handleAddRxItem());
        Button submitRxBtn=new Button("Create Prescription");
        submitRxBtn.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;");
        submitRxBtn.setOnAction(e->handleCreatePrescription());
        HBox rxActions=new HBox(10,addRxItemBtn,submitRxBtn);
        rxPreviewList.setPrefHeight(160);
        VBox rxTabContent=new VBox(10,rxGrid,rxActions,new Label("Prescription Items"),rxPreviewList);
        rxTabContent.setPadding(new Insets(16));
        tabs.getTabs().addAll(new Tab("Vitals & Symptoms",vitalsTabContent),new Tab("Diagnosis & Notes",diagnosisTabContent),new Tab("Prescription",rxTabContent));
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        return tabs;
    }
    
    private void loadPatientsAndMedications(){
        try {
            patientSelector.setItems(FXCollections.observableArrayList(context.patientRepo.findAll()));
            medSelector.setItems(FXCollections.observableArrayList(context.pharmacyService.getAllMedications()));

            patientSelector.setCellFactory(lv->new ListCell<>() {
                @Override
                protected void updateItem(Patient p,boolean empty) {
                    super.updateItem(p,empty);
                    setText(empty||p==null?"":p.getId()+" - "+p.getName());
                }
            });
            patientSelector.setButtonCell(patientSelector.getCellFactory().call(null));

            medSelector.setCellFactory(lv->new ListCell<>() {
                @Override
                protected void updateItem(Medication m,boolean empty) {
                    super.updateItem(m,empty);
                    setText(empty||m==null?"":m.getName()+" (Stock: "+ m.getStockQty()+ ")");
                }
            });
            medSelector.setButtonCell(medSelector.getCellFactory().call(null));
        } catch (HospitalException e) {
            showAlert(Alert.AlertType.ERROR,"Load Error",e.getMessage());
        }
    }
    private void refreshPatientSummary(){
        if(selectedPatient==null) return;
        try{
            MedicalRecord mr=context.consultationService.getOrCreateMedRecord(selectedPatient.getId());
            allergiesList.setItems(FXCollections.observableArrayList(mr.getAllergies()));

            List<Consultation> past=context.consultationService.getPatientConsultations(selectedPatient.getId());
            DateTimeFormatter fmt=DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm");
            List<String> lines=new ArrayList<>();
            for(Consultation c:past) {
                lines.add(c.getDateTime().format(fmt)+" · "+(c.getDiagnosis()==null?"In Progress":c.getDiagnosis()));
            }
            historyList.setItems(FXCollections.observableArrayList(lines));
        } catch (HospitalException e){
            showAlert(Alert.AlertType.ERROR,"Error",e.getMessage());
        }    
    }
    
    private void handleAddAllergy(){
        if(selectedPatient==null){
            showAlert(Alert.AlertType.WARNING,"No Patient","Please select a patient.");
            return;
        }
        try{
            context.consultationService.addAllergy(currentUser,selectedPatient.getId(),allergyField.getText());
            allergyField.clear();
            refreshPatientSummary();
            
        }catch(HospitalException e){
            showAlert(Alert.AlertType.ERROR,"Error",e.getMessage());
        }
    }
    private void handleStartVisit(){
        if(selectedPatient==null){
            showAlert(Alert.AlertType.WARNING,"No Patient","Please select a patient.");
            return;
        }
        try {
            activeConsultation=context.clinicalFacade.startConsultation(
                currentUser, selectedPatient.getId(), activeAppointmentId
            );
            statusBadge.setText("IN PROGRESS ("+activeConsultation.getConsultationId()+")");
            startVisitBtn.setDisable(true);
            completeVisitBtn.setDisable(false);
            setWorkspaceEnabled(true);
            refreshPatientSummary();
        }catch(HospitalException e){
            showAlert(Alert.AlertType.ERROR,"Cannot Start Visit",e.getMessage());
        }
    }
    private void handleSaveDetails() {
        if (activeConsultation==null) return;
        try {
            VitalSigns vitals=new VitalSigns(
                    bpField.getText(),
                    Integer.parseInt(hrField.getText().trim()),
                    Double.parseDouble(tempField.getText().trim()),
                    Integer.parseInt(spo2Field.getText().trim())
            );
            context.consultationService.updateConsultationDetails(
                    currentUser, activeConsultation.getConsultationId(),
                    symptomsArea.getText(),vitals,diagnosisField.getText(),notesArea.getText()
            );
            showAlert(Alert.AlertType.INFORMATION,"Saved","Clinical details saved.");
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR,"Invalid Input","Heart rate, temperature, and SpO2 must be numeric.");
        } catch (HospitalException e) {
            showAlert(Alert.AlertType.ERROR,"Save Failed",e.getMessage());
        }
    }
    private void handleRequestTest() {
        if (activeConsultation==null) return;
        try {
            String test=testField.getText();
            context.consultationService.requestMedicalTest(currentUser,activeConsultation.getConsultationId(),test);
            testsList.getItems().add(test.trim());
            testField.clear();
        } catch (HospitalException e) {
            showAlert(Alert.AlertType.ERROR,"Error",e.getMessage());
        }
    }
    private void handleAddRxItem() {
        Medication med=medSelector.getValue();
        if (med==null) {
            showAlert(Alert.AlertType.WARNING,"Select Medication","Choose a medication first.");
            return;
        }
        try {
            int qty=Integer.parseInt(qtyField.getText().trim());
            PrescriptionItem item=new PrescriptionItem(
                    med.getMedicationId(),med.getName(),
                    dosageField.getText(),freqField.getText(),
                    durationField.getText(),instructionsField.getText(),qty,med.getUnitPrice()
            );
            draftRxItems.add(item);
            rxPreviewList.getItems().add(med.getName()+" - "+qty+" units ("+dosageField.getText()+", "+freqField.getText()+")");
            qtyField.clear();
            dosageField.clear();
            freqField.clear();
            durationField.clear();
            instructionsField.clear();
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR,"Invalid Quantity","Quantity must be a whole number.");
        } catch (HospitalException e) {
            showAlert(Alert.AlertType.ERROR,"Error",e.getMessage());
        }
    } 
    private void handleCreatePrescription() {
        if (activeConsultation==null) return;
        try {
            context.consultationService.createPrescription(currentUser,activeConsultation.getConsultationId(),new ArrayList<>(draftRxItems));
            draftRxItems.clear();
            rxPreviewList.getItems().clear();
            showAlert(Alert.AlertType.INFORMATION,"Prescription Created","Sent to Pharmacy queue.");
        } catch (HospitalException e) {
            showAlert(Alert.AlertType.ERROR,"Error",e.getMessage());
        }
    }
    
    private void handleLoadFromQueue() {
    String token = appointmentIdField.getText();
    if (token == null || token.isBlank()) {
        showAlert(Alert.AlertType.WARNING, "Missing Token", "Enter a Queue Token first (e.g. A-004).");
        return;
    }

    try {
        Optional<QueueEntry> entry = context.queueManager.findByToken(token.trim());
        if (entry.isPresent()) {
            QueueEntry qe = entry.get();
            activeAppointmentId = qe.getAppointmentId();

            boolean found = false;
            for (Patient p : patientSelector.getItems()) {
                if (p.getId().equalsIgnoreCase(qe.getPatientId())) {
                    patientSelector.setValue(p);
                    selectedPatient = p;
                    patientHeaderLabel.setText("Patient: " + p.getName() + " (" + p.getId() + ")");
                    refreshPatientSummary();
                    found = true;
                    break;
                }
            }

            if (!found) {
                showAlert(Alert.AlertType.WARNING, "Patient Not Found",
                        "Found token " + qe.getToken() + ", but no registered patient has ID: " + qe.getPatientId());
            }
        } else {
            showAlert(Alert.AlertType.INFORMATION, "Not Found",
                    "No queue entry found for token: " + token);
        }
    } catch (HospitalException e) {
        showAlert(Alert.AlertType.ERROR, "Queue Error", e.getMessage());
    }
}



    private void handleCompleteVisit() {
        if (activeConsultation==null) return;
        try {
            context.clinicalFacade.completeVisitAndPrescribe(currentUser,activeConsultation.getConsultationId(),new ArrayList<>(draftRxItems),200.0);
            activeConsultation=null;
            appointmentIdField.clear(); 
            clearWorkspace();
            statusBadge.setText("COMPLETED");
            completeVisitBtn.setDisable(true);
            startVisitBtn.setDisable(false);
            setWorkspaceEnabled(false);
            refreshPatientSummary();
            showAlert(Alert.AlertType.INFORMATION,"Visit Completed","Consultation closed and saved to patient record.");
        } catch (HospitalException e) {
            showAlert(Alert.AlertType.ERROR,"Cannot Complete",e.getMessage());
        }
    }

    private void setWorkspaceEnabled(boolean enabled) {
        bpField.setDisable(!enabled);
        hrField.setDisable(!enabled);
        tempField.setDisable(!enabled);
        spo2Field.setDisable(!enabled);
        symptomsArea.setDisable(!enabled);
        diagnosisField.setDisable(!enabled);
        notesArea.setDisable(!enabled);
        testField.setDisable(!enabled);
        medSelector.setDisable(!enabled);
    }

    private void showAlert(Alert.AlertType type,String title,String msg) {
        Alert alert=new Alert(type,msg,ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
        private void clearWorkspace() {
        bpField.clear();
        hrField.clear();
        tempField.clear();
        spo2Field.clear();
        symptomsArea.clear();
        diagnosisField.clear();
        notesArea.clear();
        testField.clear();
        testsList.getItems().clear();
        medSelector.setValue(null);
        dosageField.clear();
        freqField.clear();
        durationField.clear();
        instructionsField.clear();
        qtyField.clear();
        draftRxItems.clear();
        rxPreviewList.getItems().clear();
    }
}
