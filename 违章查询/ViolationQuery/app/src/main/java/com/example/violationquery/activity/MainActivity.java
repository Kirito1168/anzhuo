package com.example.violationquery.activity;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;

import com.example.violationquery.R;
import com.example.violationquery.db.DBManager;
import com.example.violationquery.model.Vehicle;
import com.example.violationquery.model.Violation;
import com.example.violationquery.util.NotificationUtil;
import com.example.violationquery.util.TimeUtil;

import java.util.List;

/** 首页：展示默认车辆概况、功能入口与最近违章 */
public class MainActivity extends BaseNavActivity {

    private DBManager db;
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
        tvPlate = findViewById(R.id.tv_plate);
        tvCarInfo = findViewById(R.id.tv_car_info);
        tvTotal = findViewById(R.id.tv_total);
        tvPoints = findViewById(R.id.tv_points);
        tvFine = findViewById(R.id.tv_fine);
        tvRecent = findViewById(R.id.tv_recent);

        setupBottomNav(0);
        bindButtons();
        requestNotificationPermission();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void bindButtons() {
        findViewById(R.id.btn_query).setOnClickListener(v -> go(QueryActivity.class));
        findViewById(R.id.btn_vehicle).setOnClickListener(v -> go(VehicleListActivity.class));
        findViewById(R.id.btn_history).setOnClickListener(v -> go(HistoryActivity.class));
        findViewById(R.id.btn_remind).setOnClickListener(v -> go(ReminderActivity.class));
        findViewById(R.id.btn_stat).setOnClickListener(v -> go(StatisticsActivity.class));
        findViewById(R.id.btn_settings).setOnClickListener(v -> go(SettingsActivity.class));
        findViewById(R.id.btn_about).setOnClickListener(v -> go(AboutActivity.class));
        findViewById(R.id.btn_pay).setOnClickListener(v -> openUnpaidList());
        findViewById(R.id.btn_all_violation).setOnClickListener(v -> openViolationList());
    }

    private void go(Class<?> target) {
        startActivity(new Intent(this, target));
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
