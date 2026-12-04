package com.aeroreserve.ui;

import com.aeroreserve.exception.InvalidInputException;
import com.aeroreserve.exception.PaymentFailedException;
import com.aeroreserve.exception.SeatNotAvailableException;
import com.aeroreserve.model.Booking;
import com.aeroreserve.model.Flight;
import com.aeroreserve.model.Passenger;
import com.aeroreserve.model.Payment;
import com.aeroreserve.model.Payment.PaymentMethod;
import com.aeroreserve.model.Seat;
import com.aeroreserve.service.BookingService;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.ArrayList;

/**
 * ReviewAndPaymentScreen displays the itinerary summary, fare breakdown,
 * and simulated payment checkout.
 */
public class ReviewAndPaymentScreen {

    private BorderPane root;

    private final Flight flight;
    private final ArrayList<Passenger> passengers;
    private final ArrayList<String> seatNos;
    private final String baggageOption;
    private final double totalFare;

    private PaymentMethod selectedMethod = PaymentMethod.CREDIT_CARD;

    private Button creditCardBtn;
    private Button debitCardBtn;
    private Button netBankingBtn;
    private Button walletBtn;

    private VBox paymentDetailsBox;
    private TextField cardNumberField;
    private TextField cardHolderField;
    private TextField cardExpiryField;
    private TextField cardCvvField;
    private ComboBox<String> bankCombo;
    private TextField upiIdField;

    private Label inlineStatusLabel;
    private Button payBtn;
    private Button retryBtn;

    public ReviewAndPaymentScreen() {
        this.flight = AeroReserveApp.selectedFlight;
        this.passengers = AeroReserveApp.pendingPassengers;
        this.seatNos = AeroReserveApp.pendingSeatNos;
        this.baggageOption = AeroReserveApp.pendingBaggageOption;

        ArrayList<Seat> selectedSeats = new ArrayList<>();
        for (String sNo : seatNos) {
            Seat s = flight.getSeatByNumber(sNo);
            if (s != null) selectedSeats.add(s);
        }
        this.totalFare = BookingService.calculateFare(flight, selectedSeats, baggageOption);

        createUI();
    }

    private void createUI() {
        root = new BorderPane();
        root.setPadding(new Insets(20, 32, 20, 32));

        root.setTop(createTopHeader());

        HBox contentBox = new HBox(24);
        contentBox.setPadding(new Insets(16, 0, 0, 0));

        VBox leftColumn = createLeftColumn();
        HBox.setHgrow(leftColumn, Priority.ALWAYS);

        VBox rightColumn = createStickyFareCard();
        contentBox.getChildren().addAll(leftColumn, rightColumn);
        root.setCenter(contentBox);
    }

