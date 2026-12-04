package com.aeroreserve.ui;

import com.aeroreserve.model.Booking;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;

/**
 * ConfirmationScreen displays the issued boarding pass and e-ticket actions.
 */
public class ConfirmationScreen {

    private ScrollPane scrollPane;
    private final Booking booking;

    public ConfirmationScreen(Booking booking) {
        this.booking = booking;
        createUI();
    }

    private void createUI() {
        VBox contentBox = new VBox(20);
        contentBox.setAlignment(Pos.TOP_CENTER);
        contentBox.setPadding(new Insets(24, 32, 44, 32));

        // Step bar + Confirmation header
        HBox stepWrapper = new HBox(UiComponents.createStepBar(4));
        stepWrapper.setAlignment(Pos.CENTER);
        stepWrapper.setMaxWidth(680);

        HBox titleBox = new HBox(12);
        titleBox.setAlignment(Pos.CENTER);
        StackPane okBadge = new StackPane(Icons.create(Icons.CHECK_CIRCLE, 26, "#059669"));
        VBox titleText = new VBox(2);
        Label title = new Label("Booking Confirmed");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Your boarding pass is ready. A copy of your e-ticket has been saved.");
        subtitle.getStyleClass().add("text-secondary");
        titleText.getChildren().addAll(title, subtitle);
        titleBox.getChildren().addAll(okBadge, titleText);

        VBox boardingPass = createBoardingPassCard();
        HBox ticketActionsCard = createTicketNoticeCard();

        contentBox.getChildren().addAll(stepWrapper, titleBox, boardingPass, ticketActionsCard);

        scrollPane = new ScrollPane(contentBox);
        scrollPane.getStyleClass().add("scroll-transparent");
        scrollPane.setFitToWidth(true);
    }

