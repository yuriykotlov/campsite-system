package org.example.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;

import org.example.AppState;
import org.example.controller.model.AppAddGuest;
import org.example.managers.BookingService;
import org.example.managers.CampsiteSystem;
import org.example.managers.GuestService;
import org.example.model.Booking;
import org.example.model.ContactInformation;
import org.example.model.Guest;
import org.example.util.TableHelper;

/*
    Guests page: lists every guest, and shows the selected guest's record:
    their details plus their pending and past bookings.
    Guests can be found by Id, added and edited, and have their bookings cancelled.
*/

public class AppGuests {
    @FXML private TextField guestIdField;
    @FXML private Button viewGuestButton;
    @FXML private Button addGuestButton;
    @FXML private Button editGuestButton;

    @FXML private ListView<Guest> guestList;

    @FXML private Label guestDetailsLabel;
    @FXML private TableView<Booking> pendingTable;
    @FXML private Label pendingTotalLabel;
    @FXML private Button cancelBookingButton;
    @FXML private TableView<Booking> pastTable;
    @FXML private Label pastTotalLabel;

    private final CampsiteSystem campsiteSystem = AppState.getSystem();
    private final BookingService bookingService = AppState.getBookingService();
    private final GuestService guestService = AppState.getGuestService();

    @FXML
    private void initialize(){
        setUpGuestList();
        setUpColumns(pendingTable);
        setUpColumns(pastTable);

        viewGuestButton.setOnAction(event -> viewGuestById());
        addGuestButton.setOnAction(event -> AppAddGuest.open(null));
        editGuestButton.setOnAction(event -> AppAddGuest.open(selectedGuest()));
        cancelBookingButton.setOnAction(event -> cancelSelectedBooking());

        showGuest(null);
    }

    /*
        SETUP
    */

    private void setUpGuestList(){
        for(Guest guest : campsiteSystem.getGuests()){
            guestList.getItems().add(guest);
        }

        // Show "#3 Jane Smith" instead of the object's toString()
        guestList.setCellFactory(view -> new ListCell<>() {
            @Override
            protected void updateItem(Guest guest, boolean empty){
                super.updateItem(guest, empty);
                setText(empty || guest == null ? null : "#" + guest.getId() + " " + guest.getName());
            }
        });

        guestList.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldGuest, newGuest) -> showGuest(newGuest)
        );
    }

    private void setUpColumns(TableView<Booking> table){
        TableHelper.addColumn(table, "Booking #", booking -> booking.getId());
        TableHelper.addColumn(table, "Camping Area", booking -> booking.getCampingArea().getAreaIdentifier());
        TableHelper.addColumn(table, "Plot", booking -> booking.getPlot().getIdentifier());
        TableHelper.addColumn(table, "Start", booking -> booking.getStartDate());
        TableHelper.addColumn(table, "End", booking -> booking.getEndDate());
        TableHelper.addColumn(table, "Nights", booking -> booking.getTotalNightsBooked());
        TableHelper.addColumn(table, "Guests", booking -> booking.getPreferences().getNumberOfGuests());
        TableHelper.addColumn(table, "Cost (€)", booking -> booking.getTotalBookedCost());
    }

    /*
        GUEST RECORD
    */

    // Fills the details and both tables for a guest or clears them if guest is null
    private void showGuest(Guest guest){
        pendingTable.getItems().clear();
        pastTable.getItems().clear();

        editGuestButton.setDisable(guest == null);
        cancelBookingButton.setDisable(guest == null);

        if(guest == null){
            guestDetailsLabel.setText("Select a guest or enter their Id and click view");
            pendingTotalLabel.setText("");
            pastTotalLabel.setText("");
            return;
        }

        ContactInformation contact = guest.getContactInformation();
        guestDetailsLabel.setText(
                "Guest #" + guest.getId() + ": " + guest.getName()
                        + "\nDate of birth: " + guest.getDateOfBirth()
                        + "\nAddress: " + contact.getAddress()
                        + "\nPhone: " + contact.getPhoneNumber()
                        + "\nEmail: " + contact.getEmail()
                        + "\nNotes: " + guest.getNotes()
        );

        int pendingCount = 0;
        int pastCount = 0;
        double pendingCost = 0;
        double pastCost = 0;

        for(Booking booking : bookingService.bookingsForGuest(guest.getId())){
            if(bookingService.isPending(booking)){
                pendingTable.getItems().add(booking);
                pendingCount++;
                pendingCost += booking.getTotalBookedCost();
            } else {
                pastTable.getItems().add(booking);
                pastCount++;
                pastCost += booking.getTotalBookedCost();
            }
        }

        pendingTotalLabel.setText(pendingCount + " pending booking(s) total, €" + pendingCost);
        pastTotalLabel.setText(pastCount + " pending booking(s), total €" + pastCost);
    }

    /*
        ACTIONS
    */

    private void viewGuestById(){
        int guestId;

        try{
            guestId = Integer.parseInt(guestIdField.getText().trim());
        } catch(NumberFormatException e){
            new Alert(Alert.AlertType.ERROR, "Enter a guest ID number").showAndWait();
            return;
        }

        Guest guest = guestService.findGuest(guestId);
        if(guest == null){
            new Alert(Alert.AlertType.ERROR, "No guest has ID " + guestId).showAndWait();
            return;
        }

        // Selecting the guest in the list triggers showGuest through the listener
        guestList.getSelectionModel().select(guest);
        guestList.scrollTo(guest);
    }

    private void cancelSelectedBooking(){
        Booking booking = pendingTable.getSelectionModel().getSelectedItem();
        if(booking == null){
            new Alert(Alert.AlertType.WARNING, "Select a pending booking to cancel").showAndWait();
            return;
        }

        boolean confirmed = new Alert(Alert.AlertType.CONFIRMATION,
                "Cancel booking #" + booking.getId() + " (" + booking.getStartDate() + " to " + booking.getEndDate() + ")?")
                .showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;

        if(confirmed){
            bookingService.cancelBooking(booking);
            showGuest(selectedGuest());
        }
    }

    private Guest selectedGuest(){
        return guestList.getSelectionModel().getSelectedItem();
    }
}
