package com.aeroreserve.ui;

import com.aeroreserve.model.Flight;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 * SearchScreen allows passengers to search for domestic flights.
 */
public class SearchScreen {

    private ScrollPane scrollPane;

    private ComboBox<String> fromCombo;
    private ComboBox<String> toCombo;
    private DatePicker datePicker;
    private Label passengerCountLabel;
    private Label errorLabel;

    private int passengers = 1;

    private final String[] CITIES = {
        "HYD - Hyderabad",
        "BOM - Mumbai",
        "DEL - Delhi",
        "BLR - Bengaluru",
        "MAA - Chennai",
        "CCU - Kolkata"
    };

    public SearchScreen() {
        if (AeroReserveApp.headerBar != null) {
            AeroReserveApp.headerBar.setActiveTab("SEARCH");
        }
        createUI();
    }

    private void createUI() {
        VBox root = new VBox(0);
        root.setAlignment(Pos.TOP_CENTER);

        // 1. Dark Slate Header Band
        VBox banner = new VBox(8);
        banner.getStyleClass().add("search-banner");
        banner.setAlignment(Pos.CENTER);

        Label bannerTitle = new Label("Where are you flying next?");
        bannerTitle.getStyleClass().add("search-banner-title");

        Label bannerSubtitle = new Label("Compare direct domestic fares, choose seats on the aircraft map, and download your boarding pass.");
        bannerSubtitle.getStyleClass().add("search-banner-subtitle");

        banner.getChildren().addAll(bannerTitle, bannerSubtitle);

        // 2. Elevated Search Card overlapping the header band
        VBox contentWrapper = new VBox(28);
        contentWrapper.setAlignment(Pos.TOP_CENTER);
        contentWrapper.setPadding(new Insets(-42, 40, 48, 40));

        VBox searchCard = new VBox(18);
        searchCard.getStyleClass().add("search-card");
        searchCard.setMaxWidth(1040);

        // Trip type header row
        HBox cardHeader = new HBox(16);
        cardHeader.setAlignment(Pos.CENTER_LEFT);

        RadioButton oneWayRadio = new RadioButton("One Way");
        oneWayRadio.setSelected(true);
        RadioButton roundTripRadio = new RadioButton("Round Trip");
        roundTripRadio.setDisable(true);
        Tooltip.install(roundTripRadio, new Tooltip("Domestic one-way routes currently enabled"));

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        Label routeNote = new Label("All prices include taxes & fees");
        routeNote.setStyle("-fx-font-size: 12; -fx-text-fill: #64748B;");

        cardHeader.getChildren().addAll(oneWayRadio, roundTripRadio, headerSpacer, routeNote);

        // Unified single-strip search bar (no nested double boxes)
        HBox unifiedBar = createUnifiedSearchBar();

        // Bottom row: validation error + popular routes + search CTA
        HBox actionRow = createActionRow();

        searchCard.getChildren().addAll(cardHeader, unifiedBar, actionRow);

        // 3. Popular Routes + Value Strip below card
        VBox popularSection = createPopularRoutesSection();
        popularSection.setMaxWidth(1040);

        HBox highlightsRow = createHighlightsStrip();
        highlightsRow.setMaxWidth(1040);

        contentWrapper.getChildren().addAll(searchCard, popularSection, highlightsRow);
        root.getChildren().addAll(banner, contentWrapper);

        scrollPane = new ScrollPane(root);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("scroll-transparent");
    }

