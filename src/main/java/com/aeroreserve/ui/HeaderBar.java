package com.aeroreserve.ui;

import com.aeroreserve.model.User;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

/**
 * HeaderBar represents the persistent top navigation bar displayed once logged in.
 */
public class HeaderBar {

    private HBox bar;

    private Button searchNavBtn;
    private Button myBookingsBtn;
    private Button adminDashBtn;
    private Button customerViewBtn;

    public HeaderBar(User user) {
        createUI(user);
    }

    private void createUI(User user) {
        bar = new HBox(24);
        bar.getStyleClass().add("app-header");
        bar.setAlignment(Pos.CENTER_LEFT);

        // Brand mark + wordmark
        HBox brandBox = new HBox(10);
        brandBox.setAlignment(Pos.CENTER_LEFT);
        brandBox.setStyle("-fx-cursor: hand;");

        StackPane logoMark = new StackPane(Icons.create(Icons.PLANE_RIGHT, 16, "#FFFFFF"));
        logoMark.setMinSize(30, 30);
        logoMark.setMaxSize(30, 30);
        logoMark.setStyle("-fx-background-color: #EA580C; -fx-background-radius: 7;");

        Label logoLabel = new Label("AeroReserve");
        logoLabel.getStyleClass().add("header-logo-text");

        brandBox.getChildren().addAll(logoMark, logoLabel);
        brandBox.setOnMouseClicked(e -> {
            if ("ADMIN".equals(user.getRole())) {
                setActiveTab("ADMIN");
                AeroReserveApp.showScreen(new AdminScreen().getView());
            } else {
                setActiveTab("SEARCH");
                AeroReserveApp.showScreen(new SearchScreen().getView());
            }
        });

        // Navigation links
        HBox navBox = new HBox(4);
        navBox.setAlignment(Pos.CENTER_LEFT);
        if ("CUSTOMER".equals(user.getRole())) {
            searchNavBtn = new Button("Search Flights");
            searchNavBtn.getStyleClass().addAll("header-nav-btn", "header-nav-btn-active");
            searchNavBtn.setOnAction(e -> {
                setActiveTab("SEARCH");
                AeroReserveApp.showScreen(new SearchScreen().getView());
            });

            myBookingsBtn = new Button("My Bookings");
            myBookingsBtn.getStyleClass().add("header-nav-btn");
            myBookingsBtn.setOnAction(e -> {
                setActiveTab("BOOKINGS");
                AeroReserveApp.showScreen(new MyBookingsScreen().getView());
            });

            navBox.getChildren().addAll(searchNavBtn, myBookingsBtn);
        } else if ("ADMIN".equals(user.getRole())) {
            adminDashBtn = new Button("Operations");
            adminDashBtn.getStyleClass().addAll("header-nav-btn", "header-nav-btn-active");
            adminDashBtn.setOnAction(e -> {
                setActiveTab("ADMIN");
                AeroReserveApp.showScreen(new AdminScreen().getView());
            });

            customerViewBtn = new Button("Book as Customer");
            customerViewBtn.getStyleClass().add("header-nav-btn");
            customerViewBtn.setOnAction(e -> {
                setActiveTab("CUSTOMER_VIEW");
                AeroReserveApp.showScreen(new SearchScreen().getView());
            });

            navBox.getChildren().addAll(adminDashBtn, customerViewBtn);
        }

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // User chip with initial avatar
        HBox userChip = new HBox(9);
        userChip.setAlignment(Pos.CENTER);

        String initials = extractInitials(user.getName());
        StackPane avatar = new StackPane();
        avatar.setMinSize(28, 28);
        avatar.setMaxSize(28, 28);
        avatar.setStyle("-fx-background-color: #1E293B; -fx-border-color: #334155; -fx-border-width: 1; -fx-border-radius: 14; -fx-background-radius: 14;");
        Label initLbl = new Label(initials);
        initLbl.setStyle("-fx-text-fill: #E2E8F0; -fx-font-size: 11; -fx-font-weight: bold;");
        avatar.getChildren().add(initLbl);

        Label userNameLabel = new Label(user.getName());
        userNameLabel.setStyle("-fx-text-fill: #F8FAFC; -fx-font-size: 13; -fx-font-weight: bold;");

        if ("ADMIN".equals(user.getRole())) {
            Label roleBadge = new Label("ADMIN");
            roleBadge.setStyle("-fx-background-color: rgba(234, 88, 12, 0.20); -fx-text-fill: #FB923C; " +
                    "-fx-border-color: rgba(234, 88, 12, 0.45); -fx-border-width: 1; -fx-border-radius: 4; " +
                    "-fx-background-radius: 4; -fx-font-size: 9; -fx-font-weight: bold; -fx-padding: 2 6;");
            userChip.getChildren().addAll(avatar, userNameLabel, roleBadge);
        } else {
            userChip.getChildren().addAll(avatar, userNameLabel);
        }

        Button logoutBtn = new Button("Sign Out");
        logoutBtn.getStyleClass().add("btn-outline-white");
        logoutBtn.setOnAction(e -> AeroReserveApp.showLoginScreen());

        bar.getChildren().addAll(brandBox, navBox, spacer, userChip, logoutBtn);
    }

    private String extractInitials(String name) {
        if (name == null || name.trim().isEmpty()) return "U";
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) return parts[0].substring(0, 1).toUpperCase();
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
    }

    public void setActiveTab(String tab) {
        if (searchNavBtn != null) searchNavBtn.getStyleClass().remove("header-nav-btn-active");
        if (myBookingsBtn != null) myBookingsBtn.getStyleClass().remove("header-nav-btn-active");
        if (adminDashBtn != null) adminDashBtn.getStyleClass().remove("header-nav-btn-active");
        if (customerViewBtn != null) customerViewBtn.getStyleClass().remove("header-nav-btn-active");

        if ("SEARCH".equals(tab) && searchNavBtn != null) {
            searchNavBtn.getStyleClass().add("header-nav-btn-active");
        } else if ("BOOKINGS".equals(tab) && myBookingsBtn != null) {
            myBookingsBtn.getStyleClass().add("header-nav-btn-active");
        } else if ("ADMIN".equals(tab) && adminDashBtn != null) {
            adminDashBtn.getStyleClass().add("header-nav-btn-active");
        } else if ("CUSTOMER_VIEW".equals(tab) && customerViewBtn != null) {
            customerViewBtn.getStyleClass().add("header-nav-btn-active");
        }
    }

    public HBox getView() {
        return bar;
    }
}
