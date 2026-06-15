package com.smartestate.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AnnouncementRequest {
    private String title;
    private String content;
    private String category;
    private Boolean top;
    private Integer eventCapacity;
    private String eventLocation;
    private LocalDateTime eventStartTime;
    private LocalDateTime registrationDeadline;
}
