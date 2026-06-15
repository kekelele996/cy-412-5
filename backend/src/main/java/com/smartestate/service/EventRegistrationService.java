package com.smartestate.service;

import com.smartestate.dto.EventRegisterRequest;
import com.smartestate.entity.EventRegistration;

import java.util.List;

public interface EventRegistrationService {
    EventRegistration register(Long announcementId, Long userId, String role, EventRegisterRequest request);
    void cancel(Long announcementId, Long userId, String role);
    List<EventRegistration> listByAnnouncement(Long announcementId, String role);
    EventRegistration checkIn(Long registrationId, String role);
    byte[] exportSignInSheet(Long announcementId, String role);
    Integer getRegisteredCount(Long announcementId);
    boolean isUserRegistered(Long announcementId, Long userId);
}
