package com.group.lanfilemanager.model;

public class SharedStorage extends Storage {

    public SharedStorage() {
        super();
    }

    public SharedStorage(int id, long quota, long usedSize) {
        super(id, quota, usedSize);
    }

    public void uploadFile(File file) {
        // TODO: Tải tập tin lên khu vực lưu trữ dùng chung
    }

    public void uploadFolder(Folder folder) {
        // TODO: Tải thư mục lên khu vực lưu trữ dùng chung
    }
}