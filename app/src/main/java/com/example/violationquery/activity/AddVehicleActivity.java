package com.example.violationquery.activity;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;

import com.example.violationquery.R;
import com.example.violationquery.db.DBManager;
import com.example.violationquery.model.Vehicle;
import com.example.violationquery.util.Validator;

/** 绑定车辆 / 编辑车辆，校验车牌号、车架号与发动机号 */
public class AddVehicleActivity extends BaseNavActivity {

    private DBManager db;
    private Vehicle editing;
    private EditText etPlate;
    private EditText etVin;
    private EditText etEngine;
    private EditText etBrand;
    private EditText etColor;
    private EditText etOwner;
    private EditText etNote;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_vehicle);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        setTitle(R.string.title_add_vehicle);
        toolbar.setNavigationIcon(android.R.drawable.ic_menu_revert);
        toolbar.setNavigationOnClickListener(v -> finish());

        db = DBManager.get(this);
        editing = (Vehicle) getIntent().getSerializableExtra("vehicle");
        if (editing != null) {
            setTitle(R.string.title_edit_vehicle);
        }

        etPlate = findViewById(R.id.et_plate);
        etVin = findViewById(R.id.et_vin);
        etEngine = findViewById(R.id.et_engine);
        etBrand = findViewById(R.id.et_brand);
        etColor = findViewById(R.id.et_color);
        etOwner = findViewById(R.id.et_owner);
        etNote = findViewById(R.id.et_note);

        if (editing != null) {
            etPlate.setText(editing.getPlate());
            etVin.setText(editing.getVin());
            etEngine.setText(editing.getEngine());
            etBrand.setText(editing.getBrand());
            etColor.setText(editing.getColor());
            etOwner.setText(editing.getOwner());
            etNote.setText(editing.getNote());
        }

        findViewById(R.id.btn_cancel).setOnClickListener(v -> finish());
        findViewById(R.id.btn_save).setOnClickListener(v -> save());
    }

    private void save() {
        String plate = Validator.normalizePlate(etPlate.getText().toString());
        String vin = etVin.getText().toString().trim().toUpperCase();
        String engine = etEngine.getText().toString().trim().toUpperCase();
        String brand = etBrand.getText().toString().trim();
        String color = etColor.getText().toString().trim();
        String owner = etOwner.getText().toString().trim();
        String note = etNote.getText().toString().trim();

        if (!Validator.isPlate(plate)) {
            etPlate.setError("车牌号格式不正确，例如：苏A12345");
            return;
        }
        if (!Validator.isVin(vin)) {
            etVin.setError("车架号应为 17 位字母或数字（不含 I、O、Q）");
            return;
        }
        if (!Validator.isEngine(engine)) {
            etEngine.setError("发动机号应为 6~20 位字母或数字");
            return;
        }
        if (brand.isEmpty()) {
            etBrand.setError("请输入品牌型号");
            return;
        }
        if (owner.isEmpty()) {
            etOwner.setError("请输入车主姓名");
            return;
        }

        String error;
        if (editing == null) {
            error = db.insertVehicle(plate, vin, engine, brand, color, owner, note);
        } else {
            error = db.updateVehicle(editing.getId(), plate, vin, engine,
                    brand, color, owner, note);
        }
        if (error != null) {
            Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            return;
        }
        Toast.makeText(this, editing == null ? "车辆绑定成功：" + plate : "已保存修改",
                Toast.LENGTH_SHORT).show();
        finish();
    }
}
