package com.example.violationquery.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;

import com.example.violationquery.R;
import com.example.violationquery.adapter.ViolationAdapter;
import com.example.violationquery.db.DBManager;
import com.example.violationquery.model.Vehicle;
import com.example.violationquery.model.Violation;
import com.example.violationquery.util.TimeUtil;

import java.util.ArrayList;
import java.util.List;

/** 违章列表：全部 / 待处理 / 待缴费三种筛选，可重新拉取模拟数据 */
public class ViolationListActivity extends BaseNavActivity {

    private DBManager db;
    private int vehicleId;
    private String filter = "all";
    private ListView listView;
    private TextView tvSummary;
    private List<Violation> data;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_violation_list);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        setTitle(R.string.title_violation_list);

        // 通过底部导航进入时无参数，作为一级 tab 不显示返回箭头
        boolean tabMode = !getIntent().hasExtra("vehicleId");
        if (tabMode) {
            setupBottomNav(1);
        } else {
            toolbar.setNavigationIcon(android.R.drawable.ic_menu_revert);
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        db = DBManager.get(this);
        vehicleId = getIntent().getIntExtra("vehicleId", -1);
        String f = getIntent().getStringExtra("filter");
        if (f != null) {
            filter = f;
        }
        if (vehicleId < 0) {
            Vehicle v = db.getDefaultVehicle();
            if (v == null) {
                Toast.makeText(this, "请先绑定车辆", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            vehicleId = v.getId();
        }

        listView = findViewById(R.id.lv_violation);
        tvSummary = findViewById(R.id.tv_summary);
        data = new ArrayList<>();
        listView.setAdapter(new ViolationAdapter(this, data));

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(this, ViolationDetailActivity.class);
            intent.putExtra("violation", data.get(position));
            startActivity(intent);
        });

        findViewById(R.id.btn_all).setOnClickListener(v -> changeFilter("all"));
        findViewById(R.id.btn_unhandled).setOnClickListener(v -> changeFilter("unhandled"));
        findViewById(R.id.btn_unpaid).setOnClickListener(v -> changeFilter("unpaid"));
        findViewById(R.id.btn_refresh).setOnClickListener(v -> {
            int added = db.simulateQuery(vehicleId);
            Toast.makeText(this, added > 0 ? "查询到 " + added + " 条新违章"
                    : "暂无新的违章记录", Toast.LENGTH_SHORT).show();
            refresh();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void changeFilter(String value) {
        filter = value;
        refresh();
    }

    private void refresh() {
        data.clear();
        data.addAll(db.queryViolations(vehicleId, filter));
        ((ViolationAdapter) listView.getAdapter()).notifyDataSetChanged();

        double[] stat = db.getStats(vehicleId);
        Vehicle car = db.getVehicle(vehicleId);
        tvSummary.setText((car == null ? "" : car.getPlate() + "：")
                + "共 " + (int) stat[0] + " 条 / 累计扣分 " + (int) stat[3]
                + " / 待缴 " + TimeUtil.money(stat[2]) + " 元");
    }
}