    private HBox createUnifiedSearchBar() {
        HBox bar = new HBox(0);
        bar.getStyleClass().add("search-bar-unified");
        bar.setAlignment(Pos.CENTER_LEFT);

        // FROM cell
        VBox fromBox = new VBox(3);
        fromBox.getStyleClass().add("search-cell");
        Label fromTitle = new Label("FROM");
        fromTitle.getStyleClass().add("micro-label");
        fromCombo = new ComboBox<>();
        fromCombo.getItems().addAll(CITIES);
        fromCombo.setValue(CITIES[0]);
        fromCombo.getStyleClass().add("search-combo-seamless");
        fromCombo.setMaxWidth(Double.MAX_VALUE);
        fromBox.getChildren().addAll(fromTitle, fromCombo);
        HBox.setHgrow(fromBox, Priority.ALWAYS);

        // Swap button centered on divider
        StackPane swapZone = new StackPane();
        swapZone.setPadding(new Insets(0, 4, 0, 4));
        Region div1 = new Region();
        div1.getStyleClass().add("search-cell-divider");
        div1.setMaxHeight(Double.MAX_VALUE);

        Button swapBtn = new Button();
        swapBtn.setGraphic(Icons.create(Icons.SWAP, 15, "#334155"));
        swapBtn.getStyleClass().add("swap-btn");
        swapBtn.setTooltip(new Tooltip("Swap origin & destination"));
        swapBtn.setOnAction(e -> handleSwap());
        swapBtn.setOnMouseEntered(e -> swapBtn.setGraphic(Icons.create(Icons.SWAP, 15, "#FFFFFF")));
        swapBtn.setOnMouseExited(e -> swapBtn.setGraphic(Icons.create(Icons.SWAP, 15, "#334155")));
        swapZone.getChildren().addAll(div1, swapBtn);

        // TO cell
        VBox toBox = new VBox(3);
        toBox.getStyleClass().add("search-cell");
        Label toTitle = new Label("TO");
        toTitle.getStyleClass().add("micro-label");
        toCombo = new ComboBox<>();
        toCombo.getItems().addAll(CITIES);
        toCombo.setValue(CITIES[1]);
        toCombo.getStyleClass().add("search-combo-seamless");
        toCombo.setMaxWidth(Double.MAX_VALUE);
        toBox.getChildren().addAll(toTitle, toCombo);
        HBox.setHgrow(toBox, Priority.ALWAYS);

        Region div2 = new Region();
        div2.getStyleClass().add("search-cell-divider");
        div2.setMaxHeight(Double.MAX_VALUE);

        // DATE cell
        VBox dateBox = new VBox(3);
        dateBox.getStyleClass().add("search-cell");
        dateBox.setPrefWidth(205);
        Label dateTitle = new Label("DEPARTURE");
        dateTitle.getStyleClass().add("micro-label");
        datePicker = new DatePicker(LocalDate.of(2025, 12, 15));
        datePicker.getStyleClass().add("search-date-seamless");
        datePicker.setMaxWidth(Double.MAX_VALUE);
        dateBox.getChildren().addAll(dateTitle, datePicker);

        Region div3 = new Region();
        div3.getStyleClass().add("search-cell-divider");
        div3.setMaxHeight(Double.MAX_VALUE);

        // TRAVELLERS cell
        VBox passBox = new VBox(5);
        passBox.getStyleClass().add("search-cell");
        passBox.setMinWidth(165);
        Label passTitle = new Label("TRAVELLERS");
        passTitle.getStyleClass().add("micro-label");

        HBox counterBox = new HBox(10);
        counterBox.setAlignment(Pos.CENTER_LEFT);

        Button minusBtn = new Button("-");
        minusBtn.getStyleClass().add("stepper-btn");
        minusBtn.setOnAction(e -> {
            if (passengers > 1) {
                passengers--;
                updatePassengerLabel();
            }
        });

        passengerCountLabel = new Label("1 Adult");
        passengerCountLabel.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: #0F172A; -fx-min-width: 64; -fx-alignment: center;");

        Button plusBtn = new Button("+");
        plusBtn.getStyleClass().add("stepper-btn");
        plusBtn.setOnAction(e -> {
            if (passengers < 6) {
                passengers++;
                updatePassengerLabel();
            }
        });

        counterBox.getChildren().addAll(minusBtn, passengerCountLabel, plusBtn);
        passBox.getChildren().addAll(passTitle, counterBox);

        bar.getChildren().addAll(fromBox, swapZone, toBox, div2, dateBox, div3, passBox);
        return bar;
    }

    private void updatePassengerLabel() {
        passengerCountLabel.setText(passengers + (passengers == 1 ? " Adult" : " Adults"));
    }

    private void handleSwap() {
        String temp = fromCombo.getValue();
        fromCombo.setValue(toCombo.getValue());
        toCombo.setValue(temp);
    }

    private HBox createActionRow() {
        HBox row = new HBox(16);
        row.setAlignment(Pos.CENTER_LEFT);

        errorLabel = new Label();
        errorLabel.getStyleClass().add("label-error");
        errorLabel.setWrapText(true);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button searchBtn = new Button("Search Flights");
        searchBtn.setGraphic(Icons.create(Icons.SEARCH, 15, "#FFFFFF"));
        searchBtn.setGraphicTextGap(8);
        searchBtn.getStyleClass().add("btn-accent");
        searchBtn.setMinWidth(175);
        searchBtn.setOnAction(e -> handleSearch());

        row.getChildren().addAll(errorLabel, spacer, searchBtn);
        return row;
    }

