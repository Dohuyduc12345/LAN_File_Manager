package com.group.lanfilemanager.service;

import com.group.lanfilemanager.model.*;
import com.group.lanfilemanager.repository.StorageRepository;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class QuotaService {
    private static final long MIN_PERSONAL_QUOTA = 5L * 1024 * 1024 * 1024; // Tối thiểu 5 GB (E4)
    private final StorageRepository storageRepository = new StorageRepository();

    // Xem thông tin dung lượng theo vai trò (Member: A1; Admin: toàn hệ thống)
    public Map<String, Object> getQuotaOverview(User currentUser) throws Exception {
        if (currentUser == null) {
            throw new SecurityException("Phiên đăng nhập không hợp lệ!");
        }
        try {
            Map<String, Object> overview = new HashMap<>();
            overview.put("sharedStorage", storageRepository.findSharedStorage());

            if (currentUser instanceof Admin) {
                overview.put("personalStorages", storageRepository.findAllPersonalStorages());
            } else {
                overview.put("myPersonalStorage", storageRepository.findPersonalStorageByOwner(currentUser.getId()));
            }
            return overview;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi truy xuất thông tin dung lượng từ cơ sở dữ liệu!", e);
        }
    }

    // Admin điều chỉnh quota cho PersonalStorage (A2, A5, E1, E2, E4)
    public String adjustPersonalQuota(int storageId, long currentQuotaBytes, int newQuotaGB, User currentUser) throws Exception {
        if (!(currentUser instanceof Admin)) {
            throw new SecurityException("Chỉ Quản trị viên (Admin) mới được phép điều chỉnh quota!");
        }
        // Ngoại lệ E1: Giá trị nhập không hợp lệ
        if (newQuotaGB <= 0) {
            throw new IllegalArgumentException("Giá trị quota nhập vào không hợp lệ!");
        }
        long newQuotaBytes = (long) newQuotaGB * 1024 * 1024 * 1024;

        // Ngoại lệ E4: Quota Personal Storage không được thấp hơn 5 GB
        if (newQuotaBytes < MIN_PERSONAL_QUOTA) {
            throw new IllegalArgumentException("Mức quota tối thiểu của Personal Storage là 5 GB!");
        }

        try {
            // Nhánh A5: Nếu giảm quota so với hiện tại, áp dụng sau thời hạn thông báo 3 ngày
            if (newQuotaBytes < currentQuotaBytes) {
                boolean scheduled = storageRepository.scheduleQuotaReduction(storageId, newQuotaBytes);
                if (!scheduled) {
                    throw new IllegalStateException("Không tìm thấy kho lưu trữ cá nhân cần điều chỉnh!");
                }
                return "Đã ghi nhận điều chỉnh giảm quota. Hệ thống sẽ gửi thông báo và tự động áp dụng sau 3 ngày!";
            }

            // Nhánh A2: Tăng hoặc giữ nguyên quota -> áp dụng ngay lập tức
            boolean updated = storageRepository.updateQuota(storageId, newQuotaBytes);
            if (!updated) {
                throw new IllegalStateException("Không tìm thấy kho lưu trữ cá nhân cần điều chỉnh!");
            }
            return "Cập nhật quota Personal Storage thành công!";
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi kết nối cơ sở dữ liệu, quota hiện tại được giữ nguyên!", e);
        }
    }

    // Admin điều chỉnh quota cho SharedStorage (A3, E1, E2, E3)
    public String adjustSharedQuota(int storageId, int newQuotaGB, User currentUser) throws Exception {
        if (!(currentUser instanceof Admin)) {
            throw new SecurityException("Chỉ Quản trị viên (Admin) mới được phép điều chỉnh quota!");
        }
        if (newQuotaGB <= 0) {
            throw new IllegalArgumentException("Giá trị quota nhập vào không hợp lệ!");
        }
        long newQuotaBytes = (long) newQuotaGB * 1024 * 1024 * 1024;

        try {
            boolean updated = storageRepository.updateQuota(storageId, newQuotaBytes);
            if (!updated) {
                throw new IllegalStateException("Không tìm thấy khu vực Shared Storage!");
            }
            return "Cập nhật quota Shared Storage thành công!";
        } catch (SQLException e) {
            throw new RuntimeException("Không thể cập nhật quota do lỗi cơ sở dữ liệu!", e);
        }
    }
}