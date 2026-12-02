package org.example;

import org.example.data_structures.LinkedList;
import org.example.managers.BookingService;
import org.example.managers.CampsiteSystem;
import org.example.managers.GuestService;
import org.example.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/*
    Tests for creating, rejecting and cancelling bookings.

    Each test starts with a fresh system containing:
    one campsite, camping area, plot (static home, 2 beds, €50 a night), and guest.
*/

public class BookingServiceTest {
    // A fixed "today", so the tests give the same result whenever they run
    private static final LocalDate TODAY = LocalDate.of(2026, 6, 1);

    private CampsiteSystem system;
    private BookingService bookingService;
    private GuestService guestService;
    private Campsite campsite;
    private CampingArea area;
    private Plot plot;
    private Guest guest;

    @BeforeEach
    public void setUp(){
        system = new CampsiteSystem();
        bookingService = new BookingService(system, TODAY);
        guestService = new GuestService(system);

        campsite = system.addCampsite("Lakeside", 4, "1 Lake Road", "0123456", "info@lakeside.ie", new LinkedList<>());
        area = campsite.addCampingArea("Lake View Area 1", "By the water");
        plot = area.addPlot(
                "Plot 1", PlotType.STATIC_MOBILE_HOME, true,
                2, 2, 45, new LinkedList<>(), 50, ""
        );
        guest = guestService.addGuest("Jane", LocalDate.of(1990, 1, 1), "Dublin", "0871234", "jane@mail.ie", "");
    }

    // Preferences that this plot matches: any type, 2 guests, no other requirements
    private Preferences anyPlotFor(int guests){
        return new Preferences(null, guests, false, 0, 0, 0, 0, new LinkedList<>());
    }

    @Test
    public void bookingIsRecordedOnPlotAndGuest(){
        Booking booking = bookingService.createBookingSpecificPlot(
                guest, TODAY, TODAY.plusDays(2), area, plot, anyPlotFor(2)
        );

        assertNotNull(booking);
        assertEquals(1, plot.getBookings().size());
        assertEquals(1, guest.getBookings().size());
    }

    @Test
    public void overlappingBookingIsRejected(){
        bookingService.createBookingSpecificPlot(guest, TODAY, TODAY.plusDays(3), area, plot, anyPlotFor(2));

        // Starts in the middle of the first booking
        Booking second = bookingService.createBookingSpecificPlot(
                guest, TODAY.plusDays(1), TODAY.plusDays(4), area, plot, anyPlotFor(2)
        );

        assertNull(second);
        assertEquals(1, plot.getBookings().size());
    }

    @Test
    public void backToBackBookingsAreAllowed(){
        bookingService.createBookingSpecificPlot(guest, TODAY, TODAY.plusDays(2), area, plot, anyPlotFor(2));

        // Checks in on the day the first guest checks out
        Booking second = bookingService.createBookingSpecificPlot(
                guest, TODAY.plusDays(2), TODAY.plusDays(4), area, plot, anyPlotFor(2)
        );

        assertNotNull(second);
    }

    @Test
    public void noBookingWhenNoPlotMatches(){
        // 5 guests won't fit in a plot with 2 beds
        Booking booking = bookingService.createBookingBestMatch(
                guest, TODAY, TODAY.plusDays(2), area, anyPlotFor(5)
        );

        assertNull(booking);
    }

    @Test
    public void cancellingRemovesTheBookingFromPlotAndGuest(){
        Booking booking = bookingService.createBookingSpecificPlot(
                guest, TODAY, TODAY.plusDays(2), area, plot, anyPlotFor(2)
        );

        bookingService.cancelBooking(booking);

        assertEquals(0, plot.getBookings().size());
        assertEquals(0, guest.getBookings().size());
    }

    @Test
    public void duplicateCampingAreaIdentifierIsRejected(){
        CampingArea duplicate = campsite.addCampingArea("Lake View Area 1", "Another area");

        assertNull(duplicate);
        assertEquals(1, campsite.getCampingAreas().size());
    }
}
