package com.example.library.application.port.query;

import com.example.library.application.dto.query.NotificationQuery;
import com.example.library.application.dto.view.NotificationView;
import com.example.library.application.dto.view.PageView;

/**
 * 读侧端口：通知分页与未读计数。
 */
public interface NotificationQueryPort {

    PageView<NotificationView> search(NotificationQuery query);

    long countUnread();
}
