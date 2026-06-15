package com.smartestate.controller;

import com.smartestate.common.Constants;
import com.smartestate.common.Result;
import com.smartestate.dto.EventRegisterRequest;
import com.smartestate.entity.EventRegistration;
import com.smartestate.service.EventRegistrationService;
import com.smartestate.utils.LogUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/events")
public class EventRegistrationController {
    private final EventRegistrationService eventRegistrationService;

    public EventRegistrationController(EventRegistrationService eventRegistrationService) {
        this.eventRegistrationService = eventRegistrationService;
    }

    @PostMapping("/{announcementId}/register")
    public Result<EventRegistration> register(@PathVariable Long announcementId,
                                              @RequestBody EventRegisterRequest body,
                                              HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(Constants.CURRENT_USER_ID);
        String role = (String) request.getAttribute(Constants.CURRENT_USER_ROLE);
        LogUtil.info("EventRegistrationController register announcementId=%d userId=%d role=%s", announcementId, userId, role);
        return Result.ok(eventRegistrationService.register(announcementId, userId, role, body));
    }

    @DeleteMapping("/{announcementId}/register")
    public Result<Void> cancel(@PathVariable Long announcementId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(Constants.CURRENT_USER_ID);
        String role = (String) request.getAttribute(Constants.CURRENT_USER_ROLE);
        LogUtil.info("EventRegistrationController cancel announcementId=%d userId=%d role=%s", announcementId, userId, role);
        eventRegistrationService.cancel(announcementId, userId, role);
        return Result.ok(null);
    }

    @GetMapping("/{announcementId}/registrations")
    public Result<List<EventRegistration>> listRegistrations(@PathVariable Long announcementId,
                                                              HttpServletRequest request) {
        String role = (String) request.getAttribute(Constants.CURRENT_USER_ROLE);
        LogUtil.info("EventRegistrationController listRegistrations announcementId=%d role=%s", announcementId, role);
        return Result.ok(eventRegistrationService.listByAnnouncement(announcementId, role));
    }

    @PutMapping("/registrations/{registrationId}/check-in")
    public Result<EventRegistration> checkIn(@PathVariable Long registrationId,
                                              HttpServletRequest request) {
        String role = (String) request.getAttribute(Constants.CURRENT_USER_ROLE);
        LogUtil.info("EventRegistrationController checkIn registrationId=%d role=%s", registrationId, role);
        return Result.ok(eventRegistrationService.checkIn(registrationId, role));
    }

    @GetMapping("/{announcementId}/export")
    public ResponseEntity<byte[]> exportSignInSheet(@PathVariable Long announcementId,
                                                     HttpServletRequest request) {
        String role = (String) request.getAttribute(Constants.CURRENT_USER_ROLE);
        LogUtil.info("EventRegistrationController exportSignInSheet announcementId=%d role=%s", announcementId, role);
        byte[] data = eventRegistrationService.exportSignInSheet(announcementId, role);
        String filename = "event_" + announcementId + "_signin.csv";
        String encodedFilename = URLEncoder.encode(filename, StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedFilename)
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(data);
    }
}
