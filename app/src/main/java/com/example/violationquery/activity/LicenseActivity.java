package com.example.violationquery.activity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.violationquery.R;
import com.example.violationquery.db.DBManager;
import com.example.violationquery.model.DriverLicense;
import com.example.violationquery.util.TimeUtil;

/** 驾驶证记分：已用分进度、记分周期倒计时与本周期清分 */
public class LicenseActivity extends AppCompatActivity {

    private DBManager db;
    private TextView tvUsed;
    private TextView tvTotal;
    private TextView tvRemain;
    private TextView tvLevel;
    private TextView tvName;
    private TextView tvNo;
    private TextView tvCycle;
    private TextView tvCountdown;
    private TextView tvIssue;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_license);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        setTitle(R.string.mine_license);
        toolbar.setNavigationIcon(android.R.drawable.ic_menu_revert);
        toolbar.setNavigationOnClickListener(v -> finish());

        db = DBManager.get(this);
        tvUsed = findViewById(R.id.tv_used_points);
        tvTotal = findViewById(R.id.tv_total_points);
        tvRemain = findViewById(R.id.tv_remain_points);
        tvLevel = findViewById(R.id.tv_level);
        tvName = findViewById(R.id.tv_name);
        tvNo = findViewById(R.id.tv_license_no);
        tvCycle = findViewById(R.id.tv_cycle);
        tvCountdown = findViewById(R.id.tv_countdown);
        tvIssue = findViewById(R.id.tv_issue);
        progressBar = findViewById(R.id.pb_points);

        Button btnReset = findViewById(R.id.btn_reset_cycle);
        btnReset.setOnClickListener(v -> confirmReset());
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        DriverLicense license = db.getLicense();
        if (license == null) {
            tvUsed.setText("0");
            tvTotal.setText("/ 12 " + getString(R.string.label_points));
            tvRemain.setText(getString(R.string.remain_points, 12));
            tvCountdown.setText(R.string.license_countdown_done);
            return;
        }

        tvUsed.setText(String.valueOf(license.getUsedPoints()));
        tvTotal.setText("/ " + license.getTotalPoints() + " " + getString(R.string.label_points));
        tvRemain.setText(getString(R.string.remain_points, license.getRemainPoints()));
        progressBar.setProgress(Math.round(license.getUsedRatio() * 100));

        tvLevel.setText(license.getLevel() == null ? "C1" : license.getLevel());
        tvName.setText(getString(R.string.label_owner) + "：" + license.getName());
        tvNo.setText("证号：" + license.getMaskedNo());
        tvCycle.setText(getString(R.string.license_cycle,
                license.getCycleStart(), license.getCycleEnd()));

        int days = TimeUtil.daysBetween(TimeUtil.today(), license.getCycleEnd());
        if (days > 0) {
            tvCountdown.setText(getString(R.string.license_countdown, days, license.getCycleEnd()));
        } else {
            tvCountdown.setText(R.string.license_countdown_done);
        }

        tvIssue.setText(getString(R.string.license_issue, license.getIssueDate()));
    }

    private void confirmReset() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.license_reset)
                .setMessage(R.string.license_reset_tip)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.ok, (d, w) -> {
                    db.resetLicenseCycle();
                    Toast.makeText(this, R.string.license_reset_done, Toast.LENGTH_SHORT).show();
                    refresh();
                })
                .show();
    }
}
