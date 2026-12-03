package com.sandesh.watch;

import org.junit.Test;
import java.time.Instant;
import java.util.Calendar;
import static org.junit.Assert.*;

public class WorldClockTest {
    @Test public void winterSummerAndIndependentDates() {
        long winter=Instant.parse("2026-12-03T20:15:00Z").toEpochMilli();
        Calendar india=WorldClock.at(WorldClock.INDIA,winter), london=WorldClock.at(WorldClock.LONDON,winter);
        assertEquals(1,india.get(Calendar.HOUR_OF_DAY)); assertEquals(45,india.get(Calendar.MINUTE)); assertEquals(4,india.get(Calendar.DAY_OF_MONTH));
        assertEquals(20,london.get(Calendar.HOUR_OF_DAY)); assertEquals(3,london.get(Calendar.DAY_OF_MONTH));
        long summer=Instant.parse("2026-07-01T12:00:00Z").toEpochMilli();
        assertEquals(13,WorldClock.at(WorldClock.LONDON,summer).get(Calendar.HOUR_OF_DAY));
        assertEquals(17,WorldClock.at(WorldClock.INDIA,summer).get(Calendar.HOUR_OF_DAY));
    }
    @Test public void springAndAutumnTransitionsUseZoneRules() {
        assertEquals(0,WorldClock.at(WorldClock.LONDON,Instant.parse("2026-03-29T00:59:00Z").toEpochMilli()).get(Calendar.HOUR_OF_DAY));
        assertEquals(2,WorldClock.at(WorldClock.LONDON,Instant.parse("2026-03-29T01:00:00Z").toEpochMilli()).get(Calendar.HOUR_OF_DAY));
        Calendar before=WorldClock.at(WorldClock.LONDON,Instant.parse("2026-10-25T00:59:00Z").toEpochMilli());
        Calendar after=WorldClock.at(WorldClock.LONDON,Instant.parse("2026-10-25T01:00:00Z").toEpochMilli());
        assertEquals(1,before.get(Calendar.HOUR_OF_DAY));assertEquals(1,after.get(Calendar.HOUR_OF_DAY));
        assertTrue(before.get(Calendar.DST_OFFSET)>0);assertEquals(0,after.get(Calendar.DST_OFFSET));
        new FaceDesign("world","India & London","WORLD_TIME","BLUE",true,true,true,true);
        assertThrows(IllegalArgumentException.class,()->WorldClock.at("wrong-zone",0));
    }
}
