package com.example.violationquery.model;

import java.io.Serializable;

/** 提醒实体：对应 reminders 表 */
public class Reminder implements Serializable {

    public static final int LEVEL_NORMAL = 1;
    public static final int LEVEL_IMPORTANT = 2;
    public static final int LEVEL_URGENT = 3;

    private int id;
    private int vehicleId;
    private String title;
    private String content;
    private String remindDate;
    private int level;
    private boolean read;
    private String createdAt;

    public Reminder() {
    }

    public Reminder(int id, int vehicleId, String title, String content,
                    String remindDate, int level, boolean read, String createdAt) {
        this.id = id;
        this.vehicleId = vehicleId;
        this.title = title;
        this.content = content;
        this.remindDate = remindDate;
        this.level = level;
        this.read = read;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getVehicleId() { return vehicleId; }
    public void setVehicleId(int vehicleId) { this.vehicleId = vehicleId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getRemindDate() { return remindDate; }
    public void setRemindDate(String remindDate) { this.remindDate = remindDate; }
    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = level; }
    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getLevelText() {
        if (level == LEVEL_URGENT) {
            return "紧急";
        }
        if (level == LEVEL_IMPORTANT) {
            return "重要";
        }
        return "普通";
    }
}
