package com.aeroreserve.ui;

import com.aeroreserve.model.Flight;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.Slider;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;

/**
 * ResultsScreen displays available flights matching the user's search.
 */
public class ResultsScreen {

    private BorderPane root;

    private final String fromCode;
    private final String toCode;
    private final String travelDate;
    private final int passengerCount;

    private final ArrayList<Flight> masterFlights;
    private final ArrayList<Flight> displayedFlights;

    private Slider priceSlider;
    private Label priceSliderValueLabel;
    private CheckBox earlyMorningCheck;
    private CheckBox morningCheck;
    private CheckBox afternoonCheck;
    private CheckBox eveningCheck;
    private ArrayList<CheckBox> airlineCheckBoxes;

    private Button cheapestTab;
    private Button fastestTab;
    private Button earliestTab;
    private String currentSort = "CHEAPEST";

    private VBox flightsContainer;
    private Label resultsCountLabel;

    public ResultsScreen(String fromCode, String toCode, String travelDate,
                         int passengerCount, ArrayList<Flight> flights) {
        this.fromCode = fromCode;
        this.toCode = toCode;
        this.travelDate = travelDate;
        this.passengerCount = passengerCount;
        this.masterFlights = new ArrayList<>(flights);
        this.displayedFlights = new ArrayList<>(flights);

        createUI();
        applyFiltersAndSort();
    }

    private void createUI() {
        root = new BorderPane();
        root.setPadding(new Insets(20, 32, 24, 32));

        root.setTop(createTopBar());

        HBox contentBox = new HBox(24);
        contentBox.setPadding(new Insets(18, 0, 0, 0));

        VBox sidebar = createFilterSidebar();
        VBox resultsColumn = createResultsColumn();
        HBox.setHgrow(resultsColumn, Priority.ALWAYS);

        contentBox.getChildren().addAll(sidebar, resultsColumn);
        root.setCenter(contentBox);
    }

