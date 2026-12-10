package com.example.violationquery.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;

import com.example.violationquery.R;
import com.example.violationquery.db.DBManager;
import com.example.violationquery.model.Vehicle;
import com.example.violationquery.util.TimeUtil;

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
    }
}
