package com.academicerp.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.DayOfWeek;
import java.time.LocalTime;

public record ScheduleResponse(
        Integer id,
        DayOfWeek day,
        @JsonFormat(pattern = "HH:mm") LocalTime time,
        String room,
        String building
) {
}