    private HBox createTopHeader() {
        HBox topBar = new HBox(14);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.getStyleClass().add("card-sm");

        Button backBtn = new Button("Back");
        backBtn.setGraphic(Icons.create(Icons.ARROW_LEFT, 13, "#334155"));
        backBtn.setGraphicTextGap(6);
        backBtn.getStyleClass().add("btn-outline");
        backBtn.setOnAction(e ->
            AeroReserveApp.showScreen(new PassengerAndSeatScreen(flight, passengers.size()).getView())
        );

        Label title = new Label("Review & Payment");
        title.getStyleClass().add("section-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        topBar.getChildren().addAll(backBtn, title, spacer, UiComponents.createStepBar(3));
        return topBar;
    }

    private VBox createLeftColumn() {
        VBox col = new VBox(16);

        VBox cardsContainer = new VBox(16);
        cardsContainer.getChildren().addAll(
            createFlightReviewCard(),
            createPassengersReviewCard(),
            createPaymentCard()
        );

        ScrollPane scrollPane = new ScrollPane(cardsContainer);
        scrollPane.getStyleClass().add("scroll-transparent");
        scrollPane.setFitToWidth(true);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        col.getChildren().add(scrollPane);
        return col;
    }

    private VBox createFlightReviewCard() {
        VBox card = new VBox(14);
        card.getStyleClass().add("card");

        HBox headerRow = new HBox(10);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label airlineBadge = UiComponents.createAirlineBadge(flight.getAirline());
        Label flightNoLabel = new Label(flight.getFlightNo());
        flightNoLabel.setStyle("-fx-font-size: 13; -fx-font-weight: bold; -fx-text-fill: #0F172A;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox datePill = new HBox(6);
        datePill.setAlignment(Pos.CENTER);
        datePill.getChildren().addAll(
            Icons.create(Icons.CALENDAR, 13, "#64748B"),
            new Label(flight.getDate()) {{
                setStyle("-fx-font-size: 12; -fx-font-weight: bold; -fx-text-fill: #475569;");
            }}
        );

        headerRow.getChildren().addAll(airlineBadge, flightNoLabel, spacer, datePill);

        HBox routeRow = new HBox(22);
        routeRow.setAlignment(Pos.CENTER_LEFT);
        routeRow.setPadding(new Insets(4, 0, 4, 0));

        VBox depBox = new VBox(2);
        Label depTime = new Label(flight.getDepartureTime());
        depTime.getStyleClass().add("flight-time");
        Label depAirport = new Label(flight.getFrom() + " · " + UiComponents.getCityName(flight.getFrom()));
        depAirport.getStyleClass().add("text-secondary");
        depBox.getChildren().addAll(depTime, depAirport);

        VBox trackBox = UiComponents.createFlightTrack(flight.getDurationString(), "Non-stop", "#0F172A");

        VBox arrBox = new VBox(2);
        Label arrTime = new Label(flight.getArrivalTime());
        arrTime.getStyleClass().add("flight-time");
        Label arrAirport = new Label(flight.getTo() + " · " + UiComponents.getCityName(flight.getTo()));
        arrAirport.getStyleClass().add("text-secondary");
        arrBox.getChildren().addAll(arrTime, arrAirport);

        Region rSpacer = new Region();
        HBox.setHgrow(rSpacer, Priority.ALWAYS);

        HBox baggagePill = new HBox(6);
        baggagePill.setAlignment(Pos.CENTER);
        baggagePill.setStyle("-fx-background-color: #ECFDF5; -fx-border-color: #A7F3D0; -fx-border-width: 1; " +
                "-fx-border-radius: 6; -fx-background-radius: 6; -fx-padding: 5 10;");
        baggagePill.getChildren().addAll(
            Icons.create(Icons.LUGGAGE, 13, "#065F46"),
            new Label("Baggage: " + baggageOption) {{
                setStyle("-fx-font-size: 11; -fx-font-weight: bold; -fx-text-fill: #065F46;");
            }}
        );

        routeRow.getChildren().addAll(depBox, trackBox, arrBox, rSpacer, baggagePill);

        card.getChildren().addAll(headerRow, new Separator(), routeRow);
        return card;
    }

    private VBox createPassengersReviewCard() {
        VBox card = new VBox(10);
        card.getStyleClass().add("card");

        Label title = new Label("Travellers (" + passengers.size() + ")");
        title.getStyleClass().add("card-title");
        card.getChildren().add(title);

        for (int i = 0; i < passengers.size(); i++) {
            Passenger p = passengers.get(i);
            String seatNo = (i < seatNos.size()) ? seatNos.get(i) : "-";
            Seat seatObj = flight.getSeatByNumber(seatNo);
            String seatTypeStr = (seatObj != null) ? seatObj.getType().name().replace('_', ' ') : "";

            HBox paxRow = new HBox(12);
            paxRow.setAlignment(Pos.CENTER_LEFT);
            paxRow.setStyle("-fx-background-color: #F8FAFC; -fx-padding: 10 14; -fx-background-radius: 8; " +
                    "-fx-border-color: #E2E8F0; -fx-border-width: 1; -fx-border-radius: 8;");

            Label indexLabel = new Label(String.valueOf(i + 1));
            indexLabel.setStyle("-fx-background-color: #E2E8F0; -fx-text-fill: #334155; -fx-font-size: 11; " +
                    "-fx-font-weight: bold; -fx-min-width: 22; -fx-min-height: 22; -fx-alignment: center; -fx-background-radius: 11;");

            VBox infoBox = new VBox(2);
            Label nameLabel = new Label(p.getName() + " · " + p.getGender() + ", " + p.getAge());
            nameLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #0F172A; -fx-font-size: 13;");
            Label contactLabel = new Label(p.getPhone() + "  ·  " + p.getEmail());
            contactLabel.setStyle("-fx-font-size: 11; -fx-text-fill: #64748B;");
            infoBox.getChildren().addAll(nameLabel, contactLabel);
            HBox.setHgrow(infoBox, Priority.ALWAYS);

            VBox seatBox = new VBox(2);
            seatBox.setAlignment(Pos.CENTER_RIGHT);
            Label seatBadge = new Label("Seat " + seatNo);
            seatBadge.setStyle("-fx-background-color: #0F172A; -fx-text-fill: #FFFFFF; -fx-font-weight: bold; " +
                    "-fx-font-size: 11; -fx-padding: 3 9; -fx-background-radius: 5;");
            Label seatTypeLabel = new Label(seatTypeStr);
            seatTypeLabel.setStyle("-fx-font-size: 10; -fx-text-fill: #64748B;");
            seatBox.getChildren().addAll(seatBadge, seatTypeLabel);

            paxRow.getChildren().addAll(indexLabel, infoBox, seatBox);
            card.getChildren().add(paxRow);
        }

        return card;
    }

    private VBox createPaymentCard() {
        VBox card = new VBox(14);
        card.getStyleClass().add("card");

        Label title = new Label("Payment Method");
        title.getStyleClass().add("card-title");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        creditCardBtn = createPaymentMethodButton("Credit Card", Icons.CARD, PaymentMethod.CREDIT_CARD);
        debitCardBtn  = createPaymentMethodButton("Debit Card", Icons.CARD, PaymentMethod.DEBIT_CARD);
        netBankingBtn = createPaymentMethodButton("Net Banking", Icons.BANK, PaymentMethod.NET_BANKING);
        walletBtn     = createPaymentMethodButton("UPI / Wallet", Icons.PHONE, PaymentMethod.WALLET);

        grid.add(creditCardBtn, 0, 0);
        grid.add(debitCardBtn, 1, 0);
        grid.add(netBankingBtn, 0, 1);
        grid.add(walletBtn, 1, 1);

        updatePaymentMethodUI();

        paymentDetailsBox = new VBox(12);
        paymentDetailsBox.setStyle("-fx-background-color: #F8FAFC; -fx-padding: 16; -fx-background-radius: 8; " +
                "-fx-border-color: #E2E8F0; -fx-border-width: 1; -fx-border-radius: 8;");
        renderPaymentFields();

        inlineStatusLabel = new Label();
        inlineStatusLabel.setWrapText(true);
        inlineStatusLabel.setStyle("-fx-font-size: 12; -fx-font-weight: bold;");

        HBox actionsRow = new HBox(12);
        actionsRow.setAlignment(Pos.CENTER_LEFT);

        payBtn = new Button("Pay ₹" + String.format("%,.0f", totalFare) + " & Issue Ticket");
        payBtn.getStyleClass().add("btn-accent");
        payBtn.setMinWidth(240);
        payBtn.setOnAction(e -> executePaymentSimulation());

        retryBtn = new Button("Retry Payment");
        retryBtn.getStyleClass().add("btn-primary");
        retryBtn.setVisible(false);
        retryBtn.setManaged(false);
        retryBtn.setOnAction(e -> executePaymentSimulation());

        actionsRow.getChildren().addAll(payBtn, retryBtn);

        card.getChildren().addAll(title, grid, paymentDetailsBox, inlineStatusLabel, actionsRow);
        return card;
    }

    private Button createPaymentMethodButton(String text, String iconPath, PaymentMethod method) {
        Button btn = new Button(text);
        btn.setGraphic(Icons.create(iconPath, 16, "#334155"));
        btn.setGraphicTextGap(10);
        btn.getStyleClass().add("payment-method-btn");
        btn.setMaxWidth(Double.MAX_VALUE);
        GridPane.setHgrow(btn, Priority.ALWAYS);
        btn.setOnAction(e -> {
            selectedMethod = method;
            updatePaymentMethodUI();
            renderPaymentFields();
            inlineStatusLabel.setText("");
        });
        return btn;
    }

    private void updatePaymentMethodUI() {
        creditCardBtn.getStyleClass().remove("payment-method-btn-selected");
        debitCardBtn.getStyleClass().remove("payment-method-btn-selected");
        netBankingBtn.getStyleClass().remove("payment-method-btn-selected");
        walletBtn.getStyleClass().remove("payment-method-btn-selected");

        switch (selectedMethod) {
            case CREDIT_CARD -> creditCardBtn.getStyleClass().add("payment-method-btn-selected");
            case DEBIT_CARD  -> debitCardBtn.getStyleClass().add("payment-method-btn-selected");
            case NET_BANKING -> netBankingBtn.getStyleClass().add("payment-method-btn-selected");
            case WALLET      -> walletBtn.getStyleClass().add("payment-method-btn-selected");
        }
    }

    private void renderPaymentFields() {
        paymentDetailsBox.getChildren().clear();

        if (selectedMethod == PaymentMethod.CREDIT_CARD || selectedMethod == PaymentMethod.DEBIT_CARD) {
            Label fieldTitle = new Label(selectedMethod == PaymentMethod.CREDIT_CARD ? "Credit card details" : "Debit card details");
            fieldTitle.getStyleClass().add("field-label");

            VBox numBox = new VBox(4);
            Label numLbl = new Label("Card number");
            numLbl.setStyle("-fx-font-size: 11; -fx-text-fill: #64748B;");
            cardNumberField = new TextField("4532 8901 2345 6789");
            cardNumberField.getStyleClass().add("text-input-custom");
            numBox.getChildren().addAll(numLbl, cardNumberField);

            HBox row = new HBox(12);
            VBox nameBox = new VBox(4);
            Label nameLbl = new Label("Cardholder name");
            nameLbl.setStyle("-fx-font-size: 11; -fx-text-fill: #64748B;");
            cardHolderField = new TextField("Rahul Sharma");
            cardHolderField.getStyleClass().add("text-input-custom");
            nameBox.getChildren().addAll(nameLbl, cardHolderField);
            HBox.setHgrow(nameBox, Priority.ALWAYS);

            VBox expBox = new VBox(4);
            Label expLbl = new Label("Expiry (MM/YY)");
            expLbl.setStyle("-fx-font-size: 11; -fx-text-fill: #64748B;");
            cardExpiryField = new TextField("12/28");
            cardExpiryField.getStyleClass().add("text-input-custom");
            expBox.getChildren().addAll(expLbl, cardExpiryField);
            expBox.setPrefWidth(115);

            VBox cvvBox = new VBox(4);
            Label cvvLbl = new Label("CVV");
            cvvLbl.setStyle("-fx-font-size: 11; -fx-text-fill: #64748B;");
            cardCvvField = new PasswordField();
            cardCvvField.setText("123");
            cardCvvField.getStyleClass().add("text-input-custom");
            cvvBox.getChildren().addAll(cvvLbl, cardCvvField);
            cvvBox.setPrefWidth(82);

            row.getChildren().addAll(nameBox, expBox, cvvBox);
            paymentDetailsBox.getChildren().addAll(fieldTitle, numBox, row);

        } else if (selectedMethod == PaymentMethod.NET_BANKING) {
            Label fieldTitle = new Label("Select Bank");
            fieldTitle.getStyleClass().add("field-label");

            bankCombo = new ComboBox<>();
            bankCombo.getItems().addAll("HDFC Bank", "State Bank of India (SBI)", "ICICI Bank", "Axis Bank", "Kotak Mahindra Bank");
            bankCombo.setValue("HDFC Bank");
            bankCombo.getStyleClass().add("combo-custom");
            bankCombo.setMaxWidth(Double.MAX_VALUE);

            paymentDetailsBox.getChildren().addAll(fieldTitle, bankCombo);

        } else if (selectedMethod == PaymentMethod.WALLET) {
            Label fieldTitle = new Label("UPI ID / Mobile Wallet");
            fieldTitle.getStyleClass().add("field-label");

            upiIdField = new TextField("rahul@okaxis");
            upiIdField.setPromptText("mobile@upi");
            upiIdField.getStyleClass().add("text-input-custom");

            Label hint = new Label("Supports Google Pay, PhonePe, Paytm, and BHIM UPI");
            hint.getStyleClass().add("text-muted");

            paymentDetailsBox.getChildren().addAll(fieldTitle, upiIdField, hint);
        }
    }

    private VBox createStickyFareCard() {
        VBox card = new VBox(14);
        card.getStyleClass().add("fare-summary-card");

        Label title = new Label("Fare Summary");
        title.getStyleClass().add("card-title");

        double baseTotal = flight.getPrice() * passengers.size();
        HBox baseRow = createFareLine(
            "Base fare (" + passengers.size() + (passengers.size() > 1 ? " travellers)" : " traveller)"),
            "₹" + String.format("%,.0f", baseTotal)
        );

        int legroomCount = 0;
        for (String sNo : seatNos) {
            Seat s = flight.getSeatByNumber(sNo);
            if (s != null && s.getType() == Seat.SeatType.EXTRA_LEGROOM) legroomCount++;
        }
        HBox legroomRow = createFareLine(
            "Extra legroom (" + legroomCount + ")",
            legroomCount == 0 ? "₹0" : "₹" + String.format("%,d", legroomCount * 500)
        );

        double bagCost = 0;
        if (baggageOption.contains("15 kg")) bagCost = 500;
        else if (baggageOption.contains("20 kg")) bagCost = 800;
        else if (baggageOption.contains("25 kg")) bagCost = 1200;
        HBox baggageRow = createFareLine("Baggage (" + baggageOption + ")", "₹" + String.format("%,.0f", bagCost));

        HBox taxRow = createFareLine("Taxes & fees", "Included");

        HBox totalRow = new HBox();
        totalRow.setAlignment(Pos.CENTER_LEFT);
        Label totalLabel = new Label("Total due");
        totalLabel.getStyleClass().add("fare-total-label");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label totalVal = new Label("₹" + String.format("%,.0f", totalFare));
        totalVal.getStyleClass().add("fare-total-value");
        totalRow.getChildren().addAll(totalLabel, spacer, totalVal);

        HBox secureRow = new HBox(6);
        secureRow.setAlignment(Pos.CENTER);
        secureRow.setPadding(new Insets(6, 0, 0, 0));
        Label secureText = new Label("Simulated gateway · ~15% decline test");
        secureText.getStyleClass().add("text-muted");
        secureRow.getChildren().addAll(Icons.create(Icons.LOCK, 13, "#94A3B8"), secureText);

        card.getChildren().addAll(title, baseRow, legroomRow, baggageRow, taxRow, new Separator(), totalRow, secureRow);
        return card;
    }

    private HBox createFareLine(String label, String value) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        Label lbl = new Label(label);
        lbl.getStyleClass().add("fare-row-label");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label val = new Label(value);
        val.getStyleClass().add("fare-row-value");
        row.getChildren().addAll(lbl, spacer, val);
        return row;
    }

    private void executePaymentSimulation() {
        inlineStatusLabel.setText("");

        if (selectedMethod == PaymentMethod.CREDIT_CARD || selectedMethod == PaymentMethod.DEBIT_CARD) {
            String cardNum = cardNumberField != null && cardNumberField.getText() != null
                    ? cardNumberField.getText().replaceAll("\\s+", "") : "";
            if (!cardNum.matches("\\d{16}")) {
                showPaymentError("Enter a valid 16-digit card number.");
                return;
            }
            String exp = cardExpiryField != null && cardExpiryField.getText() != null ? cardExpiryField.getText().trim() : "";
            if (!exp.matches("(0[1-9]|1[0-2])/\\d{2}")) {
                showPaymentError("Enter a valid expiry date (MM/YY).");
                return;
            }
            String cvv = cardCvvField != null && cardCvvField.getText() != null ? cardCvvField.getText().trim() : "";
            if (!cvv.matches("\\d{3}")) {
                showPaymentError("CVV must be 3 digits.");
                return;
            }
        } else if (selectedMethod == PaymentMethod.WALLET) {
            String upi = upiIdField != null && upiIdField.getText() != null ? upiIdField.getText().trim() : "";
            if (!upi.contains("@") || upi.length() < 4) {
                showPaymentError("Enter a valid UPI ID (e.g. mobile@upi).");
                return;
            }
        }

        inlineStatusLabel.setStyle("-fx-font-size: 12; -fx-font-weight: bold; -fx-text-fill: #1D4ED8;");
        inlineStatusLabel.setText("Authorizing payment...");
        payBtn.setDisable(true);
        retryBtn.setVisible(false);
        retryBtn.setManaged(false);

        new Thread(() -> {
            try {
                Payment payment = AeroReserveApp.paymentService.processPayment(selectedMethod, totalFare);

                Platform.runLater(() -> {
                    try {
                        String customerEmail = (AeroReserveApp.currentUser != null)
                                ? AeroReserveApp.currentUser.getEmail()
                                : "demo@example.com";

                        Booking booking = AeroReserveApp.bookingService.createBooking(
                            customerEmail, flight, passengers, seatNos, baggageOption
                        );
                        AeroReserveApp.bookingService.attachPayment(booking.getBookingRef(), payment);
                        AeroReserveApp.showScreen(new ConfirmationScreen(booking).getView());

                    } catch (SeatNotAvailableException | InvalidInputException ex) {
                        showPaymentError("Booking error: " + ex.getMessage());
                    }
                });

            } catch (PaymentFailedException ex) {
                Platform.runLater(() -> {
                    showPaymentError(ex.getMessage());
                    retryBtn.setVisible(true);
                    retryBtn.setManaged(true);
                });
            }
        }).start();
    }

    private void showPaymentError(String msg) {
        inlineStatusLabel.setStyle("-fx-font-size: 12; -fx-font-weight: bold; -fx-text-fill: #DC2626;");
        inlineStatusLabel.setText(msg);
        payBtn.setDisable(false);
    }

    public Parent getView() {
        return root;
    }
}
