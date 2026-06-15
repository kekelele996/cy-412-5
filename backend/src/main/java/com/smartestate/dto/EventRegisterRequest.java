package com.smartestate.dto;

import lombok.Data;

@Data
public class EventRegisterRequest {
    private String contactName;
    private String contactPhone;
    private Integer participants;
}
