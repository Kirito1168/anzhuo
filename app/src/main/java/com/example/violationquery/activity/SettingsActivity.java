package com.example.violationquery.activity;

import android.os.Bundle;
import android.widget.RadioGroup;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;

import com.example.violationquery.R;
import com.example.violationquery.util.AppPrefs;

/** 系统设置：提醒开关与扣分预警阈值，使用 SharedPreferences 持久化 */
public class SettingsActivity extends BaseNavActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        setTitle(R.string.title_settings);

        Switch swRemind = findViewById(R.id.sw_remind);
        swRemind.setChecked(AppPrefs.remindEnabled(this));
        swRemind.setOnCheckedChangeListener((buttonView, checked) -> {
            AppPrefs.setRemindEnabled(this, checked);
            Toast.makeText(this, checked ? "已开启提醒通知" : "已关闭提醒通知",
                    Toast.LENGTH_SHORT).show();
        });

        RadioGroup rg = findViewById(R.id.rg_threshold);
        int threshold = AppPrefs.pointThreshold(this);
        if (threshold == 6) {
            rg.check(R.id.rb_6);
        } else if (threshold == 11) {
            rg.check(R.id.rb_11);
        } else {
            rg.check(R.id.rb_9);
        }
        rg.setOnCheckedChangeListener((group, checkedId) -> {
            int value = checkedId == R.id.rb_6 ? 6 : (checkedId == R.id.rb_11 ? 11 : 9);
            AppPrefs.setPointThreshold(this, value);
            Toast.makeText(this, "扣分预警阈值已设为 " + value + " 分",
                    Toast.LENGTH_SHORT).show();
        });

        setupAlertSubscribe();
    }

    /** 违章预警订阅：开关 + 扣分阈值 + 罚款阈值 */
    private void setupAlertSubscribe() {
        Switch swAlert = findViewById(R.id.sw_alert);
        swAlert.setChecked(AppPrefs.alertEnabled(this));
        swAlert.setOnCheckedChangeListener((buttonView, checked) -> {
            AppPrefs.setAlertEnabled(this, checked);
            Toast.makeText(this, checked ? "已开启违章预警订阅" : "已关闭违章预警订阅",
                    Toast.LENGTH_SHORT).show();
        });

        RadioGroup rgPoints = findViewById(R.id.rg_alert_points);
        int points = AppPrefs.alertPoints(this);
        rgPoints.check(points == 6 ? R.id.rb_alert_6
                : points == 11 ? R.id.rb_alert_11 : R.id.rb_alert_9);
        rgPoints.setOnCheckedChangeListener((group, checkedId) -> {
            int value = checkedId == R.id.rb_alert_6 ? 6
                    : checkedId == R.id.rb_alert_11 ? 11 : 9;
            AppPrefs.setAlertPoints(this, value);
        });

        RadioGroup rgFine = findViewById(R.id.rg_alert_fine);
        int fine = AppPrefs.alertFine(this);
        rgFine.check(fine == 300 ? R.id.rb_fine_300
                : fine == 1000 ? R.id.rb_fine_1000 : R.id.rb_fine_500);
        rgFine.setOnCheckedChangeListener((group, checkedId) -> {
            int value = checkedId == R.id.rb_fine_300 ? 300
                    : checkedId == R.id.rb_fine_1000 ? 1000 : 500;
            AppPrefs.setAlertFine(this, value);
        });
    }
}
