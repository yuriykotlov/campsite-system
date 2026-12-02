package org.example.managers;

import org.example.data_structures.LinkedList;
import org.example.model.*;
import org.example.model.SmartFindResult;

import java.time.LocalDate;

/*
    Smart find: searches for the cheapest plot and which best matches
    the entered preferences
*/

public class SmartFindService {
    private final CampsiteSystem campsiteSystem;
    private final BookingService bookingService;

    public SmartFindService(CampsiteSystem campsiteSystem, BookingService bookingService) {
        this.campsiteSystem = campsiteSystem;
        this.bookingService = bookingService;
    }

    /*
        GET RESULT
    */

    // Returns the best option or null if nothing found
    public SmartFindResult smartFind(
            Preferences preferences, int minStars, LinkedList<String> requiredFacilities,
            LocalDate startDate, LocalDate endDate
    ) {
        BookingService.areDatesValid(startDate, endDate);

        SmartFindResult bestResult = null;

        for (Campsite campsite : campsiteSystem.getCampsites()) {
            if (campsite.getStars() < minStars) continue;

            for (CampingArea campingArea : campsite.getCampingAreas()) {
                for (Plot plot : campingArea.getPlots()) {
                    if (!bookingService.doPreferencesMatch(plot, preferences, startDate, endDate)) continue;
                    if (!bookingService.isPlotAvailable(plot, startDate, endDate)) continue;
                    if (!hasFacilities(campsite, plot, requiredFacilities)) continue;

                    if (bestResult == null || getBestMatch(campsite, plot, bestResult)) {
                        bestResult = new SmartFindResult(campsite, campingArea, plot);
                    }
                }
            }
        }

        return bestResult;
    }

    /*
        HELPERS
    */

    private boolean getBestMatch(Campsite campsite, Plot plot, SmartFindResult bestResult){
        if(plot.getCostPerNight() != bestResult.getPlot().getCostPerNight()){
            return plot.getCostPerNight() < bestResult.getPlot().getCostPerNight();
        }
        return campsite.getStars() > bestResult.getCampsite().getStars();
    }

    private boolean hasFacilities(Campsite campsite, Plot plot, LinkedList<String> requiredFacilities) {
        for (String facility : requiredFacilities) {
            if (
                    !checkList(plot.getFacilities(), facility) && !checkList(campsite.getFacilities(), facility)
            ) return false;
        }
        return true;
    }

    private boolean checkList(LinkedList<String> list, String value) {
        if (list == null) return false;
        for (String item : list) {
            if (item.equalsIgnoreCase(value)) return true;
        }
        return false;
    }
}