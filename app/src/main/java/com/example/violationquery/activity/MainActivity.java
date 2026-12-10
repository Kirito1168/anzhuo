package com.example.violationquery.activity;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;

import com.example.violationquery.R;
import com.example.violationquery.db.DBManager;
import com.example.violationquery.model.Vehicle;
import com.example.violationquery.model.Violation;
import com.example.violationquery.util.AppPrefs;
import com.example.violationquery.util.NotificationUtil;
import com.example.violationquery.util.TimeUtil;

import java.util.List;

/** 首页：展示默认车辆概况、功能入口与最近违章 */
public class MainActivity extends BaseNavActivity {

    private DBManager db;
    private TextView tvGreeting;
    private TextView tvPlate;
    private TextView tvCarInfo;
    private TextView tvTotal;
    private TextView tvPoints;
    private TextView tvFine;
    private TextView tvRecent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        setTitle(R.string.app_name);

        db = DBManager.get(this);
        tvGreeting = findViewById(R.id.tv_greeting);
        tvPlate = findViewById(R.id.tv_plate);
        tvCarInfo = findViewById(R.id.tv_car_info);
        tvTotal = findViewById(R.id.tv_total);
        tvPoints = findViewById(R.id.tv_points);
        tvFine = findViewById(R.id.tv_fine);
        tvRecent = findViewById(R.id.tv_recent);

        setupBottomNav(0);
        bindTiles();
        requestNotificationPermission();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    /** 首页功能方块：图标 + 文字 + 可选未读角标 */
    private void bindTiles() {
        int[] layouts = {R.id.tile_0, R.id.tile_1, R.id.tile_2, R.id.tile_3, R.id.tile_4,
                R.id.tile_5, R.id.tile_6, R.id.tile_7, R.id.tile_8, R.id.tile_9};
        int[] icons = {R.drawable.ic_search, R.drawable.ic_nav_vehicle, R.drawable.ic_history,
                R.drawable.ic_notification, R.drawable.ic_wallet, R.drawable.ic_chart_bar,
                R.drawable.ic_certificate, R.drawable.ic_tools, R.drawable.ic_setting,
                R.drawable.ic_info_circle};
        int[] labels = {R.string.home_quick_query, R.string.home_quick_vehicle,
                R.string.home_quick_history, R.string.home_quick_remind,
                R.string.home_quick_pay, R.string.home_quick_stat,
                R.string.home_quick_license, R.string.home_quick_upkeep,
                R.string.home_quick_settings, R.string.home_quick_about};

        for (int i = 0; i < layouts.length; i++) {
            View tile = findViewById(layouts[i]);
            if (tile == null) {
                continue;
            }
            ImageView icon = tile.findViewById(R.id.tile_icon);
            TextView label = tile.findViewById(R.id.tile_label);
            icon.setImageResource(icons[i]);
            label.setText(labels[i]);

            final int index = i;
            tile.setOnClickListener(v -> onTileClick(index));
        }

        refreshBadge();
    }

    /** 消息提醒方块展示未读数，onCreate 与每次 onResume 都会调用 */
    private void refreshBadge() {
        View messageTile = findViewById(R.id.tile_3);
        if (messageTile == null) {
            return;
        }
        TextView badge = messageTile.findViewById(R.id.tile_badge);
        int unread = db.unreadCount();
        if (unread > 0) {
            badge.setVisibility(View.VISIBLE);
            badge.setText(unread > 99 ? "99+" : String.valueOf(unread));
        } else {
            badge.setVisibility(View.GONE);
        }
    }

