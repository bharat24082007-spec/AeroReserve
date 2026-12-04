package com.aeroreserve.ui;

import com.aeroreserve.model.Booking;
import com.aeroreserve.model.Booking.BookingStatus;
import com.aeroreserve.model.Passenger;
import com.aeroreserve.model.Seat;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.ArrayList;

/**
 * MyBookingsScreen displays all bookings for the logged-in customer.
 */
public class MyBookingsScreen {

    private ScrollPane scrollPane;
    private VBox bookingsListContainer;
    private TextField searchField;
    private ComboBox<String> statusFilter;
    private Label countBadge;

    public MyBookingsScreen() {
        if (AeroReserveApp.headerBar != null) {
            AeroReserveApp.headerBar.setActiveTab("BOOKINGS");
        }
        createUI();
    }

    private void createUI() {
        VBox root = new VBox(20);
        root.setPadding(new Insets(28, 40, 48, 40));
        root.setMaxWidth(1060);
        root.setAlignment(Pos.TOP_CENTER);

        // Header
        HBox headerRow = new HBox(12);
        headerRow.setAlignment(Pos.CENTER_LEFT);
        headerRow.setMaxWidth(1000);

        VBox titleCol = new VBox(3);
        HBox titleLine = new HBox(10);
        titleLine.setAlignment(Pos.CENTER_LEFT);

        Label pageTitle = new Label("My Bookings");
        pageTitle.getStyleClass().add("page-title");

        countBadge = new Label("0");
        countBadge.setStyle("-fx-background-color: #E2E8F0; -fx-text-fill: #0F172A; -fx-font-size: 12; " +
                "-fx-font-weight: bold; -fx-padding: 3 10; -fx-background-radius: 12;");

        titleLine.getChildren().addAll(pageTitle, countBadge);

        Label pageSubtitle = new Label("Manage upcoming flights, view boarding passes, and download e-tickets.");
        pageSubtitle.getStyleClass().add("text-secondary");
        titleCol.getChildren().addAll(titleLine, pageSubtitle);

        Region hSpacer = new Region();
        HBox.setHgrow(hSpacer, Priority.ALWAYS);

        Button bookNewBtn = new Button("Book Flight");
        bookNewBtn.setGraphic(Icons.create(Icons.PLUS, 14, "#FFFFFF"));
        bookNewBtn.setGraphicTextGap(6);
        bookNewBtn.getStyleClass().add("btn-accent");
        bookNewBtn.setOnAction(e -> AeroReserveApp.showScreen(new SearchScreen().getView()));

        headerRow.getChildren().addAll(titleCol, hSpacer, bookNewBtn);

        // Filter Bar
        HBox filterBar = new HBox(12);
        filterBar.setAlignment(Pos.CENTER_LEFT);
        filterBar.setMaxWidth(1000);
        filterBar.getStyleClass().add("card-sm");

        filterBar.getChildren().add(Icons.create(Icons.SEARCH, 15, "#64748B"));

        searchField = new TextField();
        searchField.setPromptText("Search by PNR (ARB-00001), flight, airline, or airport code...");
        searchField.getStyleClass().add("text-input-custom");
        HBox.setHgrow(searchField, Priority.ALWAYS);
        searchField.textProperty().addListener((obs, oldVal, newVal) -> refreshBookings());

        statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll("All Statuses", "Confirmed Only", "Cancelled Only");
        statusFilter.setValue("All Statuses");
        statusFilter.getStyleClass().add("combo-custom");
        statusFilter.setPrefWidth(165);
        statusFilter.setOnAction(e -> refreshBookings());

        filterBar.getChildren().addAll(searchField, statusFilter);

        bookingsListContainer = new VBox(14);
        bookingsListContainer.setMaxWidth(1000);
        bookingsListContainer.setAlignment(Pos.TOP_CENTER);

        refreshBookings();

        root.getChildren().addAll(headerRow, filterBar, bookingsListContainer);

        scrollPane = new ScrollPane(root);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("scroll-transparent");
    }

    private void refreshBookings() {
        bookingsListContainer.getChildren().clear();

        if (AeroReserveApp.currentUser == null) return;

        String userEmail = AeroReserveApp.currentUser.getEmail();
        ArrayList<Booking> userBookings = AeroReserveApp.bookingService.getBookingsByCustomer(userEmail);

        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        String selectedStatus = statusFilter.getValue();

        ArrayList<Booking> filtered = new ArrayList<>();
        for (Booking b : userBookings) {
            if ("Confirmed Only".equals(selectedStatus) && b.getStatus() != BookingStatus.CONFIRMED) continue;
            if ("Cancelled Only".equals(selectedStatus) && b.getStatus() != BookingStatus.CANCELLED) continue;

            if (!query.isEmpty()) {
                boolean match = b.getBookingRef().toLowerCase().contains(query)
                        || b.getFlight().getFlightNo().toLowerCase().contains(query)
                        || b.getFlight().getFrom().toLowerCase().contains(query)
                        || b.getFlight().getTo().toLowerCase().contains(query)
                        || b.getFlight().getAirline().toLowerCase().contains(query);
                if (!match) continue;
            }
            filtered.add(b);
        }

        countBadge.setText(filtered.size() + (filtered.size() == 1 ? " Booking" : " Bookings"));

        if (filtered.isEmpty()) {
            bookingsListContainer.getChildren().add(buildEmptyState(userBookings.isEmpty()));
            return;
        }

        for (Booking booking : filtered) {
            bookingsListContainer.getChildren().add(buildBookingCard(booking));
        }
    }

