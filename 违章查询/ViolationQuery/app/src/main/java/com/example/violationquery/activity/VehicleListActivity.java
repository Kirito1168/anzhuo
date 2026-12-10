package com.example.violationquery.activity;

import android.content.Intent;
import android.graphics.PorterDuff;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;

import com.example.violationquery.R;
import com.example.violationquery.adapter.VehicleAdapter;
import com.example.violationquery.db.DBManager;
import com.example.violationquery.model.Vehicle;

import java.util.List;

/** 多车辆管理：绑定、编辑、删除、设置默认车辆 */
public class VehicleListActivity extends BaseNavActivity {

    private DBManager db;
    private ListView listView;
    private VehicleAdapter adapter;
    private List<Vehicle> vehicles;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vehicle_list);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        setTitle(R.string.title_vehicle_list);

        db = DBManager.get(this);
        listView = findViewById(R.id.lv_vehicle);
        setupBottomNav(1);
        refresh();

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(this, VehicleDetailActivity.class);
            intent.putExtra("vehicle", vehicles.get(position));
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        vehicles = db.queryVehicles();
        adapter = new VehicleAdapter(this, vehicles);
        adapter.setOnActionListener(new VehicleAdapter.OnActionListener() {
            @Override
            public void onSetDefault(Vehicle vehicle, int position) {
                db.setDefaultVehicle(vehicle.getId());
                Toast.makeText(VehicleListActivity.this, "已设为默认车辆：" + vehicle.getPlate(),
                        Toast.LENGTH_SHORT).show();
                refresh();
            }

            @Override
            public void onEdit(Vehicle vehicle, int position) {
                Intent intent = new Intent(VehicleListActivity.this, AddVehicleActivity.class);
                intent.putExtra("vehicle", vehicle);
                startActivity(intent);
            }

            @Override
            public void onDelete(Vehicle vehicle, int position) {
                new AlertDialog.Builder(VehicleListActivity.this)
                        .setTitle("删除车辆")
                        .setMessage(R.string.delete_confirm)
                        .setNegativeButton(R.string.cancel, null)
                        .setPositiveButton(R.string.ok, (dialog, which) -> {
                            db.deleteVehicle(vehicle.getId());
                            Toast.makeText(VehicleListActivity.this, "已删除 " + vehicle.getPlate(),
                                    Toast.LENGTH_SHORT).show();
                            refresh();
                        }).show();
            }
        });
        listView.setAdapter(adapter);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_vehicle_list, menu);
        MenuItem add = menu.findItem(R.id.action_add_vehicle);
        if (add != null && add.getIcon() != null) {
            add.getIcon().setColorFilter(getResources().getColor(R.color.brandColor),
                    PorterDuff.Mode.SRC_IN);
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_add_vehicle) {
            startActivity(new Intent(this, AddVehicleActivity.class));
            return true;
        }
        if (item.getItemId() == R.id.action_payment_record) {
            startActivity(new Intent(this, PaymentRecordActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
