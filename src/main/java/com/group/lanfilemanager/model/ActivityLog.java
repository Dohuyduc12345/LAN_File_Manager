package com.group.lanfilemanager.model;

import java.util.Date;

public class ActivityLog {
    private int id;
    private String actionType;
    private String target;
    private Date time;
    private String result;

    // Quan hệ ghi nhận hoạt động của User (1 - 0..*)
    private User user;

    public ActivityLog() {
    }

    public ActivityLog(int id, String actionType, String target, Date time, String result) {
        this.id = id;
        this.actionType = actionType;
        this.target = target;
        this.time = time;
        this.result = result;
    }

    // Getter & Setter
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getActionType() { return actionType; }
    public void setActionType(String actionType) { this.actionType = actionType; }

    public String getTarget() { return target; }
    public void setTarget(String target) { this.target = target; }

    public Date getTime() { return time; }
    public void setTime(Date time) { this.time = time; }

    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
}