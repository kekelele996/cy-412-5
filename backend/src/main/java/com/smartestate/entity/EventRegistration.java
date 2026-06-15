package com.smartestate.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("event_registrations")
public class EventRegistration {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long announcementId;
    private Long userId;
    private String contactName;
    private String contactPhone;
    private Integer participants;
    private Boolean checkedIn;
    private LocalDateTime checkInAt;
    private LocalDateTime registeredAt;

    @TableField(exist = false)
    private User user;

    @TableField(exist = false)
    private Announcement announcement;
}
