package com.group.lanfilemanager.service;

import com.group.lanfilemanager.model.*;
import com.group.lanfilemanager.repository.RecycleBinRepository;
import java.sql.SQLException;
import java.util.List;

public class RecycleBinService {
    private final RecycleBinRepository recycleBinRepository = new RecycleBinRepository();

    public List<File> getRecycleBinFiles(User currentUser) throws Exception {
        // Ngoại lệ E1: Kiểm tra phiên đăng nhập và quyền truy cập
        if (currentUser == null) {
            throw new SecurityException("Bạn không có quyền truy cập chức năng Recycle Bin!");
        }
        try {
            return recycleBinRepository.findDeletedFiles(currentUser);
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi truy xuất dữ liệu Recycle Bin từ máy chủ!", e);
        }
    }

    public void restoreItem(int itemId, String itemType, User currentUser) throws Exception {
        if (currentUser == null) {
            throw new SecurityException("Không đủ quyền thực hiện thao tác khôi phục!");
        }
        try {
            boolean restored = "FOLDER".equalsIgnoreCase(itemType)
                    ? recycleBinRepository.restoreFolder(itemId, currentUser)
                    : recycleBinRepository.restoreFile(itemId, currentUser);

            // Ngoại lệ E2: Đối tượng không còn tồn tại, đã bị xóa vĩnh viễn hoặc không thuộc quyền sở hữu
            if (!restored) {
                throw new IllegalStateException("Dữ liệu không còn tồn tại trong Recycle Bin hoặc bạn không có quyền khôi phục!");
            }
        } catch (SQLException e) {
            // Ngoại lệ E3: Lỗi kết nối CSDL/LAN, giữ nguyên dữ liệu trong Recycle Bin
            throw new RuntimeException("Khôi phục thất bại do lỗi kết nối máy chủ. Dữ liệu vẫn được giữ trong Recycle Bin!", e);
        }
    }
    // [UC-13] Xóa vĩnh viễn một hoặc nhiều đối tượng (chỉ dành cho Admin)
    public void permanentDeleteItems(List<Integer> itemIds, List<String> itemTypes, User currentUser) throws Exception {
        if (!(currentUser instanceof Admin)) {
            throw new SecurityException("Chỉ Quản trị viên (Admin) mới có quyền xóa vĩnh viễn dữ liệu!");
        }
        if (itemIds == null || itemIds.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng chọn ít nhất một tập tin hoặc thư mục cần xóa vĩnh viễn!");
        }

        try {
            for (int i = 0; i < itemIds.size(); i++) {
                int id = itemIds.get(i);
                String type = itemTypes.get(i);

                boolean deleted = "FOLDER".equalsIgnoreCase(type)
                        ? recycleBinRepository.permanentDeleteFolder(id)
                        : recycleBinRepository.permanentDeleteFile(id);

                if (!deleted) {
                    throw new IllegalStateException("Dữ liệu (ID: " + id + ") không còn tồn tại hoặc đã bị xóa trước đó!");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Xóa vĩnh viễn thất bại do lỗi cơ sở dữ liệu. Dữ liệu vẫn được giữ nguyên!", e);
        }
    }
}