package com.smartestate.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.smartestate.common.ErrorCode;
import com.smartestate.constants.LogTemplates;
import com.smartestate.dto.EventRegisterRequest;
import com.smartestate.entity.Announcement;
import com.smartestate.entity.EventRegistration;
import com.smartestate.entity.User;
import com.smartestate.mapper.AnnouncementMapper;
import com.smartestate.mapper.EventRegistrationMapper;
import com.smartestate.mapper.UserMapper;
import com.smartestate.service.EventRegistrationService;
import com.smartestate.service.OperationLogService;
import com.smartestate.utils.LogUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class EventRegistrationServiceImpl implements EventRegistrationService {
    private final EventRegistrationMapper eventRegistrationMapper;
    private final AnnouncementMapper announcementMapper;
    private final UserMapper userMapper;
    private final OperationLogService operationLogService;

    public EventRegistrationServiceImpl(EventRegistrationMapper eventRegistrationMapper,
                                        AnnouncementMapper announcementMapper,
                                        UserMapper userMapper,
                                        OperationLogService operationLogService) {
        this.eventRegistrationMapper = eventRegistrationMapper;
        this.announcementMapper = announcementMapper;
        this.userMapper = userMapper;
        this.operationLogService = operationLogService;
    }

    @Override
    @Transactional
    public EventRegistration register(Long announcementId, Long userId, String role, EventRegisterRequest request) {
        Announcement announcement = announcementMapper.selectById(announcementId);
        if (announcement == null) {
            throw new IllegalArgumentException(ErrorCode.EVENT_NOT_FOUND.format(announcementId, role));
        }
        if (!"event".equals(announcement.getCategory())) {
            throw new IllegalArgumentException(ErrorCode.EVENT_NOT_EVENT.format(announcementId, role));
        }
        if (announcement.getRegistrationDeadline() != null
                && LocalDateTime.now().isAfter(announcement.getRegistrationDeadline())) {
            throw new IllegalArgumentException(ErrorCode.EVENT_REGISTRATION_CLOSED.format(announcementId, role));
        }
        EventRegistration existing = eventRegistrationMapper.selectOne(
                new LambdaQueryWrapper<EventRegistration>()
                        .eq(EventRegistration::getAnnouncementId, announcementId)
                        .eq(EventRegistration::getUserId, userId));
        if (existing != null) {
            throw new IllegalArgumentException(ErrorCode.EVENT_ALREADY_REGISTERED.format(announcementId, role));
        }
        Integer rawParticipants = request.getParticipants();
        if (rawParticipants != null && rawParticipants < 1) {
            throw new IllegalArgumentException(ErrorCode.EVENT_PARTICIPANTS_INVALID.format(announcementId, role));
        }
        int requestParticipants = rawParticipants != null ? rawParticipants : 1;
        if (announcement.getEventCapacity() != null && announcement.getEventCapacity() > 0) {
            Integer registered = getRegisteredCount(announcementId);
            if (registered + requestParticipants > announcement.getEventCapacity()) {
                throw new IllegalArgumentException(ErrorCode.EVENT_FULL.format(announcementId, role));
            }
        }
        User user = userMapper.selectById(userId);
        EventRegistration registration = new EventRegistration();
        registration.setAnnouncementId(announcementId);
        registration.setUserId(userId);
        registration.setContactName(request.getContactName() != null ? request.getContactName() : (user != null ? user.getNickname() : ""));
        registration.setContactPhone(request.getContactPhone() != null ? request.getContactPhone() : (user != null ? user.getPhone() : ""));
        registration.setParticipants(requestParticipants);
        registration.setCheckedIn(false);
        registration.setRegisteredAt(LocalDateTime.now());
        eventRegistrationMapper.insert(registration);
        operationLogService.record(userId, role, "event.register", "EventRegistration", registration.getId(),
                String.format(LogTemplates.EVENT_REGISTER, announcementId, userId, role));
        LogUtil.info(LogTemplates.EVENT_REGISTER, announcementId, userId, role);
        return registration;
    }

    @Override
    @Transactional
    public void cancel(Long announcementId, Long userId, String role) {
        Announcement announcement = announcementMapper.selectById(announcementId);
        if (announcement == null) {
            throw new IllegalArgumentException(ErrorCode.EVENT_NOT_FOUND.format(announcementId, role));
        }
        EventRegistration existing = eventRegistrationMapper.selectOne(
                new LambdaQueryWrapper<EventRegistration>()
                        .eq(EventRegistration::getAnnouncementId, announcementId)
                        .eq(EventRegistration::getUserId, userId));
        if (existing == null) {
            throw new IllegalArgumentException(ErrorCode.EVENT_NOT_REGISTERED.format(announcementId, role));
        }
        eventRegistrationMapper.deleteById(existing.getId());
        operationLogService.record(userId, role, "event.cancel", "EventRegistration", existing.getId(),
                String.format(LogTemplates.EVENT_CANCEL, announcementId, userId, role));
        LogUtil.info(LogTemplates.EVENT_CANCEL, announcementId, userId, role);
    }

    @Override
    public List<EventRegistration> listByAnnouncement(Long announcementId, String role) {
        Announcement announcement = announcementMapper.selectById(announcementId);
        if (announcement == null) {
            throw new IllegalArgumentException(ErrorCode.EVENT_NOT_FOUND.format(announcementId, role));
        }
        List<EventRegistration> registrations = eventRegistrationMapper.selectList(
                new LambdaQueryWrapper<EventRegistration>()
                        .eq(EventRegistration::getAnnouncementId, announcementId)
                        .orderByAsc(EventRegistration::getRegisteredAt));
        for (EventRegistration reg : registrations) {
            User user = userMapper.selectById(reg.getUserId());
            if (user != null) {
                user.setPasswordHash(null);
                reg.setUser(user);
            }
        }
        operationLogService.record(null, role, "event.registrationList", "Announcement", announcementId,
                String.format(LogTemplates.EVENT_REGISTRATION_LIST, announcementId, role));
        LogUtil.info(LogTemplates.EVENT_REGISTRATION_LIST, announcementId, role);
        return registrations;
    }

    @Override
    @Transactional
    public EventRegistration checkIn(Long registrationId, String role) {
        EventRegistration registration = eventRegistrationMapper.selectById(registrationId);
        if (registration == null) {
            throw new IllegalArgumentException(ErrorCode.EVENT_NOT_FOUND.format(registrationId, role));
        }
        eventRegistrationMapper.update(null,
                new LambdaUpdateWrapper<EventRegistration>()
                        .eq(EventRegistration::getId, registrationId)
                        .set(EventRegistration::getCheckedIn, true)
                        .set(EventRegistration::getCheckInAt, LocalDateTime.now()));
        registration.setCheckedIn(true);
        registration.setCheckInAt(LocalDateTime.now());
        operationLogService.record(null, role, "event.checkIn", "EventRegistration", registrationId,
                String.format(LogTemplates.EVENT_CHECK_IN, registration.getAnnouncementId(), registration.getUserId(), role));
        LogUtil.info(LogTemplates.EVENT_CHECK_IN, registration.getAnnouncementId(), registration.getUserId(), role);
        return registration;
    }

    @Override
    public byte[] exportSignInSheet(Long announcementId, String role) {
        Announcement announcement = announcementMapper.selectById(announcementId);
        if (announcement == null) {
            throw new IllegalArgumentException(ErrorCode.EVENT_NOT_FOUND.format(announcementId, role));
        }
        List<EventRegistration> registrations = listByAnnouncement(announcementId, role);
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            OutputStreamWriter writer = new OutputStreamWriter(baos, StandardCharsets.UTF_8);
            writer.write('\uFEFF');
            writer.write("序号,姓名,联系电话,楼栋单元,参与人数,报名时间,签到状态,签到时间\n");
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            int index = 1;
            for (EventRegistration reg : registrations) {
                User user = reg.getUser();
                String buildingRoom = "";
                if (user != null) {
                    if (user.getBuilding() != null) buildingRoom += user.getBuilding();
                    if (user.getUnit() != null) buildingRoom += user.getUnit();
                    if (user.getRoom() != null) buildingRoom += user.getRoom();
                }
                String checkInStatus = Boolean.TRUE.equals(reg.getCheckedIn()) ? "已签到" : "未签到";
                String checkInTime = reg.getCheckInAt() != null ? reg.getCheckInAt().format(formatter) : "";
                writer.write(String.format("%d,%s,%s,%s,%d,%s,%s,%s\n",
                        index++,
                        reg.getContactName(),
                        reg.getContactPhone(),
                        buildingRoom,
                        reg.getParticipants(),
                        reg.getRegisteredAt().format(formatter),
                        checkInStatus,
                        checkInTime));
            }
            writer.flush();
            operationLogService.record(null, role, "event.export", "Announcement", announcementId,
                    String.format(LogTemplates.EVENT_EXPORT, announcementId, role));
            LogUtil.info(LogTemplates.EVENT_EXPORT, announcementId, role);
            return baos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("导出签到表失败", e);
        }
    }

    @Override
    public Integer getRegisteredCount(Long announcementId) {
        List<EventRegistration> registrations = eventRegistrationMapper.selectList(
                new LambdaQueryWrapper<EventRegistration>()
                        .eq(EventRegistration::getAnnouncementId, announcementId)
                        .select(EventRegistration::getParticipants));
        return registrations.stream().mapToInt(r -> r.getParticipants() != null ? r.getParticipants() : 1).sum();
    }

    @Override
    public boolean isUserRegistered(Long announcementId, Long userId) {
        EventRegistration existing = eventRegistrationMapper.selectOne(
                new LambdaQueryWrapper<EventRegistration>()
                        .eq(EventRegistration::getAnnouncementId, announcementId)
                        .eq(EventRegistration::getUserId, userId));
        return existing != null;
    }
}
