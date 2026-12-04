package com.aeroreserve.ui;

import com.aeroreserve.model.Booking;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

/**
 * Shared UI building blocks used across multiple screens to ensure visual
 * consistency and avoid duplicated widget code.
 */
public final class UiComponents {

    private UiComponents() {}

    /**
     * Maps 3-letter IATA codes to full city names.
     */
    public static String getCityName(String code) {
        if (code == null) return "";
        return switch (code.toUpperCase()) {
            case "HYD" -> "Hyderabad";
            case "BOM" -> "Mumbai";
            case "DEL" -> "Delhi";
            case "BLR" -> "Bengaluru";
            case "MAA" -> "Chennai";
            case "CCU" -> "Kolkata";
            default -> code.toUpperCase();
        };
    }

    /**
     * Creates an airline badge with distinct subtle brand color per carrier.
     */
    public static Label createAirlineBadge(String airline) {
        Label badge = new Label(airline);
        String style = switch (airline) {
            case "IndiGo" -> "-fx-background-color: #EEF2FF; -fx-border-color: #C7D2FE; -fx-text-fill: #3730A3;";
            case "Air India" -> "-fx-background-color: #FEF2F2; -fx-border-color: #FECACA; -fx-text-fill: #991B1B;";
            case "Vistara" -> "-fx-background-color: #F5F3FF; -fx-border-color: #DDD6FE; -fx-text-fill: #5B21B6;";
            case "SpiceJet" -> "-fx-background-color: #FFF7ED; -fx-border-color: #FED7AA; -fx-text-fill: #9A3412;";
            case "Akasa Air" -> "-fx-background-color: #FFFBEB; -fx-border-color: #FDE68A; -fx-text-fill: #92400E;";
            default -> "-fx-background-color: #F0F9FF; -fx-border-color: #BAE6FD; -fx-text-fill: #075985;";
        };
        badge.setStyle(style + " -fx-border-width: 1; -fx-border-radius: 5; -fx-background-radius: 5; " +
                "-fx-font-size: 11; -fx-font-weight: bold; -fx-padding: 3 8;");
        return badge;
    }

    /**
     * Creates a clean horizontal 4-step booking flow indicator.
     * activeStep: 1=Flights, 2=Seats & Travellers, 3=Payment, 4=Boarding Pass.
     */
    public static HBox createStepBar(int activeStep) {
        HBox bar = new HBox(8);
        bar.setAlignment(Pos.CENTER_RIGHT);

        String[] labels = {"Select Flight", "Travellers & Seats", "Payment", "Boarding Pass"};
        for (int i = 0; i < labels.length; i++) {
            int stepNum = i + 1;
            boolean done = stepNum < activeStep;
            boolean active = stepNum == activeStep;

            HBox pill = new HBox(6);
            pill.setAlignment(Pos.CENTER);

            StackPane circle = new StackPane();
            circle.setMinSize(20, 20);
            circle.setMaxSize(20, 20);
            if (done) {
                circle.setStyle("-fx-background-color: #059669; -fx-background-radius: 10;");
                circle.getChildren().add(Icons.create(Icons.CHECK, 11, "#FFFFFF"));
            } else if (active) {
                circle.setStyle("-fx-background-color: #0F172A; -fx-background-radius: 10;");
                Label n = new Label(String.valueOf(stepNum));
                n.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 10; -fx-font-weight: bold;");
                circle.getChildren().add(n);
            } else {
                circle.setStyle("-fx-background-color: #E2E8F0; -fx-background-radius: 10;");
                Label n = new Label(String.valueOf(stepNum));
                n.setStyle("-fx-text-fill: #64748B; -fx-font-size: 10; -fx-font-weight: bold;");
                circle.getChildren().add(n);
            }

            Label text = new Label(labels[i]);
            if (active) {
                text.setStyle("-fx-font-size: 12; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
            } else if (done) {
                text.setStyle("-fx-font-size: 12; -fx-font-weight: bold; -fx-text-fill: #059669;");
            } else {
                text.setStyle("-fx-font-size: 12; -fx-text-fill: #94A3B8;");
            }

            pill.getChildren().addAll(circle, text);
            bar.getChildren().add(pill);

            if (i < labels.length - 1) {
                Region sep = new Region();
                sep.setPrefSize(18, 1);
                sep.setMaxHeight(1);
                sep.setStyle("-fx-background-color: " + (done ? "#059669" : "#CBD5E1") + ";");
                bar.getChildren().add(sep);
            }
        }
        return bar;
    }

    /**
     * Creates a crisp flight route trajectory track with origin ring, line, SVG plane, and destination dot.
     */
    public static VBox createFlightTrack(String durationText, String subText, String accentColor) {
        VBox trackCol = new VBox(4);
        trackCol.setAlignment(Pos.CENTER);
        trackCol.setMinWidth(135);

        Label durationLabel = new Label(durationText);
        durationLabel.setStyle("-fx-font-size: 11; -fx-font-weight: bold; -fx-text-fill: #64748B;");

        HBox lineRow = new HBox(5);
        lineRow.setAlignment(Pos.CENTER);

        Region originDot = new Region();
        originDot.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: " + accentColor +
                "; -fx-border-width: 2; -fx-border-radius: 4; -fx-background-radius: 4; " +
                "-fx-min-width: 7; -fx-min-height: 7; -fx-max-width: 7; -fx-max-height: 7;");

        Region lineLeft = new Region();
        lineLeft.setStyle("-fx-background-color: #CBD5E1; -fx-pref-height: 1.5; -fx-max-height: 1.5;");
        HBox.setHgrow(lineLeft, Priority.ALWAYS);

        StackPane plane = Icons.create(Icons.PLANE_RIGHT, 13, accentColor);

        Region lineRight = new Region();
        lineRight.setStyle("-fx-background-color: #CBD5E1; -fx-pref-height: 1.5; -fx-max-height: 1.5;");
        HBox.setHgrow(lineRight, Priority.ALWAYS);

        Region destDot = new Region();
        destDot.setStyle("-fx-background-color: " + accentColor +
                "; -fx-background-radius: 4; -fx-min-width: 7; -fx-min-height: 7; -fx-max-width: 7; -fx-max-height: 7;");

        lineRow.getChildren().addAll(originDot, lineLeft, plane, lineRight, destDot);

        Label subLabel = new Label(subText);
        subLabel.setStyle("-fx-text-fill: #64748B; -fx-font-size: 11;");

        trackCol.getChildren().addAll(durationLabel, lineRow, subLabel);
        return trackCol;
    }

