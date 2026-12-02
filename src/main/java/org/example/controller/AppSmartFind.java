package org.example.controller;import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;

import org.example.AppState;
import org.example.data_structures.LinkedList;
import org.example.managers.*;
import org.example.model.*;
import org.example.util.*;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/*
    Smart Find page: the user enters what they want, and the system suggests
    the cheapest suitable plot across every campsite. Clicking `book()` confirms it.
*/
public class AppSmartFind {
    @FXML private ComboBox<Guest> guestComboBox;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private Spinner<Integer> guestsSpinner;
    @FXML private Spinner<Integer> minStarsSpinner;
    @FXML private ComboBox<PlotType> typeComboBox;
    @FXML private CheckBox powerCheckBox;
    @FXML private TextField budgetField;
    @FXML private TextField facilitiesField;
    @FXML private Label resultLabel;

    @FXML private Label warningLabel;

    @FXML private Button findButton;
    @FXML private Button bookButton;

    private final CampsiteSystem campsiteSystem = AppState.getSystem();
    private final BookingService bookingService = AppState.getBookingService();
    private final SmartFindService smartFindService = AppState.getSmartFindService();

    // Remembered from the last search so `book()` uses exactly what was found
    private SmartFindResult lastResult;
    private Preferences lastPreferences;
    private LocalDate lastStartDate;
    private LocalDate lastEndDate;

    @FXML
    private void initialize(){
        for(Guest guest : campsiteSystem.getGuests()){
            // shown using Guest.toString()
            guestComboBox.getItems().add(guest);
        }

        // null means "Any" type
        typeComboBox.getItems().add(null);
        typeComboBox.getItems().addAll(PlotType.values());
        typeComboBox.setConverter(new StringConverter<>() {
            @Override public String toString(PlotType type){ return type == null ? "Any" : StringUtil.plotTypeToString(type); }
            @Override public PlotType fromString(String text){ return null; }
        });
        typeComboBox.setValue(null);

        startDatePicker.setValue(LocalDate.now());
        endDatePicker.setValue(LocalDate.now().plusDays(1));
        guestsSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 20, 2));
        minStarsSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 5, 0));

        findButton.setOnAction(event -> find());
        bookButton.setOnAction(event -> book());
        bookButton.setDisable(true);
    }

    private void find(){
        warningLabel.setText("");
        resultLabel.setText("");
        bookButton.setDisable(true);
        lastResult = null;

        // Budget (empty or 0 = none)
        int budget = 0;

        if(!budgetField.getText().isBlank()){
            try{
                budget = Integer.parseInt(budgetField.getText().trim());
            } catch(NumberFormatException e){
                warningLabel.setText("Budget must be a whole number.");
                return;
            }
        }

        LinkedList<String> facilities = ListHelper.parseList(facilitiesField.getText());

        // minSizeSqM, minBedrooms or minBeds aren't asked for on this page so they're set to 0
        Preferences preferences = new Preferences(
                typeComboBox.getValue(),
                guestsSpinner.getValue(),
                powerCheckBox.isSelected(),
                0,
                0,
                0,
                budget,
                facilities
        );

        LocalDate startDate = startDatePicker.getValue();
        LocalDate endDate = endDatePicker.getValue();

        SmartFindResult result;

        try{
            result = smartFindService.smartFind(preferences, minStarsSpinner.getValue(), facilities, startDate, endDate);
        } catch(IllegalArgumentException e){
            // When an invalid or missing dates
            warningLabel.setText(e.getMessage());
            return;
        }

        if(result == null){
            warningLabel.setText("No suitable plot found for those dates and requirements.");
            return;
        }

        // Remember the search so `book()` uses it
        lastResult = result;
        lastPreferences = preferences;
        lastStartDate = startDate;
        lastEndDate = endDate;

        long nights = ChronoUnit.DAYS.between(startDate, endDate);
        Plot plot = result.getPlot();

        resultLabel.setText(
                "Best match:"
                        + "\nCampsite: " + result.getCampsite().getName() + " (" + result.getCampsite().getStars() + " stars)"
                        + "\nCamping Area: " + result.getCampingArea().getAreaIdentifier()
                        + "\nPlot: " + plot.getId() + " (" + StringUtil.plotTypeToString(plot.getType()) + ")"
                        + "\nDates: " + startDate + " to " + endDate + " (" + nights + " nights)"
                        + "\nTotal cost: " + (plot.getCostPerNight() * nights) + " euro"
        );
        bookButton.setDisable(false);
    }

    private void book(){
        Guest guest = guestComboBox.getValue();

        if(guest == null){
            warningLabel.setText("Select a guest to book for.");
            return;
        }
        
        if(lastResult == null) return;

        Booking booking = bookingService.createBookingSpecificPlot(
                guest, lastStartDate, lastEndDate,
                lastResult.getCampingArea(), lastResult.getPlot(), lastPreferences
        );

        if(booking == null){
            warningLabel.setText("That plot is no longer available");
            return;
        }

        bookButton.setDisable(true);
        lastResult = null;
        resultLabel.setText("");
    }
}
