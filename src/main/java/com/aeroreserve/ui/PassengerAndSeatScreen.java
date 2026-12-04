package com.aeroreserve.ui;

import com.aeroreserve.exception.InvalidInputException;
import com.aeroreserve.model.Flight;
import com.aeroreserve.model.Passenger;
import com.aeroreserve.model.Seat;
import com.aeroreserve.service.BookingService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * PassengerAndSeatScreen manages traveller details, baggage allowance,
 * and interactive aircraft seat selection.
 */
public class PassengerAndSeatScreen {

    private BorderPane root;

    private final Flight flight;
    private final int passengerCount;

    private final ArrayList<PassengerFormGroup> passengerForms;
    private final ArrayList<String> selectedSeatNos;
    private final HashMap<String, Button> seatButtonMap;
    private final HashMap<String, HBox> baggageCardMap;

    private String selectedBaggage = "15 kg";

    private Label seatSelectionSummaryLabel;
    private Label liveFareLabel;
    private Label inlineErrorLabel;

    public PassengerAndSeatScreen(Flight flight, int passengerCount) {
        this.flight = flight;
        this.passengerCount = passengerCount;
        this.selectedSeatNos = new ArrayList<>();
        this.seatButtonMap = new HashMap<>();
        this.passengerForms = new ArrayList<>();
        this.baggageCardMap = new HashMap<>();

        createUI();
        updateFareSummary();
    }

    private void createUI() {
        root = new BorderPane();
        root.setPadding(new Insets(20, 32, 20, 32));

        root.setTop(createTopHeader());

        HBox columns = new HBox(24);
        columns.setPadding(new Insets(16, 0, 0, 0));

        VBox leftColumn = createLeftColumn();
        HBox.setHgrow(leftColumn, Priority.ALWAYS);

        VBox rightColumn = createSeatMapColumn();
        rightColumn.setMinWidth(460);
        rightColumn.setMaxWidth(460);

        columns.getChildren().addAll(leftColumn, rightColumn);
        root.setCenter(columns);
    }

    private HBox createTopHeader() {
        HBox topBar = new HBox(14);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.getStyleClass().add("card-sm");

        Button backBtn = new Button("Back");
        backBtn.setGraphic(Icons.create(Icons.ARROW_LEFT, 13, "#334155"));
        backBtn.setGraphicTextGap(6);
        backBtn.getStyleClass().add("btn-outline");
        backBtn.setOnAction(e -> {
            ArrayList<Flight> results = AeroReserveApp.flightService.searchFlights(
                flight.getFrom(), flight.getTo(), flight.getDate()
            );
            AeroReserveApp.showScreen(new ResultsScreen(
                flight.getFrom(), flight.getTo(), flight.getDate(), passengerCount, results
            ).getView());
        });

        VBox info = new VBox(2);
        Label title = new Label(flight.getFrom() + " → " + flight.getTo() + " · " + flight.getFlightNo());
        title.setStyle("-fx-font-size: 15; -fx-font-weight: bold; -fx-text-fill: #0F172A;");

        Label recap = new Label(
            flight.getAirline() + "  ·  " + flight.getDate() + "  ·  " +
            flight.getDepartureTime() + "–" + flight.getArrivalTime() + "  ·  " +
            passengerCount + (passengerCount > 1 ? " Travellers" : " Traveller")
        );
        recap.setStyle("-fx-font-size: 12; -fx-text-fill: #64748B;");
        info.getChildren().addAll(title, recap);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        topBar.getChildren().addAll(backBtn, info, spacer, UiComponents.createStepBar(2));
        return topBar;
    }

