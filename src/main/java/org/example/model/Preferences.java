package org.example.model;

import java.io.Serializable;
import java.util.Objects;

import org.example.data_structures.LinkedList;

public class Preferences implements Serializable {
    private PlotType type;
    private int numberOfGuests;
    private boolean hasPower;
    private int minSizeSqM;
    private int minBedrooms;
    private int minBeds;
    private int budget;
    private LinkedList<String> facilities;

    public Preferences(
            PlotType type,
            int numberOfGuests,
            boolean hasPower,
            int minSizeSqM,
            int minBedrooms,
            int minBeds,
            int budget,
            LinkedList<String> facilities
    ){
        this.type = type;
        this.numberOfGuests = Math.max(numberOfGuests, 0);
        this.hasPower = hasPower;
        this.minSizeSqM = Math.max(minSizeSqM, 0);
        this.minBedrooms = Math.max(minBedrooms, 0);
        this.minBeds = Math.max(minBeds, 0);
        this.budget = Math.max(budget, 0);
        this.facilities = facilities;
    }

/*
    Getters and Setters

    Type null means "any type", and if a passed
    parameter is less than 0, set it to 0.
*/

    public PlotType getType() {
        return type;
    }
    public void setType(PlotType type) { this.type = type; }

    public int getNumberOfGuests() {
        return numberOfGuests;
    }
    public void setNumberOfGuests(int numberOfGuests) {
        this.numberOfGuests = Math.max(numberOfGuests, 0);
    }

    public boolean hasPower() {
        return hasPower;
    }
    public void setHasPower(boolean hasPower) {
        this.hasPower = hasPower;
    }

    public int getMinSizeSqM() {
        return minSizeSqM;
    }
    public void setMinSizeSqM(int minSizeSqM) {
        this.minSizeSqM = Math.max(minSizeSqM, 0);
    }

    public int getMinBedrooms() {
        return minBedrooms;
    }
    public void setMinBedrooms(int minBedrooms) {
        this.minBedrooms = Math.max(minBedrooms, 0);
    }

    public int getMinBeds() {
        return minBeds;
    }
    public void setMinBeds(int minBeds) {
        this.minBeds = Math.max(minBeds, 0);
    }

    public int getBudget() {
        return budget;
    }
    public void setBudget(int budget) {
        this.budget = Math.max(budget, 0);
    }

    public LinkedList<String> getFacilities() {
        return facilities;
    }
    public void setFacilities(LinkedList<String> facilities){ this.facilities = facilities; }
}
