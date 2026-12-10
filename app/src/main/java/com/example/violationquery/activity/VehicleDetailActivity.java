package com.example.violationquery.activity;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;

import com.example.violationquery.R;
import com.example.violationquery.db.DBManager;
import com.example.violationquery.model.Vehicle;
import com.example.violationquery.util.TimeUtil;

import java.util.Calendar;
import java.util.Locale;

/** 车辆详情：显示车辆完整信息与违章统计 */
public class VehicleDetailActivity extends BaseNavActivity {

    private DBManager db;
    private Vehicle vehicle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vehicle_detail);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        setTitle(R.string.title_vehicle_detail);
        toolbar.setNavigationIcon(android.R.drawable.ic_menu_revert);
        toolbar.setNavigationOnClickListener(v -> finish());

        db = DBManager.get(this);
        vehicle = (Vehicle) getIntent().getSerializableExtra("vehicle");
        if (vehicle == null) {
            Toast.makeText(this, "车辆信息不存在", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        ((TextView) findViewById(R.id.tv_plate)).setText(vehicle.getPlate());
        ((TextView) findViewById(R.id.tv_vin)).setText(vehicle.getVin());
        ((TextView) findViewById(R.id.tv_engine)).setText(vehicle.getEngine());
        ((TextView) findViewById(R.id.tv_brand)).setText(vehicle.getBrand());
        ((TextView) findViewById(R.id.tv_color)).setText(vehicle.getColor());
        ((TextView) findViewById(R.id.tv_owner)).setText(vehicle.getOwner());
        ((TextView) findViewById(R.id.tv_note)).setText(vehicle.getNote());

        double[] stat = db.getStats(vehicle.getId());
        ((TextView) findViewById(R.id.tv_count)).setText("违章 " + (int) stat[0] + " 条");
        ((TextView) findViewById(R.id.tv_points)).setText("扣分 " + (int) stat[3]);
        ((TextView) findViewById(R.id.tv_fine)).setText("待缴 " + TimeUtil.money(stat[2]));

        findViewById(R.id.btn_violations).setOnClickListener(v -> {
            Intent intent = new Intent(this, ViolationListActivity.class);
            intent.putExtra("vehicleId", vehicle.getId());
            intent.putExtra("filter", "all");
            startActivity(intent);
        });

        findViewById(R.id.btn_upkeep).setOnClickListener(v ->
                startActivity(new Intent(this, UpkeepActivity.class)));

        findViewById(R.id.btn_edit_dates).setOnClickListener(v -> pickInspectionDate());
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshDueDates();
    }

    /** 年检 / 保险到期倒计时 */
    private void refreshDueDates() {
        Vehicle fresh = db.getVehicle(vehicle.getId());
        if (fresh != null) {
            vehicle = fresh;
        }
        TextView tvInspection = findViewById(R.id.tv_due_inspection);
        TextView tvInsurance = findViewById(R.id.tv_due_insurance);
        tvInspection.setText(dueText(vehicle.getInspectionDate()));
        tvInsurance.setText(dueText(vehicle.getInsuranceDate()));
    }

    private String dueText(String date) {
        if (date == null || date.length() < 10) {
            return getString(R.string.due_unset);
        }
        String day = date.substring(0, 10);
        int days = TimeUtil.daysBetween(TimeUtil.today(), day);
        if (days < 0) {
            return day + "\n" + getString(R.string.due_expired);
        }
        return day + "\n" + getString(R.string.due_days_left, days);
    }

    /** 先选年检日期，确认后再选保险日期 */
    private void pickInspectionDate() {
        showPicker(getString(R.string.due_pick_inspection), vehicle.getInspectionDate(),
                (year, month, day) -> {
                    String inspection = format(year, month, day);
                    showPicker(getString(R.string.due_pick_insurance), vehicle.getInsuranceDate(),
                            (y2, m2, d2) -> {
                                db.updateVehicleDates(vehicle.getId(), inspection,
                                        format(y2, m2, d2));
                                refreshDueDates();
                                Toast.makeText(this, "到期日已更新", Toast.LENGTH_SHORT).show();
                            });
                });
    }

    private void showPicker(String title, String current, OnDatePicked listener) {
        Calendar calendar = Calendar.getInstance();
        try {
            if (current != null && current.length() >= 10) {
                calendar.setTime(TimeUtil.parseDate(current));
            }
        } catch (Exception ignored) {
            // 解析失败就用当前日期
        }
        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, year, monthOfYear, dayOfMonth) ->
                        listener.onPicked(year, monthOfYear, dayOfMonth),
                calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH));
        dialog.setTitle(title);
        dialog.show();
    }

    private String format(int year, int month, int day) {
        return String.format(Locale.CHINA, "%04d-%02d-%02d", year, month + 1, day);
    }

    private interface OnDatePicked {
        void onPicked(int year, int month, int day);
    }
}
