package com.epam.conference.excuses.util;

import java.time.LocalDateTime;
import java.time.DayOfWeek;

public final class TimeUtils {

    private TimeUtils() {
        // Private constructor to prevent instantiation of utility class
    }

    public static boolean isWeekend(LocalDateTime dateTime) {
        DayOfWeek dayOfWeek = dateTime.getDayOfWeek();
        return dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY;
    }

    public static boolean isFridayAfternoon(LocalDateTime dateTime) {
        return dateTime.getDayOfWeek() == DayOfWeek.FRIDAY && dateTime.getHour() >= 12;
    }

    public static boolean isEndOfWorkday(LocalDateTime dateTime) {
        return dateTime.getHour() >= 16;
    }

    public static boolean isWorkday(LocalDateTime dateTime) {
        return !isWeekend(dateTime);
    }
}