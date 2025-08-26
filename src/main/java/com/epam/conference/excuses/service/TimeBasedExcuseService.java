package com.epam.conference.excuses.service;

import com.epam.conference.excuses.model.DayType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
public class TimeBasedExcuseService {
    
    @Value("${time.friday-readonly-hour:15}")
    private int fridayReadonlyHour;
    
    private final Clock clock;
    
    public TimeBasedExcuseService(@Value("${app.timezone:UTC}") String timezone) {
        this.clock = Clock.system(ZoneId.of(timezone));
    }
    
    public DayType determineDayType() {
        LocalDateTime now = LocalDateTime.now(clock);
        DayOfWeek dayOfWeek = now.getDayOfWeek();
        LocalTime currentTime = now.toLocalTime();
        
        
        if (isFridayAfternoon(dayOfWeek, currentTime)) {
            return DayType.FRIDAY_AFTERNOON;
        }
        
        return DayType.WEEKDAY;
    }
    
    public boolean isFridayAfternoon() {
        LocalDateTime now = LocalDateTime.now(clock);
        return isFridayAfternoon(now.getDayOfWeek(), now.toLocalTime());
    }
    
    public String getTimeBasedContext() {
        LocalDateTime now = LocalDateTime.now(clock);
        DayType dayType = determineDayType();
        
        return "Current time: " + now.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) + 
               ", Day type: " + dayType.getValue();
    }
    
    private boolean isFridayAfternoon(DayOfWeek dayOfWeek, LocalTime currentTime) {
        LocalTime fridayAfternoonStart = LocalTime.of(fridayReadonlyHour, 0);
        return dayOfWeek == DayOfWeek.FRIDAY && currentTime.isAfter(fridayAfternoonStart);
    }
    
    
}