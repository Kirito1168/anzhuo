package com.example.violationquery.activity;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.violationquery.R;
import com.example.violationquery.adapter.UpkeepAdapter;
import com.example.violationquery.db.DBManager;
import com.example.violationquery.model.UpkeepRecord;
import com.example.violationquery.model.Vehicle;
import com.example.violationquery.util.TimeUtil;

import java.util.ArrayList;
import java.util.List;

/** 加油保养：按车辆筛选的用车记录、花费汇总与记账入口 */
public class UpkeepActivity extends AppCompatActivity {

    private DBManager db;
    private TextView tvTotal;
    private TextView tvCount;
    private ListView listView;
    private Spinner spVehicle;
    private UpkeepAdapter adapter;
    private final List<UpkeepRecord> data = new ArrayList<>();

    private List<Vehicle> vehicles;
    private int[] vehicleIds;
    private int selectedVehicleId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_upkeep);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        setTitle(R.string.upkeep_title);
        toolbar.setNavigationIcon(android.R.drawable.ic_menu_revert);
        toolbar.setNavigationOnClickListener(v -> finish());

        db = DBManager.get(this);
        tvTotal = findViewById(R.id.tv_total);
        tvCount = findViewById(R.id.tv_count);
        listView = findViewById(R.id.lv_upkeep);
        spVehicle = findViewById(R.id.sp_vehicle);

        adapter = new UpkeepAdapter(this, data);
        listView.setAdapter(adapter);
        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            confirmDelete(data.get(position));
            return true;
        });

        setupVehicleFilter();
        findViewById(R.id.btn_add).setOnClickListener(v -> showAddDialog());
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void setupVehicleFilter() {
        vehicles = db.queryVehicles();
        List<String> labels = new ArrayList<>();
        vehicleIds = new int[vehicles.size() + 1];
        vehicleIds[0] = 0;
        labels.add(getString(R.string.upkeep_all_vehicle));
        for (int i = 0; i < vehicles.size(); i++) {
            vehicleIds[i + 1] = vehicles.get(i).getId();
            labels.add(vehicles.get(i).getPlate());
        }
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, labels);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spVehicle.setAdapter(spinnerAdapter);
        spVehicle.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view,
                                       int position, long id) {
                selectedVehicleId = vehicleIds[position];
                refresh();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
                // 保持当前选择
            }
        });
    }

    private void refresh() {
        data.clear();
        data.addAll(db.queryUpkeep(selectedVehicleId));
        adapter.notifyDataSetChanged();

        tvTotal.setText(TimeUtil.money(db.upkeepTotal(selectedVehicleId)));
        tvCount.setText(getString(R.string.upkeep_count, data.size()));
    }

    private void showAddDialog() {
        if (vehicles.isEmpty()) {
            Toast.makeText(this, R.string.empty_vehicle, Toast.LENGTH_SHORT).show();
            return;
        }
        View form = LayoutInflater.from(this).inflate(R.layout.dialog_upkeep, null, false);
        EditText etAmount = form.findViewById(R.id.et_amount);
        EditText etMileage = form.findViewById(R.id.et_mileage);
        EditText etDate = form.findViewById(R.id.et_date);
        EditText etRemark = form.findViewById(R.id.et_remark);
        RadioGroup rgType = form.findViewById(R.id.rg_type);
        etDate.setText(TimeUtil.today());

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.upkeep_add)
                .setView(form)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.upkeep_save, (d, w) -> { /* 由 onShow 覆盖 */ })
                .create();
        // 点保存时不自动关闭，校验通过才收起
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    if (saveRecord(rgType, etAmount, etMileage, etDate, etRemark)) {
                        dialog.dismiss();
                    }
                }));
        dialog.show();
    }

    /** 返回 true 表示已保存成功 */
    private boolean saveRecord(RadioGroup rgType, EditText etAmount, EditText etMileage,
                               EditText etDate, EditText etRemark) {
        String amountText = etAmount.getText().toString().trim();
        String mileageText = etMileage.getText().toString().trim();
        String date = etDate.getText().toString().trim();
        String remark = etRemark.getText().toString().trim();

        if (TextUtils.isEmpty(amountText)) {
            toast(getString(R.string.upkeep_err_amount));
            return false;
        }
        if (TextUtils.isEmpty(mileageText)) {
            toast(getString(R.string.upkeep_err_mileage));
            return false;
        }
        if (TextUtils.isEmpty(date)) {
            date = TimeUtil.today();
        }

        double amount;
        try {
            amount = Double.parseDouble(amountText);
        } catch (NumberFormatException e) {
            toast(getString(R.string.upkeep_err_amount));
            return false;
        }
        if (amount <= 0) {
            toast(getString(R.string.upkeep_err_amount));
            return false;
        }

        int mileage;
        try {
            mileage = Integer.parseInt(mileageText);
        } catch (NumberFormatException e) {
            toast(getString(R.string.upkeep_err_mileage));
            return false;
        }

        String type = UpkeepRecord.TYPE_FUEL;
        int checked = rgType.getCheckedRadioButtonId();
        if (checked == R.id.rb_maintain) {
            type = UpkeepRecord.TYPE_MAINTAIN;
        } else if (checked == R.id.rb_repair) {
            type = UpkeepRecord.TYPE_REPAIR;
        }

        // 记到当前筛选的车辆；筛选为「全部」时记到默认车辆
        Vehicle target = selectedVehicleId > 0
                ? db.getVehicle(selectedVehicleId) : db.getDefaultVehicle();
        if (target == null) {
            toast(getString(R.string.empty_vehicle));
            return false;
        }

        db.addUpkeep(target.getId(), target.getPlate(), type, amount, mileage, date, remark);
        toast(getString(R.string.upkeep_saved));
        refresh();
        return true;
    }

    private void confirmDelete(UpkeepRecord record) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.upkeep_delete_confirm)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.ok, (d, w) -> {
                    db.deleteUpkeep(record.getId());
                    refresh();
                })
                .show();
    }

    private void toast(String text) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }
}
