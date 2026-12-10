package com.example.violationquery.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;

import com.example.violationquery.R;
import com.example.violationquery.db.DBManager;
import com.example.violationquery.model.User;
import com.example.violationquery.util.AppPrefs;

/** 我的：账号信息与个人服务入口 */
public class MineActivity extends BaseNavActivity {

    private DBManager db;
    private TextView tvName;
    private TextView tvTip;
    private Button btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mine);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        setTitle(R.string.tab_mine);
        setupBottomNav(3);

        db = DBManager.get(this);
        tvName = findViewById(R.id.tv_account_name);
        tvTip = findViewById(R.id.tv_account_tip);
        btnLogout = findViewById(R.id.btn_logout);

        findViewById(R.id.card_account).setOnClickListener(v -> {
            if (!AppPrefs.isLoggedIn(this)) {
                startActivity(new Intent(this, LoginActivity.class));
            }
        });
        btnLogout.setOnClickListener(v -> confirmLogout());

        bindRow(R.id.row_license, R.drawable.ic_certificate, R.string.mine_license, LicenseActivity.class);
        bindRow(R.id.row_message, R.drawable.ic_notification, R.string.mine_message, ReminderActivity.class);
        bindRow(R.id.row_upkeep, R.drawable.ic_tools, R.string.mine_upkeep, UpkeepActivity.class);
        bindRow(R.id.row_statistics, R.drawable.ic_chart_bar, R.string.mine_statistics, StatisticsActivity.class);
        bindRow(R.id.row_history, R.drawable.ic_history, R.string.mine_history, HistoryActivity.class);
        bindRow(R.id.row_payment, R.drawable.ic_wallet, R.string.mine_payment, PaymentRecordActivity.class);
        bindRow(R.id.row_settings, R.drawable.ic_setting, R.string.mine_settings, SettingsActivity.class);
        bindRow(R.id.row_about, R.drawable.ic_info_circle, R.string.mine_about, AboutActivity.class);
    }

    private void bindRow(int includeId, int icon, int title, Class<?> target) {
        View row = findViewById(includeId);
        ((ImageView) row.findViewById(R.id.row_icon)).setImageResource(icon);
        ((TextView) row.findViewById(R.id.row_title)).setText(title);
        row.setOnClickListener(v -> startActivity(new Intent(this, target)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshAccount();
        refreshBadge();
    }

    private void refreshAccount() {
        if (!AppPrefs.isLoggedIn(this)) {
            tvName.setText(R.string.not_login);
            tvTip.setText(R.string.not_login_tip);
            btnLogout.setVisibility(View.GONE);
            return;
        }
        User user = db.getUser(AppPrefs.currentUserId(this));
        String name = user != null ? user.getDisplayName() : AppPrefs.currentNickname(this);
        if (name == null || name.isEmpty()) {
            name = AppPrefs.currentUsername(this);
        }
        tvName.setText(name);
        tvTip.setText("账号 " + AppPrefs.currentUsername(this) + " · 数据仅保存在本机");
        btnLogout.setVisibility(View.VISIBLE);
    }

    private void refreshBadge() {
        TextView badge = findViewById(R.id.row_message).findViewById(R.id.row_badge);
        int unread = db.unreadCount();
        if (unread > 0) {
            badge.setVisibility(View.VISIBLE);
            badge.setText(unread > 99 ? "99+" : String.valueOf(unread));
        } else {
            badge.setVisibility(View.GONE);
        }
    }

    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.logout)
                .setMessage(R.string.logout_confirm)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.ok, (d, w) -> {
                    AppPrefs.logout(this);
                    Toast.makeText(this, R.string.logout_success, Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(this, LoginActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .show();
    }
}
