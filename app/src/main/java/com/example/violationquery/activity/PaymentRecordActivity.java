package com.example.violationquery.activity;

import android.os.Bundle;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;

import com.example.violationquery.R;
import com.example.violationquery.adapter.PaymentAdapter;
import com.example.violationquery.db.DBManager;
import com.example.violationquery.model.PaymentRecord;

import java.util.ArrayList;
import java.util.List;

/** 缴费记录：显示全部在线缴费流水 */
public class PaymentRecordActivity extends BaseNavActivity {

    private DBManager db;
    private ListView listView;
    private List<PaymentRecord> data;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment_record);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        setTitle(R.string.title_payment_record);
        toolbar.setNavigationIcon(android.R.drawable.ic_menu_revert);
        toolbar.setNavigationOnClickListener(v -> finish());

        db = DBManager.get(this);
        listView = findViewById(R.id.lv_payment);
        data = new ArrayList<>();
        listView.setAdapter(new PaymentAdapter(this, data));
        refresh();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        data.clear();
        data.addAll(db.queryPayments());
        ((PaymentAdapter) listView.getAdapter()).notifyDataSetChanged();
        if (data.isEmpty()) {
            Toast.makeText(this, R.string.empty_payment, Toast.LENGTH_SHORT).show();
        }
    }
}
