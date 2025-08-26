package com.epam.conference.excuses.service.impl;

import com.epam.conference.excuses.config.properties.TimeProperties;
import com.epam.conference.excuses.service.TimeBasedExcuseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class TimeBasedExcuseServiceImpl implements TimeBasedExcuseService {

    private final TimeProperties timeProperties;

    @Override
    public boolean isFridayAfternoon() {
        LocalDateTime now = LocalDateTime.now();
        return isFridayAfternoon(now.getDayOfWeek(), now.toLocalTime());
    }

    @Override
    public boolean isEndOfWorkday() {
        LocalDateTime now = LocalDateTime.now();
        return isWorkDay(now.getDayOfWeek()) && isEndOfWorkday(now.toLocalTime());
    }

    private boolean isWorkDay(DayOfWeek dayOfWeek) {
        return dayOfWeek != DayOfWeek.SATURDAY && dayOfWeek != DayOfWeek.SUNDAY;
    }

    private boolean isFridayAfternoon(DayOfWeek dayOfWeek, LocalTime currentTime) {
        LocalTime fridayAfternoonStart = LocalTime.of(timeProperties.fridayReadonlyHour(), 0);
        return dayOfWeek == DayOfWeek.FRIDAY && currentTime.isAfter(fridayAfternoonStart);
    }

    private boolean isEndOfWorkday(LocalTime currentTime) {
        LocalTime endOfWorkdayStart = LocalTime.of(timeProperties.workdayEndHour() - 2, 0);
        return currentTime.isAfter(endOfWorkdayStart);
    }
}