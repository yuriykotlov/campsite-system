package org.example.managers;

import org.example.data_structures.LinkedList;
import org.example.model.*;
import org.example.util.StringChecker;

import java.io.Serializable;
import java.time.LocalDate;

public class CampsiteSystem implements Serializable {
    private LinkedList<Campsite> campsites = new LinkedList<>();
    private LinkedList<Guest> guests = new LinkedList<>();

    // Used to supply an id to the campsites, guests and bookings
    private int totalCampsites = 0;
    private int totalGuests = 0;
    private int totalBookings = 0;

/*
    GETTERS

    No setters as the CRUD methods will manage all the variables' data.
 */

    public LinkedList<Campsite> getCampsites(){ return campsites; }
    public LinkedList<Guest> getGuests(){ return guests; }

    public int getTotalCampsites(){ return totalCampsites; }
    public int getTotalGuests(){ return totalGuests; }
    public int getTotalBookings(){ return totalBookings; }

    public int getNextCampsiteId(){
        totalCampsites++;
        return totalCampsites;
    }
    public int getNextGuestId(){
        totalGuests++;
        return totalGuests;
    }
    public int getNextBookingId(){
        totalBookings++;
        return totalBookings;
    }

/*
    CRUD

    Called from booking.fxml, and adds a new campsite after supplying the required fields.
*/

    /* CAMPSITE CRUD */

    public Campsite addCampsite(String name, int stars, String address, String phoneNumber, String email, LinkedList<String> facilities){
        Campsite campsite = new Campsite(getNextCampsiteId(), name, stars, address, phoneNumber, email, facilities);
        campsites.add(campsite);

        return campsite;
    }

    // Update a single campsite
    public Campsite updateCampsite(
            int targetCampsiteId,
            String name, int stars, String address, String phoneNumber, String email
    ){
        Campsite campsite = findCampsite(targetCampsiteId);

        if(campsite != null){
            campsite.setName(name);
            campsite.setStars(stars);
            campsite.setContactInformation(address, phoneNumber, email);
        }

        return campsite;
    }
    public Campsite findCampsite(int targetCampsiteId){
        return campsites.find(campsite -> campsite.getId() == targetCampsiteId);
    }

    public void removeCampsite(int targetCampsiteId){ campsites.remove(findCampsite(targetCampsiteId)); }

    /* GUEST CRUD */

    public Guest addGuest(String name, LocalDate dateOfBirth, String address, String phoneNumber, String email, String notes){
        Guest guest = new Guest(getNextGuestId(), name, dateOfBirth, address, phoneNumber, email, notes);
        guests.add(guest);

        return guest;
    }

    // Update a single guest's information
    public Guest updateGuest(
            int targetGuestId,
            String name, LocalDate dateOfBirth, String address, String phoneNumber, String email, String notes
    ){
        Guest guest = findGuest(targetGuestId);

        if (guest != null) {
            guest.setName(name);
            guest.setDateOfBirth(dateOfBirth);
            guest.setContactInformation(address, phoneNumber, email);
            guest.setNotes(notes);
        }

        return guest;
    }

    public Guest findGuest(int targetGuestId){
        return guests.find(guest -> guest.getId() == targetGuestId);
    }

    public void removeGuest(int targetGuestId){ guests.remove(findGuest(targetGuestId)); }

    /*
        SAVING FUNCTIONALITY
    */

    public void clear(){
        campsites.clear();
        guests.clear();

        totalCampsites = 0;
        totalGuests = 0;
        totalBookings = 0;
    }

    // Load another CampsiteSystem
    public void load(CampsiteSystem other){
        clear();

        for(Campsite campsite : other.campsites){ campsites.add(campsite); }
        for(Guest guest : other.guests){ guests.add(guest); }

        totalCampsites = other.totalCampsites;
        totalGuests = other.totalGuests;
        totalBookings = other.totalBookings;
    }
}