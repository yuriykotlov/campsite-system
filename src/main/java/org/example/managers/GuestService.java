package org.example.managers;

import org.example.data_structures.LinkedList;
import org.example.model.*;

import java.time.LocalDate;

// Manages Guests in the system but doesn't store them, like BookingService

public class GuestService {
    private CampsiteSystem campsiteSystem;

    public GuestService(CampsiteSystem campsiteSystem){
        this.campsiteSystem = campsiteSystem;
    }

    public LinkedList<Guest> getGuests(){
        return campsiteSystem.getGuests();
    }

    public Guest addGuest(String name, LocalDate dateOfBirth, String address, String phoneNumber, String email, String notes){
        Guest guest = new Guest(campsiteSystem.getNextGuestId(), name, dateOfBirth, address, phoneNumber, email, notes);
        campsiteSystem.getGuests().add(guest);

        return guest;
    }

    // Update a single guest's information
    public Guest updateGuest(
            int targetGuestId,
            String name, LocalDate dateOfBirth, String address, String phoneNumber, String email, String notes
    ){
        Guest guest = findGuest(targetGuestId);

        if(guest != null){
            guest.setName(name);
            guest.setDateOfBirth(dateOfBirth);
            guest.setContactInformation(address, phoneNumber, email);
            guest.setNotes(notes);
        }

        return guest;
    }

    public Guest findGuest(int targetGuestId){
        return campsiteSystem.getGuests().find(guest -> guest.getId() == targetGuestId);
    }

    public void removeGuest(int targetGuestId){
        campsiteSystem.getGuests().remove(findGuest(targetGuestId));
    }
}
