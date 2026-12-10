package com.example.violationquery.activity;

import android.content.DialogInterface;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;

import com.example.violationquery.R;
import com.example.violationquery.adapter.QueryRecordAdapter;
import com.example.violationquery.db.DBManager;
import com.example.violationquery.model.QueryRecord;

import java.util.ArrayList;
import java.util.List;

/** 查询历史：记录每次查询的关键字、方式、时间与结果条数 */
public class HistoryActivity extends BaseNavActivity {

    private DBManager db;
    private ListView listView;
    private List<QueryRecord> data;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        setTitle(R.string.title_history);
        toolbar.setNavigationIcon(android.R.drawable.ic_menu_revert);
        toolbar.setNavigationOnClickListener(v -> finish());

        db = DBManager.get(this);
        listView = findViewById(R.id.lv_history);
        data = new ArrayList<>();
        listView.setAdapter(new QueryRecordAdapter(this, data));

        findViewById(R.id.btn_clear).setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("清空历史")
                        .setMessage("确定清空全部查询历史吗？")
                        .setNegativeButton(R.string.cancel, null)
                        .setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                db.clearHistory();
                                refresh();
                                Toast.makeText(HistoryActivity.this, "查询历史已清空",
                                        Toast.LENGTH_SHORT).show();
                            }
                        }).show());
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        data.clear();
        data.addAll(db.queryHistory());
        ((QueryRecordAdapter) listView.getAdapter()).notifyDataSetChanged();
    }
}
