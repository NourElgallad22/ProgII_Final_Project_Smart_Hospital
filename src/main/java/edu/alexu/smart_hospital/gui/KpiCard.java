/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package edu.alexu.smart_hospital.gui;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class KpiCard extends VBox {

    private final Label value = new Label("0");

    public KpiCard(String title, String subtitle, String accentColor) {
        Region icon = new Region();
        icon.getStyleClass().add("kpi-icon");
        icon.setStyle("-fx-background-color: " + accentColor + ";");

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("kpi-title");
        HBox top = new HBox(10, icon, titleLabel);
        top.setAlignment(Pos.CENTER_LEFT);

        Label subLabel = new Label(subtitle);
        subLabel.getStyleClass().add("kpi-sub");
        value.getStyleClass().add("kpi-value");

        getStyleClass().addAll("panel", "kpi-card");
        getChildren().addAll(top, value, subLabel);
    }

    public void setValue(String text) { value.setText(text); }
}