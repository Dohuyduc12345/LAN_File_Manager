package com.group.lanfilemanager.service;

import com.group.lanfilemanager.model.User;
import com.group.lanfilemanager.repository.StorageRepository;
import java.sql.SQLException;

public class FileService {
    private final StorageRepository storageRepository = new StorageRepository();

    public void deleteItem(int itemId, String itemType, User currentUser) throws Exception {
        if (currentUser == null) {
            throw new SecurityException("Phiên đăng nhập không hợp lệ!");
        }
        try {
            boolean isFolder = "FOLDER".equalsIgnoreCase(itemType);

            // Bước 4 & Ngoại lệ E1/E2: Kiểm tra quyền xóa theo vai trò (Admin/Member) và sự tồn tại của dữ liệu
            boolean allowed = isFolder
                    ? storageRepository.canDeleteFolder(itemId, currentUser)
                    : storageRepository.canDeleteFile(itemId, currentUser);

            if (!allowed) {
                throw new SecurityException("Bạn không có quyền xóa đối tượng này hoặc dữ liệu không còn tồn tại!");
            }

            // Bước 7: Chuyển dữ liệu vào Recycle Bin tương ứng (lưu tối đa 30 ngày)
            boolean moved = isFolder
                    ? storageRepository.softDeleteFolder(itemId)
                    : storageRepository.softDeleteFile(itemId);

            if (!moved) {
                throw new IllegalStateException("Không thể chuyển dữ liệu vào Recycle Bin. Vui lòng thử lại!");
            }
        } catch (SQLException e) {
            // Ngoại lệ E3: Lỗi kết nối CSDL/LAN, giữ nguyên trạng thái dữ liệu
            throw new RuntimeException("Lỗi hệ thống khi chuyển dữ liệu vào Recycle Bin!", e);
        }
    }
}