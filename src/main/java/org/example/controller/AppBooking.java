package org.example.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;

import org.example.AppState;
import org.example.managers.BookingService;
import org.example.managers.CampsiteSystem;
import org.example.model.*;
import org.example.util.TableHelper;

public class AppBooking {
    @FXML private ComboBox<Campsite> campsiteBox;
    @FXML private TableView<BookingRow> bookingTable;
    @FXML private Label totalLabel;

    @FXML private Button cancelBookingButton;
    @FXML private Button showAllButton;

    private final CampsiteSystem campsiteSystem = AppState.getSystem();
    private final BookingService bookingService = AppState.getBookingService();

    // One table row: a booking plus the campsite it's in, since Booking doesn't store its campsite.
    // Display only; the real data stays in CampsiteSystem.

    private static class BookingRow {
        private final Campsite campsite;
        private final Booking booking;

        BookingRow(Campsite campsite, Booking booking){
            this.campsite = campsite;
            this.booking = booking;
        }

        Campsite getCampsite(){ return campsite; }
        Booking getBooking(){ return booking; }
    }

    @FXML
    private void initialize(){
        setUpCampsiteFilter();
        setUpColumns();

        cancelBookingButton.setOnAction(event -> cancelSelected());
        showAllButton.setOnAction(event -> campsiteBox.setValue(null));

        refresh();
    }

    /*
        SETUP
    */

    private void setUpCampsiteFilter(){
        for(Campsite campsite : campsiteSystem.getCampsites()){
            campsiteBox.getItems().add(campsite); // shown using Campsite.toString()
        }

        // shown when nothing is selected
        campsiteBox.setPromptText("All campsites");
        campsiteBox.valueProperty().addListener(
                (value, oldCampsite, newCampsite) -> refresh()
        );
    }

    private void setUpColumns(){
        TableHelper.addColumn(bookingTable, "Campsite", row -> row.getCampsite().getName());
        TableHelper.addColumn(bookingTable, "Camping Area", row -> row.getBooking().getCampingArea().getAreaIdentifier());
        TableHelper.addColumn(bookingTable, "Plot", row -> row.getBooking().getPlot().getIdentifier());
        TableHelper.addColumn(bookingTable, "Booking #", row -> row.getBooking().getId());
        TableHelper.addColumn(bookingTable, "Guest", row ->
                "#" + row.getBooking().getGuest().getId() + " " + row.getBooking().getGuest().getName());
        TableHelper.addColumn(bookingTable, "Start", row -> row.getBooking().getStartDate());
        TableHelper.addColumn(bookingTable, "End", row -> row.getBooking().getEndDate());
        TableHelper.addColumn(bookingTable, "Nights", row -> row.getBooking().getTotalNightsBooked());
        TableHelper.addColumn(bookingTable, "Guests", row -> row.getBooking().getPreferences().getNumberOfGuests());
        TableHelper.addColumn(bookingTable, "Cost (€)", row -> row.getBooking().getTotalBookedCost());
    }

    /*
        TABLE
    */

    // Rebuilds the table from the data, going through campsite -> camping area -> plot
    private void refresh(){
        bookingTable.getItems().clear();

        Campsite selectedCampsite = campsiteBox.getValue();
        int bookingCount = 0;
        int guestCount = 0;
        double totalCost = 0;

        for(Campsite campsite : campsiteSystem.getCampsites()){
            if(selectedCampsite != null && campsite != selectedCampsite) continue;

            for(CampingArea campingArea : campsite.getCampingAreas()){
                for(Plot plot : campingArea.getPlots()){
                    for(Booking booking : bookingService.getPendingBookings(plot)){
                        bookingTable.getItems().add(new BookingRow(campsite, booking));

                        bookingCount++;
                        guestCount += booking.getPreferences().getNumberOfGuests();
                        totalCost += booking.getTotalBookedCost();
                    }
                }
            }
        }

        totalLabel.setText(
                bookingCount + " pending booking(s), " + guestCount + " guest(s), €" + totalCost + " total"
        );
    }

    /*
        ACTIONS
    */

    private void cancelSelected(){
        BookingRow row = bookingTable.getSelectionModel().getSelectedItem();

        if(row == null){
            new Alert(Alert.AlertType.WARNING, "Select a booking to cancel.").showAndWait();
            return;
        }

        Booking booking = row.getBooking();
        String message = "Cancel booking #" + booking.getId() + " for " + booking.getGuest().getName()
                + " (" + booking.getStartDate() + " to " + booking.getEndDate() + ")?";

        boolean confirmed = new Alert(
                Alert.AlertType.CONFIRMATION, message
        ).showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;

        if(confirmed){
            bookingService.cancelBooking(booking);
            refresh();
        }
    }
}
