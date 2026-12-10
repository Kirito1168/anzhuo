package com.example.violationquery.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.violationquery.R;

/** 带底部导航的 Activity 基类，统一四个入口的跳转与选中态着色 */
public abstract class BaseNavActivity extends AppCompatActivity {

    /** current: 0 首页 1 违章 2 车辆 3 我的 */
    protected void setupBottomNav(int current) {
        int[] tabIds = {R.id.nav_home, R.id.nav_violation, R.id.nav_vehicle, R.id.nav_mine};
        int[] iconIds = {R.id.nav_home_icon, R.id.nav_violation_icon,
                R.id.nav_vehicle_icon, R.id.nav_mine_icon};
        int[] labelIds = {R.id.nav_home_label, R.id.nav_violation_label,
                R.id.nav_vehicle_label, R.id.nav_mine_label};
        int[] activeIcons = {R.drawable.ic_nav_home_active, R.drawable.ic_nav_violation_active,
                R.drawable.ic_nav_vehicle_active, R.drawable.ic_nav_mine_active};
        int[] normalIcons = {R.drawable.ic_nav_home, R.drawable.ic_nav_violation,
                R.drawable.ic_nav_vehicle, R.drawable.ic_nav_mine};
        Class<?>[] targets = {
                MainActivity.class, ViolationListActivity.class,
                VehicleListActivity.class, MineActivity.class
        };

        for (int i = 0; i < tabIds.length; i++) {
            final int index = i;
            TextView label = findViewById(labelIds[i]);
            ImageView icon = findViewById(iconIds[i]);
            if (label == null || icon == null) {
                continue;
            }
            boolean active = index == current;
            label.setTextColor(ContextCompat.getColor(this,
                    active ? R.color.colorPrimary : R.color.textSecondary));
            icon.setImageResource(active ? activeIcons[i] : normalIcons[i]);
            icon.setColorFilter(ContextCompat.getColor(this,
                    active ? R.color.colorPrimary : R.color.textSecondary));

            final Class<?> target = targets[i];
            findViewById(tabIds[i]).setOnClickListener(v -> {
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
