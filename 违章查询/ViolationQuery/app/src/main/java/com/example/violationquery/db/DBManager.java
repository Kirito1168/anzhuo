package com.example.violationquery.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.text.TextUtils;

import com.example.violationquery.model.PaymentRecord;
import com.example.violationquery.model.QueryRecord;
import com.example.violationquery.model.Reminder;
import com.example.violationquery.model.Vehicle;
import com.example.violationquery.model.Violation;
import com.example.violationquery.util.AppPrefs;
import com.example.violationquery.util.TimeUtil;

import java.util.ArrayList;
import java.util.List;

/** 数据库访问统一入口：Activity 不直接操作 SQLiteDatabase。 */
public class DBManager {

    private static DBManager instance;
    private final DBHelper helper;
    private final Context context;

    private DBManager(Context context) {
        this.context = context.getApplicationContext();
        helper = new DBHelper(this.context);
    }

    public static synchronized DBManager get(Context context) {
        if (instance == null) {
            instance = new DBManager(context);
        }
        return instance;
    }

    private SQLiteDatabase db() {
        return helper.getWritableDatabase();
    }

    // ---------------- 车辆管理 ----------------

    public List<Vehicle> queryVehicles() {
        List<Vehicle> list = new ArrayList<>();
        Cursor c = db().query(DBHelper.T_VEHICLE, null, null, null, null, null,
                "is_default DESC, id ASC");
        while (c.moveToNext()) {
            list.add(new Vehicle(
                    c.getInt(0), c.getString(1), c.getString(2), c.getString(3),
                    c.getString(4), c.getString(5), c.getString(6), c.getString(7),
                    c.getInt(8) == 1, c.getString(9)));
        }
        c.close();
        return list;
    }

    public Vehicle getVehicle(int id) {
        Cursor c = db().query(DBHelper.T_VEHICLE, null, "id=?",
                new String[]{String.valueOf(id)}, null, null, null);
        Vehicle v = null;
        if (c.moveToFirst()) {
            v = vehicleFrom(c);
        }
        c.close();
        return v;
    }

    /** 按车牌号 / 车架号 / 发动机号查找车辆，key 自动去空格并转大写 */
    public Vehicle findVehicle(String key, String type) {
        if (TextUtils.isEmpty(key)) {
            return null;
        }
        String column;
        if ("vin".equals(type)) {
            column = "vin";
        } else if ("engine".equals(type)) {
            column = "engine";
        } else {
            column = "plate";
        }
        String value = key.trim().toUpperCase();
        Cursor c = db().query(DBHelper.T_VEHICLE, null,
                "UPPER(" + column + ")=?", new String[]{value}, null, null, null);
        Vehicle v = null;
        if (c.moveToFirst()) {
            v = vehicleFrom(c);
        }
        c.close();
        return v;
    }

    /** 返回 null 表示添加成功，否则返回失败原因 */
    public String insertVehicle(String plate, String vin, String engine, String brand,
                                String color, String owner, String note) {
        if (findVehicle(plate, "plate") != null) {
            return "车牌号 " + plate + " 已绑定";
        }
        ContentValues v = new ContentValues();
        v.put("plate", plate);
        v.put("vin", vin);
        v.put("engine", engine);
        v.put("brand", brand);
        v.put("color", color);
        v.put("owner", owner);
        v.put("note", note);
        v.put("is_default", queryVehicles().isEmpty() ? 1 : 0);
        v.put("created_at", TimeUtil.now());
        db().insert(DBHelper.T_VEHICLE, null, v);
        return null;
    }

    public String updateVehicle(int id, String plate, String vin, String engine,
                                String brand, String color, String owner, String note) {
        Vehicle other = findVehicle(plate, "plate");
        if (other != null && other.getId() != id) {
            return "车牌号 " + plate + " 已绑定其他车辆";
        }
        ContentValues v = new ContentValues();
        v.put("plate", plate);
        v.put("vin", vin);
        v.put("engine", engine);
        v.put("brand", brand);
        v.put("color", color);
        v.put("owner", owner);
        v.put("note", note);
        db().update(DBHelper.T_VEHICLE, v, "id=?", new String[]{String.valueOf(id)});
        return null;
    }

