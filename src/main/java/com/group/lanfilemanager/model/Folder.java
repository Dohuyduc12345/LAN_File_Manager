package com.group.lanfilemanager.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Folder {
    private int id;
    private String name;
    private Date createdAt;
    private boolean isDeleted;
    private Date deletedAt;
    private String status;

    // Quan hệ kết hợp & đệ quy thư mục cha (0..1) - con (0..*)
    private User creator;
    private Storage storage;
    private Folder parentFolder;
    private List<Folder> subFolders = new ArrayList<>();
    private List<File> files = new ArrayList<>();

    public Folder() {
    }

    public Folder(int id, String name, Date createdAt, boolean isDeleted, Date deletedAt, String status) {
        this.id = id;
        this.name = name;
        this.createdAt = createdAt;
        this.isDeleted = isDeleted;
        this.deletedAt = deletedAt;
        this.status = status;
    }

    public Folder createSubFolder(String name) {
        // TODO: Tạo thư mục con bên trong thư mục hiện tại
        return null;
    }

    public void uploadFolder(Folder folder) {
        // TODO: Tải thư mục con vào thư mục hiện tại
    }

    public File createFile(String name) {
        // TODO: Tạo tập tin mới trong thư mục
        return null;
    }

    public void uploadFile(File file) {
        // TODO: Tải tập tin vào thư mục
    }

    public void rename(String newName) {
        // TODO: Đổi tên thư mục
    }

    public void delete() {
        // TODO: Xóa tạm thời thư mục (chuyển vào Recycle Bin)
    }

    public void restore() {
        // TODO: Khôi phục thư mục từ Recycle Bin
    }

    public void download() {
        // TODO: Nén và tải xuống thư mục
    }

    // Getter & Setter
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public boolean isDeleted() { return isDeleted; }
    public void setDeleted(boolean deleted) { isDeleted = deleted; }

    public Date getDeletedAt() { return deletedAt; }
    public void setDeletedAt(Date deletedAt) { this.deletedAt = deletedAt; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public User getCreator() { return creator; }
    public void setCreator(User creator) { this.creator = creator; }

    public Storage getStorage() { return storage; }
    public void setStorage(Storage storage) { this.storage = storage; }

    public Folder getParentFolder() { return parentFolder; }
    public void setParentFolder(Folder parentFolder) { this.parentFolder = parentFolder; }

    public List<Folder> getSubFolders() { return subFolders; }
    public List<File> getFiles() { return files; }
}