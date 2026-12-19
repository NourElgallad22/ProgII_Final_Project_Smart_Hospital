package edu.alexu.smart_hospital.gui;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import edu.alexu.smart_hospital.roles.Roles;

public class Sidebar extends VBox {

    private static final String[] ITEMS = {
        "Overview", "Patients", "Doctors","Staff", "Appointments",
        "Queue", "Consultations", "Pharmacy", "Billing", "Reports"
    };

    private final Map<String, Button> buttons = new LinkedHashMap<>();

    public Sidebar(String userName, Roles userRole, Consumer<String> onNavigate, Runnable onLogout) {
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

        Set<String> allowedTabs = getAllowedTabs(userRole);

        for (String key : ITEMS) {
            if (!allowedTabs.contains(key)) {
                continue;
            }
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
        Label role = new Label(formatRole(userRole));
        role.getStyleClass().add("user-role");
        VBox userCard = new VBox(2, name, role);
        userCard.getStyleClass().add("user-card");

        Button logout = new Button("Logout");
        logout.getStyleClass().add("nav-button");
        logout.setMaxWidth(Double.MAX_VALUE);
        logout.setAlignment(Pos.CENTER_LEFT);
        logout.setStyle("-fx-text-fill: #f6dcd8; -fx-font-weight: bold;");
        logout.setOnAction(e -> {
            if (onLogout != null) {
                onLogout.run();
            }
        });

        VBox bottomBox = new VBox(8, userCard, logout);
        getChildren().addAll(spacer, bottomBox);
    }

    /**
     * Highlights the button of the page currently shown.
     */
    public void setActive(String key) {
        buttons.forEach((k, b) -> {
            b.getStyleClass().remove("nav-active");
            if (k.equals(key)) {
                b.getStyleClass().add("nav-active");
            }
        });
    }

    private Set<String> getAllowedTabs(Roles role) {
        if (role == null) {
            return Set.of("Overview");
        }
        switch (role) {
            case ADMIN:
                return Set.of(ITEMS);
            case RECEPTIONIST:
                return Set.of("Overview", "Patients", "Appointments", "Queue");
            case DOCTOR:
                return Set.of("Overview", "Patients", "Queue", "Consultations");
            case PHARMACIST:
                return Set.of("Overview", "Pharmacy");
            case ACCOUNTANT:
                return Set.of("Overview", "Billing", "Reports");
            default:
                return Set.of("Overview");
        }
    }

    private String formatRole(Roles role) {
        if (role == null) {
            return "Staff";
        }
        String lower = role.name().toLowerCase();
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }

}
