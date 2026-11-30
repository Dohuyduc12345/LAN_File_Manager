package com.group.lanfilemanager.service;

import com.group.lanfilemanager.model.*;
import com.group.lanfilemanager.repository.UserRepository;
import java.sql.SQLException;
import java.util.List;

public class AccountService {
    private final UserRepository userRepository = new UserRepository();

    private void checkAdminPermission(User currentUser) {
        if (!(currentUser instanceof Admin)) {
            throw new SecurityException("Chỉ Quản trị viên (Admin) mới có quyền quản lý tài khoản!");
        }
    }

    public List<Member> getMemberAccounts(User currentUser) throws Exception {
        checkAdminPermission(currentUser);
        try {
            return userRepository.findAllMembers();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi truy xuất danh sách tài khoản Member!", e);
        }
    }

    public void createMemberAccount(String username, String password, User currentUser) throws Exception {
        checkAdminPermission(currentUser);

        // Ngoại lệ E1: Kiểm tra tính hợp lệ của thông tin đầu vào
        if (username == null || username.trim().length() < 3
                || password == null || password.trim().length() < 6) {
            throw new IllegalArgumentException("Tên đăng nhập phải từ 3 ký tự và mật khẩu từ 6 ký tự trở lên!");
        }

        try {
            // Ngoại lệ E2: Kiểm tra tính duy nhất của tên đăng nhập
            if (userRepository.existsByUsername(username.trim())) {
                throw new IllegalArgumentException("Tên đăng nhập đã tồn tại, vui lòng nhập tên khác!");
            }
            userRepository.createMemberWithDefaultStorage(username.trim(), password);
        } catch (SQLException e) {
            // Ngoại lệ E3: Quá trình tạo tài khoản thất bại
            throw new RuntimeException("Tạo tài khoản thất bại do lỗi cơ sở dữ liệu!", e);
        }
    }

    public void updateMemberAccount(int userId, String newPassword, User currentUser) throws Exception {
        checkAdminPermission(currentUser);
        if (newPassword == null || newPassword.trim().length() < 6) {
            throw new IllegalArgumentException("Mật khẩu mới không hợp lệ (tối thiểu 6 ký tự)!");
        }
        try {
            if (!userRepository.updateMemberInfo(userId, newPassword)) {
                throw new IllegalStateException("Không tìm thấy tài khoản Member cần cập nhật!");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Cập nhật thông tin tài khoản thất bại!", e);
        }
    }

    public void setMemberLockStatus(int userId, boolean lock, User currentUser) throws Exception {
        checkAdminPermission(currentUser);
        try {
            if (!userRepository.updateLockStatus(userId, lock)) {
                throw new IllegalStateException("Không thể thay đổi trạng thái khóa của tài khoản!");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi cập nhật trạng thái tài khoản trên máy chủ!", e);
        }
    }
}