    private VBox createLeftColumn() {
        VBox leftBox = new VBox(14);
        VBox formContainer = new VBox(14);

        // Section header with subtle sample-fill link
        HBox secHeader = new HBox(10);
        secHeader.setAlignment(Pos.CENTER_LEFT);
        Label secTitle = new Label("Traveller Details");
        secTitle.getStyleClass().add("section-title");

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        Button fillBtn = new Button("Fill sample details");
        fillBtn.getStyleClass().add("btn-link");
        fillBtn.setOnAction(e -> quickFillDemoPassengers());
        secHeader.getChildren().addAll(secTitle, sp, fillBtn);
        formContainer.getChildren().add(secHeader);

        for (int i = 1; i <= passengerCount; i++) {
            PassengerFormGroup group = new PassengerFormGroup(i);
            passengerForms.add(group);
            formContainer.getChildren().add(group.getCard());
        }

        formContainer.getChildren().add(createBaggageCard());

        ScrollPane scrollPane = new ScrollPane(formContainer);
        scrollPane.getStyleClass().add("scroll-transparent");
        scrollPane.setFitToWidth(true);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        leftBox.getChildren().addAll(scrollPane, createActionCard());
        return leftBox;
    }

    private VBox createBaggageCard() {
        VBox card = new VBox(10);
        card.getStyleClass().add("card");

        HBox titleRow = new HBox(8);
        titleRow.setAlignment(Pos.CENTER_LEFT);
        titleRow.getChildren().add(Icons.create(Icons.LUGGAGE, 17, "#0F172A"));
        Label title = new Label("Check-in Baggage Allowance");
        title.getStyleClass().add("card-title");
        titleRow.getChildren().add(title);

        VBox optionsBox = new VBox(8);
        optionsBox.getChildren().addAll(
            createBaggageOption("No Baggage", "Cabin Only (7 kg)", "No check-in bag", "Included"),
            createBaggageOption("15 kg", "15 kg Standard", "1 check-in bag per booking", "+₹500"),
            createBaggageOption("20 kg", "20 kg Plus", "Extra allowance for longer trips", "+₹800"),
            createBaggageOption("25 kg", "25 kg Heavy", "Maximum domestic allowance", "+₹1,200")
        );

        selectBaggageOption("15 kg");

        card.getChildren().addAll(titleRow, optionsBox);
        return card;
    }

