-- ============================================================
-- 逾期提醒去重标记：每条借阅记录只发送一次逾期通知
-- ============================================================

ALTER TABLE borrow_records
    ADD COLUMN overdue_notified BOOLEAN NOT NULL DEFAULT FALSE;
