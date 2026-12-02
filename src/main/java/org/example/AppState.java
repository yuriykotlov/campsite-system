package org.example;

import org.example.managers.BookingService;
import org.example.managers.CampsiteSystem;
import org.example.managers.SmartFindService;

import java.time.LocalDate;

public class AppState {
    private static final CampsiteSystem campsiteSystem = new CampsiteSystem();
    private static final BookingService bookingService = new BookingService(campsiteSystem, LocalDate.now());
    private static final SmartFindService smartFindService = new SmartFindService(campsiteSystem, bookingService);

    public static CampsiteSystem getSystem(){ return campsiteSystem; }
    public static BookingService getBookingService(){ return bookingService; }
    public static SmartFindService getSmartFindService(){ return smartFindService; }
}