    private HBox createBaggageOption(String key, String name, String desc, String priceText) {
        HBox row = new HBox(12);
        row.getStyleClass().add("baggage-option-card");
        row.setAlignment(Pos.CENTER_LEFT);

        VBox textCol = new VBox(1);
        Label nameLbl = new Label(name);
        nameLbl.setStyle("-fx-font-size: 13; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        Label descLbl = new Label(desc);
        descLbl.setStyle("-fx-font-size: 11; -fx-text-fill: #64748B;");
        textCol.getChildren().addAll(nameLbl, descLbl);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label priceLbl = new Label(priceText);
        priceLbl.setStyle("-fx-font-size: 13; -fx-font-weight: bold; -fx-text-fill: #0F172A;");

        row.getChildren().addAll(textCol, spacer, priceLbl);
        row.setOnMouseClicked(e -> selectBaggageOption(key));

        baggageCardMap.put(key, row);
        return row;
    }

    private void selectBaggageOption(String key) {
        selectedBaggage = key;
        for (var entry : baggageCardMap.entrySet()) {
            entry.getValue().getStyleClass().remove("baggage-option-selected");
            if (entry.getKey().equals(key)) {
                entry.getValue().getStyleClass().add("baggage-option-selected");
            }
        }
        updateFareSummary();
    }

    private VBox createActionCard() {
        VBox card = new VBox(10);
        card.getStyleClass().add("card-sm");

        HBox summaryRow = new HBox(16);
        summaryRow.setAlignment(Pos.CENTER_LEFT);

        VBox seatsInfo = new VBox(2);
        Label seatsLabel = new Label("SELECTED SEATS");
        seatsLabel.getStyleClass().add("micro-label");
        seatSelectionSummaryLabel = new Label("None selected (0 of " + passengerCount + ")");
        seatSelectionSummaryLabel.setStyle("-fx-font-size: 13; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        seatsInfo.getChildren().addAll(seatsLabel, seatSelectionSummaryLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        VBox fareInfo = new VBox(1);
        fareInfo.setAlignment(Pos.CENTER_RIGHT);
        Label fareTitle = new Label("ESTIMATED TOTAL");
        fareTitle.getStyleClass().add("micro-label");
        liveFareLabel = new Label("₹0");
        liveFareLabel.getStyleClass().add("flight-price");
        fareInfo.getChildren().addAll(fareTitle, liveFareLabel);

        Button continueBtn = new Button("Continue to Payment");
        continueBtn.setGraphic(Icons.create(Icons.ARROW_RIGHT, 14, "#FFFFFF"));
        continueBtn.setContentDisplay(javafx.scene.control.ContentDisplay.RIGHT);
        continueBtn.setGraphicTextGap(8);
        continueBtn.getStyleClass().add("btn-accent");
        continueBtn.setOnAction(e -> handleContinue());

        summaryRow.getChildren().addAll(seatsInfo, spacer, fareInfo, continueBtn);

        inlineErrorLabel = new Label();
        inlineErrorLabel.getStyleClass().add("label-error");
        inlineErrorLabel.setWrapText(true);
        inlineErrorLabel.setManaged(false);
        inlineErrorLabel.setVisible(false);

        card.getChildren().addAll(summaryRow, inlineErrorLabel);
        return card;
    }

    private VBox createSeatMapColumn() {
        VBox col = new VBox(12);
        col.getStyleClass().add("card");
        col.setAlignment(Pos.TOP_CENTER);

        HBox head = new HBox(8);
        head.setAlignment(Pos.CENTER_LEFT);
        head.getChildren().add(Icons.create(Icons.SEAT, 16, "#0F172A"));
        Label mapTitle = new Label("Aircraft Cabin · A320 (3–3)");
        mapTitle.getStyleClass().add("card-title");
        head.getChildren().add(mapTitle);

        HBox legendBox = createLegendBox();

        // Fuselage container
        VBox aircraftBox = new VBox(8);
        aircraftBox.getStyleClass().add("aircraft-container");
        aircraftBox.setAlignment(Pos.TOP_CENTER);
        VBox.setVgrow(aircraftBox, Priority.ALWAYS);

        // Cockpit nose indicator
        HBox cockpitRow = new HBox(6);
        cockpitRow.setAlignment(Pos.CENTER);
        cockpitRow.setPadding(new Insets(0, 0, 4, 0));
        cockpitRow.getChildren().add(Icons.create(Icons.PLANE, 14, "#0F172A"));
        Label cockpitLabel = new Label("COCKPIT / FRONT");
        cockpitLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #475569; -fx-font-size: 10;");
        cockpitRow.getChildren().add(cockpitLabel);

        // Column Letters Header: A B C   D E F
        HBox colHeader = new HBox(7);
        colHeader.setAlignment(Pos.CENTER);
        Label rowBlank = new Label("");
        rowBlank.setMinWidth(22);

        colHeader.getChildren().addAll(
            rowBlank,
            createColumnHeaderLabel("A"),
            createColumnHeaderLabel("B"),
            createColumnHeaderLabel("C")
        );

        Region aisleSpacer = new Region();
        aisleSpacer.setMinWidth(24);
        colHeader.getChildren().add(aisleSpacer);

        colHeader.getChildren().addAll(
            createColumnHeaderLabel("D"),
            createColumnHeaderLabel("E"),
            createColumnHeaderLabel("F")
        );

        VBox rowsGrid = new VBox(5);
        rowsGrid.setAlignment(Pos.TOP_CENTER);

        Label legroomHeader = new Label("EXTRA LEGROOM (+₹500)");
        legroomHeader.setStyle("-fx-font-size: 9; -fx-font-weight: bold; -fx-text-fill: #B45309; -fx-padding: 2 0;");
        rowsGrid.getChildren().add(legroomHeader);

        for (int r = 1; r <= 30; r++) {
            if (r == 4) {
                Label economyDivider = new Label("STANDARD ECONOMY");
                economyDivider.setStyle("-fx-font-size: 9; -fx-font-weight: bold; -fx-text-fill: #64748B; -fx-padding: 8 0 2 0;");
                rowsGrid.getChildren().add(economyDivider);
            }
            rowsGrid.getChildren().add(createSeatRow(r));
        }

        ScrollPane seatScroll = new ScrollPane(rowsGrid);
        seatScroll.getStyleClass().add("scroll-transparent");
        seatScroll.setFitToWidth(true);
        seatScroll.setPrefHeight(480);
        VBox.setVgrow(seatScroll, Priority.ALWAYS);

        aircraftBox.getChildren().addAll(cockpitRow, colHeader, seatScroll);
        col.getChildren().addAll(head, legendBox, aircraftBox);
        return col;
    }

    private HBox createSeatRow(int rowNumber) {
        HBox row = new HBox(7);
        row.setAlignment(Pos.CENTER);

        Label rowLabel = new Label(String.valueOf(rowNumber));
        rowLabel.getStyleClass().add("row-number-label");
        row.getChildren().add(rowLabel);

        row.getChildren().addAll(
            buildSeatButton(rowNumber + "A"),
            buildSeatButton(rowNumber + "B"),
            buildSeatButton(rowNumber + "C")
        );

        Region aisle = new Region();
        aisle.setMinWidth(24);
        row.getChildren().add(aisle);

        row.getChildren().addAll(
            buildSeatButton(rowNumber + "D"),
            buildSeatButton(rowNumber + "E"),
            buildSeatButton(rowNumber + "F")
        );

        return row;
    }

    private Button buildSeatButton(String seatNo) {
        Seat seat = flight.getSeatByNumber(seatNo);
        Button btn = new Button(seatNo);
        btn.getStyleClass().add("seat-btn");

        seatButtonMap.put(seatNo, btn);

        if (seat == null || seat.isBooked()) {
            btn.getStyleClass().add("seat-booked");
            btn.setDisable(true);
            Tooltip.install(btn, new Tooltip("Seat " + seatNo + " · Occupied"));
        } else if (seat.getType() == Seat.SeatType.EXTRA_LEGROOM) {
            btn.getStyleClass().add("seat-extra-legroom");
            Tooltip.install(btn, new Tooltip("Seat " + seatNo + " · Extra Legroom (+₹500)"));
            btn.setOnAction(e -> handleSeatClick(seatNo));
        } else {
            btn.getStyleClass().add("seat-available");
            Tooltip.install(btn, new Tooltip("Seat " + seatNo + " · " + seat.getType()));
            btn.setOnAction(e -> handleSeatClick(seatNo));
        }

        return btn;
    }

    private void handleSeatClick(String seatNo) {
        clearError();

        Seat seat = flight.getSeatByNumber(seatNo);
        if (seat == null || seat.isBooked()) return;

        Button btn = seatButtonMap.get(seatNo);

        if (selectedSeatNos.contains(seatNo)) {
            selectedSeatNos.remove(seatNo);
            btn.getStyleClass().remove("seat-selected");
            if (seat.getType() == Seat.SeatType.EXTRA_LEGROOM) {
                btn.getStyleClass().add("seat-extra-legroom");
            } else {
                btn.getStyleClass().add("seat-available");
            }
        } else {
            if (selectedSeatNos.size() >= passengerCount) {
                showError("All " + passengerCount + " seat(s) selected. Deselect a seat to change.");
                return;
            }
            selectedSeatNos.add(seatNo);
            btn.getStyleClass().removeAll("seat-available", "seat-extra-legroom");
            btn.getStyleClass().add("seat-selected");
        }

        updateFareSummary();
    }

    private void updateFareSummary() {
        if (seatSelectionSummaryLabel != null) {
            if (selectedSeatNos.isEmpty()) {
                seatSelectionSummaryLabel.setText("None (0 of " + passengerCount + ")");
            } else {
                seatSelectionSummaryLabel.setText(String.join(", ", selectedSeatNos) +
                        " (" + selectedSeatNos.size() + "/" + passengerCount + ")");
            }
        }

        if (liveFareLabel != null) {
            ArrayList<Seat> tempSeats = new ArrayList<>();
            for (String sNo : selectedSeatNos) {
                Seat s = flight.getSeatByNumber(sNo);
                if (s != null) tempSeats.add(s);
            }
            while (tempSeats.size() < passengerCount) {
                tempSeats.add(new Seat("TEMP", Seat.SeatType.MIDDLE));
            }

            double total = BookingService.calculateFare(flight, tempSeats, selectedBaggage);
            liveFareLabel.setText("₹" + String.format("%,.0f", total));
        }
    }

    private HBox createLegendBox() {
        HBox box = new HBox(12);
        box.setAlignment(Pos.CENTER);

        box.getChildren().addAll(
            createLegendItem("seat-available", "Available"),
            createLegendItem("seat-selected", "Selected"),
            createLegendItem("seat-extra-legroom", "Extra Legroom"),
            createLegendItem("seat-booked", "Booked")
        );
        return box;
    }

    private HBox createLegendItem(String styleClass, String text) {
        HBox item = new HBox(5);
        item.setAlignment(Pos.CENTER);

        Region swatch = new Region();
        swatch.getStyleClass().addAll("seat-btn", styleClass);
        swatch.setMinSize(14, 14);
        swatch.setMaxSize(14, 14);

        Label label = new Label(text);
        label.setStyle("-fx-font-size: 11; -fx-text-fill: #475569;");

        item.getChildren().addAll(swatch, label);
        return item;
    }

    private Label createColumnHeaderLabel(String letter) {
        Label lbl = new Label(letter);
        lbl.setStyle("-fx-font-size: 11; -fx-font-weight: bold; -fx-min-width: 34; -fx-alignment: center; -fx-text-fill: #64748B;");
        return lbl;
    }

    private void quickFillDemoPassengers() {
        String[][] demoData = {
            {"Rahul Sharma", "28", "Male", "9876543210", "rahul@example.com"},
            {"Priya Sharma", "26", "Female", "9876543211", "priya@example.com"},
            {"Amit Kumar",   "32", "Male", "9876543212", "amit@example.com"},
            {"Neha Patel",   "29", "Female", "9876543213", "neha@example.com"},
            {"Vikas Singh",  "40", "Male", "9876543214", "vikas@example.com"},
            {"Ananya Rao",   "22", "Female", "9876543215", "ananya@example.com"}
        };

        for (int i = 0; i < passengerForms.size(); i++) {
            if (i < demoData.length) {
                passengerForms.get(i).fill(
                    demoData[i][0], demoData[i][1], demoData[i][2], demoData[i][3], demoData[i][4]
                );
            }
        }

        if (selectedSeatNos.isEmpty()) {
            String[] cols = {"A", "B", "C", "D", "E", "F"};
            for (int r = 5; r <= 30 && selectedSeatNos.size() < passengerCount; r++) {
                for (String col : cols) {
                    if (selectedSeatNos.size() >= passengerCount) break;
                    String seatNo = r + col;
                    Seat s = flight.getSeatByNumber(seatNo);
                    if (s != null && !s.isBooked()) {
                        handleSeatClick(seatNo);
                    }
                }
            }
        }
        clearError();
    }

    private void showError(String msg) {
        inlineErrorLabel.setText(msg);
        inlineErrorLabel.setVisible(true);
        inlineErrorLabel.setManaged(true);
    }

    private void clearError() {
        inlineErrorLabel.setText("");
        inlineErrorLabel.setVisible(false);
        inlineErrorLabel.setManaged(false);
    }

    private void handleContinue() {
        clearError();

        if (selectedSeatNos.size() != passengerCount) {
            showError("Select " + passengerCount + " seat(s) on the cabin map (" +
                    selectedSeatNos.size() + " selected).");
            return;
        }

        ArrayList<Passenger> passengers = new ArrayList<>();
        for (PassengerFormGroup form : passengerForms) {
            try {
                passengers.add(form.validateAndGet());
            } catch (InvalidInputException ex) {
                showError(ex.getMessage());
                return;
            }
        }

        AeroReserveApp.pendingPassengers = passengers;
        AeroReserveApp.pendingSeatNos = new ArrayList<>(selectedSeatNos);
        AeroReserveApp.pendingBaggageOption = selectedBaggage;

        AeroReserveApp.showScreen(new ReviewAndPaymentScreen().getView());
    }

    public Parent getView() {
        return root;
    }

    private static class PassengerFormGroup {
        private final int passengerIndex;
        private VBox card;
        private TextField nameField;
        private TextField ageField;
        private ComboBox<String> genderCombo;
        private TextField phoneField;
        private TextField emailField;

        public PassengerFormGroup(int index) {
            this.passengerIndex = index;
            createCard();
        }

        private void createCard() {
            card = new VBox(12);
            card.getStyleClass().add("card");

            HBox header = new HBox(8);
            header.setAlignment(Pos.CENTER_LEFT);
            header.getChildren().add(Icons.create(Icons.USER, 16, "#0F172A"));
            Label title = new Label("Passenger " + passengerIndex + (passengerIndex == 1 ? " · Lead Traveller" : ""));
            title.getStyleClass().add("card-title");
            header.getChildren().add(title);

            HBox row1 = new HBox(12);
            VBox nameBox = new VBox(4);
            Label nameLbl = new Label("Full Name");
            nameLbl.getStyleClass().add("field-label");
            nameField = new TextField();
            nameField.setPromptText("As printed on govt. ID");
            nameField.getStyleClass().add("text-input-custom");
            nameBox.getChildren().addAll(nameLbl, nameField);
            HBox.setHgrow(nameBox, Priority.ALWAYS);

            VBox ageBox = new VBox(4);
            Label ageLbl = new Label("Age");
            ageLbl.getStyleClass().add("field-label");
            ageField = new TextField();
            ageField.setPromptText("28");
            ageField.getStyleClass().add("text-input-custom");
            ageBox.getChildren().addAll(ageLbl, ageField);
            ageBox.setPrefWidth(84);

            VBox genderBox = new VBox(4);
            Label genderLbl = new Label("Gender");
            genderLbl.getStyleClass().add("field-label");
            genderCombo = new ComboBox<>();
            genderCombo.getItems().addAll("Male", "Female", "Other");
            genderCombo.setValue("Male");
            genderCombo.getStyleClass().add("combo-custom");
            genderBox.getChildren().addAll(genderLbl, genderCombo);
            genderBox.setPrefWidth(118);

            row1.getChildren().addAll(nameBox, ageBox, genderBox);

            HBox row2 = new HBox(12);
            VBox phoneBox = new VBox(4);
            Label phoneLbl = new Label("Mobile Number");
            phoneLbl.getStyleClass().add("field-label");
            phoneField = new TextField();
            phoneField.setPromptText("10-digit number");
            phoneField.getStyleClass().add("text-input-custom");
            phoneBox.getChildren().addAll(phoneLbl, phoneField);
            HBox.setHgrow(phoneBox, Priority.ALWAYS);

            VBox emailBox = new VBox(4);
            Label emailLbl = new Label("Email");
            emailLbl.getStyleClass().add("field-label");
            emailField = new TextField();
            emailField.setPromptText("For e-ticket delivery");
            emailField.getStyleClass().add("text-input-custom");
            emailBox.getChildren().addAll(emailLbl, emailField);
            HBox.setHgrow(emailBox, Priority.ALWAYS);

            row2.getChildren().addAll(phoneBox, emailBox);

            card.getChildren().addAll(header, row1, row2);
        }

        public void fill(String name, String age, String gender, String phone, String email) {
            nameField.setText(name);
            ageField.setText(age);
            genderCombo.setValue(gender);
            phoneField.setText(phone);
            emailField.setText(email);
        }

        public Passenger validateAndGet() throws InvalidInputException {
            String name = nameField.getText() != null ? nameField.getText().trim() : "";
            if (name.length() < 2) {
                throw new InvalidInputException("Passenger " + passengerIndex + ": Enter a valid full name.");
            }

            int age;
            try {
                age = Integer.parseInt(ageField.getText().trim());
                if (age <= 0 || age > 120) {
                    throw new InvalidInputException("Passenger " + passengerIndex + ": Age must be 1–120.");
                }
            } catch (NumberFormatException e) {
                throw new InvalidInputException("Passenger " + passengerIndex + ": Enter a valid numeric age.");
            }

            String gender = genderCombo.getValue();

            String phone = phoneField.getText() != null ? phoneField.getText().trim() : "";
            if (!phone.matches("\\d{10}")) {
                throw new InvalidInputException("Passenger " + passengerIndex + ": Mobile number must be 10 digits.");
            }

            String email = emailField.getText() != null ? emailField.getText().trim() : "";
            if (!email.contains("@") || !email.contains(".")) {
                throw new InvalidInputException("Passenger " + passengerIndex + ": Enter a valid email address.");
            }

            return new Passenger(name, age, gender, phone, email);
        }

        public VBox getCard() {
            return card;
        }
    }
}
