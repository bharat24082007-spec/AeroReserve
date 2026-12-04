package com.aeroreserve.ui;

import com.aeroreserve.exception.InvalidInputException;
import com.aeroreserve.model.Booking;
import com.aeroreserve.model.Booking.BookingStatus;
import com.aeroreserve.model.Flight;
import com.aeroreserve.model.Seat;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * AdminScreen provides fleet operations, KPIs, and system-wide booking management.
 */
public class AdminScreen {

    private ScrollPane scrollPane;
    private VBox mainContentArea;

    private Button tabOverviewBtn;
    private Button tabFlightsBtn;
    private Button tabBookingsBtn;

    private VBox addFlightFormCard;
    private TextField flightNoField;
    private ComboBox<String> airlineCombo;
    private ComboBox<String> fromCombo;
    private ComboBox<String> toCombo;
    private DatePicker flightDatePicker;
    private TextField depTimeField;
    private TextField arrTimeField;
    private TextField priceField;
    private Label formErrorLabel;
    private VBox flightsContainer;
    private TextField flightSearchField;

    private VBox allBookingsContainer;
    private TextField bookingSearchField;
    private ComboBox<String> adminStatusFilter;

    public AdminScreen() {
        if (AeroReserveApp.headerBar != null) {
            AeroReserveApp.headerBar.setActiveTab("ADMIN");
        }
        createUI();
    }

    private void createUI() {
        VBox root = new VBox(0);
        root.setAlignment(Pos.TOP_CENTER);

        // Top Banner (properly styled dark slate)
        VBox banner = new VBox(6);
        banner.getStyleClass().add("hero-banner");
        banner.setAlignment(Pos.CENTER_LEFT);

        HBox bannerTitleRow = new HBox(12);
        bannerTitleRow.setAlignment(Pos.CENTER_LEFT);

        Label titleLabel = new Label("Operations Console");
        titleLabel.setStyle("-fx-font-size: 24; -fx-font-weight: bold; -fx-text-fill: #FFFFFF;");

        Label adminPill = new Label("ADMIN");
        adminPill.setStyle("-fx-background-color: rgba(234, 88, 12, 0.22); -fx-text-fill: #FB923C; " +
                "-fx-border-color: rgba(234, 88, 12, 0.45); -fx-border-width: 1; " +
                "-fx-font-size: 10; -fx-font-weight: bold; -fx-padding: 3 9; -fx-background-radius: 5; -fx-border-radius: 5;");

        bannerTitleRow.getChildren().addAll(titleLabel, adminPill);

        Label subLabel = new Label("Fleet schedules, capacity utilization, and passenger reservation ledger");
        subLabel.setStyle("-fx-font-size: 13; -fx-text-fill: #94A3B8;");

        banner.getChildren().addAll(bannerTitleRow, subLabel);

        // Sub-navigation Tabs
        HBox tabContainer = new HBox(8);
        tabContainer.getStyleClass().add("admin-tabs-container");
        tabContainer.setAlignment(Pos.CENTER_LEFT);

        tabOverviewBtn = new Button("Overview");
        tabOverviewBtn.setGraphic(Icons.create(Icons.CHART, 14, "#0F172A"));
        tabOverviewBtn.setGraphicTextGap(7);
        tabOverviewBtn.getStyleClass().addAll("admin-tab", "admin-tab-active");
        tabOverviewBtn.setOnAction(e -> switchTab("OVERVIEW"));

        tabFlightsBtn = new Button("Flight Fleet");
        tabFlightsBtn.setGraphic(Icons.create(Icons.PLANE, 14, "#64748B"));
        tabFlightsBtn.setGraphicTextGap(7);
        tabFlightsBtn.getStyleClass().add("admin-tab");
        tabFlightsBtn.setOnAction(e -> switchTab("FLIGHTS"));

        tabBookingsBtn = new Button("All Bookings");
        tabBookingsBtn.setGraphic(Icons.create(Icons.TICKET, 14, "#64748B"));
        tabBookingsBtn.setGraphicTextGap(7);
        tabBookingsBtn.getStyleClass().add("admin-tab");
        tabBookingsBtn.setOnAction(e -> switchTab("BOOKINGS"));

        tabContainer.getChildren().addAll(tabOverviewBtn, tabFlightsBtn, tabBookingsBtn);

        mainContentArea = new VBox(22);
        mainContentArea.setPadding(new Insets(26, 40, 48, 40));
        mainContentArea.setMaxWidth(1120);
        mainContentArea.setAlignment(Pos.TOP_CENTER);

        renderOverviewTab();

        root.getChildren().addAll(banner, tabContainer, mainContentArea);

        scrollPane = new ScrollPane(root);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("scroll-transparent");
    }