    public void deleteVehicle(int id) {
        SQLiteDatabase database = db();
        database.beginTransaction();
        try {
            database.delete(DBHelper.T_VEHICLE, "id=?", new String[]{String.valueOf(id)});
            database.delete(DBHelper.T_VIOLATION, "vehicle_id=?", new String[]{String.valueOf(id)});
            database.delete(DBHelper.T_REMINDER, "vehicle_id=?", new String[]{String.valueOf(id)});
            database.setTransactionSuccessful();
        } finally {
            database.endTransaction();
        }
        SQLiteDatabase d = db();
        Cursor c = d.query(DBHelper.T_VEHICLE, null, "is_default=1", null, null, null, null);
        if (!c.moveToFirst()) {
            c.close();
            ContentValues v = new ContentValues();
            v.put("is_default", 1);
            d.update(DBHelper.T_VEHICLE, v, null, null);
        } else {
            c.close();
        }
    }

    public void setDefaultVehicle(int id) {
        SQLiteDatabase database = db();
        database.beginTransaction();
        try {
            ContentValues off = new ContentValues();
            off.put("is_default", 0);
            database.update(DBHelper.T_VEHICLE, off, null, null);
            ContentValues on = new ContentValues();
            on.put("is_default", 1);
            database.update(DBHelper.T_VEHICLE, on, "id=?", new String[]{String.valueOf(id)});
            database.setTransactionSuccessful();
        } finally {
            database.endTransaction();
        }
    }

    public Vehicle getDefaultVehicle() {
        Cursor c = db().query(DBHelper.T_VEHICLE, null, "is_default=1", null, null, null, null);
        Vehicle v = null;
        if (c.moveToFirst()) {
            v = vehicleFrom(c);
        }
        c.close();
        return v;
    }

    private Vehicle vehicleFrom(Cursor c) {
        return new Vehicle(c.getInt(0), c.getString(1), c.getString(2), c.getString(3),
                c.getString(4), c.getString(5), c.getString(6), c.getString(7),
                c.getInt(8) == 1, c.getString(9));
    }

    // ---------------- 违章查询 ----------------

    /** filter: all / unhandled / unpaid */
    public List<Violation> queryViolations(int vehicleId, String filter) {
        List<Violation> list = new ArrayList<>();
        String where = "vehicle_id=?";
        if ("unhandled".equals(filter)) {
            where += " AND handled=0";
        } else if ("unpaid".equals(filter)) {
            where += " AND paid=0";
        }
        Cursor c = db().query(DBHelper.T_VIOLATION, null, where,
                new String[]{String.valueOf(vehicleId)}, null, null, "violation_time DESC");
        while (c.moveToNext()) {
            list.add(violationFrom(c));
        }
        c.close();
        return list;
    }

    public Violation getViolation(int id) {
        Cursor c = db().query(DBHelper.T_VIOLATION, null, "id=?",
                new String[]{String.valueOf(id)}, null, null, null);
        Violation v = null;
        if (c.moveToFirst()) {
            v = violationFrom(c);
        }
        c.close();
        return v;
    }

    private Violation violationFrom(Cursor c) {
        return new Violation(c.getInt(0), c.getInt(1), c.getString(2), c.getString(3),
                c.getString(4), c.getString(5), c.getString(6), c.getDouble(7),
                c.getInt(8), c.getString(9), c.getInt(10) == 1, c.getInt(11) == 1,
                c.getString(12));
    }

    /** 统计：下标 0 条数、1 总罚款、2 待缴罚款、3 累计扣分 */
    public double[] getStats(int vehicleId) {
        double[] result = new double[4];
        Cursor c = db().query(DBHelper.T_VIOLATION,
                new String[]{"COUNT(*)", "IFNULL(SUM(fine),0)", "SUM(CASE WHEN paid=0 THEN fine ELSE 0 END)",
                        "IFNULL(SUM(points),0)"},
                "vehicle_id=?", new String[]{String.valueOf(vehicleId)}, null, null, null);
        if (c.moveToFirst()) {
            result[0] = c.getInt(0);
            result[1] = c.getDouble(1);
            result[2] = c.getDouble(2);
            result[3] = c.getInt(3);
        }
        c.close();
        return result;
    }