    private HBox createTopBar() {
        HBox topBar = new HBox(14);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.getStyleClass().add("card-sm");

        Button modifyBtn = new Button("Modify");
        modifyBtn.setGraphic(Icons.create(Icons.ARROW_LEFT, 13, "#334155"));
        modifyBtn.setGraphicTextGap(6);
        modifyBtn.getStyleClass().add("btn-outline");
        modifyBtn.setOnAction(e -> AeroReserveApp.showScreen(new SearchScreen().getView()));

        VBox routeInfo = new VBox(2);
        Label routeLabel = new Label(fromCode + "  →  " + toCode);
        routeLabel.setStyle("-fx-font-size: 16; -fx-font-weight: bold; -fx-text-fill: #0F172A;");

        Label subLabel = new Label(
                UiComponents.getCityName(fromCode) + " to " + UiComponents.getCityName(toCode) +
                "  ·  " + travelDate + "  ·  " + passengerCount +
                (passengerCount > 1 ? " Travellers" : " Traveller")
        );
        subLabel.setStyle("-fx-font-size: 12; -fx-text-fill: #64748B;");
        routeInfo.getChildren().addAll(routeLabel, subLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox stepBar = UiComponents.createStepBar(1);

        topBar.getChildren().addAll(modifyBtn, routeInfo, spacer, stepBar);
        return topBar;
    }

    private VBox createFilterSidebar() {
        VBox sidebar = new VBox(18);
        sidebar.getStyleClass().add("filter-sidebar");

        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("Filters");
        title.getStyleClass().add("filter-section-title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button resetBtn = new Button("Reset all");
        resetBtn.getStyleClass().add("btn-link");
        resetBtn.setOnAction(e -> resetFilters());
        header.getChildren().addAll(title, spacer, resetBtn);

        // Price Filter
        VBox priceBox = new VBox(8);
        double maxFare = computeMaxFare();
        HBox priceHeader = new HBox();
        priceHeader.setAlignment(Pos.CENTER_LEFT);
        Label priceTitle = new Label("Max fare");
        priceTitle.getStyleClass().add("field-label");
        Region pSpacer = new Region();
        HBox.setHgrow(pSpacer, Priority.ALWAYS);
        priceSliderValueLabel = new Label("₹" + (int) maxFare);
        priceSliderValueLabel.setStyle("-fx-font-size: 12; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
        priceHeader.getChildren().addAll(priceTitle, pSpacer, priceSliderValueLabel);

        priceSlider = new Slider(1500, Math.max(10000, maxFare), maxFare);
        priceSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            priceSliderValueLabel.setText("₹" + newVal.intValue());
            applyFiltersAndSort();
        });
        priceBox.getChildren().addAll(priceHeader, priceSlider);

        // Departure Time Filter
        VBox timeBox = new VBox(8);
        Label timeTitle = new Label("Departure time");
        timeTitle.getStyleClass().add("field-label");

        earlyMorningCheck = new CheckBox("Before 06:00");
        morningCheck      = new CheckBox("06:00 – 12:00");
        afternoonCheck    = new CheckBox("12:00 – 18:00");
        eveningCheck      = new CheckBox("After 18:00");

        earlyMorningCheck.setOnAction(e -> applyFiltersAndSort());
        morningCheck.setOnAction(e -> applyFiltersAndSort());
        afternoonCheck.setOnAction(e -> applyFiltersAndSort());
        eveningCheck.setOnAction(e -> applyFiltersAndSort());

        timeBox.getChildren().addAll(timeTitle, earlyMorningCheck, morningCheck, afternoonCheck, eveningCheck);

        // Airline Filter
        VBox airlineBox = new VBox(8);
        Label airlineTitle = new Label("Airlines");
        airlineTitle.getStyleClass().add("field-label");

        airlineCheckBoxes = new ArrayList<>();
        Set<String> airlines = new HashSet<>();
        for (Flight f : masterFlights) {
            airlines.add(f.getAirline());
        }
        if (airlines.isEmpty()) {
            airlines.add("IndiGo");
            airlines.add("Air India");
            airlines.add("SpiceJet");
            airlines.add("Vistara");
        }

        airlineBox.getChildren().add(airlineTitle);
        for (String airline : airlines) {
            CheckBox cb = new CheckBox(airline);
            cb.setSelected(true);
            cb.setOnAction(e -> applyFiltersAndSort());
            airlineCheckBoxes.add(cb);
            airlineBox.getChildren().add(cb);
        }

        sidebar.getChildren().addAll(header, new Separator(), priceBox, new Separator(), timeBox, new Separator(), airlineBox);
        return sidebar;
    }

    private VBox createResultsColumn() {
        VBox col = new VBox(14);

        HBox toolbar = new HBox(16);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        resultsCountLabel = new Label();
        resultsCountLabel.setStyle("-fx-font-size: 13; -fx-font-weight: bold; -fx-text-fill: #334155;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox sortBar = createSortTabBar();

        toolbar.getChildren().addAll(resultsCountLabel, spacer, sortBar);

        flightsContainer = new VBox(12);
        ScrollPane scrollPane = new ScrollPane(flightsContainer);
        scrollPane.getStyleClass().add("scroll-transparent");
        scrollPane.setFitToWidth(true);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        col.getChildren().addAll(toolbar, scrollPane);
        return col;
    }

    private HBox createSortTabBar() {
        HBox bar = new HBox(4);
        bar.getStyleClass().add("sort-tab-bar");

        cheapestTab = new Button("Cheapest");
        cheapestTab.getStyleClass().addAll("sort-tab", "sort-tab-active");
        cheapestTab.setOnAction(e -> setSort("CHEAPEST"));

        fastestTab = new Button("Fastest");
        fastestTab.getStyleClass().add("sort-tab");
        fastestTab.setOnAction(e -> setSort("FASTEST"));

        earliestTab = new Button("Earliest");
        earliestTab.getStyleClass().add("sort-tab");
        earliestTab.setOnAction(e -> setSort("EARLIEST"));

        bar.getChildren().addAll(cheapestTab, fastestTab, earliestTab);
        return bar;
    }

    private void setSort(String sortType) {
        this.currentSort = sortType;

        cheapestTab.getStyleClass().remove("sort-tab-active");
        fastestTab.getStyleClass().remove("sort-tab-active");
        earliestTab.getStyleClass().remove("sort-tab-active");

        if ("CHEAPEST".equals(sortType)) cheapestTab.getStyleClass().add("sort-tab-active");
        else if ("FASTEST".equals(sortType)) fastestTab.getStyleClass().add("sort-tab-active");
        else if ("EARLIEST".equals(sortType)) earliestTab.getStyleClass().add("sort-tab-active");

        applyFiltersAndSort();
    }

    private void resetFilters() {
        double maxFare = computeMaxFare();
        priceSlider.setValue(maxFare);
        earlyMorningCheck.setSelected(false);
        morningCheck.setSelected(false);
        afternoonCheck.setSelected(false);
        eveningCheck.setSelected(false);

        for (CheckBox cb : airlineCheckBoxes) {
            cb.setSelected(true);
        }
        applyFiltersAndSort();
    }

    private double computeMaxFare() {
        double max = 6000;
        for (Flight f : masterFlights) {
            if (f.getPrice() > max) max = f.getPrice();
        }
        return max;
    }

    private void applyFiltersAndSort() {
        displayedFlights.clear();

        double maxPriceAllowed = priceSlider != null ? priceSlider.getValue() : Double.MAX_VALUE;

        boolean anyTimeFilter = earlyMorningCheck != null && (
            earlyMorningCheck.isSelected() || morningCheck.isSelected() ||
            afternoonCheck.isSelected() || eveningCheck.isSelected()
        );

        Set<String> allowedAirlines = new HashSet<>();
        if (airlineCheckBoxes != null) {
            for (CheckBox cb : airlineCheckBoxes) {
                if (cb.isSelected()) allowedAirlines.add(cb.getText());
            }
        }

        for (Flight f : masterFlights) {
            if (f.getPrice() > maxPriceAllowed) continue;
            if (!allowedAirlines.contains(f.getAirline())) continue;

            if (anyTimeFilter) {
                int depHour = Integer.parseInt(f.getDepartureTime().split(":")[0]);
                boolean matches = false;
                if (earlyMorningCheck.isSelected() && depHour < 6) matches = true;
                if (morningCheck.isSelected() && depHour >= 6 && depHour < 12) matches = true;
                if (afternoonCheck.isSelected() && depHour >= 12 && depHour < 18) matches = true;
                if (eveningCheck.isSelected() && depHour >= 18) matches = true;
                if (!matches) continue;
            }

            displayedFlights.add(f);
        }

        if ("CHEAPEST".equals(currentSort)) {
            Collections.sort(displayedFlights, Comparator.comparingDouble(Flight::getPrice));
        } else if ("FASTEST".equals(currentSort)) {
            Collections.sort(displayedFlights, Comparator.comparingInt(Flight::getDurationMinutes));
        } else if ("EARLIEST".equals(currentSort)) {
            Collections.sort(displayedFlights, Comparator.comparing(Flight::getDepartureTime));
        }

        renderFlightCards();
    }

    private void renderFlightCards() {
        flightsContainer.getChildren().clear();

        resultsCountLabel.setText(displayedFlights.size() + " of " + masterFlights.size() + " flights available");

        if (displayedFlights.isEmpty()) {
            VBox emptyCard = new VBox(14);
            emptyCard.getStyleClass().add("empty-state-card");
            emptyCard.setAlignment(Pos.CENTER);

            emptyCard.getChildren().add(Icons.create(Icons.PLANE, 36, "#94A3B8"));

            Label noFlightsTitle = new Label(masterFlights.isEmpty() ? "No direct flights on this date" : "No flights match your filters");
            noFlightsTitle.getStyleClass().add("empty-state-title");

            Label noFlightsMsg = new Label(masterFlights.isEmpty()
                    ? "Try choosing another date (for example, 15 Dec 2025) or a different city pair."
                    : "Try adjusting your price ceiling, departure window, or airline filters.");
            noFlightsMsg.getStyleClass().add("empty-state-desc");

            Button actionBtn = new Button(masterFlights.isEmpty() ? "Change Search" : "Reset Filters");
            actionBtn.getStyleClass().add("btn-outline");
            actionBtn.setOnAction(e -> {
                if (masterFlights.isEmpty()) {
                    AeroReserveApp.showScreen(new SearchScreen().getView());
                } else {
                    resetFilters();
                }
            });

            emptyCard.getChildren().addAll(noFlightsTitle, noFlightsMsg, actionBtn);
            flightsContainer.getChildren().add(emptyCard);
            return;
        }

        for (Flight flight : displayedFlights) {
            flightsContainer.getChildren().add(createFlightCard(flight));
        }
    }

    private HBox createFlightCard(Flight flight) {
        HBox card = new HBox(22);
        card.getStyleClass().add("flight-card");
        card.setAlignment(Pos.CENTER_LEFT);

        // 1. Airline & Flight No
        VBox airlineCol = new VBox(6);
        airlineCol.setAlignment(Pos.CENTER_LEFT);
        airlineCol.setMinWidth(115);

        Label airlineBadge = UiComponents.createAirlineBadge(flight.getAirline());
        Label flightNoLabel = new Label(flight.getFlightNo());
        flightNoLabel.setStyle("-fx-font-size: 12; -fx-font-weight: bold; -fx-text-fill: #64748B;");
        airlineCol.getChildren().addAll(airlineBadge, flightNoLabel);

        // 2. Departure
        VBox depCol = new VBox(2);
        depCol.setAlignment(Pos.CENTER_LEFT);
        depCol.setMinWidth(74);
        Label depTime = new Label(flight.getDepartureTime());
        depTime.getStyleClass().add("flight-time");
        Label depAirport = new Label(flight.getFrom());
        depAirport.getStyleClass().add("flight-airport");
        depCol.getChildren().addAll(depTime, depAirport);

        // 3. Trajectory Track
        VBox trackCol = UiComponents.createFlightTrack(flight.getDurationString(), "Non-stop", "#0F172A");

        // 4. Arrival
        VBox arrCol = new VBox(2);
        arrCol.setAlignment(Pos.CENTER_LEFT);
        arrCol.setMinWidth(74);
        Label arrTime = new Label(flight.getArrivalTime());
        arrTime.getStyleClass().add("flight-time");
        Label arrAirport = new Label(flight.getTo());
        arrAirport.getStyleClass().add("flight-airport");
        arrCol.getChildren().addAll(arrTime, arrAirport);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // 5. Seats + Fare + Select
        int avail = flight.getAvailableSeatCount();
        VBox priceBox = new VBox(2);
        priceBox.setAlignment(Pos.CENTER_RIGHT);

        Label priceLabel = new Label("₹" + String.format("%,.0f", flight.getPrice()));
        priceLabel.getStyleClass().add("flight-price");

        Label seatsLabel = new Label(avail + " seats left");
        seatsLabel.setStyle("-fx-font-size: 11; -fx-font-weight: bold; -fx-text-fill: " +
                (avail < 20 ? "#DC2626" : "#059669") + ";");

        priceBox.getChildren().addAll(priceLabel, seatsLabel);

        Button selectBtn = new Button("Select");
        selectBtn.getStyleClass().add("btn-accent");
        selectBtn.setMinWidth(96);
        selectBtn.setOnAction(e -> handleSelectFlight(flight));

        card.getChildren().addAll(airlineCol, depCol, trackCol, arrCol, spacer, priceBox, selectBtn);
        return card;
    }

    private void handleSelectFlight(Flight flight) {
        AeroReserveApp.selectedFlight = flight;
        AeroReserveApp.passengerCount = passengerCount;

        PassengerAndSeatScreen seatScreen = new PassengerAndSeatScreen(flight, passengerCount);
        AeroReserveApp.showScreen(seatScreen.getView());
    }

    public Parent getView() {
        return root;
    }
}