    private VBox buildBookingCard(Booking booking) {
        VBox card = new VBox(14);
        card.getStyleClass().add("booking-row-card");

        // Top Row
        HBox topRow = new HBox(10);
        topRow.setAlignment(Pos.CENTER_LEFT);

        Label pnrBadge = new Label(booking.getBookingRef());
        pnrBadge.getStyleClass().add("badge-pnr");

        Label statusChip = new Label(booking.getStatus().name());
        statusChip.getStyleClass().add(booking.getStatus() == BookingStatus.CONFIRMED ? "chip-confirmed" : "chip-cancelled");

        HBox datePill = new HBox(5);
        datePill.setAlignment(Pos.CENTER);
        datePill.getStyleClass().add("badge-route");
        datePill.getChildren().addAll(
            Icons.create(Icons.CALENDAR, 12, "#475569"),
            new Label(booking.getFlight().getDate()) {{
                setStyle("-fx-font-size: 11; -fx-font-weight: bold; -fx-text-fill: #334155;");
            }}
        );

        Region spacerTop = new Region();
        HBox.setHgrow(spacerTop, Priority.ALWAYS);

        Label fareVal = new Label("₹" + String.format("%,.0f", booking.getTotalFare()));
        fareVal.setStyle("-fx-font-size: 19; -fx-font-weight: bold; -fx-text-fill: #0F172A;");

        topRow.getChildren().addAll(pnrBadge, statusChip, datePill, spacerTop, fareVal);

        // Middle Route Row
        HBox routeRow = new HBox(20);
        routeRow.setAlignment(Pos.CENTER_LEFT);

        VBox airlineBox = new VBox(4);
        airlineBox.setMinWidth(115);
        airlineBox.getChildren().addAll(
            UiComponents.createAirlineBadge(booking.getFlight().getAirline()),
            new Label(booking.getFlight().getFlightNo()) {{
                setStyle("-fx-font-size: 12; -fx-font-weight: bold; -fx-text-fill: #64748B;");
            }}
        );

        VBox depBox = new VBox(1);
        Label depTime = new Label(booking.getFlight().getDepartureTime());
        depTime.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        Label depCity = new Label(booking.getFlight().getFrom());
        depCity.setStyle("-fx-font-size: 12; -fx-font-weight: bold; -fx-text-fill: #64748B;");
        depBox.getChildren().addAll(depTime, depCity);

        VBox trackBox = UiComponents.createFlightTrack(booking.getFlight().getDurationString(), "Non-stop", "#0F172A");

        VBox arrBox = new VBox(1);
        Label arrTime = new Label(booking.getFlight().getArrivalTime());
        arrTime.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        Label arrCity = new Label(booking.getFlight().getTo());
        arrCity.setStyle("-fx-font-size: 12; -fx-font-weight: bold; -fx-text-fill: #64748B;");
        arrBox.getChildren().addAll(arrTime, arrCity);

        routeRow.getChildren().addAll(airlineBox, depBox, trackBox, arrBox);

        // Passenger & Baggage Chips
        HBox paxBox = new HBox(8);
        paxBox.setAlignment(Pos.CENTER_LEFT);

        ArrayList<Passenger> passengers = booking.getPassengers();
        ArrayList<Seat> seats = booking.getSeats();
        for (int i = 0; i < passengers.size(); i++) {
            String pName = passengers.get(i).getName();
            String sNo = (i < seats.size()) ? seats.get(i).getSeatNo() : "N/A";

            HBox pChip = new HBox(5);
            pChip.setAlignment(Pos.CENTER);
            pChip.setStyle("-fx-background-color: #F8FAFC; -fx-border-color: #E2E8F0; -fx-border-width: 1; " +
                    "-fx-border-radius: 5; -fx-background-radius: 5; -fx-padding: 4 9;");
            pChip.getChildren().addAll(
                Icons.create(Icons.USER, 11, "#475569"),
                new Label(pName + " · " + sNo) {{
                    setStyle("-fx-text-fill: #0F172A; -fx-font-size: 11; -fx-font-weight: bold;");
                }}
            );
            paxBox.getChildren().add(pChip);
        }

        HBox bagChip = new HBox(5);
        bagChip.setAlignment(Pos.CENTER);
        bagChip.setStyle("-fx-background-color: #FFFBEB; -fx-border-color: #FDE68A; -fx-border-width: 1; " +
                "-fx-border-radius: 5; -fx-background-radius: 5; -fx-padding: 4 9;");
        bagChip.getChildren().addAll(
            Icons.create(Icons.LUGGAGE, 11, "#92400E"),
            new Label(booking.getBaggageOption()) {{
                setStyle("-fx-text-fill: #92400E; -fx-font-size: 11; -fx-font-weight: bold;");
            }}
        );
        paxBox.getChildren().add(bagChip);

        // Action Row
        HBox actionsRow = new HBox(10);
        actionsRow.setAlignment(Pos.CENTER_RIGHT);

        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            Button boardingPassBtn = new Button("Boarding Pass");
            boardingPassBtn.getStyleClass().add("btn-primary");
            boardingPassBtn.setOnAction(e -> AeroReserveApp.showScreen(new ConfirmationScreen(booking).getView()));

            Button eTicketBtn = new Button("View E-Ticket");
            eTicketBtn.getStyleClass().add("btn-outline");
            eTicketBtn.setOnAction(e -> UiComponents.showTicketDialog(booking, "E-Ticket — " + booking.getBookingRef()));

            Button cancelBtn = new Button("Cancel");
            cancelBtn.getStyleClass().add("btn-danger");
            cancelBtn.setOnAction(e -> handleCancellation(booking));

            actionsRow.getChildren().addAll(boardingPassBtn, eTicketBtn, cancelBtn);
        } else {
            Label cancelledNote = new Label("Reservation cancelled · seats released");
            cancelledNote.setStyle("-fx-text-fill: #991B1B; -fx-font-size: 12;");

            Region cancelSpacer = new Region();
            HBox.setHgrow(cancelSpacer, Priority.ALWAYS);

            Button eTicketBtn = new Button("View Archive Ticket");
            eTicketBtn.getStyleClass().add("btn-outline");
            eTicketBtn.setOnAction(e -> UiComponents.showTicketDialog(booking, "E-Ticket Archive — " + booking.getBookingRef()));

            actionsRow.getChildren().addAll(cancelledNote, cancelSpacer, eTicketBtn);
        }

