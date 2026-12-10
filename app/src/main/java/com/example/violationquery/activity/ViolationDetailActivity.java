package com.example.violationquery.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;

import com.example.violationquery.R;
import com.example.violationquery.db.DBManager;
import com.example.violationquery.model.Violation;
import com.example.violationquery.util.TimeUtil;

/** 违章详情：路段、时间、类别、罚款、扣分与处理状态 */
public class ViolationDetailActivity extends BaseNavActivity {

    private DBManager db;
    private Violation violation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_violation_detail);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        setTitle(R.string.title_violation_detail);
        toolbar.setNavigationIcon(android.R.drawable.ic_menu_revert);
        toolbar.setNavigationOnClickListener(v -> finish());

        db = DBManager.get(this);
        violation = (Violation) getIntent().getSerializableExtra("violation");
        if (violation == null) {
            Toast.makeText(this, "违章信息不存在", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setText(R.id.tv_plate, violation.getPlate());
        setText(R.id.tv_code, violation.getCode());
        setText(R.id.tv_type, violation.getType());
        setText(R.id.tv_location, violation.getLocation());
        setText(R.id.tv_time, violation.getTime());
        setText(R.id.tv_fine, TimeUtil.money(violation.getFine()) + " 元");
        setText(R.id.tv_points, violation.getPoints() + " 分");
        setText(R.id.tv_deadline, violation.getDeadline() + "（"
                + TimeUtil.deadlineText(violation.getDeadline()) + "）");
        setText(R.id.tv_status, violation.getStatusText()
                + "  |  查询于 " + violation.getQueryTime());

        Button btnPay = findViewById(R.id.btn_pay);
        if (violation.isPaid()) {
            btnPay.setText("该违章已缴清");
            btnPay.setEnabled(false);
        }
        btnPay.setOnClickListener(v -> {
            Intent intent = new Intent(this, PaymentActivity.class);
            intent.putExtra("violation", violation);
            startActivity(intent);
        });

        Button btnHandled = findViewById(R.id.btn_handled);
        if (violation.isHandled()) {
            btnHandled.setText("已处理");
            btnHandled.setEnabled(false);
        }
        btnHandled.setOnClickListener(v -> {
            db.markHandled(violation.getId());
            Toast.makeText(this, "已标记为处理完成", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (violation == null) {
            return;
        }
        Violation fresh = db.getViolation(violation.getId());
        if (fresh != null) {
            violation = fresh;
            if (violation.isPaid()) {
                Button btnPay = findViewById(R.id.btn_pay);
                btnPay.setText("该违章已缴清");
                btnPay.setEnabled(false);
            }
        }
    }

    private void setText(int id, String value) {
        ((TextView) findViewById(id)).setText(value);
    }
}
