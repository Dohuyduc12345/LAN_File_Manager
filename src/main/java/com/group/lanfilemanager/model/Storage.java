package com.group.lanfilemanager.model;

import java.util.ArrayList;
import java.util.List;

public abstract class Storage {
    private int id;
    private long quota;
    private long usedSize;

    // Quan hệ chứa 1 - 0..* với Folder và File
    private List<Folder> folders = new ArrayList<>();
    private List<File> files = new ArrayList<>();

    public Storage() {
    }

    public Storage(int id, long quota, long usedSize) {
        this.id = id;
        this.quota = quota;
        this.usedSize = usedSize;
    }

    public boolean hasEnoughSpace(long size) {
        // TODO: Kiểm tra dung lượng khả dụng (quota - usedSize >= size)
        return false;
    }

    public void updateUsedSize(long delta) {
        // TODO: Cập nhật dung lượng đã sử dụng sau khi thêm/xóa dữ liệu
    }

    // Getter & Setter
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public long getQuota() { return quota; }
    public void setQuota(long quota) { this.quota = quota; }

    public long getUsedSize() { return usedSize; }
    public void setUsedSize(long usedSize) { this.usedSize = usedSize; }

    public List<Folder> getFolders() { return folders; }
    public List<File> getFiles() { return files; }
}