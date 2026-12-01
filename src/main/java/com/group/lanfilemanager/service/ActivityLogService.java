package com.group.lanfilemanager.service;

import com.group.lanfilemanager.model.*;
import com.group.lanfilemanager.repository.ActivityLogRepository;
import java.sql.SQLException;
import java.util.List;

public class ActivityLogService {
    private final ActivityLogRepository activityLogRepository = new ActivityLogRepository();

    private void checkAdminPermission(User currentUser) {
        if (!(currentUser instanceof Admin)) {
            throw new SecurityException("Chỉ Quản trị viên (Admin) mới được phép truy cập lịch sử hoạt động!");
        }
    }

    public List<ActivityLog> getActivityLogs(String usernameFilter, User currentUser) throws Exception {
        checkAdminPermission(currentUser);
        try {
            if (usernameFilter == null || usernameFilter.trim().isEmpty()) {
                return activityLogRepository.findRecentLogs();
            }
            // Nhánh A1: Lọc nhật ký theo tài khoản người dùng
            return activityLogRepository.findLogsByUsername(usernameFilter.trim());
        } catch (SQLException e) {
            // Ngoại lệ E1: Không thể truy xuất lịch sử do lỗi CSDL hoặc kết nối
            throw new RuntimeException("Lỗi truy xuất lịch sử hoạt động từ máy chủ dữ liệu!", e);
        }
    }

    public ActivityLog getLogDetail(int logId, User currentUser) throws Exception {
        checkAdminPermission(currentUser);
        try {
            ActivityLog log = activityLogRepository.findById(logId);
            // Ngoại lệ E2: Bản ghi không còn tồn tại hoặc không thể truy xuất chi tiết
            if (log == null) {
                throw new IllegalStateException("Bản ghi hoạt động không còn tồn tại trong hệ thống!");
            }
            return log;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi kết nối cơ sở dữ liệu khi tải chi tiết hoạt động!", e);
        }
    }
}