package com.example.violationquery.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.violationquery.R;

/** 带底部导航的 Activity 基类，统一四个入口的跳转逻辑 */
public abstract class BaseNavActivity extends AppCompatActivity {

    /** current: 0 首页 1 车辆 2 提醒 3 我的 */
    protected void setupBottomNav(int current) {
        int[] ids = {R.id.nav_home, R.id.nav_vehicle, R.id.nav_remind, R.id.nav_mine};
        Class<?>[] targets = {
                MainActivity.class, VehicleListActivity.class,
                ReminderActivity.class, SettingsActivity.class
        };
        for (int i = 0; i < ids.length; i++) {
            final int index = i;
            TextView tab = findViewById(ids[i]);
            if (tab == null) {
                continue;
            }
            tab.setTextColor(getResources().getColor(
                    index == current ? R.color.colorPrimary : R.color.textSecondary));
            final Class<?> target = targets[i];
            tab.setOnClickListener(v -> {
                if (index != current) {
                    startActivity(new Intent(this, target));
                    finish();
                }
            });
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }
}
