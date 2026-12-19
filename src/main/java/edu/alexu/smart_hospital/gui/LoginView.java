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
        left.getStyleClass().add("sidebar");
        left.setAlignment(Pos.CENTER);
        left.setPrefWidth(290);
        left.setPadding(new Insets(32));
        
        Label logo = new Label("KLNS");
        logo.getStyleClass().add("brand");
        Label subLogo = new Label("HOSPITAL SYSTEM");
        subLogo.getStyleClass().add("brand-sub");
        Label menu = new Label("Clinics, Queue, Pharmacy & Billing Management");
        menu.setStyle("-fx-text-fill: #cde3d4; -fx-text-alignment: center; -fx-padding: 15 0 0 0;");
        menu.setWrapText(true);
        menu.setAlignment(Pos.CENTER);
        
        left.getChildren().addAll(logo,subLogo,menu);
        
        VBox form = new VBox(14);
        form.setAlignment(Pos.CENTER_LEFT);
        form.setPadding(new Insets(40,50,40,50));
        form.setStyle("-fx-background-color: white;");
        HBox.setHgrow(form,Priority.ALWAYS);
        
        Label welcome = new Label("Staff Sign In");
        welcome.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #1f4d34;");
        Label prompt = new Label("Enter your hospital credentials to continue");
         prompt.setStyle("-fx-font-size: 12px; -fx-font-style: italic; -fx-text-fill: #5a7362;");
        
        TextField username = new TextField();
        username.setPromptText("Username: ");
        username.setPrefHeight(38);
        
        PasswordField password = new PasswordField();
        password.setPromptText("Password: ");
        password.setPrefHeight(38);
        
        TextField visiblePassword = new TextField();
        visiblePassword.setPromptText("Password");
        visiblePassword.setPrefHeight(38);
        visiblePassword.setManaged(false);
        visiblePassword.setVisible(false);
        visiblePassword.textProperty().bindBidirectional(password.textProperty());

        CheckBox showPass = new CheckBox("Show Password");
        showPass.setStyle("-fx-text-fill: #1f4d34; -fx-font-size: 12px;");
        showPass.selectedProperty().addListener((obs, wasSelected, isSelected) -> {
            visiblePassword.setVisible(isSelected);
            visiblePassword.setManaged(isSelected);
            password.setVisible(!isSelected);
            password.setManaged(!isSelected);
        });
        
        Label error = new Label();
        error.setStyle("-fx-text-fill: #a63d2f; -fx-font-weight: bold; -fx-font-size: 12px;");
        error.setWrapText(true);
        
        Button login = new Button("Sign In");
        login.setPrefHeight(40);
        login.setMaxWidth(Double.MAX_VALUE);
        
        Runnable attemptLogin = () -> {
            error.setText("");
            try {
                UserAccess access = context.authService.login(username.getText(), password.getText());
                Dashboard dashboard = new Dashboard(context,access);
                stage.setScene(new Scene(dashboard,1200,750));
                stage.setTitle("KLNS Hospital System - Dashboard");
                stage.centerOnScreen();
            } catch(HospitalException ex) {
                error.setText(ex.getMessage());
            }
        };
        login.setOnAction(e-> attemptLogin.run());
        password.setOnAction(e -> attemptLogin.run()); //to press enter for logging in
        visiblePassword.setOnAction(e -> attemptLogin.run());
        
        form.getChildren().addAll(welcome,prompt,new Label("Username"),username,new Label("Password"),password,visiblePassword,showPass,error,login);
        
        HBox root = new HBox(left,form);
        UITheme.apply(root);
        
        Scene scene = new Scene(root,760,440);
        stage.setTitle("KLNS Hospital System - Login");
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }
}
