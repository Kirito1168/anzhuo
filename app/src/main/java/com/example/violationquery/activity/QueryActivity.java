package com.example.violationquery.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;

import com.example.violationquery.R;
import com.example.violationquery.adapter.ViolationAdapter;
import com.example.violationquery.db.DBManager;
import com.example.violationquery.model.Vehicle;
import com.example.violationquery.model.Violation;
import com.example.violationquery.util.TimeUtil;
import com.example.violationquery.util.Validator;

import java.util.ArrayList;
import java.util.List;

/** 违章查询：按车牌号 / 车架号 / 发动机号查询，并记录查询历史 */
public class QueryActivity extends BaseNavActivity {

    private DBManager db;
    private RadioGroup rgType;
    private EditText etKey;
    private TextView tvSummary;
    private ListView listView;
    private View emptyView;
    private TextView tvEmptyTip;
    private List<Violation> result;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_query);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        setTitle(R.string.title_query);
        toolbar.setNavigationIcon(android.R.drawable.ic_menu_revert);
        toolbar.setNavigationOnClickListener(v -> finish());

        db = DBManager.get(this);
        rgType = findViewById(R.id.rg_type);
        etKey = findViewById(R.id.et_key);
        tvSummary = findViewById(R.id.tv_summary);
        listView = findViewById(R.id.lv_result);
        emptyView = findViewById(R.id.ll_result_empty);
        tvEmptyTip = findViewById(R.id.tv_result_empty);
        result = new ArrayList<>();
        listView.setAdapter(new ViolationAdapter(this, result));
        listView.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(this, ViolationDetailActivity.class);
            intent.putExtra("violation", result.get(position));
            startActivity(intent);
        });
        showEmpty(R.string.query_empty_hint);

        rgType.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rb_vin) {
                etKey.setHint(R.string.hint_vin);
            } else if (checkedId == R.id.rb_engine) {
                etKey.setHint(R.string.hint_engine);
            } else {
                etKey.setHint(R.string.hint_plate);
            }
        });

        findViewById(R.id.btn_query).setOnClickListener(v -> doQuery());
    }

    private String queryType() {
        if (rgType.getCheckedRadioButtonId() == R.id.rb_vin) {
            return "vin";
        }
        if (rgType.getCheckedRadioButtonId() == R.id.rb_engine) {
            return "engine";
        }
        return "plate";
    }

    private void doQuery() {
        String key = etKey.getText().toString().trim();
        String type = queryType();
        String error = Validator.checkQueryKey(key, type);
        if (error != null) {
            etKey.setError(error);
            return;
        }

        Vehicle car = db.findVehicle(key, type);
        if (car == null) {
            result.clear();
            ((ViolationAdapter) listView.getAdapter()).notifyDataSetChanged();
            showEmpty(R.string.query_no_result);
            tvSummary.setVisibility(View.VISIBLE);
            tvSummary.setText(R.string.query_no_result);
            db.addQueryRecord(key.toUpperCase(), type, 0);
            return;
        }

        int added = db.simulateQuery(car.getId());     // 模拟服务器返回最新数据
        result.clear();
        result.addAll(db.queryViolations(car.getId(), "all"));
        ((ViolationAdapter) listView.getAdapter()).notifyDataSetChanged();
        if (result.isEmpty()) {
            showEmpty(R.string.query_no_violation);
        } else {
            hideEmpty();
        }

        double fine = 0;
        int points = 0;
        for (Violation v : result) {
            if (!v.isPaid()) {
                fine += v.getFine();
                points += v.getPoints();
            }
        }
        tvSummary.setVisibility(View.VISIBLE);
        tvSummary.setText("车辆 " + car.getPlate() + "：共 " + result.size()
                + " 条违章，待处理扣分 " + points + " 分，待缴罚款 "
                + TimeUtil.money(fine) + " 元" + (added > 0 ? "（本次新增 " + added + " 条）" : ""));

        db.addQueryRecord(key.toUpperCase(), type, result.size());
        Toast.makeText(this, "查询完成，共 " + result.size() + " 条记录",
                Toast.LENGTH_SHORT).show();
    }

    /** 结果为空时展示空状态占位，避免出现空白卡片 */
    private void showEmpty(int tipRes) {
        tvEmptyTip.setText(tipRes);
        emptyView.setVisibility(View.VISIBLE);
    }

    private void hideEmpty() {
        emptyView.setVisibility(View.GONE);
    }
}
