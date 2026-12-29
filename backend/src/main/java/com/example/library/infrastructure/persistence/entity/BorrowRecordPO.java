package com.example.library.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.example.library.domain.model.BorrowStatus;
import lombok.Data;

import java.time.Instant;

@Data
@TableName("borrow_records")
public class BorrowRecordPO {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long bookId;

    private Long readerId;

    private Instant borrowDate;

    private Instant dueDate;

    private Instant returnDate;

    private BorrowStatus status;

    private Long operatorId;

    private String remark;

    private Boolean overdueNotified;

    @TableField(fill = FieldFill.INSERT)
    private Instant createdAt;

    @TableField(exist = false)
    private String bookTitle;

    @TableField(exist = false)
    private String bookIsbn;

    @TableField(exist = false)
    private String readerName;

    @TableField(exist = false)
    private String readerCardNo;

    @TableField(exist = false)
    private String operatorName;
}