        card.getChildren().addAll(topRow, new Separator(), routeRow, paxBox, actionsRow);
        return card;
    }

    private void handleCancellation(Booking booking) {
        StringBuilder seatList = new StringBuilder();
        for (Seat s : booking.getSeats()) {
            if (seatList.length() > 0) seatList.append(", ");
            seatList.append(s.getSeatNo());
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Cancellation");
        confirmAlert.setHeaderText("Cancel Booking " + booking.getBookingRef() + "?");
        confirmAlert.setContentText(
            "Flight: " + booking.getFlight().getFlightNo() + " (" + booking.getFlight().getFrom() + " → " + booking.getFlight().getTo() + ")\n" +
            "Seats to release: " + seatList + "\n\n" +
            "Seats will be returned to inventory immediately."
        );

        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    AeroReserveApp.bookingService.cancelBooking(booking.getBookingRef());
                    refreshBookings();
                } catch (Exception ex) {
                    Alert errAlert = new Alert(Alert.AlertType.ERROR);
                    errAlert.setTitle("Cancellation Failed");
                    errAlert.setContentText(ex.getMessage());
                    errAlert.showAndWait();
                }
            }
        });
    }

    private VBox buildEmptyState(boolean isCompletelyEmpty) {
        VBox emptyCard = new VBox(14);
        emptyCard.getStyleClass().add("empty-state-card");
        emptyCard.setMaxWidth(800);

        emptyCard.getChildren().add(Icons.create(Icons.TICKET, 36, "#94A3B8"));

        Label titleLbl = new Label(isCompletelyEmpty ? "No bookings yet" : "No matching bookings");
        titleLbl.getStyleClass().add("empty-state-title");

        Label descLbl = new Label(isCompletelyEmpty
            ? "Search domestic routes and reserve your seats to see your trips here."
            : "No bookings match your current search or status filter."
        );
        descLbl.getStyleClass().add("empty-state-desc");
        descLbl.setWrapText(true);

        emptyCard.getChildren().addAll(titleLbl, descLbl);

        if (isCompletelyEmpty) {
            Button bookBtn = new Button("Search Flights");
            bookBtn.getStyleClass().add("btn-accent");
            bookBtn.setOnAction(e -> AeroReserveApp.showScreen(new SearchScreen().getView()));
            emptyCard.getChildren().add(bookBtn);
        }

        return emptyCard;
    }

    public ScrollPane getView() {
        return scrollPane;
    }
}
