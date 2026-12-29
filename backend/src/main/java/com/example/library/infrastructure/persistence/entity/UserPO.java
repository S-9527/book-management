package com.example.library.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.example.library.domain.model.Role;
import lombok.Data;

import java.time.Instant;

@Data
@TableName("users")
public class UserPO {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;

    private String passwordHash;

    private String nickname;

    private Role role;

    private Boolean status;

    @TableField(fill = FieldFill.INSERT)
    private Instant createdAt;
}
