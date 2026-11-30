package com.group.lanfilemanager.model;

import java.util.ArrayList;
import java.util.List;

public abstract class User {
    private int id;
    private String username;
    private String password;
    private boolean isLocked;

    // Quan hệ kết hợp (Association)
    private List<Folder> createdFolders = new ArrayList<>();
    private List<File> uploadedFiles = new ArrayList<>();
    private List<ActivityLog> activityLogs = new ArrayList<>();

    public User() {
    }

    public User(int id, String username, String password, boolean isLocked) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.isLocked = isLocked;
    }

    public boolean checkPassword(String password) {
        // TODO: Đối chiếu mật khẩu đầu vào với mật khẩu đã lưu
        return false;
    }

    public void changePassword(String newPassword) {
        // TODO: Cập nhật mật khẩu mới cho tài khoản
    }

    // Getter & Setter
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public boolean isLocked() { return isLocked; }
    public void setLocked(boolean locked) { isLocked = locked; }

    public List<Folder> getCreatedFolders() { return createdFolders; }
    public List<File> getUploadedFiles() { return uploadedFiles; }
    public List<ActivityLog> getActivityLogs() { return activityLogs; }
}