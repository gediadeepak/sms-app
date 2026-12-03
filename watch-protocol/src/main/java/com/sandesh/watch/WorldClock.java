package com.sandesh.watch;

import java.util.Calendar;
import java.util.TimeZone;

/** Named zones, not a fixed India/UK difference: London observes daylight saving. */
public final class WorldClock {
    public static final String INDIA="Asia/Kolkata", LONDON="Europe/London";
    private WorldClock() {}
    public static Calendar at(String zone,long instant) {
        if(!INDIA.equals(zone) && !LONDON.equals(zone)) throw new IllegalArgumentException("Unknown world clock city");
        Calendar time=Calendar.getInstance(TimeZone.getTimeZone(zone));
        time.setTimeInMillis(instant);
        return time;
    }
}
