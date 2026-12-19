package edu.alexu.smart_hospital.gui;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class UITheme {

    public static void apply(Parent root) {
        var css = UITheme.class.getResource("/dashboard.css");
        if (css != null && !root.getStylesheets().contains(css.toExternalForm())) {
            root.getStylesheets().add(css.toExternalForm());
        }
        root.setStyle("-fx-background-color: #f4f7f4; -fx-font-family: \"Georgia\", \"DejaVu Serif\", serif;");
    }

    public static HBox buildHeader(String titleText, String subtitleText, Node rightAction) {
        Label title = new Label(titleText);
        title.getStyleClass().add("banner-title");
        Label sub = new Label(subtitleText);
        sub.getStyleClass().add("banner-sub");
        VBox titleBox = new VBox(3,title,sub);
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        HBox banner = new HBox(15,titleBox,spacer);
        if(rightAction != null) {
            banner.getChildren().add(rightAction);
        }
        banner.setAlignment(Pos.CENTER_LEFT);
        banner.getStyleClass().add("banner");
        return banner;
    }
    
     public static Button primaryButton(String text) {
        Button btn = new Button(text);
        btn.getStyleClass().add("primary-button");
        return btn;
    }

    public static Button secondaryButton(String text) {
        Button btn = new Button(text);
        btn.getStyleClass().add("secondary-button");
        return btn;
    }

    public static void styleTable(TableView<?> table) {
        table.setStyle("-fx-background-color: white; -fx-border-color: #b9ccbd; -fx-border-radius: 4; -fx-background-radius: 4;");
    }

}
