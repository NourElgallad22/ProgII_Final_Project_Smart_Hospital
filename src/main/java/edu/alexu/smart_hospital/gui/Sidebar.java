/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.alexu.smart_hospital.gui;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class Sidebar extends VBox {

    private static final String[] ITEMS = {
        "Overview", "Patients", "Doctors", "Appointments",
        "Queue", "Consultations", "Pharmacy", "Billing", "Reports"
    };

    private final Map<String, Button> buttons = new LinkedHashMap<>();

    public Sidebar(String userName, String roleName, Consumer<String> onNavigate) {
        getStyleClass().add("sidebar");
        setPrefWidth(230);
        setMinWidth(230);

        Label brand = new Label("KLNS");
        brand.getStyleClass().add("brand");
        Label brandSub = new Label("HOSPITAL SYSTEM");
        brandSub.getStyleClass().add("brand-sub");
        VBox brandBox = new VBox(2, brand, brandSub);
        brandBox.setPadding(new Insets(0, 0, 22, 4));
        getChildren().add(brandBox);

        for (String key : ITEMS) {
            Button b = new Button(key);
            b.getStyleClass().add("nav-button");
            b.setMaxWidth(Double.MAX_VALUE);
            b.setAlignment(Pos.CENTER_LEFT);
            b.setOnAction(e -> onNavigate.accept(key));
            buttons.put(key, b);
            getChildren().add(b);
        }

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Label name = new Label(userName);
        name.getStyleClass().add("user-name");
        Label role = new Label(roleName);
        role.getStyleClass().add("user-role");
        VBox userCard = new VBox(2, name, role);
        userCard.getStyleClass().add("user-card");

        getChildren().addAll(spacer, userCard);
    }

    /** Highlights the button of the page currently shown. */
    public void setActive(String key) {
        buttons.forEach((k, b) -> {
            b.getStyleClass().remove("nav-active");
            if (k.equals(key)) b.getStyleClass().add("nav-active");
        });
    }
}