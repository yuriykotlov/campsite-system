package org.example.model;


// Returns an object with the best matched preferences found
public class SmartFindResult {
    private final Campsite campsite;
    private final CampingArea campingArea;
    private final Plot plot;

    public SmartFindResult(Campsite campsite, CampingArea campingArea, Plot plot) {
        this.campsite = campsite;
        this.campingArea = campingArea;
        this.plot = plot;
    }

    public Campsite getCampsite() {
        return campsite;
    }

    public CampingArea getCampingArea() {
        return campingArea;
    }

    public Plot getPlot() {
        return plot;
    }
}
