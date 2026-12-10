package com.example.violationquery.activity;

import android.os.Bundle;

import androidx.appcompat.widget.Toolbar;

import com.example.violationquery.R;

/** 关于软件：版本信息与数据来源说明 */
public class AboutActivity extends BaseNavActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        setTitle(R.string.title_about);
        toolbar.setNavigationIcon(android.R.drawable.ic_menu_revert);
        toolbar.setNavigationOnClickListener(v -> finish());
        setupBottomNav(3);
    }
}
