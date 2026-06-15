package com.smartestate.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("announcements")
public class Announcement {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String content;
    private String category;
    private Long publisherId;
    private LocalDateTime publishAt;
    private Boolean top;
    private Integer readCount;
    private Integer eventCapacity;
    private String eventLocation;
    private LocalDateTime eventStartTime;
    private LocalDateTime registrationDeadline;

    @TableField(exist = false)
    private User publisher;

    @TableField(exist = false)
    private Integer registeredCount;

    @TableField(exist = false)
    private Boolean userRegistered;
}