    private VBox createBoardingPassCard() {
        VBox pass = new VBox(0);
        pass.getStyleClass().add("boarding-pass");
        pass.setMaxWidth(680);

        // Top Dark Slate Section
        VBox topSection = new VBox(16);
        topSection.getStyleClass().add("bp-top-section");

        HBox topRow = new HBox(10);
        topRow.setAlignment(Pos.CENTER_LEFT);
        topRow.getChildren().add(Icons.create(Icons.PLANE_RIGHT, 15, "#EA580C"));

        Label airlineTag = new Label(booking.getFlight().getAirline().toUpperCase() + "  ·  BOARDING PASS");
        airlineTag.setStyle("-fx-text-fill: #E2E8F0; -fx-font-weight: bold; -fx-font-size: 11;");

        Region spacer1 = new Region();
        HBox.setHgrow(spacer1, Priority.ALWAYS);

        HBox confirmedChip = new HBox(5);
        confirmedChip.setAlignment(Pos.CENTER);
        confirmedChip.getStyleClass().add("chip-confirmed");
        confirmedChip.getChildren().addAll(
            Icons.create(Icons.CHECK, 11, "#065F46"),
            new Label("CONFIRMED") {{
                setStyle("-fx-text-fill: #065F46; -fx-font-size: 11; -fx-font-weight: bold;");
            }}
        );

        topRow.getChildren().addAll(airlineTag, spacer1, confirmedChip);

        // Airport Codes Row
        HBox airportRow = new HBox(20);
        airportRow.setAlignment(Pos.CENTER);
        airportRow.setPadding(new Insets(6, 0, 6, 0));

        VBox originBox = new VBox(2);
        originBox.setAlignment(Pos.CENTER_LEFT);
        Label fromCode = new Label(booking.getFlight().getFrom());
        fromCode.getStyleClass().add("bp-airport-code");
        Label fromCity = new Label(UiComponents.getCityName(booking.getFlight().getFrom()));
        fromCity.getStyleClass().add("bp-airport-name");
        originBox.getChildren().addAll(fromCode, fromCity);

        Region spacerA = new Region();
        HBox.setHgrow(spacerA, Priority.ALWAYS);

        VBox flightArrowBox = new VBox(4);
        flightArrowBox.setAlignment(Pos.CENTER);
        flightArrowBox.getChildren().add(Icons.create(Icons.PLANE_RIGHT, 22, "#EA580C"));
        Label nonStop = new Label(booking.getFlight().getDurationString() + " · NON-STOP");
        nonStop.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 10; -fx-font-weight: bold;");
        flightArrowBox.getChildren().add(nonStop);

        Region spacerB = new Region();
        HBox.setHgrow(spacerB, Priority.ALWAYS);

        VBox destBox = new VBox(2);
        destBox.setAlignment(Pos.CENTER_RIGHT);
        Label toCode = new Label(booking.getFlight().getTo());
        toCode.getStyleClass().add("bp-airport-code");
        Label toCity = new Label(UiComponents.getCityName(booking.getFlight().getTo()));
        toCity.getStyleClass().add("bp-airport-name");
        destBox.getChildren().addAll(toCode, toCity);

        airportRow.getChildren().addAll(originBox, spacerA, flightArrowBox, spacerB, destBox);

        HBox subRow = new HBox(32);
        subRow.setAlignment(Pos.CENTER_LEFT);
        subRow.setPadding(new Insets(4, 0, 0, 0));
        subRow.getChildren().addAll(
            createHeaderMetaTag("FLIGHT", booking.getFlight().getFlightNo()),
            createHeaderMetaTag("DATE", booking.getFlight().getDate()),
            createHeaderMetaTag("PNR REFERENCE", booking.getBookingRef())
        );

        topSection.getChildren().addAll(topRow, airportRow, subRow);

        // Perforated Tear-Off Line with circular notches
        HBox tearOffLine = createDashedTearOffLine();

        // Bottom White Stub Section
        VBox bottomSection = new VBox(18);
        bottomSection.getStyleClass().add("bp-bottom-section");

        GridPane paxGrid = new GridPane();
        paxGrid.setHgap(32);
        paxGrid.setVgap(16);

        StringBuilder namesBuilder = new StringBuilder();
        for (int i = 0; i < booking.getPassengers().size(); i++) {
            if (i > 0) namesBuilder.append(", ");
            namesBuilder.append(booking.getPassengers().get(i).getName());
        }

        StringBuilder seatsBuilder = new StringBuilder();
        for (int i = 0; i < booking.getSeats().size(); i++) {
            if (i > 0) seatsBuilder.append(", ");
            seatsBuilder.append(booking.getSeats().get(i).getSeatNo());
        }

        paxGrid.add(createFieldCell("PASSENGER(S)", namesBuilder.toString()), 0, 0);
        paxGrid.add(createFieldCell("SEAT(S)", seatsBuilder.toString()), 1, 0);
        paxGrid.add(createFieldCell("GATE", "4B"), 2, 0);
        paxGrid.add(createFieldCell("BOARDING", "T-40 min"), 3, 0);

        paxGrid.add(createFieldCell("DEPARTURE", booking.getFlight().getDepartureTime()), 0, 1);
        paxGrid.add(createFieldCell("ARRIVAL", booking.getFlight().getArrivalTime()), 1, 1);
        paxGrid.add(createFieldCell("CABIN", "Economy (Y)"), 2, 1);
        paxGrid.add(createFieldCell("BAGGAGE", booking.getBaggageOption()), 3, 1);

        HBox paymentRow = new HBox(16);
        paymentRow.setAlignment(Pos.CENTER_LEFT);
        paymentRow.setStyle("-fx-background-color: #F8FAFC; -fx-padding: 10 14; -fx-background-radius: 8; " +
                "-fx-border-color: #E2E8F0; -fx-border-width: 1; -fx-border-radius: 8;");

        String method = booking.getPayment() != null ? booking.getPayment().getMethod().toString().replace('_', ' ') : "Credit Card";
        Label payLabel = new Label("Paid via " + method);
        payLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155; -fx-font-size: 12;");

        Region paySpacer = new Region();
        HBox.setHgrow(paySpacer, Priority.ALWAYS);

        Label amtLabel = new Label("Total: ₹" + String.format("%,.0f", booking.getTotalFare()));
        amtLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #0F172A; -fx-font-size: 13;");

        paymentRow.getChildren().addAll(payLabel, paySpacer, amtLabel);
        bottomSection.getChildren().addAll(paxGrid, paymentRow);

        VBox barcodeStrip = createBarcodeStrip();

        pass.getChildren().addAll(topSection, tearOffLine, bottomSection, barcodeStrip);
        return pass;
    }

    private HBox createDashedTearOffLine() {
        HBox lineBox = new HBox(0);
        lineBox.setAlignment(Pos.CENTER);
        lineBox.setStyle("-fx-background-color: #FFFFFF;");

        Circle leftNotch = new Circle(9, Color.web("#F6F7F9"));
        leftNotch.setTranslateX(-9);

        Region dashedLine = new Region();
        dashedLine.setStyle("-fx-border-color: #CBD5E1; -fx-border-style: dashed; -fx-border-width: 1.5 0 0 0; -fx-pref-height: 1; -fx-max-height: 1;");
        HBox.setHgrow(dashedLine, Priority.ALWAYS);

        Circle rightNotch = new Circle(9, Color.web("#F6F7F9"));
        rightNotch.setTranslateX(9);

        lineBox.getChildren().addAll(leftNotch, dashedLine, rightNotch);
        return lineBox;
    }

