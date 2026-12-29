package com.example.library.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.library.domain.model.TopBook;
import com.example.library.domain.model.BorrowStatus;
import com.example.library.infrastructure.persistence.entity.BorrowRecordPO;
import org.apache.ibatis.annotations.Param;

import java.time.Instant;
import java.util.List;

public interface BorrowRecordMapper extends BaseMapper<BorrowRecordPO> {

    IPage<BorrowRecordPO> selectRecordPage(Page<BorrowRecordPO> page,
                                           @Param("keyword") String keyword,
                                           @Param("status") BorrowStatus status,
                                           @Param("readerId") Long readerId);

    BorrowRecordPO selectRecordDetail(@Param("id") Long id);

    List<BorrowRecordPO> selectRecent(@Param("limit") int limit);

    List<TopBook> selectTopBorrowedBooks(@Param("limit") int limit);

    List<BorrowRecordPO> selectOverdue(@Param("now") Instant now, @Param("limit") int limit);
}
