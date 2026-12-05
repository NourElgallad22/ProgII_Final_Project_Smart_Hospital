package edu.alexu.smart_hospital.main;

import edu.alexu.smart_hospital.gui.*;
import edu.alexu.smart_hospital.pattern.UserAccess;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        AppContext context = new AppContext();
        new LoginView(stage,context).show();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
    
    
//    for dr/dep window
    
//    @Override
//    public void start(Stage primaryStage) throws Exception {
//        AppContext context = new AppContext();
//    
//        UserAccess adminAccess = context.authService.login("admin", "admin123");
//
//        DrDepView view = new DrDepView(context, adminAccess);
//        primaryStage.setTitle("Doctors & Departments Management Test");
//        primaryStage.setScene(new Scene(view, 1050, 650));
//        primaryStage.show();
//    }
    
//    for patient window
    
//    @Override
//    public void start(Stage primaryStage) throws Exception {
//        AppContext context = new AppContext();
//
//        UserAccess adminAccess = context.authService.login("admin", "admin123");
//
//        ViewPatients view = new ViewPatients(context, adminAccess);
//        primaryStage.setTitle("Patient Directory & Registration Test");
//        primaryStage.setScene(new Scene(view, 950, 600));
//        primaryStage.show();
//    }
}
