package com.example.violationquery.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * 数据库辅助类：创建 violation.db 及五张业务表，并写入可演示的模拟数据。
 * 表结构：vehicles 车辆、violations 违章、query_history 查询历史、
 * payments 缴费记录、reminders 提醒。
 */
public class DBHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "violation.db";
    public static final int DB_VERSION = 1;

    public static final String T_VEHICLE = "vehicles";
    public static final String T_VIOLATION = "violations";
    public static final String T_HISTORY = "query_history";
    public static final String T_PAYMENT = "payments";
    public static final String T_REMINDER = "reminders";

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + T_VEHICLE + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "plate TEXT NOT NULL UNIQUE, "
                + "vin TEXT NOT NULL, "
                + "engine TEXT NOT NULL, "
                + "brand TEXT, "
                + "color TEXT, "
                + "owner TEXT, "
                + "note TEXT, "
                + "is_default INTEGER DEFAULT 0, "
                + "created_at TEXT)");

        db.execSQL("CREATE TABLE " + T_VIOLATION + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "vehicle_id INTEGER NOT NULL, "
                + "plate TEXT NOT NULL, "
                + "code TEXT, "
                + "type TEXT NOT NULL, "
                + "location TEXT NOT NULL, "
                + "violation_time TEXT NOT NULL, "
                + "fine REAL DEFAULT 0, "
                + "points INTEGER DEFAULT 0, "
                + "deadline TEXT, "
                + "handled INTEGER DEFAULT 0, "
                + "paid INTEGER DEFAULT 0, "
                + "query_time TEXT)");

        db.execSQL("CREATE TABLE " + T_HISTORY + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "keyword TEXT NOT NULL, "
                + "query_type TEXT NOT NULL, "
                + "result_count INTEGER DEFAULT 0, "
                + "query_time TEXT NOT NULL)");

        db.execSQL("CREATE TABLE " + T_PAYMENT + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "violation_id INTEGER NOT NULL, "
                + "plate TEXT NOT NULL, "
                + "violation_type TEXT, "
                + "amount REAL NOT NULL, "
                + "method TEXT, "
                + "trade_no TEXT NOT NULL UNIQUE, "
                + "pay_time TEXT, "
                + "status TEXT DEFAULT '支付成功')");

        db.execSQL("CREATE TABLE " + T_REMINDER + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "vehicle_id INTEGER, "
                + "title TEXT NOT NULL, "
                + "content TEXT, "
                + "remind_date TEXT, "
                + "level INTEGER DEFAULT 1, "
                + "is_read INTEGER DEFAULT 0, "
                + "created_at TEXT)");

        seedVehicles(db);
        seedViolations(db);
        seedHistory(db);
        seedPayments(db);
        seedReminders(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + T_VEHICLE);
        db.execSQL("DROP TABLE IF EXISTS " + T_VIOLATION);
        db.execSQL("DROP TABLE IF EXISTS " + T_HISTORY);
        db.execSQL("DROP TABLE IF EXISTS " + T_PAYMENT);
        db.execSQL("DROP TABLE IF EXISTS " + T_REMINDER);
        onCreate(db);
    }

    private void seedVehicles(SQLiteDatabase db) {
        db.execSQL("INSERT INTO " + T_VEHICLE + " VALUES (1,'苏A12345',"
                + "'LSVAU033X92134567','1234567','大众朗逸','白色','吴奕宇',"
                + "'日常通勤',1,'2026-09-10 10:00')");
        db.execSQL("INSERT INTO " + T_VEHICLE + " VALUES (2,'苏B66888',"
                + "'LGBH12E20HY123456','8877665','丰田卡罗拉','黑色','吴奕宇',"
                + "'家庭用车',0,'2026-09-12 11:20')");
        db.execSQL("INSERT INTO " + T_VEHICLE + " VALUES (3,'沪C88888',"
                + "'LFV3A23C7K3012345','5566778','奥迪A4L','灰色','李晓',"
                + "'出差用车',0,'2026-09-15 09:30')");
    }

    private void seedViolations(SQLiteDatabase db) {
        String sql = "INSERT INTO " + T_VIOLATION + " (vehicle_id,plate,code,type,location,"
                + "violation_time,fine,points,deadline,handled,paid,query_time) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
        Object[][] rows = {
                {1, "苏A12345", "16360", "闯红灯", "中山北路与云南路交叉口", "2026-09-18 10:32", 200.0, 6, "2026-12-15", 0, 0, "2026-11-20 09:10"},
                {1, "苏A12345", "13120", "超速行驶", "内环高架中山北路段", "2026-09-25 08:15", 100.0, 3, "2026-12-20", 0, 0, "2026-11-20 09:10"},
                {1, "苏A12345", "70120", "违规停车", "北京西路 1 号附近", "2026-10-02 15:40", 50.0, 0, "2026-12-25", 0, 0, "2026-11-20 09:10"},
                {1, "苏A12345", "12080", "不按导向车道行驶", "中山南路高架入口", "2026-10-11 17:55", 100.0, 2, "2026-11-10", 1, 1, "2026-10-15 14:05"},
                {2, "苏B66888", "16360", "闯红灯", "太湖大道与通园路交叉口", "2026-10-05 21:10", 200.0, 6, "2026-12-18", 0, 0, "2026-11-21 16:30"},
                {2, "苏B66888", "47020", "违反禁止标线", "人民路中段", "2026-10-14 09:05", 100.0, 3, "2026-12-28", 0, 0, "2026-11-21 16:30"},
                {2, "苏B66888", "13450", "超速未达 10%", "苏嘉杭高速 K12+300", "2026-10-20 13:22", 50.0, 0, "2027-01-10", 0, 0, "2026-11-21 16:30"},
                {3, "沪C88888", "16360", "闯红灯", "延安高架江苏路下匝道", "2026-11-01 07:48", 200.0, 6, "2026-12-16", 0, 0, "2026-11-25 20:12"},
                {3, "沪C88888", "12080", "不按导向车道行驶", "南北高架共和新路", "2026-11-06 18:30", 100.0, 2, "2026-12-22", 0, 0, "2026-11-25 20:12"},
                {3, "沪C88888", "70120", "违规停车", "南京西路商圈", "2026-11-11 12:00", 50.0, 0, "2026-12-30", 0, 0, "2026-11-25 20:12"},
                {3, "沪C88888", "60930", "未系安全带", "外环高速沪青平段", "2026-11-18 08:12", 50.0, 1, "2026-11-30", 1, 1, "2026-11-25 20:12"},
                {3, "沪C88888", "47020", "违反禁止标线", "世纪大道浦东南路", "2026-11-25 16:45", 100.0, 3, "2027-01-15", 0, 0, "2026-11-25 20:12"}
        };
        for (Object[] r : rows) {
            db.execSQL(sql, r);
        }
    }

    private void seedHistory(SQLiteDatabase db) {
        db.execSQL("INSERT INTO " + T_HISTORY + " VALUES (1,'苏A12345','plate',4,'2026-11-20 09:10')");
        db.execSQL("INSERT INTO " + T_HISTORY + " VALUES (2,'苏B66888','plate',3,'2026-11-21 16:30')");
        db.execSQL("INSERT INTO " + T_HISTORY + " VALUES (3,'LFV3A23C7K3012345','vin',5,'2026-11-25 20:12')");
    }

    private void seedPayments(SQLiteDatabase db) {
        db.execSQL("INSERT INTO " + T_PAYMENT + " VALUES (1,4,'苏A12345',"
                + "'不按导向车道行驶',100.0,'微信','WX2026101514050012',"
                + "'2026-10-15 14:05','支付成功')");
        db.execSQL("INSERT INTO " + T_PAYMENT + " VALUES (2,11,'沪C88888',"
                + "'未系安全带',50.0,'支付宝','ALI2026112508120036',"
                + "'2026-11-25 20:15','支付成功')");
    }

    private void seedReminders(SQLiteDatabase db) {
        db.execSQL("INSERT INTO " + T_REMINDER + " VALUES (1,1,'违章处理到期提醒',"
                + "'苏A12345 有 3 条违章即将到达处理截止日期，请尽快处理',"
                + "'2026-12-15',2,0,'2026-11-28 08:00')");
        db.execSQL("INSERT INTO " + T_REMINDER + " VALUES (2,2,'驾驶证扣分预警',"
                + "'苏B66888 当前累计扣分 9 分，接近 12 分满分，请谨慎驾驶',"
                + "'2026-12-10',2,0,'2026-11-28 08:05')");
        db.execSQL("INSERT INTO " + T_REMINDER + " VALUES (3,3,'缴费成功提醒',"
                + "'沪C88888 的违章罚款 50 元已支付成功',"
                + "'2026-11-25',1,1,'2026-11-25 20:15')");
        db.execSQL("INSERT INTO " + T_REMINDER + " VALUES (4,1,'新增违章提醒',"
                + "'系统查询到苏A12345 有新的违章记录，请及时查看详情',"
                + "'2026-11-26',1,1,'2026-11-26 10:30')");
    }
}
