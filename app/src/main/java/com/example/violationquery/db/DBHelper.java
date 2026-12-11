package com.example.violationquery.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.violationquery.util.PasswordUtil;
import com.example.violationquery.util.TimeUtil;

/**
 * 数据库辅助类：创建 violation.db 及各业务表，并写入可演示的模拟数据。
 * <p>
 * v1：vehicles / violations / query_history / payments / reminders
 * v2：新增 users（账号）、driver_license（驾驶证记分）、upkeep_records（加油保养），
 * 并为 vehicles 补充年检/保险到期日、reminders 补充消息类型。
 * <p>
 * v2 的升级只做「建表 + 加列」，不再 DROP 重建，避免丢用户数据。
 */
public class DBHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "violation.db";
    public static final int DB_VERSION = 2;

    public static final String T_VEHICLE = "vehicles";
    public static final String T_VIOLATION = "violations";
    public static final String T_HISTORY = "query_history";
    public static final String T_PAYMENT = "payments";
    public static final String T_REMINDER = "reminders";
    public static final String T_USER = "users";
    public static final String T_LICENSE = "driver_license";
    public static final String T_UPKEEP = "upkeep_records";

    /** reminders.type 取值 */
    public static final String REMIND_TYPE_VIOLATION = "violation";
    public static final String REMIND_TYPE_PAYMENT = "payment";
    public static final String REMIND_TYPE_INSPECTION = "inspection";
    public static final String REMIND_TYPE_INSURANCE = "insurance";
    public static final String REMIND_TYPE_LICENSE = "license";

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        createAllTables(db);
        seedAll(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // 增量迁移：只补结构，不清空历史数据
        createAllTables(db);
        if (oldVersion < 2) {
            addColumnIfMissing(db, T_VEHICLE, "inspection_date", "TEXT");
            addColumnIfMissing(db, T_VEHICLE, "insurance_date", "TEXT");
            addColumnIfMissing(db, T_REMINDER, "type", "TEXT");
            // v1 的消息行没有 type，新增列默认 NULL，必须回填，否则分类筛不出来
            backfillReminderType(db);
        }
        seedAll(db);
    }

    /** 按标题/内容给 type 为 NULL 的历史消息补类型，只匹配 NULL 行，可重复执行 */
    private void backfillReminderType(SQLiteDatabase db) {
        fillType(db, "title LIKE '%驾驶证%' OR title LIKE '%记分%' OR title LIKE '%清分%'"
                + " OR content LIKE '%记分周期%'", REMIND_TYPE_LICENSE);
        fillType(db, "title LIKE '%缴费%' OR title LIKE '%支付%'"
                + " OR content LIKE '%已支付%'", REMIND_TYPE_PAYMENT);
        fillType(db, "title LIKE '%年检%' OR content LIKE '%年检%'", REMIND_TYPE_INSPECTION);
        fillType(db, "title LIKE '%保险%' OR title LIKE '%交强险%'"
                + " OR content LIKE '%续保%' OR content LIKE '%保险%'", REMIND_TYPE_INSURANCE);
        fillType(db, "1=1", REMIND_TYPE_VIOLATION);
    }

    private void fillType(SQLiteDatabase db, String where, String type) {
        ContentValues v = new ContentValues();
        v.put("type", type);
        db.update(T_REMINDER, v, "(type IS NULL OR type='') AND (" + where + ")", null);
    }

    // ---------------- 建表 ----------------

    private void createAllTables(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + T_VEHICLE + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "plate TEXT NOT NULL UNIQUE, "
                + "vin TEXT NOT NULL, "
                + "engine TEXT NOT NULL, "
                + "brand TEXT, "
                + "color TEXT, "
                + "owner TEXT, "
                + "note TEXT, "
                + "is_default INTEGER DEFAULT 0, "
                + "created_at TEXT, "
                + "inspection_date TEXT, "
                + "insurance_date TEXT)");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + T_VIOLATION + " ("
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

        db.execSQL("CREATE TABLE IF NOT EXISTS " + T_HISTORY + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "keyword TEXT NOT NULL, "
                + "query_type TEXT NOT NULL, "
                + "result_count INTEGER DEFAULT 0, "
                + "query_time TEXT NOT NULL)");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + T_PAYMENT + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "violation_id INTEGER NOT NULL, "
                + "plate TEXT NOT NULL, "
                + "violation_type TEXT, "
                + "amount REAL NOT NULL, "
                + "method TEXT, "
                + "trade_no TEXT NOT NULL UNIQUE, "
                + "pay_time TEXT, "
                + "status TEXT DEFAULT '支付成功')");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + T_REMINDER + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "vehicle_id INTEGER, "
                + "title TEXT NOT NULL, "
                + "content TEXT, "
                + "remind_date TEXT, "
                + "level INTEGER DEFAULT 1, "
                + "is_read INTEGER DEFAULT 0, "
                + "created_at TEXT, "
                + "type TEXT)");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + T_USER + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "username TEXT NOT NULL UNIQUE, "
                + "password TEXT NOT NULL, "
                + "nickname TEXT, "
                + "phone TEXT, "
                + "created_at TEXT)");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + T_LICENSE + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL, "
                + "license_no TEXT NOT NULL, "
                + "level TEXT, "
                + "issue_date TEXT, "
                + "cycle_start TEXT, "
                + "cycle_end TEXT, "
                + "used_points INTEGER DEFAULT 0, "
                + "total_points INTEGER DEFAULT 12)");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + T_UPKEEP + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "vehicle_id INTEGER NOT NULL, "
                + "plate TEXT, "
                + "type TEXT NOT NULL, "
                + "amount REAL DEFAULT 0, "
                + "mileage INTEGER DEFAULT 0, "
                + "record_date TEXT, "
                + "remark TEXT)");
    }

    private void addColumnIfMissing(SQLiteDatabase db, String table, String column, String type) {
        if (hasColumn(db, table, column)) {
            return;
        }
        db.execSQL("ALTER TABLE " + table + " ADD COLUMN " + column + " " + type);
    }

    private boolean hasColumn(SQLiteDatabase db, String table, String column) {
        Cursor c = null;
        try {
            c = db.rawQuery("PRAGMA table_info(" + table + ")", null);
            while (c.moveToNext()) {
                if (column.equalsIgnoreCase(c.getString(1))) {
                    return true;
                }
            }
        } catch (Exception ignored) {
            return false;
        } finally {
            if (c != null) {
                c.close();
            }
        }
        return false;
    }

    // ---------------- 种子数据 ----------------

    private void seedAll(SQLiteDatabase db) {
        if (count(db, T_VEHICLE) == 0) {
            seedVehicles(db);
            seedViolations(db);
            seedHistory(db);
            seedPayments(db);
            seedReminders(db);
        }
        if (count(db, T_LICENSE) == 0) {
            seedLicense(db);
        }
        if (count(db, T_UPKEEP) == 0) {
            seedUpkeep(db);
        }
        if (count(db, T_USER) == 0) {
            seedUser(db);
        }
    }

    private int count(SQLiteDatabase db, String table) {
        Cursor c = null;
        try {
            c = db.rawQuery("SELECT COUNT(*) FROM " + table, null);
            return c.moveToFirst() ? c.getInt(0) : 0;
        } catch (Exception e) {
            return 0;
        } finally {
            if (c != null) {
                c.close();
            }
        }
    }

    private void seedVehicles(SQLiteDatabase db) {
        String sql = "INSERT INTO " + T_VEHICLE
                + " (id,plate,vin,engine,brand,color,owner,note,is_default,created_at,"
                + "inspection_date,insurance_date) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
        Object[][] rows = {
                {1, "苏A12345", "LSVAU033X92134567", "1234567", "大众朗逸", "白色", "吴奕宇",
                        "日常通勤", 1, "2026-09-10 10:00", "2027-01-20", "2027-03-15"},
                {2, "苏B66888", "LGBH12E20HY123456", "8877665", "丰田卡罗拉", "黑色", "吴奕宇",
                        "家庭用车", 0, "2026-09-12 11:20", "2026-12-28", "2027-06-30"},
                {3, "沪C88888", "LFV3A23C7K3012345", "5566778", "奥迪A4L", "灰色", "李晓",
                        "出差用车", 0, "2026-09-15 09:30", "2027-08-10", "2026-12-25"}
        };
        for (Object[] r : rows) {
            db.execSQL(sql, r);
        }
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
        String sql = "INSERT INTO " + T_REMINDER
                + " (id,vehicle_id,title,content,remind_date,level,is_read,created_at,type)"
                + " VALUES (?,?,?,?,?,?,?,?,?)";
        Object[][] rows = {
                {1, 1, "违章处理到期提醒", "苏A12345 有 3 条违章即将到达处理截止日期，请尽快处理",
                        "2026-12-15", 2, 0, "2026-11-28 08:00", REMIND_TYPE_VIOLATION},
                {2, 2, "驾驶证扣分预警", "苏B66888 当前累计扣分 9 分，接近 12 分满分，请谨慎驾驶",
                        "2026-12-10", 2, 0, "2026-11-28 08:05", REMIND_TYPE_LICENSE},
                {3, 3, "缴费成功提醒", "沪C88888 的违章罚款 50 元已支付成功",
                        "2026-11-25", 1, 1, "2026-11-25 20:15", REMIND_TYPE_PAYMENT},
                {4, 1, "新增违章提醒", "系统查询到苏A12345 有新的违章记录，请及时查看详情",
                        "2026-11-26", 1, 1, "2026-11-26 10:30", REMIND_TYPE_VIOLATION},
                {5, 3, "交强险即将到期", "沪C88888 的商业险将于 2026-12-25 到期，请及时续保",
                        "2026-12-25", 3, 0, "2026-12-01 09:00", REMIND_TYPE_INSURANCE},
                {6, 2, "年检即将到期", "苏B66888 的年检有效期至 2026-12-28，请提前预约检测站",
                        "2026-12-28", 2, 0, "2026-12-02 09:00", REMIND_TYPE_INSPECTION}
        };
        for (Object[] r : rows) {
            db.execSQL(sql, r);
        }
    }

    private void seedLicense(SQLiteDatabase db) {
        // 记分周期：2026-05-01 ~ 2027-04-30，本周期已用 9 分
        db.execSQL("INSERT INTO " + T_LICENSE + " (name,license_no,level,issue_date,"
                + "cycle_start,cycle_end,used_points,total_points) VALUES ("
                + "'吴奕宇','320102199001011234','C1','2020-04-18',"
                + "'2026-05-01','2027-04-30',9,12)");
    }

    private void seedUpkeep(SQLiteDatabase db) {
        String sql = "INSERT INTO " + T_UPKEEP
                + " (vehicle_id,plate,type,amount,mileage,record_date,remark)"
                + " VALUES (?,?,?,?,?,?,?)";
        Object[][] rows = {
                {1, "苏A12345", "加油", 420.0, 28600, "2026-11-02", "92# 加满，中石化"},
                {1, "苏A12345", "保养", 680.0, 28000, "2026-10-15", "小保养，更换机油机滤"},
                {2, "苏B66888", "加油", 380.0, 15420, "2026-11-08", "95# 加满"},
                {3, "沪C88888", "保养", 1280.0, 46000, "2026-10-28", "大保养，四轮定位"}
        };
        for (Object[] r : rows) {
            db.execSQL(sql, r);
        }
    }

    /** 预置演示账号：admin / 123456，密码同样以「盐:摘要」形式存储 */
    private void seedUser(SQLiteDatabase db) {
        db.execSQL("INSERT INTO " + T_USER
                        + " (username,password,nickname,phone,created_at) VALUES (?,?,?,?,?)",
                new Object[]{"admin", PasswordUtil.hash("123456"), "演示用户",
                        "13800000000", TimeUtil.now()});
    }
}