    private VBox createBarcodeStrip() {
        VBox strip = new VBox(6);
        strip.getStyleClass().add("bp-barcode-strip");
        strip.setAlignment(Pos.CENTER);

        HBox barcodeRow = new HBox(2);
        barcodeRow.setAlignment(Pos.CENTER);

        int[] stripePattern = {
            2, 1, 4, 1, 2, 3, 1, 2, 4, 1, 3, 2, 1, 4, 2, 1, 3, 1, 4, 2,
            1, 3, 2, 4, 1, 2, 3, 1, 4, 2, 1, 3, 2, 1, 4, 3, 1, 2, 4, 1,
            3, 1, 2, 4, 1, 3, 2, 1, 4, 2, 1, 3, 1, 4, 2, 1, 3, 2, 4, 1
        };

        for (int width : stripePattern) {
            Rectangle stripe = new Rectangle(width, 22);
            stripe.setFill(Color.web("#F8FAFC"));
            barcodeRow.getChildren().add(stripe);
        }

        Label barcodeCode = new Label("* " + booking.getBookingRef() + " *");
        barcodeCode.setStyle("-fx-text-fill: #94A3B8; -fx-font-family: 'Consolas', monospace; -fx-font-size: 11;");

        strip.getChildren().addAll(barcodeRow, barcodeCode);
        return strip;
    }

    private HBox createTicketNoticeCard() {
        HBox card = new HBox(14);
        card.getStyleClass().add("card-sm");
        card.setMaxWidth(680);
        card.setAlignment(Pos.CENTER_LEFT);

        String ticketFilePath = "data/ticket_" + booking.getBookingRef() + ".txt";

        HBox info = new HBox(10);
        info.setAlignment(Pos.CENTER_LEFT);
        info.getChildren().add(Icons.create(Icons.FILE_TEXT, 18, "#0F172A"));

        VBox textCol = new VBox(2);
        Label noticeTitle = new Label("E-ticket saved");
        noticeTitle.setStyle("-fx-font-size: 13; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        Label pathLabel = new Label(ticketFilePath);
        pathLabel.setStyle("-fx-font-family: 'Consolas', monospace; -fx-font-size: 11; -fx-text-fill: #64748B;");
        textCol.getChildren().addAll(noticeTitle, pathLabel);
        info.getChildren().add(textCol);

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        Button viewFileBtn = new Button("View E-Ticket");
        viewFileBtn.getStyleClass().add("btn-outline");
        viewFileBtn.setOnAction(e -> UiComponents.showTicketDialog(booking, "E-Ticket — " + booking.getBookingRef()));

        Button myBookingsBtn = new Button("My Bookings");
        myBookingsBtn.getStyleClass().add("btn-primary");
        myBookingsBtn.setOnAction(e -> AeroReserveApp.showScreen(new MyBookingsScreen().getView()));

        Button bookAnotherBtn = new Button("Book Another");
        bookAnotherBtn.getStyleClass().add("btn-accent");
        bookAnotherBtn.setOnAction(e -> AeroReserveApp.showScreen(new SearchScreen().getView()));

        card.getChildren().addAll(info, sp, viewFileBtn, myBookingsBtn, bookAnotherBtn);
        return card;
    }

    private VBox createFieldCell(String label, String value) {
        VBox cell = new VBox(2);
        Label lbl = new Label(label);
        lbl.getStyleClass().add("bp-field-label");
        Label val = new Label(value);
        val.getStyleClass().add("bp-field-value");
        val.setWrapText(true);
        cell.getChildren().addAll(lbl, val);
        return cell;
    }

    private VBox createHeaderMetaTag(String label, String value) {
        VBox box = new VBox(1);
        Label lbl = new Label(label);
        lbl.setStyle("-fx-font-size: 10; -fx-text-fill: #94A3B8; -fx-font-weight: bold;");
        Label val = new Label(value);
        val.setStyle("-fx-font-size: 13; -fx-text-fill: #FFFFFF; -fx-font-weight: bold;");
        box.getChildren().addAll(lbl, val);
        return box;
    }

    public Parent getView() {
        return scrollPane;
    }
}
