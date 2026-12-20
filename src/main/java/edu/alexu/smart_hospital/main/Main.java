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
    
    //appointment window
//    @Override
//    public void start(Stage stage) {
//        AppContext context = new AppContext();
//        UserAccess previewAccess = null; // or a dummy/test UserAccess if your constructor requires non-null
//
//        AppointmentsWindow view = new AppointmentsWindow(context, previewAccess);
//        Scene scene = new Scene(view, 1100, 720);
//
//        stage.setTitle("Appointments Preview");
//        stage.setScene(scene);
//        stage.show();
//    }
//
//    public static void main(String[] args) {
//        launch(args);
//    }
//}
//        @Override
//    public void start(Stage primaryStage) throws Exception {
//        AppContext context = new AppContext();
//        UserAccess adminAccess = context.authService.login("admin", "admin123");
//        primaryStage.setTitle("Dashboard Test");
//        primaryStage.setScene(new Scene(new Dashboard(context, adminAccess), 1050, 650));
//        primaryStage.show();
//    }
}
