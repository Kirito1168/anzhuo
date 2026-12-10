package com.example.violationquery.model;

import java.io.Serializable;

/** 驾驶证记分实体：对应 driver_license 表 */
public class DriverLicense implements Serializable {

    private int id;
    private String name;
    private String licenseNo;
    private String level;
    private String issueDate;
    private String cycleStart;
    private String cycleEnd;
    private int usedPoints;
    private int totalPoints;

    public DriverLicense() {
    }

    public DriverLicense(int id, String name, String licenseNo, String level, String issueDate,
                         String cycleStart, String cycleEnd, int usedPoints, int totalPoints) {
        this.id = id;
        this.name = name;
        this.licenseNo = licenseNo;
        this.level = level;
        this.issueDate = issueDate;
        this.cycleStart = cycleStart;
        this.cycleEnd = cycleEnd;
        this.usedPoints = usedPoints;
        this.totalPoints = totalPoints;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getLicenseNo() { return licenseNo; }
    public void setLicenseNo(String licenseNo) { this.licenseNo = licenseNo; }
    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }
    public String getIssueDate() { return issueDate; }
    public void setIssueDate(String issueDate) { this.issueDate = issueDate; }
    public String getCycleStart() { return cycleStart; }
    public void setCycleStart(String cycleStart) { this.cycleStart = cycleStart; }
    public String getCycleEnd() { return cycleEnd; }
    public void setCycleEnd(String cycleEnd) { this.cycleEnd = cycleEnd; }
    public int getUsedPoints() { return usedPoints; }
    public void setUsedPoints(int usedPoints) { this.usedPoints = usedPoints; }
    public int getTotalPoints() { return totalPoints; }
    public void setTotalPoints(int totalPoints) { this.totalPoints = totalPoints; }

    /** 本周期剩余分数 */
    public int getRemainPoints() {
        return Math.max(0, totalPoints - usedPoints);
    }

    /** 已用分数占比 0~1，供进度条使用 */
    public float getUsedRatio() {
        if (totalPoints <= 0) {
            return 0f;
        }
        return Math.min(1f, (float) usedPoints / (float) totalPoints);
    }

    /** 证号脱敏展示 */
    public String getMaskedNo() {
        if (licenseNo == null || licenseNo.length() < 8) {
            return licenseNo == null ? "" : licenseNo;
        }
        return licenseNo.substring(0, 4) + "********" + licenseNo.substring(licenseNo.length() - 4);
    }
}
