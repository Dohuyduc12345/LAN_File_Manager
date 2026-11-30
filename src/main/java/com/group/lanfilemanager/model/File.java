package com.group.lanfilemanager.model;

import java.util.Date;

public class File {
    private int id;
    private String name;
    private long size;
    private Date uploadedAt;
    private boolean isDeleted;
    private Date deletedAt;
    private String status;

    // Quan hệ kết hợp với User (1), Storage (1) và Folder (0..1)
    private User uploader;
    private Storage storage;
    private Folder folder;

    public File() {
    }

    public File(int id, String name, long size, Date uploadedAt, boolean isDeleted, Date deletedAt, String status) {
        this.id = id;
        this.name = name;
        this.size = size;
        this.uploadedAt = uploadedAt;
        this.isDeleted = isDeleted;
        this.deletedAt = deletedAt;
        this.status = status;
    }

    public void rename(String newName) {
        // TODO: Đổi tên tập tin
    }

    public void delete() {
        // TODO: Xóa tạm thời tập tin (chuyển vào Recycle Bin)
    }

    public void restore() {
        // TODO: Khôi phục tập tin từ Recycle Bin
    }

    public void download() {
        // TODO: Tải tập tin về máy khách
    }

    // Getter & Setter
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public long getSize() { return size; }
    public void setSize(long size) { this.size = size; }

    public Date getUploadedAt() { return uploadedAt; }
    public void setUploadedAt(Date uploadedAt) { this.uploadedAt = uploadedAt; }

    public boolean isDeleted() { return isDeleted; }
    public void setDeleted(boolean deleted) { isDeleted = deleted; }

    public Date getDeletedAt() { return deletedAt; }
    public void setDeletedAt(Date deletedAt) { this.deletedAt = deletedAt; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public User getUploader() { return uploader; }
    public void setUploader(User uploader) { this.uploader = uploader; }

    public Storage getStorage() { return storage; }
    public void setStorage(Storage storage) { this.storage = storage; }

    public Folder getFolder() { return folder; }
    public void setFolder(Folder folder) { this.folder = folder; }
}