    public void markHandled(int id) {
        ContentValues v = new ContentValues();
        v.put("handled", 1);
        db().update(DBHelper.T_VIOLATION, v, "id=?", new String[]{String.valueOf(id)});
    }

    /** 模拟从交管服务器拉取数据：每辆车最多演示 6 条新增记录 */
    public int simulateQuery(int vehicleId) {
        Vehicle car = getVehicle(vehicleId);
        if (car == null) {
            return 0;
        }
        int exists = (int) getStats(vehicleId)[0];
        if (exists >= 6) {
            return 0;
        }
        String[][] pool = {
                {"17820", "占用应急车道", "绕城高速 K8+200", "200", "6"},
                {"13120", "超速行驶", "城市快速路限速 80 段", "100", "3"},
                {"70120", "违规停车", "学校门前禁停区域", "50", "0"},
                {"12080", "不按导向车道行驶", "十字路口东进口", "100", "2"},
                {"60930", "未系安全带", "城市主干道", "50", "1"}
        };
        String[] row = pool[exists % pool.length];
        ContentValues v = new ContentValues();
        v.put("vehicle_id", vehicleId);
        v.put("plate", car.getPlate());
        v.put("code", row[0]);
        v.put("type", row[1]);
        v.put("location", row[2]);
        v.put("violation_time", TimeUtil.now());
        v.put("fine", Double.parseDouble(row[3]));
        v.put("points", Integer.parseInt(row[4]));
        v.put("deadline", TimeUtil.addDays(TimeUtil.today(), 15));
        v.put("handled", 0);
        v.put("paid", 0);
        v.put("query_time", TimeUtil.now());
        db().insert(DBHelper.T_VIOLATION, null, v);
        return 1;
    }

    // ---------------- 查询历史 ----------------

    public List<QueryRecord> queryHistory() {
        List<QueryRecord> list = new ArrayList<>();
        Cursor c = db().query(DBHelper.T_HISTORY, null, null, null, null, null,
                "id DESC");
        while (c.moveToNext()) {
            list.add(new QueryRecord(c.getInt(0), c.getString(1), c.getString(2),
                    c.getInt(3), c.getString(4)));
        }
        c.close();
        return list;
    }

    public void addQueryRecord(String keyword, String type, int count) {
        ContentValues v = new ContentValues();
        v.put("keyword", keyword);
        v.put("query_type", type);
        v.put("result_count", count);
        v.put("query_time", TimeUtil.now());
        db().insert(DBHelper.T_HISTORY, null, v);
    }

    public void clearHistory() {
        db().delete(DBHelper.T_HISTORY, null, null);
    }

    // ---------------- 在线支付 ----------------

    /** 支付成功返回交易流水号 */
    public String payViolation(int id, String method) {
        Violation v = getViolation(id);
        if (v == null || v.isPaid()) {
            return null;
        }
        String tradeNo = ("微信".equals(method) ? "WX" : "ALI") + TimeUtil.tradeNo();
        SQLiteDatabase database = db();
        database.beginTransaction();
        try {
            ContentValues cv = new ContentValues();
            cv.put("paid", 1);
            cv.put("handled", 1);
            database.update(DBHelper.T_VIOLATION, cv, "id=?", new String[]{String.valueOf(id)});

            ContentValues pay = new ContentValues();
            pay.put("violation_id", id);
            pay.put("plate", v.getPlate());
            pay.put("violation_type", v.getType());
            pay.put("amount", v.getFine());
            pay.put("method", method);
            pay.put("trade_no", tradeNo);
            pay.put("pay_time", TimeUtil.now());
            pay.put("status", "支付成功");
            database.insert(DBHelper.T_PAYMENT, null, pay);

            ContentValues rem = new ContentValues();
            rem.put("vehicle_id", v.getVehicleId());
            rem.put("title", "缴费成功提醒");
            rem.put("content", v.getPlate() + " 的违章罚款 "
                    + String.format("%.0f", v.getFine()) + " 元已通过" + method + "支付成功");
            rem.put("remind_date", TimeUtil.today());
            rem.put("level", Reminder.LEVEL_NORMAL);
            rem.put("is_read", 0);
            rem.put("created_at", TimeUtil.now());
            database.insert(DBHelper.T_REMINDER, null, rem);

            database.setTransactionSuccessful();
        } finally {
            database.endTransaction();
        }
        return tradeNo;
    }

