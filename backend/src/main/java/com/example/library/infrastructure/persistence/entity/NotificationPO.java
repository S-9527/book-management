package com.example.library.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.example.library.domain.model.NotificationType;
import lombok.Data;

import java.time.Instant;

@Data
@TableName("notifications")
public class NotificationPO {

    @TableId(type = IdType.AUTO)
    private Long id;

    private NotificationType type;

    private String title;

    private String content;

    private Long refId;

    private Boolean isRead;

    @TableField(fill = FieldFill.INSERT)
    private Instant createdAt;
}
