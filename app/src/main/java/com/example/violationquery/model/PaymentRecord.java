package com.example.violationquery.model;

import java.io.Serializable;

/** 缴费记录实体：对应 payments 表 */
public class PaymentRecord implements Serializable {

    private int id;
    private int violationId;
    private String plate;
    private String violationType;
    private double amount;
    private String method;      // 微信 / 支付宝 / 银行卡
    private String tradeNo;     // 交易流水号
    private String payTime;
    private String status;

    public PaymentRecord() {
    }

    public PaymentRecord(int id, int violationId, String plate, String violationType,
                         double amount, String method, String tradeNo, String payTime,
                         String status) {
        this.id = id;
        this.violationId = violationId;
        this.plate = plate;
        this.violationType = violationType;
        this.amount = amount;
        this.method = method;
        this.tradeNo = tradeNo;
        this.payTime = payTime;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getViolationId() { return violationId; }
    public void setViolationId(int violationId) { this.violationId = violationId; }
    public String getPlate() { return plate; }
    public void setPlate(String plate) { this.plate = plate; }
    public String getViolationType() { return violationType; }
    public void setViolationType(String violationType) { this.violationType = violationType; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }
    public String getTradeNo() { return tradeNo; }
    public void setTradeNo(String tradeNo) { this.tradeNo = tradeNo; }
    public String getPayTime() { return payTime; }
    public void setPayTime(String payTime) { this.payTime = payTime; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
