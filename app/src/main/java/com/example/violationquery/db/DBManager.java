package com.example.violationquery.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.text.TextUtils;

import com.example.violationquery.model.DriverLicense;
import com.example.violationquery.model.PaymentRecord;
import com.example.violationquery.model.QueryRecord;
import com.example.violationquery.model.Reminder;
import com.example.violationquery.model.UpkeepRecord;
import com.example.violationquery.model.User;
import com.example.violationquery.model.Vehicle;
import com.example.violationquery.model.Violation;
import com.example.violationquery.util.AppPrefs;
import com.example.violationquery.util.PasswordUtil;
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
            list.add(vehicleFrom(c));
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
                c.getInt(8) == 1, c.getString(9),
                c.getString(c.getColumnIndex("inspection_date")),
                c.getString(c.getColumnIndex("insurance_date")));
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
        return queryReminders(null);
    }

    /** type 为 null 时返回全部消息，否则按消息类型过滤 */
    public List<Reminder> queryReminders(String type) {
        List<Reminder> list = new ArrayList<>();
        String selection = type == null ? null : "type=?";
        String[] args = type == null ? null : new String[]{type};
        Cursor c = db().query(DBHelper.T_REMINDER, null, selection, args, null, null,
                "is_read ASC, level DESC, remind_date ASC");
        while (c.moveToNext()) {
            list.add(new Reminder(c.getInt(0), c.getInt(1), c.getString(2),
                    c.getString(3), c.getString(4), c.getInt(5), c.getInt(6) == 1,
                    c.getString(7), c.getString(c.getColumnIndex("type"))));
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

    /** 根据未缴费违章、车辆到期日、驾驶证记分自动生成预警，返回新增条数 */
    public int generateReminders() {
        int added = 0;
        String today = TimeUtil.today();
        String limit = TimeUtil.addDays(today, 14);
        String nearLimit = TimeUtil.addDays(today, 30);
        boolean alertOn = AppPrefs.alertEnabled(context);
        int threshold = AppPrefs.alertEnabled(context)
                ? AppPrefs.alertPoints(context) : AppPrefs.pointThreshold(context);
        int fineThreshold = AppPrefs.alertFine(context);
        double unpaidTotal = 0;

        for (Vehicle car : queryVehicles()) {
            double[] s = getStats(car.getId());
            unpaidTotal += s[2];
            if (alertOn && s[3] >= threshold && s[3] < 12) {
                added += addReminderOnce(car.getId(), DBHelper.REMIND_TYPE_LICENSE,
                        "驾驶证扣分预警",
                        car.getPlate() + " 当前累计扣分 " + (int) s[3]
                                + " 分，接近 12 分满分，请谨慎驾驶", today,
                        Reminder.LEVEL_IMPORTANT);
            }
            List<Violation> list = queryViolations(car.getId(), "unpaid");
            for (Violation v : list) {
                if (!TextUtils.isEmpty(v.getDeadline())
                        && v.getDeadline().compareTo(today) >= 0
                        && v.getDeadline().compareTo(limit) <= 0) {
                    added += addReminderOnce(car.getId(), DBHelper.REMIND_TYPE_VIOLATION,
                            "违章处理到期提醒",
                            car.getPlate() + " 有一条 " + v.getType()
                                    + " 违章将于 " + v.getDeadline() + " 到期，罚款 "
                                    + String.format("%.0f", v.getFine()) + " 元",
                            v.getDeadline(), Reminder.LEVEL_URGENT);
                }
            }
            // 年检到期
            added += dueReminder(car, car.getInspectionDate(), "年检到期提醒", "年检",
                    DBHelper.REMIND_TYPE_INSPECTION, today, nearLimit);
            // 保险到期
            added += dueReminder(car, car.getInsuranceDate(), "保险到期提醒", "商业险",
                    DBHelper.REMIND_TYPE_INSURANCE, today, nearLimit);
        }

        // 罚款总额超过订阅阈值时给出一次汇总提醒
        if (alertOn && fineThreshold > 0 && unpaidTotal >= fineThreshold) {
            added += addReminderOnce(0, DBHelper.REMIND_TYPE_VIOLATION, "待缴罚款超阈值",
                    "当前待缴罚款合计 " + String.format("%.0f", unpaidTotal)
                            + " 元，已超过订阅阈值 " + fineThreshold + " 元",
                    today, Reminder.LEVEL_IMPORTANT);
        }

        // 驾驶证清分提醒
        DriverLicense license = getLicense();
        if (license != null && !TextUtils.isEmpty(license.getCycleEnd())) {
            int days = TimeUtil.daysBetween(today, license.getCycleEnd());
            if (days >= 0 && days <= 30) {
                added += addReminderOnce(0, DBHelper.REMIND_TYPE_LICENSE, "记分周期即将结束",
                        "本记分周期将于 " + license.getCycleEnd() + " 结束，当前已用 "
                                + license.getUsedPoints() + " 分，周期结束后自动清零",
                        license.getCycleEnd(), Reminder.LEVEL_NORMAL);
            }
        }
        return added;
    }

    /** 车辆到期日临近时生成一条提醒 */
    private int dueReminder(Vehicle car, String date, String title, String label,
                            String type, String today, String nearLimit) {
        if (TextUtils.isEmpty(date) || date.length() < 10) {
            return 0;
        }
        String day = date.substring(0, 10);
        if (day.compareTo(today) < 0 || day.compareTo(nearLimit) > 0) {
            return 0;
        }
        int days = TimeUtil.daysBetween(today, day);
        int level = days <= 15 ? Reminder.LEVEL_URGENT : Reminder.LEVEL_IMPORTANT;
        return addReminderOnce(car.getId(), type, title,
                car.getPlate() + " 的" + label + "将于 " + day + " 到期（还有 " + days + " 天），请及时办理",
                day, level);
    }

    private int addReminderOnce(int vehicleId, String type, String title, String content,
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
        v.put("type", type);
        db().insert(DBHelper.T_REMINDER, null, v);
        return 1;
    }

    // ---------------- 账号 ----------------

    /** 注册账号，返回 null 表示成功，否则返回失败原因 */
    public String register(String username, String password, String nickname, String phone) {
        if (findUserByName(username) != null) {
            return "该账号已被注册";
        }
        ContentValues v = new ContentValues();
        v.put("username", username);
        v.put("password", PasswordUtil.hash(password));
        v.put("nickname", nickname);
        v.put("phone", phone);
        v.put("created_at", TimeUtil.now());
        db().insert(DBHelper.T_USER, null, v);
        return null;
    }

    /** 登录校验，成功返回用户对象，失败返回 null */
    public User login(String username, String password) {
        Cursor c = db().query(DBHelper.T_USER, null, "username=?",
                new String[]{username}, null, null, null);
        User user = null;
        if (c.moveToFirst()) {
            String stored = c.getString(c.getColumnIndex("password"));
            if (PasswordUtil.verify(password, stored)) {
                user = userFrom(c);
            }
        }
        c.close();
        return user;
    }

    public User findUserByName(String username) {
        Cursor c = db().query(DBHelper.T_USER, null, "username=?",
                new String[]{username}, null, null, null);
        User user = null;
        if (c.moveToFirst()) {
            user = userFrom(c);
        }
        c.close();
        return user;
    }

    public User getUser(int id) {
        Cursor c = db().query(DBHelper.T_USER, null, "id=?",
                new String[]{String.valueOf(id)}, null, null, null);
        User user = null;
        if (c.moveToFirst()) {
            user = userFrom(c);
        }
        c.close();
        return user;
    }

    /** 返回 null 表示修改成功，否则返回失败原因 */
    public String changePassword(int userId, String oldPassword, String newPassword) {
        Cursor c = db().query(DBHelper.T_USER, new String[]{"password"}, "id=?",
                new String[]{String.valueOf(userId)}, null, null, null);
        String stored = null;
        if (c.moveToFirst()) {
            stored = c.getString(0);
        }
        c.close();
        if (stored == null || !PasswordUtil.verify(oldPassword, stored)) {
            return "原密码不正确";
        }
        ContentValues v = new ContentValues();
        v.put("password", PasswordUtil.hash(newPassword));
        db().update(DBHelper.T_USER, v, "id=?", new String[]{String.valueOf(userId)});
        return null;
    }

    private User userFrom(Cursor c) {
        return new User(c.getInt(c.getColumnIndex("id")),
                c.getString(c.getColumnIndex("username")),
                c.getString(c.getColumnIndex("nickname")),
                c.getString(c.getColumnIndex("phone")),
                c.getString(c.getColumnIndex("created_at")));
    }

    // ---------------- 驾驶证记分 ----------------

    public DriverLicense getLicense() {
        Cursor c = db().query(DBHelper.T_LICENSE, null, null, null, null, null, "id ASC");
        DriverLicense license = null;
        if (c.moveToFirst()) {
            license = new DriverLicense(
                    c.getInt(c.getColumnIndex("id")),
                    c.getString(c.getColumnIndex("name")),
                    c.getString(c.getColumnIndex("license_no")),
                    c.getString(c.getColumnIndex("level")),
                    c.getString(c.getColumnIndex("issue_date")),
                    c.getString(c.getColumnIndex("cycle_start")),
                    c.getString(c.getColumnIndex("cycle_end")),
                    c.getInt(c.getColumnIndex("used_points")),
                    c.getInt(c.getColumnIndex("total_points")));
        }
        c.close();
        return license;
    }

    /** 记分清零：新周期从今天开始，用于演示「清分」操作 */
    public void resetLicenseCycle() {
        DriverLicense license = getLicense();
        if (license == null) {
            return;
        }
        String start = TimeUtil.today();
        String end = TimeUtil.addDays(start, 364);
        ContentValues v = new ContentValues();
        v.put("cycle_start", start);
        v.put("cycle_end", end);
        v.put("used_points", 0);
        db().update(DBHelper.T_LICENSE, v, "id=?", new String[]{String.valueOf(license.getId())});
    }

    // ---------------- 加油 / 保养记录 ----------------

    /** vehicleId 传 0 表示查询全部车辆 */
    public List<UpkeepRecord> queryUpkeep(int vehicleId) {
        List<UpkeepRecord> list = new ArrayList<>();
        String selection = vehicleId > 0 ? "vehicle_id=?" : null;
        String[] args = vehicleId > 0 ? new String[]{String.valueOf(vehicleId)} : null;
        Cursor c = db().query(DBHelper.T_UPKEEP, null, selection, args, null, null,
                "record_date DESC, id DESC");
        while (c.moveToNext()) {
            list.add(new UpkeepRecord(
                    c.getInt(c.getColumnIndex("id")),
                    c.getInt(c.getColumnIndex("vehicle_id")),
                    c.getString(c.getColumnIndex("plate")),
                    c.getString(c.getColumnIndex("type")),
                    c.getDouble(c.getColumnIndex("amount")),
                    c.getInt(c.getColumnIndex("mileage")),
                    c.getString(c.getColumnIndex("record_date")),
                    c.getString(c.getColumnIndex("remark"))));
        }
        c.close();
        return list;
    }

    public void addUpkeep(int vehicleId, String plate, String type, double amount,
                          int mileage, String recordDate, String remark) {
        ContentValues v = new ContentValues();
        v.put("vehicle_id", vehicleId);
        v.put("plate", plate);
        v.put("type", type);
        v.put("amount", amount);
        v.put("mileage", mileage);
        v.put("record_date", recordDate);
        v.put("remark", remark);
        db().insert(DBHelper.T_UPKEEP, null, v);
    }

    public void deleteUpkeep(int id) {
        db().delete(DBHelper.T_UPKEEP, "id=?", new String[]{String.valueOf(id)});
    }

    /** 指定车辆（0 表示全部）的用车总花费 */
    public double upkeepTotal(int vehicleId) {
        String sql = vehicleId > 0
                ? "SELECT IFNULL(SUM(amount),0) FROM " + DBHelper.T_UPKEEP + " WHERE vehicle_id=?"
                : "SELECT IFNULL(SUM(amount),0) FROM " + DBHelper.T_UPKEEP;
        Cursor c = vehicleId > 0
                ? db().rawQuery(sql, new String[]{String.valueOf(vehicleId)})
                : db().rawQuery(sql, null);
        double total = 0;
        if (c.moveToFirst()) {
            total = c.getDouble(0);
        }
        c.close();
        return total;
    }

    // ---------------- 车辆到期日 ----------------

    public void updateVehicleDates(int vehicleId, String inspectionDate, String insuranceDate) {
        ContentValues v = new ContentValues();
        v.put("inspection_date", inspectionDate);
        v.put("insurance_date", insuranceDate);
        db().update(DBHelper.T_VEHICLE, v, "id=?", new String[]{String.valueOf(vehicleId)});
    }

    /** 未读消息按类型统计，供首页角标使用 */
    public int unreadCountOfType(String type) {
        Cursor c = db().query(DBHelper.T_REMINDER, new String[]{"COUNT(*)"},
                "is_read=0 AND type=?", new String[]{type}, null, null, null);
        int n = 0;
        if (c.moveToFirst()) {
            n = c.getInt(0);
        }
        c.close();
        return n;
    }
}