    private VBox createPopularRoutesSection() {
        VBox box = new VBox(10);

        Label heading = new Label("Popular routes on 15 Dec 2025");
        heading.setStyle("-fx-font-size: 13; -fx-font-weight: bold; -fx-text-fill: #334155;");

        HBox pillsBox = new HBox(10);
        pillsBox.getChildren().addAll(
            createRoutePill("HYD → BOM", 0, 1),
            createRoutePill("BOM → DEL", 1, 2),
            createRoutePill("DEL → BLR", 2, 3),
            createRoutePill("BLR → MAA", 3, 4),
            createRoutePill("MAA → CCU", 4, 5),
            createRoutePill("HYD → DEL", 0, 2)
        );

        box.getChildren().addAll(heading, pillsBox);
        return box;
    }

    private Button createRoutePill(String label, int fromIndex, int toIndex) {
        Button btn = new Button(label);
        btn.getStyleClass().add("route-chip");
        btn.setOnAction(e -> {
            fromCombo.setValue(CITIES[fromIndex]);
            toCombo.setValue(CITIES[toIndex]);
            datePicker.setValue(LocalDate.of(2025, 12, 15));
            errorLabel.setText("");
        });
        return btn;
    }

    private HBox createHighlightsStrip() {
        HBox row = new HBox(18);
        row.setAlignment(Pos.CENTER);

        row.getChildren().addAll(
            createHighlightCard(Icons.SEAT, "Live 180-Seat Cabin Map",
                "Pick window, aisle, or rows 1–3 extra-legroom seats with instant availability."),
            createHighlightCard(Icons.TICKET, "Instant Boarding Pass & E-Ticket",
                "Receive a scannable boarding pass and archived text ticket right at checkout."),
            createHighlightCard(Icons.CHECK_CIRCLE, "Instant Seat Release",
                "Cancel any reservation from My Bookings and release seats back immediately.")
        );
        return row;
    }

    private VBox createHighlightCard(String iconPath, String title, String desc) {
        VBox card = new VBox(8);
        card.getStyleClass().add("card-sm");
        card.setPadding(new Insets(18, 20, 18, 20));
        HBox.setHgrow(card, Priority.ALWAYS);
        card.setPrefWidth(300);

        StackPane iconBadge = new StackPane(Icons.create(iconPath, 18, "#0F172A"));
        iconBadge.setMinSize(34, 34);
        iconBadge.setMaxSize(34, 34);
        iconBadge.setStyle("-fx-background-color: #F1F5F9; -fx-background-radius: 8;");

        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-font-size: 13; -fx-font-weight: bold; -fx-text-fill: #0F172A;");

        Label descLbl = new Label(desc);
        descLbl.setStyle("-fx-font-size: 12; -fx-text-fill: #64748B;");
        descLbl.setWrapText(true);

        card.getChildren().addAll(iconBadge, titleLbl, descLbl);
        return card;
    }

    private String extractCityCode(String comboValue) {
        if (comboValue == null || comboValue.length() < 3) return "";
        return comboValue.substring(0, 3).trim();
    }

    private void handleSearch() {
        errorLabel.setText("");

        String fromCode = extractCityCode(fromCombo.getValue());
        String toCode = extractCityCode(toCombo.getValue());

        if (fromCode.equalsIgnoreCase(toCode)) {
            errorLabel.setText("Origin and destination airports cannot be the same.");
            return;
        }

        LocalDate selectedDate = datePicker.getValue();
        if (selectedDate == null) {
            errorLabel.setText("Please select a departure date.");
            return;
        }

        String dateStr = selectedDate.toString();
        ArrayList<Flight> results = AeroReserveApp.flightService.searchFlights(fromCode, toCode, dateStr);

        AeroReserveApp.passengerCount = passengers;

        ResultsScreen resultsScreen = new ResultsScreen(fromCode, toCode, dateStr, passengers, results);
        AeroReserveApp.showScreen(resultsScreen.getView());
    }

    public Parent getView() {
        return scrollPane;
    }
}
