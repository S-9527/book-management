package com.example.library.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.Instant;

@Data
@TableName("readers")
public class ReaderPO {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String cardNo;

    private String name;

    private String phone;

    private String email;

    private Boolean status;

    @TableField(fill = FieldFill.INSERT)
    private Instant createdAt;
}
