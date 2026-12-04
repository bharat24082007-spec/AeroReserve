package com.aeroreserve.ui;

import com.aeroreserve.exception.InvalidInputException;
import com.aeroreserve.exception.UserAlreadyExistsException;
import com.aeroreserve.model.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.QuadCurve;

/**
 * LoginScreen provides a split-panel authentication interface.
 */
public class LoginScreen {

    private StackPane root;

    private TextField loginEmailField;
    private PasswordField loginPasswordField;
    private Label loginErrorLabel;

    private TextField regNameField;
    private TextField regEmailField;
    private PasswordField regPasswordField;
    private Label regErrorLabel;
    private Label regSuccessLabel;

    private VBox loginFormBox;
    private VBox registerFormBox;
    private Button loginTabBtn;
    private Button registerTabBtn;

    public LoginScreen() {
        createUI();
    }

    private void createUI() {
        root = new StackPane();
        root.setStyle("-fx-background-color: #F6F7F9;");

        // Full-bleed balanced split layout (48% brand / 52% auth)
        HBox splitLayout = new HBox(0);
        splitLayout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        VBox brandPanel = createBrandPanel();
        brandPanel.setMinWidth(420);
        brandPanel.prefWidthProperty().bind(root.widthProperty().multiply(0.48));

        VBox formPanel = createFormPanel();
        formPanel.setMaxWidth(580);
        formPanel.setPrefWidth(560);
        formPanel.setMaxHeight(620);
        formPanel.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #E2E8F0; -fx-border-width: 1; " +
                "-fx-border-radius: 16; -fx-background-radius: 16; -fx-padding: 48 52 44 52; " +
                "-fx-effect: dropshadow(gaussian, rgba(15, 23, 42, 0.06), 22, 0, 0, 6);");

        StackPane rightArea = new StackPane(formPanel);
        rightArea.setStyle("-fx-background-color: #F6F7F9;");
        rightArea.setAlignment(Pos.CENTER);
        rightArea.setPadding(new Insets(40, 56, 40, 56));
        HBox.setHgrow(rightArea, Priority.ALWAYS);