    public List<PaymentRecord> queryPayments() {
        List<PaymentRecord> list = new ArrayList<>();
        Cursor c = db().query(DBHelper.T_PAYMENT, null, null, null, null, null, "id DESC");
        while (c.moveToNext()) {
            list.add(new PaymentRecord(c.getInt(0), c.getInt(1), c.getString(2),
                    c.getString(3), c.getDouble(4), c.getString(5), c.getString(6),
                    c.getString(7), c.getString(8)));
        }
        c.close();
        return list;
    }

    // ---------------- 提醒 ----------------

    public List<Reminder> queryReminders() {
        List<Reminder> list = new ArrayList<>();
        Cursor c = db().query(DBHelper.T_REMINDER, null, null, null, null, null,
                "is_read ASC, level DESC, remind_date ASC");
        while (c.moveToNext()) {
            list.add(new Reminder(c.getInt(0), c.getInt(1), c.getString(2),
                    c.getString(3), c.getString(4), c.getInt(5), c.getInt(6) == 1,
                    c.getString(7)));
        }
        c.close();
        return list;
    }

    public int unreadCount() {
        Cursor c = db().query(DBHelper.T_REMINDER, new String[]{"COUNT(*)"},
                "is_read=0", null, null, null, null);
        int n = 0;
        if (c.moveToFirst()) {
            n = c.getInt(0);
        }
        c.close();
        return n;
    }

    public void markReminderRead(int id) {
        ContentValues v = new ContentValues();
        v.put("is_read", 1);
        db().update(DBHelper.T_REMINDER, v, "id=?", new String[]{String.valueOf(id)});
    }

    public void markAllRemindersRead() {
        ContentValues v = new ContentValues();
        v.put("is_read", 1);
        db().update(DBHelper.T_REMINDER, v, null, null);
    }

    public void deleteReminder(int id) {
        db().delete(DBHelper.T_REMINDER, "id=?", new String[]{String.valueOf(id)});
    }

    /** 根据未缴费违章的截止日期和累计扣分自动生成预警，返回新增条数 */
    public int generateReminders() {
        int added = 0;
        String today = TimeUtil.today();
        String limit = TimeUtil.addDays(today, 14);
        int threshold = AppPrefs.pointThreshold(context);
        for (Vehicle car : queryVehicles()) {
            double[] s = getStats(car.getId());
            if (s[3] >= threshold && s[3] < 12) {
                added += addReminderOnce(car.getId(), "驾驶证扣分预警",
                        car.getPlate() + " 当前累计扣分 " + (int) s[3]
                                + " 分，接近 12 分满分，请谨慎驾驶", today,
                        Reminder.LEVEL_IMPORTANT);
            }
            List<Violation> list = queryViolations(car.getId(), "unpaid");
            for (Violation v : list) {
                if (!TextUtils.isEmpty(v.getDeadline())
                        && v.getDeadline().compareTo(today) >= 0
                        && v.getDeadline().compareTo(limit) <= 0) {
                    added += addReminderOnce(car.getId(), "违章处理到期提醒",
                            car.getPlate() + " 有一条 " + v.getType()
                                    + " 违章将于 " + v.getDeadline() + " 到期，罚款 "
                                    + String.format("%.0f", v.getFine()) + " 元",
                            v.getDeadline(), Reminder.LEVEL_URGENT);
                }
            }
        }
        return added;
    }

    private int addReminderOnce(int vehicleId, String title, String content,
                                String date, int level) {
        Cursor c = db().query(DBHelper.T_REMINDER, new String[]{"id"},
                "vehicle_id=? AND title=? AND remind_date=?",
                new String[]{String.valueOf(vehicleId), title, date}, null, null, null);
        boolean exists = c.moveToFirst();
        c.close();
        if (exists) {
            return 0;
        }
        ContentValues v = new ContentValues();
        v.put("vehicle_id", vehicleId);
        v.put("title", title);
        v.put("content", content);
        v.put("remind_date", date);
        v.put("level", level);
        v.put("is_read", 0);
        v.put("created_at", TimeUtil.now());
        db().insert(DBHelper.T_REMINDER, null, v);
        return 1;
    }
}