    private void onTileClick(int index) {
        switch (index) {
            case 0:
                startActivity(new Intent(this, QueryActivity.class));
                break;
            case 1:
                startActivity(new Intent(this, VehicleListActivity.class));
                break;
            case 2:
                startActivity(new Intent(this, HistoryActivity.class));
                break;
            case 3:
                startActivity(new Intent(this, ReminderActivity.class));
                break;
            case 4:
                openUnpaidList();
                break;
            case 5:
                startActivity(new Intent(this, StatisticsActivity.class));
                break;
            case 6:
                startActivity(new Intent(this, LicenseActivity.class));
                break;
            case 7:
                startActivity(new Intent(this, UpkeepActivity.class));
                break;
            case 8:
                startActivity(new Intent(this, SettingsActivity.class));
                break;
            case 9:
                startActivity(new Intent(this, AboutActivity.class));
                break;
            default:
                break;
        }
    }

    private Vehicle currentVehicle() {
        Vehicle v = db.getDefaultVehicle();
        if (v == null) {
            List<Vehicle> all = db.queryVehicles();
            if (!all.isEmpty()) {
                v = all.get(0);
            }
        }
        return v;
    }

    private void openUnpaidList() {
        Vehicle v = currentVehicle();
        if (v == null) {
            Toast.makeText(this, "请先绑定车辆", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(this, ViolationListActivity.class);
        intent.putExtra("vehicleId", v.getId());
        intent.putExtra("filter", "unpaid");
        startActivity(intent);
    }

    private void openViolationList() {
        Vehicle v = currentVehicle();
        if (v == null) {
            Toast.makeText(this, "请先绑定车辆", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(this, ViolationListActivity.class);
        intent.putExtra("vehicleId", v.getId());
        intent.putExtra("filter", "all");
        startActivity(intent);
    }

    private void refresh() {
        refreshBadge();
        refreshGreeting();
        Vehicle v = currentVehicle();
        if (v == null) {
            tvPlate.setText(R.string.home_no_vehicle);
            tvCarInfo.setText("点击“车辆管理”绑定车辆后即可查询违章");
            tvTotal.setText("0");
            tvPoints.setText("0");
            tvFine.setText("0");
            tvRecent.setText(R.string.empty_vehicle);
            return;
        }
        tvPlate.setText(v.getPlate());
        tvCarInfo.setText(v.getBrand() + "  |  " + v.getColor() + "  |  绑定时间 "
                + v.getCreatedAt());

        double[] stat = db.getStats(v.getId());
        tvTotal.setText(String.valueOf((int) stat[0]));
        tvPoints.setText(String.valueOf((int) stat[3]));
        tvFine.setText(TimeUtil.money(stat[2]));

        List<Violation> violations = db.queryViolations(v.getId(), "all");
        if (violations.isEmpty()) {
            tvRecent.setText(R.string.empty_violation);
            return;
        }
        StringBuilder sb = new StringBuilder();
        int limit = Math.min(3, violations.size());
        for (int i = 0; i < limit; i++) {
            Violation item = violations.get(i);
            sb.append(i + 1).append(". ").append(item.getType())
                    .append("   ").append(TimeUtil.money(item.getFine())).append("元 / ")
                    .append(item.getPoints()).append("分   ")
                    .append(TimeUtil.deadlineText(item.getDeadline()));
            if (i != limit - 1) {
                sb.append("\n");
            }
        }
        if (violations.size() > limit) {
            sb.append("\n……共 ").append(violations.size()).append(" 条记录");
        }
        tvRecent.setText(sb.toString());
    }

    /** 问候语优先使用登录用户昵称 */
    private void refreshGreeting() {
        if (tvGreeting == null) {
            return;
        }
        String name = "";
        if (AppPrefs.isLoggedIn(this)) {
            name = AppPrefs.currentNickname(this);
            if (name == null || name.isEmpty()) {
                name = AppPrefs.currentUsername(this);
            }
        }
        tvGreeting.setText(name.isEmpty()
                ? getString(R.string.home_greeting)
                : getString(R.string.home_greeting_user, name));
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 2001);
        }
        NotificationUtil.createChannel(this);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (grantLength(grantResults)) {
            Toast.makeText(this, "未授予通知权限，提醒将在应用内显示", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean grantLength(int[] grantResults) {
        return grantResults.length > 0 && grantResults[0] != PackageManager.PERMISSION_GRANTED;
    }
}
