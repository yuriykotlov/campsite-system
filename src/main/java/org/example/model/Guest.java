package org.example.model;

import org.example.data_structures.LinkedList;

import java.io.Serializable;
import java.time.LocalDate;

public class Guest  implements Serializable {
    private final int id;
    private String name;
    private LocalDate dateOfBirth;
    private ContactInformation contactInformation;
    private String notes;

    private LinkedList<Booking> bookings = new LinkedList<>();

    public Guest(int id, String name, LocalDate dateOfBirth, String address, String phoneNumber, String email, String notes){
        this.id = id;
        this.name = name;
        this.dateOfBirth = dateOfBirth;
        this.contactInformation = new ContactInformation(address, phoneNumber, email);
        this.notes = notes == null ? "No notes." : notes;
    }

/*
    GETTERS AND SETTERS

    Refuse updating a variable if the input is empty or null,
*/

    // There is no setter for id, only the getter.
    public int getId(){
        return id;
    }

    public String getName(){
        return name;
    }
    public void setName(String name){
        this.name = name;
    }

    public LocalDate getDateOfBirth(){
        return dateOfBirth;
    }
    public void setDateOfBirth(LocalDate dateOfBirth){
        this.dateOfBirth = dateOfBirth;
    }

    public ContactInformation getContactInformation(){
        return contactInformation;
    }
    public void setContactInformation(String address, String phoneNumber, String email){
        contactInformation = new ContactInformation(address, phoneNumber, email);
    }

    public String getNotes(){ return notes; }
    public void setNotes(String notes){ this.notes = notes; }

    public LinkedList<Booking> getBookings(){
        return bookings;
    }
    public void addBooking(Booking booking) {
        if(booking != null){
            bookings.add(booking);
        }
    }
    public void removeBooking(Booking booking) {
        bookings.remove(booking);
    }

    // Custom toString for showing guest e.g. to choose when booking
    @Override
    public String toString(){
        return "[" + id + "] " + name;
    }
}
