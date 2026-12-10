package com.example.violationquery.activity;

import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;

import com.example.violationquery.R;
import com.example.violationquery.db.DBManager;
import com.example.violationquery.model.Vehicle;
import com.example.violationquery.util.TimeUtil;

import java.util.List;

/** 违章统计：总体指标与各车辆违章数量对比条形图 */
public class StatisticsActivity extends BaseNavActivity {

    private DBManager db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        setTitle(R.string.title_statistics);
        toolbar.setNavigationIcon(android.R.drawable.ic_menu_revert);
        toolbar.setNavigationOnClickListener(v -> finish());

        db = DBManager.get(this);
        render();
    }

    @Override
    protected void onResume() {
        super.onResume();
        render();
    }

    private void render() {
        List<Vehicle> vehicles = db.queryVehicles();
        int total = 0;
        int points = 0;
        double fine = 0;
        double unpaid = 0;
        int max = 1;
        for (Vehicle v : vehicles) {
            double[] s = db.getStats(v.getId());
            total += (int) s[0];
            points += (int) s[3];
            fine += s[1];
            unpaid += s[2];
            max = Math.max(max, (int) s[0]);
        }
        setText(R.id.tv_total, String.valueOf(total));
        setText(R.id.tv_points, String.valueOf(points));
        setText(R.id.tv_fine, TimeUtil.money(fine));
        setText(R.id.tv_unpaid, TimeUtil.money(unpaid));

        LinearLayout container = findViewById(R.id.container_bars);
        container.removeAllViews();
        if (vehicles.isEmpty()) {
            Toast.makeText(this, R.string.empty_vehicle, Toast.LENGTH_SHORT).show();
            return;
        }
        int full = dp(220);
        for (Vehicle v : vehicles) {
            double[] s = db.getStats(v.getId());
            TextView label = new TextView(this);
            label.setText(v.getPlate() + "  " + (int) s[0] + " 条 / " + (int) s[3]
                    + " 分 / 待缴 " + TimeUtil.money(s[2]) + " 元");
            label.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                    getResources().getDimensionPixelSize(R.dimen.font_body_small));
            label.setTextColor(getResources().getColor(R.color.textPrimary));
            label.setPadding(0, dp(8), 0, 0);
            container.addView(label);

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

            View bar = new View(this);
            int width = (int) (full * s[0] / max);
            bar.setBackgroundResource(R.drawable.bg_bar);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(width, dp(14));
            lp.setMargins(0, dp(4), 0, dp(10));
            bar.setLayoutParams(lp);
            row.addView(bar);
            container.addView(row);
        }
    }

    private int dp(int value) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                getResources().getDisplayMetrics());
    }

    private void setText(int id, String value) {
        ((TextView) findViewById(id)).setText(value);
    }
}
