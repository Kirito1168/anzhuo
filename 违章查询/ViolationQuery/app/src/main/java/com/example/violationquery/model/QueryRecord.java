package com.example.violationquery.model;

import java.io.Serializable;

/** 查询历史实体：对应 query_history 表 */
public class QueryRecord implements Serializable {

    private int id;
    private String keyword;     // 查询关键字
    private String queryType;   // plate / vin / engine
    private int resultCount;    // 查询结果条数
    private String queryTime;   // 查询时间

    public QueryRecord() {
    }

    public QueryRecord(int id, String keyword, String queryType, int resultCount,
                       String queryTime) {
        this.id = id;
        this.keyword = keyword;
        this.queryType = queryType;
        this.resultCount = resultCount;
        this.queryTime = queryTime;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }
    public String getQueryType() { return queryType; }
    public void setQueryType(String queryType) { this.queryType = queryType; }
    public int getResultCount() { return resultCount; }
    public void setResultCount(int resultCount) { this.resultCount = resultCount; }
    public String getQueryTime() { return queryTime; }
    public void setQueryTime(String queryTime) { this.queryTime = queryTime; }

    public String getTypeName() {
        if ("vin".equals(queryType)) {
            return "车架号";
        }
        if ("engine".equals(queryType)) {
            return "发动机号";
        }
        return "车牌号";
    }
}
