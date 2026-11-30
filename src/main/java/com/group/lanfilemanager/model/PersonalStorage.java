package com.group.lanfilemanager.model;

public class PersonalStorage extends Storage {
    private Member owner;

    public PersonalStorage() {
        super();
    }

    public PersonalStorage(int id, long quota, long usedSize) {
        super(id, quota, usedSize);
    }

    public Folder createFolder(String name) {
        // TODO: Khởi tạo thư mục mới trong không gian cá nhân
        return null;
    }

    public void uploadFolder(Folder folder) {
        // TODO: Tải thư mục lên không gian cá nhân
    }

    public File createFile(String name) {
        // TODO: Tạo mới tập tin trong không gian cá nhân
        return null;
    }

    public void uploadFile(File file) {
        // TODO: Tải tập tin lên không gian cá nhân
    }

    public Member getOwner() { return owner; }
    public void setOwner(Member owner) { this.owner = owner; }
}