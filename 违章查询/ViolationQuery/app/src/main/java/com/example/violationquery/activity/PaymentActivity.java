package com.example.violationquery.activity;

import android.os.Bundle;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;

import com.example.violationquery.R;
import com.example.violationquery.db.DBManager;
import com.example.violationquery.model.Violation;
import com.example.violationquery.util.AppPrefs;
import com.example.violationquery.util.NotificationUtil;
import com.example.violationquery.util.TimeUtil;

/** 模拟在线缴费：选择支付方式、确认扣款、写入缴费记录并生成提醒 */
public class PaymentActivity extends BaseNavActivity {

    private DBManager db;
    private Violation violation;
    private RadioGroup rgMethod;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        setTitle(R.string.title_payment);
        toolbar.setNavigationIcon(android.R.drawable.ic_menu_revert);
        toolbar.setNavigationOnClickListener(v -> finish());

        db = DBManager.get(this);
        rgMethod = findViewById(R.id.rg_method);
        violation = (Violation) getIntent().getSerializableExtra("violation");
        if (violation == null) {
            Toast.makeText(this, "违章信息不存在", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        if (violation.isPaid()) {
            Toast.makeText(this, "该违章已缴清", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        ((TextView) findViewById(R.id.tv_violation)).setText(
                "违章类别：" + violation.getType() + "（" + violation.getCode() + "）\n"
                        + "违章路段：" + violation.getLocation());
        ((TextView) findViewById(R.id.tv_plate)).setText(
                "车牌号：" + violation.getPlate() + "  |  违章时间：" + violation.getTime());
        ((TextView) findViewById(R.id.tv_amount)).setText(
                "应缴金额：" + TimeUtil.money(violation.getFine()) + " 元");

        findViewById(R.id.btn_confirm).setOnClickListener(v -> confirmPay());
    }

    private void confirmPay() {
        String method = rgMethod.getCheckedRadioButtonId() == R.id.rb_wechat ? "微信" : "支付宝";
        new AlertDialog.Builder(this)
                .setTitle("确认支付")
                .setMessage("将通过" + method + "支付 " + TimeUtil.money(violation.getFine())
                        + " 元，本操作仅为教学演示，不会产生真实扣款。")
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.ok, (dialog, which) -> doPay(method))
                .show();
    }

    private void doPay(String method) {
        String tradeNo = db.payViolation(violation.getId(), method);
        if (tradeNo == null) {
            Toast.makeText(this, "支付失败，该违章可能已缴清", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        if (AppPrefs.remindEnabled(this)) {
            NotificationUtil.show(this, "缴费成功",
                    violation.getPlate() + " 已通过" + method + "支付 "
                            + TimeUtil.money(violation.getFine()) + " 元");
        }
        new AlertDialog.Builder(this)
                .setTitle("支付成功")
                .setMessage("支付方式：" + method + "\n交易流水号：" + tradeNo
                        + "\n支付时间：" + TimeUtil.now())
                .setPositiveButton(R.string.ok, (dialog, which) -> finish())
                .show();
    }
}
