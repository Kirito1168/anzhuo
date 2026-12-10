package com.example.violationquery.model;

import java.io.Serializable;

/** 用车记录实体：对应 upkeep_records 表（加油 / 保养 / 维修） */
public class UpkeepRecord implements Serializable {

    public static final String TYPE_FUEL = "加油";
    public static final String TYPE_MAINTAIN = "保养";
    public static final String TYPE_REPAIR = "维修";

    private int id;
    private int vehicleId;
    private String plate;
    private String type;
    private double amount;
    private int mileage;
    private String recordDate;
    private String remark;

    public UpkeepRecord() {
    }

    public UpkeepRecord(int id, int vehicleId, String plate, String type, double amount,
                        int mileage, String recordDate, String remark) {
        this.id = id;
        this.vehicleId = vehicleId;
        this.plate = plate;
        this.type = type;
        this.amount = amount;
        this.mileage = mileage;
        this.recordDate = recordDate;
        this.remark = remark;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getVehicleId() { return vehicleId; }
    public void setVehicleId(int vehicleId) { this.vehicleId = vehicleId; }
    public String getPlate() { return plate; }
    public void setPlate(String plate) { this.plate = plate; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public int getMileage() { return mileage; }
    public void setMileage(int mileage) { this.mileage = mileage; }
    public String getRecordDate() { return recordDate; }
    public void setRecordDate(String recordDate) { this.recordDate = recordDate; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}
