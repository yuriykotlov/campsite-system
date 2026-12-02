package org.example.controller.model;

import javafx.fxml.FXML;
import javafx.scene.control.*;

import org.example.App;
import org.example.AppState;
import org.example.managers.CampsiteSystem;
import org.example.model.ContactInformation;
import org.example.model.Guest;

import java.time.LocalDate;

/*
    Add/Edit Guest page. Opens with AppAddGuest.open(null) to add,
    or AppAddGuest.open(guest) to edit an existing guest
*/

public class AppAddGuest {
    @FXML private Label titleLabel;

    @FXML private TextField nameField;
    @FXML private DatePicker dateOfBirthPicker;
    @FXML private TextField addressField;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private TextArea notesArea;

    @FXML private Label warningLabel;

    @FXML private Button saveButton;
    @FXML private Button cancelButton;

    private final CampsiteSystem campsiteSystem = AppState.getSystem();

    private static Guest guestEdited = null;

    // Opens the AddGuest page with an existing guest supplied
    public static void open(Guest editing){
        guestEdited = editing;
        App.setRoot("AddGuest");
    }

    @FXML
    private void initialize(){
        saveButton.setOnAction(event -> saveGuest());
        cancelButton.setOnAction(event -> App.setRoot("Guests"));

        if(guestEdited == null){
            titleLabel.setText("Add Guest");
        } else {
            titleLabel.setText("Edit Guest #" + guestEdited.getId());

            ContactInformation contact = guestEdited.getContactInformation();
            nameField.setText(guestEdited.getName());
            dateOfBirthPicker.setValue(guestEdited.getDateOfBirth());
            addressField.setText(contact.getAddress());
            phoneField.setText(contact.getPhoneNumber());
            emailField.setText(contact.getEmail());
            notesArea.setText(guestEdited.getNotes());
        }
    }

    private void saveGuest(){
        String name = nameField.getText().trim();
        LocalDate dateOfBirth = dateOfBirthPicker.getValue();

        if(name.isEmpty()){
            warningLabel.setText("Name is required");
            return;
        }
        if(dateOfBirth == null){
            warningLabel.setText("Date of birth is required");
            return;
        }
        if(!dateOfBirth.isBefore(LocalDate.now())){
            warningLabel.setText("Date of birth must be in the past");
            return;
        }

        String address = addressField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        String notes = notesArea.getText().trim();

        if(guestEdited == null){
            Guest guest = campsiteSystem.addGuest(name, dateOfBirth, address, phone, email, notes);
            new Alert(Alert.AlertType.INFORMATION,
                    "Added " + guest.getName() + " with guest ID " + guest.getId() + ".").showAndWait();
        } else {
            campsiteSystem.updateGuest(guestEdited.getId(), name, dateOfBirth, address, phone, email, notes);
        }

        guestEdited = null;
        App.setRoot("Guests");
    }
}
