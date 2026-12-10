package com.example.violationquery.activity;

import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import com.example.violationquery.R;
import com.example.violationquery.adapter.ReminderAdapter;
import com.example.violationquery.db.DBHelper;
import com.example.violationquery.db.DBManager;
import com.example.violationquery.model.Reminder;
import com.example.violationquery.util.AppPrefs;
import com.example.violationquery.util.NotificationUtil;

import java.util.ArrayList;
import java.util.List;

/** 消息提醒：违章预警、到期提醒、缴费成功通知 */
public class ReminderActivity extends BaseNavActivity {

    private DBManager db;
    private ListView listView;
    private List<Reminder> data;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reminder);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        setTitle(R.string.title_reminder);

        db = DBManager.get(this);
        listView = findViewById(R.id.lv_reminder);
        data = new ArrayList<>();
        listView.setAdapter(new ReminderAdapter(this, data));

        setupTypeFilter();

        findViewById(R.id.btn_generate).setOnClickListener(v -> {
            if (!AppPrefs.remindEnabled(this)) {
                Toast.makeText(this, "提醒已在系统设置中关闭", Toast.LENGTH_SHORT).show();
                return;
            }
            int count = db.generateReminders();
            Toast.makeText(this, count > 0 ? "已生成 " + count + " 条新提醒"
                    : "暂无新的预警信息", Toast.LENGTH_SHORT).show();
            refresh();
        });

        findViewById(R.id.btn_read_all).setOnClickListener(v -> {
            db.markAllRemindersRead();
            Toast.makeText(this, "已全部标记为已读", Toast.LENGTH_SHORT).show();
            refresh();
        });

        findViewById(R.id.btn_notice).setOnClickListener(v -> sendNotice());

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Reminder r = data.get(position);
            new AlertDialog.Builder(this)
                    .setTitle(r.getTitle() + "（" + r.getLevelText() + "）")
                    .setMessage(r.getContent() + "\n\n提醒日期：" + r.getRemindDate())
                    .setPositiveButton(R.string.ok, null)
                    .show();
            db.markReminderRead(r.getId());
            refresh();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    // ---------------- 消息分类筛选 ----------------

    /** 当前筛选的消息类型，null 表示全部 */
    private String currentType;

    private void setupTypeFilter() {
        int[] chipIds = {R.id.chip_all, R.id.chip_violation, R.id.chip_payment,
                R.id.chip_inspection, R.id.chip_insurance, R.id.chip_license};
        String[] types = {null, DBHelper.REMIND_TYPE_VIOLATION, DBHelper.REMIND_TYPE_PAYMENT,
                DBHelper.REMIND_TYPE_INSPECTION, DBHelper.REMIND_TYPE_INSURANCE,
                DBHelper.REMIND_TYPE_LICENSE};

        for (int i = 0; i < chipIds.length; i++) {
            final int index = i;
            View chip = findViewById(chipIds[i]);
            if (chip == null) {
                continue;
            }
            chip.setOnClickListener(v -> {
                currentType = types[index];
                applyChipSelection(chipIds, types);
                refresh();
            });
        }
        applyChipSelection(chipIds, types);
    }

    private void applyChipSelection(int[] chipIds, String[] types) {
        for (int i = 0; i < chipIds.length; i++) {
            TextView chip = findViewById(chipIds[i]);
            if (chip == null) {
                continue;
            }
            boolean selected = types[i] == null ? currentType == null
                    : types[i].equals(currentType);
            chip.setBackgroundResource(selected
                    ? R.drawable.bg_primary : R.drawable.bg_btn_light);
            chip.setTextColor(ContextCompat.getColor(this,
                    selected ? R.color.textAnti : R.color.brandColor));
        }
    }

    private void sendNotice() {
        Reminder target = null;
        for (Reminder r : data) {
            if (!r.isRead()) {
                target = r;
                break;
            }
        }
        if (target == null) {
            Toast.makeText(this, "没有未读提醒", Toast.LENGTH_SHORT).show();
            return;
        }
        boolean sent = NotificationUtil.show(this, target.getTitle(), target.getContent());
        Toast.makeText(this, sent ? "通知已发送：" + target.getTitle()
                : "未获得通知权限，请在系统设置中开启", Toast.LENGTH_SHORT).show();
        if (sent) {
            db.markReminderRead(target.getId());
            refresh();
        }
    }

    private void refresh() {
        data.clear();
        data.addAll(db.queryReminders(currentType));
        ((ReminderAdapter) listView.getAdapter()).notifyDataSetChanged();
    }
}
