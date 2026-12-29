package com.example.library.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.library.dto.TopBook;
import com.example.library.entity.BorrowRecord;
import com.example.library.entity.BorrowStatus;
import org.apache.ibatis.annotations.Param;

import java.time.Instant;
import java.util.List;

public interface BorrowRecordMapper extends BaseMapper<BorrowRecord> {

    IPage<BorrowRecord> selectRecordPage(Page<BorrowRecord> page,
                                         @Param("keyword") String keyword,
                                         @Param("status") BorrowStatus status,
                                         @Param("readerId") Long readerId);

    BorrowRecord selectRecordDetail(@Param("id") Long id);

    List<BorrowRecord> selectRecent(@Param("limit") int limit);

    List<TopBook> selectTopBorrowedBooks(@Param("limit") int limit);

    List<BorrowRecord> selectOverdue(@Param("now") Instant now, @Param("limit") int limit);
}
