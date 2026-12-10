package com.example.violationquery.model;

import java.io.Serializable;

/** 违章记录实体：对应 violations 表 */
public class Violation implements Serializable {

    private int id;
    private int vehicleId;
    private String plate;
    private String code;          // 违章代码
    private String type;          // 违章类别
    private String location;      // 路段地点
    private String time;          // 违章时间
    private double fine;          // 罚款金额
    private int points;           // 扣分
    private String deadline;      // 处理截止日期
    private boolean handled;      // 是否已处理
    private boolean paid;         // 是否已缴费
    private String queryTime;     // 查询时间

    public Violation() {
    }

    public Violation(int id, int vehicleId, String plate, String code, String type,
                     String location, String time, double fine, int points,
                     String deadline, boolean handled, boolean paid, String queryTime) {
        this.id = id;
        this.vehicleId = vehicleId;
        this.plate = plate;
        this.code = code;
        this.type = type;
        this.location = location;
        this.time = time;
        this.fine = fine;
        this.points = points;
        this.deadline = deadline;
        this.handled = handled;
        this.paid = paid;
        this.queryTime = queryTime;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getVehicleId() { return vehicleId; }
    public void setVehicleId(int vehicleId) { this.vehicleId = vehicleId; }
    public String getPlate() { return plate; }
    public void setPlate(String plate) { this.plate = plate; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }
    public double getFine() { return fine; }
    public void setFine(double fine) { this.fine = fine; }
    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }
    public String getDeadline() { return deadline; }
    public void setDeadline(String deadline) { this.deadline = deadline; }
    public boolean isHandled() { return handled; }
    public void setHandled(boolean handled) { this.handled = handled; }
    public boolean isPaid() { return paid; }
    public void setPaid(boolean paid) { this.paid = paid; }
    public String getQueryTime() { return queryTime; }
    public void setQueryTime(String queryTime) { this.queryTime = queryTime; }

    /** 列表项右侧状态文案 */
    public String getStatusText() {
        if (paid) {
            return "已缴清";
        }
        return handled ? "已处理待缴" : "待处理";
    }
}
