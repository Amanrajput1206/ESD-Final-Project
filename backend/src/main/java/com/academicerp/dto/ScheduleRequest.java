package com.academicerp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.DayOfWeek;
import java.time.LocalTime;

/** One weekly slot. time accepts "HH:mm" or "HH:mm:ss"; day accepts MONDAY..SUNDAY. */
public record ScheduleRequest(
        @NotNull(message = "Day is required")
        DayOfWeek day,

        @NotNull(message = "Time is required")
        LocalTime time,

        @NotBlank(message = "Room is required")
        @Size(max = 20, message = "Room must be at most 20 characters")
        String room,

        @NotBlank(message = "Building is required")
        @Size(max = 50, message = "Building must be at most 50 characters")
        String building
) {
}
