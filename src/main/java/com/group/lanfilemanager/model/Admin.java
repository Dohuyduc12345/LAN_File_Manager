package com.group.lanfilemanager.model;

import java.util.ArrayList;
import java.util.List;

public class Admin extends User {
    // Quan hệ quản lý 1..* - 1..* với Storage
    private List<Storage> managedStorages = new ArrayList<>();

    public Admin() {
        super();
    }

    public Admin(int id, String username, String password, boolean isLocked) {
        super(id, username, password, isLocked);
    }

    public List<ActivityLog> viewLogs() {
        // TODO: Truy xuất danh sách nhật ký hoạt động của hệ thống
        return new ArrayList<>();
    }

    public void lockMember(Member member) {
        // TODO: Khóa tài khoản thành viên
    }

    public void unlockMember(Member member) {
        // TODO: Mở khóa tài khoản thành viên
    }

    public List<File> viewPendingFiles() {
        // TODO: Lấy danh sách tập tin đang chờ phê duyệt
        return new ArrayList<>();
    }

    public void approveFolder(Folder folder) {
        // TODO: Phê duyệt thư mục trên vùng lưu trữ chung
    }

    public void rejectFolder(Folder folder) {
        // TODO: Từ chối thư mục trên vùng lưu trữ chung
    }

    public void approveFile(File file) {
        // TODO: Phê duyệt tập tin trên vùng lưu trữ chung
    }

    public void rejectFile(File file) {
        // TODO: Từ chối tập tin trên vùng lưu trữ chung
    }

    public List<Storage> getManagedStorages() { return managedStorages; }
}