    /**
     * Opens a clean modal dialog showing the generated e-ticket text file.
     */
    public static void showTicketDialog(Booking booking, String windowTitle) {
        String filePath = "data/ticket_" + booking.getBookingRef() + ".txt";
        StringBuilder sb = new StringBuilder();
        File file = new File(filePath);
        if (file.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line).append("\n");
                }
            } catch (IOException e) {
                sb.append("Error reading ticket file: ").append(e.getMessage());
            }
        } else {
            sb.append("E-Ticket Summary for ").append(booking.getBookingRef()).append(":\n\n");
            sb.append(booking);
        }

        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle(windowTitle);

        VBox content = new VBox(14);
        content.setPadding(new Insets(24));
        content.setStyle("-fx-background-color: #FFFFFF;");

        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getChildren().addAll(
                Icons.create(Icons.TICKET, 20, "#0F172A"),
                new Label("E-Ticket · " + booking.getBookingRef()) {{
                    setStyle("-fx-font-size: 16; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
                }}
        );

        Label pathInfo = new Label(filePath);
        pathInfo.setStyle("-fx-font-family: 'Consolas', monospace; -fx-font-size: 11; -fx-text-fill: #475569; " +
                "-fx-background-color: #F1F5F9; -fx-padding: 4 10; -fx-background-radius: 4;");

        TextArea textArea = new TextArea(sb.toString());
        textArea.setEditable(false);
        textArea.setWrapText(false);
        textArea.setPrefRowCount(18);
        textArea.setPrefColumnCount(56);
        textArea.setStyle("-fx-font-family: 'Consolas', 'Courier New', monospace; -fx-font-size: 12; " +
                "-fx-control-inner-background: #F8FAFC; -fx-border-color: #E2E8F0; -fx-border-radius: 8;");
        VBox.setVgrow(textArea, Priority.ALWAYS);

        HBox closeBar = new HBox();
        closeBar.setAlignment(Pos.CENTER_RIGHT);
        Button closeBtn = new Button("Close");
        closeBtn.getStyleClass().add("btn-primary");
        closeBtn.setOnAction(e -> dialog.close());
        closeBar.getChildren().add(closeBtn);

        content.getChildren().addAll(header, pathInfo, textArea, closeBar);

        Scene scene = new Scene(content, 640, 500);
        String cssPath = UiComponents.class.getResource("/aeroreserve.css").toExternalForm();
        scene.getStylesheets().add(cssPath);

        dialog.setScene(scene);
        dialog.showAndWait();
    }
}
