package edu.alexu.smart_hospital.gui;

import edu.alexu.smart_hospital.exception.HospitalException;
import edu.alexu.smart_hospital.pattern.UserAccess;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import javafx.stage.Stage;

public class LoginView {
    private final Stage stage;
    private final AppContext context;

    public LoginView(Stage stage, AppContext context) {
        this.stage = stage;
        this.context = context;
    }
    
    public void show() {
        VBox left = new VBox(15);
        left.setAlignment(Pos.CENTER);
        left.setPrefWidth(320);
        
        Label logo = new Label("IDK Hospital");
        logo.setTextFill(Color.AQUA);
        logo.setFont(Font.font("System",FontWeight.BOLD,32));
        Label subLogo = new Label("SMART HOSPITAL SYSTEM");
        subLogo.setTextFill(Color.AZURE);
        subLogo.setFont(Font.font("System",FontWeight.SEMI_BOLD,12));
        Label menu = new Label("Clinics, Queue, Pharmacy & Billing Management");
        menu.setTextFill(Color.AQUAMARINE);
        menu.setWrapText(true);
        menu.setAlignment(Pos.CENTER);
        menu.setStyle("-fx-text-alignment: center; -fx-padding: 15 0 0 0;");
        
        left.getChildren().addAll(logo,subLogo,menu);
        
        VBox form = new VBox(14);
        form.setAlignment(Pos.CENTER_LEFT);
        form.setPadding(new Insets(40,50,40,50));
        form.setStyle("-fx-background-color: #F8FAFC;");
        HBox.setHgrow(form,Priority.ALWAYS);
        
        Label welcome = new Label("Welcome");
        welcome.setTextFill(Color.AQUA);
        welcome.setFont(Font.font("System",FontWeight.BOLD,24));
        Label prompt = new Label("Sign in with your hospital staff credentials:");
        prompt.setTextFill(Color.BLACK);
        
        TextField username = new TextField();
        username.setPromptText("Username: ");
        username.setPrefHeight(38);
        
        PasswordField password = new PasswordField();
        password.setPromptText("Password: ");
        password.setPrefHeight(38);
        
        Label error = new Label();
        error.setTextFill(Color.RED);
        error.setWrapText(true);
        
        Button login = new Button("Sign In");
        login.setPrefHeight(40);
        login.setMaxWidth(Double.MAX_VALUE);
        login.setStyle("-fx-background-color: #0F4C5C; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        Runnable attemptLogin = () -> {
            error.setText("");
            try {
                UserAccess access = context.authService.login(username.getText(), password.getText());
//                new MainDashboard().show();
            } catch(HospitalException ex) {
                error.setText(ex.getMessage());
            }
        };
        login.setOnAction(e-> attemptLogin.run());
        password.setOnAction(e -> attemptLogin.run()); //to press enter for logging in
        
        form.getChildren().addAll(welcome,prompt,new Label("Username"),username,new Label("Password"),password,error,login);
        
        HBox root = new HBox(left,form);
        Scene scene = new Scene(root,760,440);
        stage.setTitle("WTV Hospital System - Login");
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }
}