        splitLayout.getChildren().addAll(brandPanel, rightArea);
        root.getChildren().add(splitLayout);
    }

    private VBox createBrandPanel() {
        VBox panel = new VBox(0);
        panel.getStyleClass().add("login-brand-panel");
        panel.setStyle("-fx-background-color: #0F172A; -fx-padding: 52 56 48 56;");
        panel.setAlignment(Pos.CENTER);

        VBox inner = new VBox(30);
        inner.setMaxWidth(600);
        inner.setAlignment(Pos.CENTER_LEFT);
        VBox.setVgrow(inner, Priority.ALWAYS);

        // Brand mark
        HBox brandRow = new HBox(12);
        brandRow.setAlignment(Pos.CENTER_LEFT);
        StackPane mark = new StackPane(Icons.create(Icons.PLANE_RIGHT, 20, "#FFFFFF"));
        mark.setMinSize(40, 40);
        mark.setMaxSize(40, 40);
        mark.setStyle("-fx-background-color: #EA580C; -fx-background-radius: 10;");
        Label brandName = new Label("AeroReserve");
        brandName.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 24; -fx-font-weight: bold;");
        brandRow.getChildren().addAll(mark, brandName);

        // Editorial headline
        VBox copyBox = new VBox(12);
        Label headline = new Label("Domestic air travel,\nwithout the clutter.");
        headline.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 36; -fx-font-weight: bold;");
        headline.setWrapText(true);

        Label desc = new Label("Search direct routes across six Indian hubs, pick your exact seat on the cabin map, and receive your boarding pass immediately.");
        desc.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 15;");
        desc.setWrapText(true);
        copyBox.getChildren().addAll(headline, desc);

        // Geometric Flight Arc Graphic (Pure JavaFX Shapes)
        VBox routeCard = createFlightArcGraphic();

        // Key capabilities filling the mid-section cleanly
        VBox featuresBox = new VBox(18);
        featuresBox.getChildren().addAll(
                createFeatureRow(Icons.SEAT, "180-Seat Interactive Cabin Map",
                        "Choose window, aisle, or rows 1–3 extra-legroom seats with live availability."),
                createFeatureRow(Icons.TICKET, "Instant Boarding Pass & E-Ticket",
                        "Get a scannable pass and saved text e-ticket immediately at checkout."),
                createFeatureRow(Icons.CHECK_CIRCLE, "Real-Time Seat Inventory",
                        "Cancelling a booking releases your seats back to the flight instantly.")
        );

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        // Bottom metrics strip
        HBox statsRow = new HBox(32);
        statsRow.setStyle("-fx-border-color: #1E293B transparent transparent transparent; -fx-border-width: 1 0 0 0; -fx-padding: 18 0 0 0;");
        statsRow.getChildren().addAll(
                createMiniMetric("6 Hubs", "HYD · BOM · DEL · BLR · MAA · CCU"),
                createMiniMetric("5 Carriers", "IndiGo · Air India · Vistara · SpiceJet"),
                createMiniMetric("180 Seats", "30-row A320 cabin layout")
        );

        inner.getChildren().addAll(brandRow, copyBox, routeCard, featuresBox, spacer, statsRow);
        panel.getChildren().add(inner);
        return panel;
    }

    private HBox createFeatureRow(String iconPath, String title, String subtitle) {
        HBox row = new HBox(14);
        row.setAlignment(Pos.CENTER_LEFT);

        StackPane iconBox = new StackPane(Icons.create(iconPath, 16, "#FB923C"));
        iconBox.setMinSize(36, 36);
        iconBox.setMaxSize(36, 36);
        iconBox.setStyle("-fx-background-color: #1E293B; -fx-border-color: #334155; -fx-border-width: 1; " +
                "-fx-border-radius: 8; -fx-background-radius: 8;");

        VBox text = new VBox(2);
        Label t = new Label(title);
        t.setStyle("-fx-text-fill: #F8FAFC; -fx-font-size: 13; -fx-font-weight: bold;");
        Label s = new Label(subtitle);
        s.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 12;");
        s.setWrapText(true);
        text.getChildren().addAll(t, s);

        row.getChildren().addAll(iconBox, text);
        return row;
    }

    private VBox createFlightArcGraphic() {
        VBox box = new VBox(10);
        box.setStyle("-fx-background-color: #1E293B; -fx-border-color: #334155; -fx-border-width: 1; " +
                "-fx-border-radius: 12; -fx-background-radius: 12; -fx-padding: 20 24 18 24;");

        Pane arcPane = new Pane();
        arcPane.setPrefHeight(64);
        arcPane.setMinHeight(64);
        arcPane.setMaxWidth(Double.MAX_VALUE);

        QuadCurve arc = new QuadCurve(18, 48, 220, -6, 420, 48);
        arc.setFill(Color.TRANSPARENT);
        arc.setStroke(Color.web("#EA580C"));
        arc.setStrokeWidth(2.2);
        arc.getStrokeDashArray().addAll(6.0, 6.0);
        arc.controlXProperty().bind(arcPane.widthProperty().multiply(0.5));
        arc.endXProperty().bind(arcPane.widthProperty().subtract(18));

        Circle c1 = new Circle(18, 48, 5, Color.web("#FFFFFF"));
        Circle c2 = new Circle(420, 48, 5, Color.web("#EA580C"));
        c2.centerXProperty().bind(arcPane.widthProperty().subtract(18));

        StackPane plane = Icons.create(Icons.PLANE_RIGHT, 17, "#FFFFFF");
        plane.layoutXProperty().bind(arcPane.widthProperty().multiply(0.5).subtract(8.5));
        plane.setLayoutY(10);

        arcPane.getChildren().addAll(arc, c1, c2, plane);

        HBox labels = new HBox();
        Label l1 = new Label("HYD  Hyderabad");
        l1.setStyle("-fx-text-fill: #E2E8F0; -fx-font-size: 13; -fx-font-weight: bold;");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        Label l2 = new Label("DEL  New Delhi");
        l2.setStyle("-fx-text-fill: #E2E8F0; -fx-font-size: 13; -fx-font-weight: bold;");
        labels.getChildren().addAll(l1, sp, l2);

        box.getChildren().addAll(arcPane, labels);
        return box;
    }

    private VBox createMiniMetric(String title, String sub) {
        VBox box = new VBox(2);
        Label t = new Label(title);
        t.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 13; -fx-font-weight: bold;");
        Label s = new Label(sub);
        s.setStyle("-fx-text-fill: #64748B; -fx-font-size: 10;");
        box.getChildren().addAll(t, s);
        return box;
    }

    private VBox createFormPanel() {
        VBox panel = new VBox(18);
        panel.setStyle("-fx-background-color: #FFFFFF;");
        panel.setAlignment(Pos.CENTER_LEFT);

        VBox head = new VBox(6);
        Label title = new Label("Welcome back");
        title.setStyle("-fx-font-size: 28; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        Label subtitle = new Label("Sign in to manage trips or create a traveller account.");
        subtitle.setStyle("-fx-font-size: 14; -fx-text-fill: #64748B;");
        head.getChildren().addAll(title, subtitle);

        HBox tabBar = createTabBar();

        loginFormBox = createLoginForm();
        registerFormBox = createRegisterForm();
        registerFormBox.setVisible(false);
        registerFormBox.setManaged(false);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        VBox demoBox = createDemoAccountsBox();

        panel.getChildren().addAll(head, tabBar, loginFormBox, registerFormBox, spacer, demoBox);
        return panel;
    }

    private HBox createTabBar() {
        HBox tabBar = new HBox(4);
        tabBar.getStyleClass().add("tab-bar");
        tabBar.setAlignment(Pos.CENTER);

        loginTabBtn = new Button("Sign In");
        loginTabBtn.getStyleClass().addAll("tab-btn", "tab-btn-active");
        loginTabBtn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(loginTabBtn, Priority.ALWAYS);

        registerTabBtn = new Button("Create Account");
        registerTabBtn.getStyleClass().add("tab-btn");
        registerTabBtn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(registerTabBtn, Priority.ALWAYS);

        loginTabBtn.setOnAction(e -> switchTab(true));
        registerTabBtn.setOnAction(e -> switchTab(false));

        tabBar.getChildren().addAll(loginTabBtn, registerTabBtn);
        return tabBar;
    }

    private void switchTab(boolean toLogin) {
        loginErrorLabel.setText("");
        regErrorLabel.setText("");
        regSuccessLabel.setText("");

        if (toLogin) {
            if (!loginTabBtn.getStyleClass().contains("tab-btn-active")) {
                loginTabBtn.getStyleClass().add("tab-btn-active");
            }
            registerTabBtn.getStyleClass().remove("tab-btn-active");
            loginFormBox.setVisible(true);
            loginFormBox.setManaged(true);
            registerFormBox.setVisible(false);
            registerFormBox.setManaged(false);
        } else {
            if (!registerTabBtn.getStyleClass().contains("tab-btn-active")) {
                registerTabBtn.getStyleClass().add("tab-btn-active");
            }
            loginTabBtn.getStyleClass().remove("tab-btn-active");
            registerFormBox.setVisible(true);
            registerFormBox.setManaged(true);
            loginFormBox.setVisible(false);
            loginFormBox.setManaged(false);
        }
    }

    private VBox createLoginForm() {
        VBox box = new VBox(12);
        box.setAlignment(Pos.CENTER_LEFT);

        Label emailLabel = new Label("Email");
        emailLabel.getStyleClass().add("field-label");
        loginEmailField = new TextField();
        loginEmailField.setPromptText("you@example.com");
        loginEmailField.getStyleClass().add("text-input-custom");

        Label passLabel = new Label("Password");
        passLabel.getStyleClass().add("field-label");
        loginPasswordField = new PasswordField();
        loginPasswordField.setPromptText("Enter password");
        loginPasswordField.getStyleClass().add("text-input-custom");
        loginPasswordField.setOnAction(e -> handleLogin());

        loginErrorLabel = new Label();
        loginErrorLabel.getStyleClass().add("label-error");
        loginErrorLabel.setWrapText(true);

        Button submitBtn = new Button("Sign In");
        submitBtn.getStyleClass().add("btn-accent");
        submitBtn.setMaxWidth(Double.MAX_VALUE);
        submitBtn.setOnAction(e -> handleLogin());

        box.getChildren().addAll(emailLabel, loginEmailField, passLabel, loginPasswordField, loginErrorLabel, submitBtn);
        return box;
    }

    private VBox createRegisterForm() {
        VBox box = new VBox(10);
        box.setAlignment(Pos.CENTER_LEFT);

        Label nameLabel = new Label("Full Name");
        nameLabel.getStyleClass().add("field-label");
        regNameField = new TextField();
        regNameField.setPromptText("e.g. Rahul Sharma");
        regNameField.getStyleClass().add("text-input-custom");

        Label emailLabel = new Label("Email");
        emailLabel.getStyleClass().add("field-label");
        regEmailField = new TextField();
        regEmailField.setPromptText("rahul@example.com");
        regEmailField.getStyleClass().add("text-input-custom");

        Label passLabel = new Label("Password");
        passLabel.getStyleClass().add("field-label");
        regPasswordField = new PasswordField();
        regPasswordField.setPromptText("Minimum 6 characters");
        regPasswordField.getStyleClass().add("text-input-custom");
        regPasswordField.setOnAction(e -> handleRegister());

        regErrorLabel = new Label();
        regErrorLabel.getStyleClass().add("label-error");
        regErrorLabel.setWrapText(true);

        regSuccessLabel = new Label();
        regSuccessLabel.getStyleClass().add("label-success");
        regSuccessLabel.setWrapText(true);

        Button submitBtn = new Button("Create Account");
        submitBtn.getStyleClass().add("btn-primary");
        submitBtn.setMaxWidth(Double.MAX_VALUE);
        submitBtn.setOnAction(e -> handleRegister());

        box.getChildren().addAll(
                nameLabel, regNameField,
                emailLabel, regEmailField,
                passLabel, regPasswordField,
                regErrorLabel, regSuccessLabel,
                submitBtn
        );
        return box;
    }

    private VBox createDemoAccountsBox() {
        VBox box = new VBox(8);

        Separator sep = new Separator();
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);

        Label hintLabel = new Label("Demo accounts:");
        hintLabel.setStyle("-fx-font-size: 12; -fx-text-fill: #64748B;");

        Button fillCustomerBtn = new Button("Customer");
        fillCustomerBtn.getStyleClass().add("btn-link");
        fillCustomerBtn.setOnAction(e -> {
            switchTab(true);
            loginEmailField.setText("demo@example.com");
            loginPasswordField.setText("demo123");
            loginErrorLabel.setText("");
        });

        Label dot = new Label("·");
        dot.setStyle("-fx-text-fill: #CBD5E1;");

        Button fillAdminBtn = new Button("Administrator");
        fillAdminBtn.getStyleClass().add("btn-link");
        fillAdminBtn.setOnAction(e -> {
            switchTab(true);
            loginEmailField.setText("admin@aeroreserve.com");
            loginPasswordField.setText("admin123");
            loginErrorLabel.setText("");
        });

        row.getChildren().addAll(hintLabel, fillCustomerBtn, dot, fillAdminBtn);
        box.getChildren().addAll(sep, row);
        return box;
    }

    private void handleLogin() {
        loginErrorLabel.setText("");
        String email = loginEmailField.getText();
        String pass = loginPasswordField.getText();

        try {
            User user = AeroReserveApp.authService.login(email, pass);
            AeroReserveApp.onLoginSuccess(user);
        } catch (InvalidInputException ex) {
            loginErrorLabel.setText(ex.getMessage());
        } catch (Exception ex) {
            loginErrorLabel.setText("Login failed: " + ex.getMessage());
        }
    }

    private void handleRegister() {
        regErrorLabel.setText("");
        regSuccessLabel.setText("");

        String name = regNameField.getText();
        String email = regEmailField.getText();
        String pass = regPasswordField.getText();

        try {
            User newUser = AeroReserveApp.authService.register(name, email, pass);
            regSuccessLabel.setText("Account created. Signing in...");
            AeroReserveApp.onLoginSuccess(newUser);
        } catch (InvalidInputException | UserAlreadyExistsException ex) {
            regErrorLabel.setText(ex.getMessage());
        } catch (Exception ex) {
            regErrorLabel.setText("Registration error: " + ex.getMessage());
        }
    }

    public Parent getView() {
        return root;
    }
}