    private void switchTab(String tab) {
        tabOverviewBtn.getStyleClass().remove("admin-tab-active");
        tabFlightsBtn.getStyleClass().remove("admin-tab-active");
        tabBookingsBtn.getStyleClass().remove("admin-tab-active");

        tabOverviewBtn.setGraphic(Icons.create(Icons.CHART, 14, "OVERVIEW".equals(tab) ? "#0F172A" : "#64748B"));
        tabFlightsBtn.setGraphic(Icons.create(Icons.PLANE, 14, "FLIGHTS".equals(tab) ? "#0F172A" : "#64748B"));
        tabBookingsBtn.setGraphic(Icons.create(Icons.TICKET, 14, "BOOKINGS".equals(tab) ? "#0F172A" : "#64748B"));

        mainContentArea.getChildren().clear();

        switch (tab) {
            case "OVERVIEW" -> {
                tabOverviewBtn.getStyleClass().add("admin-tab-active");
                renderOverviewTab();
            }
            case "FLIGHTS" -> {
                tabFlightsBtn.getStyleClass().add("admin-tab-active");
                renderFlightsTab();
            }
            case "BOOKINGS" -> {
                tabBookingsBtn.getStyleClass().add("admin-tab-active");
                renderBookingsTab();
            }
        }
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // TAB 1: OVERVIEW
    // ─────────────────────────────────────────────────────────────────────────────

    private void renderOverviewTab() {
        ArrayList<Flight> allFlights = AeroReserveApp.flightService.getAllFlights();
        ArrayList<Booking> allBookings = AeroReserveApp.bookingService.getAllBookings();

        double totalRevenue = 0;
        int confirmedBookings = 0;
        int totalSeats = 0;
        int availableSeats = 0;

        for (Booking b : allBookings) {
            if (b.getStatus() == BookingStatus.CONFIRMED) {
                totalRevenue += b.getTotalFare();
                confirmedBookings++;
            }
        }

        Map<String, Integer> carrierCounts = new LinkedHashMap<>();
        for (Flight f : allFlights) {
            totalSeats += f.getSeats().size();
            availableSeats += f.getAvailableSeatCount();
            carrierCounts.merge(f.getAirline(), 1, Integer::sum);
        }

        int bookedSeats = totalSeats - availableSeats;
        double loadFactor = totalSeats > 0 ? (double) bookedSeats / totalSeats : 0.0;

        // KPI Row
        HBox statsGrid = new HBox(16);
        statsGrid.setAlignment(Pos.CENTER);
        statsGrid.setMaxWidth(1040);

        statsGrid.getChildren().addAll(
            createStatCard(Icons.PLANE, "Scheduled Flights", String.valueOf(allFlights.size()), "Active domestic sectors"),
            createStatCard(Icons.TICKET, "Confirmed Bookings", String.valueOf(confirmedBookings), allBookings.size() + " total records"),
            createStatCard(Icons.RUPEE, "Confirmed Revenue", "₹" + String.format("%,.0f", totalRevenue), "Gross ticket sales"),
            createStatCard(Icons.SEAT, "Available Seats", String.format("%,d", availableSeats), "of " + String.format("%,d", totalSeats) + " total seats")
        );

        // Two-column operational breakdown
        HBox detailsRow = new HBox(18);
        detailsRow.setMaxWidth(1040);

        // Left: Fleet Capacity & Carrier Distribution
        VBox fleetSummaryCard = new VBox(14);
        fleetSummaryCard.getStyleClass().add("card");
        HBox.setHgrow(fleetSummaryCard, Priority.ALWAYS);

        Label fleetTitle = new Label("Fleet & Capacity");
        fleetTitle.getStyleClass().add("card-title");

        HBox loadHeader = new HBox();
        Label loadLbl = new Label("System Load Factor");
        loadLbl.getStyleClass().add("field-label");
        Region lSp = new Region();
        HBox.setHgrow(lSp, Priority.ALWAYS);
        Label loadPct = new Label(String.format("%.1f%% (%d / %d booked)", loadFactor * 100, bookedSeats, totalSeats));
        loadPct.setStyle("-fx-font-size: 12; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        loadHeader.getChildren().addAll(loadLbl, lSp, loadPct);

        ProgressBar loadBar = new ProgressBar(loadFactor);
        loadBar.setMaxWidth(Double.MAX_VALUE);
        loadBar.setPrefHeight(10);
        loadBar.setStyle("-fx-accent: #EA580C;");

        VBox carrierBox = new VBox(8);
        Label carrierTitle = new Label("Flights by Carrier");
        carrierTitle.getStyleClass().add("field-label");
        carrierBox.getChildren().add(carrierTitle);

        for (var entry : carrierCounts.entrySet()) {
            HBox row = new HBox(10);
            row.setAlignment(Pos.CENTER_LEFT);
            Label badge = UiComponents.createAirlineBadge(entry.getKey());
            Region sp = new Region();
            HBox.setHgrow(sp, Priority.ALWAYS);
            Label cnt = new Label(entry.getValue() + (entry.getValue() == 1 ? " flight" : " flights"));
            cnt.setStyle("-fx-font-size: 12; -fx-font-weight: bold; -fx-text-fill: #334155;");
            row.getChildren().addAll(badge, sp, cnt);
            carrierBox.getChildren().add(row);
        }

        Button manageFlightsBtn = new Button("Manage Fleet");
        manageFlightsBtn.getStyleClass().add("btn-primary");
        manageFlightsBtn.setOnAction(e -> switchTab("FLIGHTS"));

        fleetSummaryCard.getChildren().addAll(fleetTitle, loadHeader, loadBar, new Separator(), carrierBox, manageFlightsBtn);

        // Right: Recent Bookings Activity
        VBox recentCard = new VBox(14);
        recentCard.getStyleClass().add("card");
        HBox.setHgrow(recentCard, Priority.ALWAYS);

        HBox recHeader = new HBox();
        recHeader.setAlignment(Pos.CENTER_LEFT);
        Label recTitle = new Label("Recent Reservations");
        recTitle.getStyleClass().add("card-title");
        Region rSp = new Region();
        HBox.setHgrow(rSp, Priority.ALWAYS);
        Button viewAllBtn = new Button("View all");
        viewAllBtn.getStyleClass().add("btn-link");
        viewAllBtn.setOnAction(e -> switchTab("BOOKINGS"));
        recHeader.getChildren().addAll(recTitle, rSp, viewAllBtn);

        recentCard.getChildren().add(recHeader);

        if (allBookings.isEmpty()) {
            Label empty = new Label("No reservations recorded yet.");
            empty.getStyleClass().add("text-secondary");
            recentCard.getChildren().add(empty);
        } else {
            int limit = Math.min(5, allBookings.size());
            for (int i = allBookings.size() - 1; i >= allBookings.size() - limit; i--) {
                Booking b = allBookings.get(i);
                HBox row = new HBox(10);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setStyle("-fx-background-color: #F8FAFC; -fx-padding: 8 12; -fx-background-radius: 6; " +
                        "-fx-border-color: #E2E8F0; -fx-border-width: 1; -fx-border-radius: 6;");

                Label pnr = new Label(b.getBookingRef());
                pnr.setStyle("-fx-font-family: 'Consolas', monospace; -fx-font-weight: bold; -fx-font-size: 11; -fx-text-fill: #0F172A;");

                Label route = new Label(b.getFlight().getFrom() + " → " + b.getFlight().getTo());
                route.setStyle("-fx-font-size: 12; -fx-font-weight: bold; -fx-text-fill: #334155;");

                Region sp = new Region();
                HBox.setHgrow(sp, Priority.ALWAYS);

                Label status = new Label(b.getStatus().name());
                status.getStyleClass().add(b.getStatus() == BookingStatus.CONFIRMED ? "chip-confirmed" : "chip-cancelled");

                Label fare = new Label("₹" + String.format("%,.0f", b.getTotalFare()));
                fare.setStyle("-fx-font-size: 12; -fx-font-weight: bold; -fx-text-fill: #0F172A;");

                row.getChildren().addAll(pnr, route, sp, status, fare);
                recentCard.getChildren().add(row);
            }
        }

        detailsRow.getChildren().addAll(fleetSummaryCard, recentCard);
        mainContentArea.getChildren().addAll(statsGrid, detailsRow);
    }

    private VBox createStatCard(String iconPath, String label, String value, String subtext) {
        VBox card = new VBox(8);
        card.getStyleClass().add("stat-card");
        card.setPrefWidth(240);
        card.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(card, Priority.ALWAYS);

        HBox top = new HBox(10);
        top.setAlignment(Pos.CENTER_LEFT);

        StackPane iconBox = new StackPane(Icons.create(iconPath, 17, "#0F172A"));
        iconBox.getStyleClass().add("stat-icon-badge");

        Label labelLbl = new Label(label);
        labelLbl.getStyleClass().add("stat-label");

        top.getChildren().addAll(iconBox, labelLbl);

        Label valLbl = new Label(value);
        valLbl.getStyleClass().add("stat-value");

        Label subLbl = new Label(subtext);
        subLbl.getStyleClass().add("stat-subtext");

        card.getChildren().addAll(top, valLbl, subLbl);
        return card;
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // TAB 2: FLIGHT FLEET MANAGEMENT
    // ─────────────────────────────────────────────────────────────────────────────

    private void renderFlightsTab() {
        VBox flightsBox = new VBox(16);
        flightsBox.setMaxWidth(1040);
        flightsBox.setAlignment(Pos.TOP_CENTER);

        HBox toolbar = new HBox(12);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.getStyleClass().add("card-sm");

        toolbar.getChildren().add(Icons.create(Icons.SEARCH, 15, "#64748B"));

        flightSearchField = new TextField();
        flightSearchField.setPromptText("Search by flight number (6E-2134), carrier, or airport code...");
        flightSearchField.getStyleClass().add("text-input-custom");
        HBox.setHgrow(flightSearchField, Priority.ALWAYS);
        flightSearchField.textProperty().addListener((obs, oldVal, newVal) -> refreshFlightList());

        Button toggleAddFlightBtn = new Button("Schedule Flight");
        toggleAddFlightBtn.setGraphic(Icons.create(Icons.PLUS, 14, "#FFFFFF"));
        toggleAddFlightBtn.setGraphicTextGap(6);
        toggleAddFlightBtn.getStyleClass().add("btn-accent");
        toggleAddFlightBtn.setOnAction(e -> {
            boolean isVisible = addFlightFormCard.isVisible();
            addFlightFormCard.setVisible(!isVisible);
            addFlightFormCard.setManaged(!isVisible);
        });

        toolbar.getChildren().addAll(flightSearchField, toggleAddFlightBtn);

        addFlightFormCard = buildAddFlightForm();
        addFlightFormCard.setVisible(false);
        addFlightFormCard.setManaged(false);

        flightsContainer = new VBox(10);
        flightsContainer.setAlignment(Pos.TOP_CENTER);

        refreshFlightList();

        flightsBox.getChildren().addAll(toolbar, addFlightFormCard, flightsContainer);
        mainContentArea.getChildren().add(flightsBox);
    }

    private VBox buildAddFlightForm() {
        VBox form = new VBox(14);
        form.getStyleClass().add("card");
        form.setMaxWidth(1040);

        Label formTitle = new Label("Schedule New Domestic Flight");
        formTitle.getStyleClass().add("card-title");

        formErrorLabel = new Label();
        formErrorLabel.getStyleClass().add("label-error");
        formErrorLabel.setVisible(false);
        formErrorLabel.setManaged(false);

        HBox row1 = new HBox(14);
        row1.setAlignment(Pos.CENTER_LEFT);

        VBox fnBox = new VBox(4);
        Label fnLbl = new Label("Flight Number");
        fnLbl.getStyleClass().add("field-label");
        flightNoField = new TextField();
        flightNoField.setPromptText("e.g. 6E-9099");
        flightNoField.getStyleClass().add("text-input-custom");
        fnBox.getChildren().addAll(fnLbl, flightNoField);
        HBox.setHgrow(fnBox, Priority.ALWAYS);

        VBox alBox = new VBox(4);
        Label alLbl = new Label("Airline");
        alLbl.getStyleClass().add("field-label");
        airlineCombo = new ComboBox<>();
        airlineCombo.getItems().addAll("IndiGo", "Air India", "SpiceJet", "Vistara", "Akasa Air");
        airlineCombo.setValue("IndiGo");
        airlineCombo.getStyleClass().add("combo-custom");
        airlineCombo.setMaxWidth(Double.MAX_VALUE);
        alBox.getChildren().addAll(alLbl, airlineCombo);
        HBox.setHgrow(alBox, Priority.ALWAYS);

        VBox fareBox = new VBox(4);
        Label fareLbl = new Label("Base Fare (INR)");
        fareLbl.getStyleClass().add("field-label");
        priceField = new TextField();
        priceField.setPromptText("e.g. 4500");
        priceField.getStyleClass().add("text-input-custom");
        fareBox.getChildren().addAll(fareLbl, priceField);
        HBox.setHgrow(fareBox, Priority.ALWAYS);

        row1.getChildren().addAll(fnBox, alBox, fareBox);

        HBox row2 = new HBox(14);
        row2.setAlignment(Pos.CENTER_LEFT);

        VBox fromBox = new VBox(4);
        Label fromLbl = new Label("Origin");
        fromLbl.getStyleClass().add("field-label");
        fromCombo = new ComboBox<>();
        fromCombo.getItems().addAll("HYD", "BOM", "DEL", "BLR", "MAA", "CCU");
        fromCombo.setValue("HYD");
        fromCombo.getStyleClass().add("combo-custom");
        fromCombo.setMaxWidth(Double.MAX_VALUE);
        fromBox.getChildren().addAll(fromLbl, fromCombo);
        HBox.setHgrow(fromBox, Priority.ALWAYS);

        VBox toBox = new VBox(4);
        Label toLbl = new Label("Destination");
        toLbl.getStyleClass().add("field-label");
        toCombo = new ComboBox<>();
        toCombo.getItems().addAll("BOM", "DEL", "BLR", "MAA", "CCU", "HYD");
        toCombo.setValue("BOM");
        toCombo.getStyleClass().add("combo-custom");
        toCombo.setMaxWidth(Double.MAX_VALUE);
        toBox.getChildren().addAll(toLbl, toCombo);
        HBox.setHgrow(toBox, Priority.ALWAYS);

        VBox dateBox = new VBox(4);
        Label dateLbl = new Label("Departure Date");
        dateLbl.getStyleClass().add("field-label");
        flightDatePicker = new DatePicker(LocalDate.now().plusDays(1));
        flightDatePicker.getStyleClass().add("date-picker-custom");
        flightDatePicker.setMaxWidth(Double.MAX_VALUE);
        dateBox.getChildren().addAll(dateLbl, flightDatePicker);
        HBox.setHgrow(dateBox, Priority.ALWAYS);

        row2.getChildren().addAll(fromBox, toBox, dateBox);

        HBox row3 = new HBox(14);
        row3.setAlignment(Pos.BOTTOM_LEFT);

        VBox depBox = new VBox(4);
        Label depLbl = new Label("Departure (HH:MM)");
        depLbl.getStyleClass().add("field-label");
        depTimeField = new TextField();
        depTimeField.setPromptText("08:30");
        depTimeField.getStyleClass().add("text-input-custom");
        depBox.getChildren().addAll(depLbl, depTimeField);

        VBox arrBox = new VBox(4);
        Label arrLbl = new Label("Arrival (HH:MM)");
        arrLbl.getStyleClass().add("field-label");
        arrTimeField = new TextField();
        arrTimeField.setPromptText("10:45");
        arrTimeField.getStyleClass().add("text-input-custom");
        arrBox.getChildren().addAll(arrLbl, arrTimeField);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button cancelBtn = new Button("Cancel");
        cancelBtn.getStyleClass().add("btn-outline");
        cancelBtn.setOnAction(e -> {
            addFlightFormCard.setVisible(false);
            addFlightFormCard.setManaged(false);
        });

        Button saveBtn = new Button("Save Flight");
        saveBtn.getStyleClass().add("btn-accent");
        saveBtn.setOnAction(e -> handleAddFlight());

        row3.getChildren().addAll(depBox, arrBox, spacer, cancelBtn, saveBtn);

        form.getChildren().addAll(formTitle, formErrorLabel, row1, row2, row3);
        return form;
    }

    private void handleAddFlight() {
        formErrorLabel.setVisible(false);
        formErrorLabel.setManaged(false);

        String fn = flightNoField.getText() == null ? "" : flightNoField.getText().trim();
        String al = airlineCombo.getValue();
        String from = fromCombo.getValue();
        String to = toCombo.getValue();
        LocalDate d = flightDatePicker.getValue();
        String dt = depTimeField.getText() == null ? "" : depTimeField.getText().trim();
        String at = arrTimeField.getText() == null ? "" : arrTimeField.getText().trim();
        String pStr = priceField.getText() == null ? "" : priceField.getText().trim();

        if (fn.isEmpty() || dt.isEmpty() || at.isEmpty() || pStr.isEmpty() || d == null) {
            showFormError("Fill in all required flight fields.");
            return;
        }
        if (from.equalsIgnoreCase(to)) {
            showFormError("Origin and destination cannot be the same.");
            return;
        }

        double fare;
        try {
            fare = Double.parseDouble(pStr);
            if (fare <= 0) {
                showFormError("Base fare must be positive.");
                return;
            }
        } catch (NumberFormatException e) {
            showFormError("Enter a valid numeric base fare.");
            return;
        }

        try {
            Flight newFlight = new Flight(fn, al, from, to, d.toString(), dt, at, fare);
            AeroReserveApp.flightService.addFlight(newFlight);

            flightNoField.clear();
            depTimeField.clear();
            arrTimeField.clear();
            priceField.clear();

            addFlightFormCard.setVisible(false);
            addFlightFormCard.setManaged(false);

            refreshFlightList();
        } catch (InvalidInputException ex) {
            showFormError(ex.getMessage());
        } catch (Exception ex) {
            showFormError("Error scheduling flight: " + ex.getMessage());
        }
    }

    private void showFormError(String msg) {
        formErrorLabel.setText(msg);
        formErrorLabel.setVisible(true);
        formErrorLabel.setManaged(true);
    }

    private void refreshFlightList() {
        flightsContainer.getChildren().clear();

        ArrayList<Flight> allFlights = AeroReserveApp.flightService.getAllFlights();
        String query = flightSearchField == null || flightSearchField.getText() == null
                ? "" : flightSearchField.getText().trim().toLowerCase();

        ArrayList<Flight> filtered = new ArrayList<>();
        for (Flight f : allFlights) {
            if (!query.isEmpty()) {
                boolean match = f.getFlightNo().toLowerCase().contains(query)
                        || f.getAirline().toLowerCase().contains(query)
                        || f.getFrom().toLowerCase().contains(query)
                        || f.getTo().toLowerCase().contains(query);
                if (!match) continue;
            }
            filtered.add(f);
        }

        if (filtered.isEmpty()) {
            VBox empty = new VBox(10);
            empty.getStyleClass().add("card");
            empty.setAlignment(Pos.CENTER);
            empty.setPadding(new Insets(32));
            Label msg = new Label("No flights matching \"" + query + "\"");
            msg.getStyleClass().add("text-secondary");
            empty.getChildren().add(msg);
            flightsContainer.getChildren().add(empty);
            return;
        }

        for (Flight f : filtered) {
            flightsContainer.getChildren().add(buildFlightRowCard(f));
        }
    }

    private VBox buildFlightRowCard(Flight flight) {
        VBox card = new VBox(0);
        card.getStyleClass().add("card-sm");

        HBox mainRow = new HBox(20);
        mainRow.setAlignment(Pos.CENTER_LEFT);

        VBox fnBox = new VBox(4);
        fnBox.setPrefWidth(135);
        Label alBadge = UiComponents.createAirlineBadge(flight.getAirline());
        Label fnLbl = new Label(flight.getFlightNo());
        fnLbl.setStyle("-fx-font-size: 13; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        fnBox.getChildren().addAll(alBadge, fnLbl);

        VBox routeBox = new VBox(3);
        routeBox.setPrefWidth(210);
        Label routeLbl = new Label(flight.getFrom() + " → " + flight.getTo());
        routeLbl.setStyle("-fx-font-size: 15; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        Label timingLbl = new Label(flight.getDepartureTime() + " – " + flight.getArrivalTime() + "  ·  " + flight.getDurationString());
        timingLbl.setStyle("-fx-font-size: 12; -fx-text-fill: #64748B;");
        routeBox.getChildren().addAll(routeLbl, timingLbl);

        VBox dateBox = new VBox(2);
        dateBox.setPrefWidth(120);
        Label dateTitle = new Label("DATE");
        dateTitle.getStyleClass().add("micro-label");
        Label dateVal = new Label(flight.getDate());
        dateVal.setStyle("-fx-font-size: 13; -fx-font-weight: bold; -fx-text-fill: #334155;");
        dateBox.getChildren().addAll(dateTitle, dateVal);

        VBox seatBox = new VBox(2);
        seatBox.setPrefWidth(135);
        Label seatTitle = new Label("CAPACITY");
        seatTitle.getStyleClass().add("micro-label");
        Label seatVal = new Label(flight.getAvailableSeatCount() + " / " + flight.getSeats().size() + " free");
        seatVal.setStyle("-fx-font-size: 13; -fx-font-weight: bold; -fx-text-fill: " +
                (flight.getAvailableSeatCount() < 20 ? "#DC2626" : "#059669") + ";");
        seatBox.getChildren().addAll(seatTitle, seatVal);

        VBox fareBox = new VBox(2);
        fareBox.setPrefWidth(100);
        Label fareTitle = new Label("BASE FARE");
        fareTitle.getStyleClass().add("micro-label");
        Label fareVal = new Label("₹" + String.format("%,.0f", flight.getPrice()));
        fareVal.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        fareBox.getChildren().addAll(fareTitle, fareVal);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button removeBtn = new Button("Remove");
        removeBtn.getStyleClass().add("btn-danger");
        removeBtn.setOnAction(e -> handleRemoveFlight(flight));

        mainRow.getChildren().addAll(fnBox, routeBox, dateBox, seatBox, fareBox, spacer, removeBtn);
        card.getChildren().add(mainRow);
        return card;
    }

    private void handleRemoveFlight(Flight flight) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Remove Flight");
        confirm.setHeaderText("Remove Flight " + flight.getFlightNo() + "?");
        confirm.setContentText(
            flight.getFlightNo() + " (" + flight.getFrom() + " → " + flight.getTo() + ") on " + flight.getDate() +
            "\nThis action cannot be undone."
        );

        confirm.showAndWait().ifPresent(res -> {
            if (res == ButtonType.OK) {
                try {
                    AeroReserveApp.flightService.removeFlight(flight.getFlightNo());
                    refreshFlightList();
                } catch (Exception ex) {
                    Alert err = new Alert(Alert.AlertType.ERROR);
                    err.setTitle("Error");
                    err.setContentText(ex.getMessage());
                    err.showAndWait();
                }
            }
        });
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // TAB 3: ALL BOOKINGS
    // ─────────────────────────────────────────────────────────────────────────────

    private void renderBookingsTab() {
        VBox bookingsBox = new VBox(16);
        bookingsBox.setMaxWidth(1040);
        bookingsBox.setAlignment(Pos.TOP_CENTER);

        HBox toolbar = new HBox(12);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.getStyleClass().add("card-sm");

        toolbar.getChildren().add(Icons.create(Icons.SEARCH, 15, "#64748B"));

        bookingSearchField = new TextField();
        bookingSearchField.setPromptText("Search by PNR (ARB-00001), customer email, or flight...");
        bookingSearchField.getStyleClass().add("text-input-custom");
        HBox.setHgrow(bookingSearchField, Priority.ALWAYS);
        bookingSearchField.textProperty().addListener((obs, oldVal, newVal) -> refreshAllBookingsList());

        adminStatusFilter = new ComboBox<>();
        adminStatusFilter.getItems().addAll("All Statuses", "Confirmed", "Cancelled");
        adminStatusFilter.setValue("All Statuses");
        adminStatusFilter.getStyleClass().add("combo-custom");
        adminStatusFilter.setPrefWidth(155);
        adminStatusFilter.setOnAction(e -> refreshAllBookingsList());

        toolbar.getChildren().addAll(bookingSearchField, adminStatusFilter);

        allBookingsContainer = new VBox(12);
        allBookingsContainer.setAlignment(Pos.TOP_CENTER);

        refreshAllBookingsList();

        bookingsBox.getChildren().addAll(toolbar, allBookingsContainer);
        mainContentArea.getChildren().add(bookingsBox);
    }

    private void refreshAllBookingsList() {
        allBookingsContainer.getChildren().clear();

        ArrayList<Booking> allBookings = AeroReserveApp.bookingService.getAllBookings();
        String query = bookingSearchField == null || bookingSearchField.getText() == null
                ? "" : bookingSearchField.getText().trim().toLowerCase();
        String selectedStatus = adminStatusFilter == null ? "All Statuses" : adminStatusFilter.getValue();

        ArrayList<Booking> filtered = new ArrayList<>();
        for (Booking b : allBookings) {
            if ("Confirmed".equals(selectedStatus) && b.getStatus() != BookingStatus.CONFIRMED) continue;
            if ("Cancelled".equals(selectedStatus) && b.getStatus() != BookingStatus.CANCELLED) continue;

            if (!query.isEmpty()) {
                boolean match = b.getBookingRef().toLowerCase().contains(query)
                        || b.getCustomerEmail().toLowerCase().contains(query)
                        || b.getFlight().getFlightNo().toLowerCase().contains(query);
                if (!match) continue;
            }
            filtered.add(b);
        }

        if (filtered.isEmpty()) {
            VBox empty = new VBox(10);
            empty.getStyleClass().add("card");
            empty.setAlignment(Pos.CENTER);
            empty.setPadding(new Insets(32));
            Label msg = new Label("No customer bookings match the current filter.");
            msg.getStyleClass().add("text-secondary");
            empty.getChildren().add(msg);
            allBookingsContainer.getChildren().add(empty);
            return;
        }

        for (Booking b : filtered) {
            allBookingsContainer.getChildren().add(buildAdminBookingCard(b));
        }
    }

    private VBox buildAdminBookingCard(Booking booking) {
        VBox card = new VBox(12);
        card.getStyleClass().add("card-sm");

        HBox topRow = new HBox(10);
        topRow.setAlignment(Pos.CENTER_LEFT);

        Label pnrBadge = new Label(booking.getBookingRef());
        pnrBadge.getStyleClass().add("badge-pnr");

        HBox emailBadge = new HBox(5);
        emailBadge.setAlignment(Pos.CENTER);
        emailBadge.getStyleClass().add("badge-route");
        emailBadge.getChildren().addAll(
            Icons.create(Icons.USER, 12, "#475569"),
            new Label(booking.getCustomerEmail()) {{
                setStyle("-fx-text-fill: #334155; -fx-font-size: 12; -fx-font-weight: bold;");
            }}
        );

        Label statusChip = new Label(booking.getStatus().name());
        statusChip.getStyleClass().add(booking.getStatus() == BookingStatus.CONFIRMED ? "chip-confirmed" : "chip-cancelled");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label fareLbl = new Label("₹" + String.format("%,.0f", booking.getTotalFare()));
        fareLbl.setStyle("-fx-font-size: 16; -fx-font-weight: bold; -fx-text-fill: #0F172A;");

        topRow.getChildren().addAll(pnrBadge, emailBadge, statusChip, spacer, fareLbl);

        HBox midRow = new HBox(16);
        midRow.setAlignment(Pos.CENTER_LEFT);

        Label airlineBadge = UiComponents.createAirlineBadge(booking.getFlight().getAirline());

        Label flightLbl = new Label(
            booking.getFlight().getFlightNo() + " · " +
            booking.getFlight().getFrom() + " → " + booking.getFlight().getTo()
        );
        flightLbl.setStyle("-fx-font-size: 13; -fx-font-weight: bold; -fx-text-fill: #0F172A;");

        Label dateLbl = new Label(booking.getFlight().getDate() + " (" + booking.getFlight().getDepartureTime() + ")");
        dateLbl.setStyle("-fx-font-size: 12; -fx-text-fill: #64748B;");

        StringBuilder seatsStr = new StringBuilder();
        for (Seat s : booking.getSeats()) {
            if (seatsStr.length() > 0) seatsStr.append(", ");
            seatsStr.append(s.getSeatNo());
        }

        Label seatLbl = new Label("Seats: " + seatsStr);
        seatLbl.setStyle("-fx-font-size: 12; -fx-font-weight: bold; -fx-text-fill: #334155;");

        Label paxCountLbl = new Label(booking.getPassengers().size() + (booking.getPassengers().size() == 1 ? " Pax" : " Pax"));
        paxCountLbl.setStyle("-fx-font-size: 12; -fx-text-fill: #64748B;");

        Region midSpacer = new Region();
        HBox.setHgrow(midSpacer, Priority.ALWAYS);

        Button viewTicketBtn = new Button("View E-Ticket");
        viewTicketBtn.getStyleClass().add("btn-outline");
        viewTicketBtn.setOnAction(e -> UiComponents.showTicketDialog(booking, "Admin E-Ticket — " + booking.getBookingRef()));

        midRow.getChildren().addAll(airlineBadge, flightLbl, dateLbl, seatLbl, paxCountLbl, midSpacer, viewTicketBtn);

        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            Button cancelAdminBtn = new Button("Cancel");
            cancelAdminBtn.getStyleClass().add("btn-danger");
            cancelAdminBtn.setOnAction(e -> handleAdminCancel(booking));
            midRow.getChildren().add(cancelAdminBtn);
        }

        card.getChildren().addAll(topRow, midRow);
        return card;
    }

    private void handleAdminCancel(Booking booking) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Admin Cancel Booking");
        confirm.setHeaderText("Cancel Booking " + booking.getBookingRef() + "?");
        confirm.setContentText("Customer: " + booking.getCustomerEmail() + "\nSeats will be released immediately.");

        confirm.showAndWait().ifPresent(res -> {
            if (res == ButtonType.OK) {
                try {
                    AeroReserveApp.bookingService.cancelBooking(booking.getBookingRef());
                    refreshAllBookingsList();
                } catch (Exception ex) {
                    Alert err = new Alert(Alert.AlertType.ERROR);
                    err.setTitle("Error");
                    err.setContentText(ex.getMessage());
                    err.showAndWait();
                }
            }
        });
    }

    public ScrollPane getView() {
        return scrollPane;
    }
}
