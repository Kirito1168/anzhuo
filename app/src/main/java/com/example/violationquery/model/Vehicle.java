package com.example.violationquery.model;

import java.io.Serializable;

/** 车辆实体：对应 vehicles 表 */
public class Vehicle implements Serializable {

    private int id;
    private String plate;       // 车牌号
    private String vin;         // 车架号
    private String engine;      // 发动机号
    private String brand;       // 品牌型号
    private String color;       // 颜色
    private String owner;       // 车主
    private String note;        // 备注
    private boolean defaultCar; // 是否默认车辆
    private String createdAt;   // 绑定时间
    private String inspectionDate; // 年检到期日
    private String insuranceDate;  // 保险到期日

    public Vehicle() {
    }

    public Vehicle(int id, String plate, String vin, String engine, String brand,
                   String color, String owner, String note, boolean defaultCar,
                   String createdAt) {
        this(id, plate, vin, engine, brand, color, owner, note, defaultCar, createdAt,
                null, null);
    }

    public Vehicle(int id, String plate, String vin, String engine, String brand,
                   String color, String owner, String note, boolean defaultCar,
                   String createdAt, String inspectionDate, String insuranceDate) {
        this.id = id;
        this.plate = plate;
        this.vin = vin;
        this.engine = engine;
        this.brand = brand;
        this.color = color;
        this.owner = owner;
        this.note = note;
        this.defaultCar = defaultCar;
        this.createdAt = createdAt;
        this.inspectionDate = inspectionDate;
        this.insuranceDate = insuranceDate;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getPlate() { return plate; }
    public void setPlate(String plate) { this.plate = plate; }
    public String getVin() { return vin; }
    public void setVin(String vin) { this.vin = vin; }
    public String getEngine() { return engine; }
    public void setEngine(String engine) { this.engine = engine; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    public String getOwner() { return owner; }
    public void setOwner(String owner) { this.owner = owner; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public boolean isDefaultCar() { return defaultCar; }
    public void setDefaultCar(boolean defaultCar) { this.defaultCar = defaultCar; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public String getInspectionDate() { return inspectionDate; }
    public void setInspectionDate(String inspectionDate) { this.inspectionDate = inspectionDate; }
    public String getInsuranceDate() { return insuranceDate; }
    public void setInsuranceDate(String insuranceDate) { this.insuranceDate = insuranceDate; }

    @Override
    public String toString() {
        return plate + "  " + (brand == null ? "" : brand);
    }
}
