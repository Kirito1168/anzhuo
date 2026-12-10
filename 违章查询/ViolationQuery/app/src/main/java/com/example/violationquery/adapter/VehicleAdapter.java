package com.example.violationquery.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.TextView;

import com.example.violationquery.R;
import com.example.violationquery.model.Vehicle;

import java.util.List;

/** 车辆列表适配器，三个按钮的操作由 Activity 通过回调处理 */
public class VehicleAdapter extends BaseAdapter {

    public interface OnActionListener {
        void onSetDefault(Vehicle vehicle, int position);
        void onEdit(Vehicle vehicle, int position);
        void onDelete(Vehicle vehicle, int position);
    }

    private final Context context;
    private final List<Vehicle> data;
    private OnActionListener listener;

    public VehicleAdapter(Context context, List<Vehicle> data) {
        this.context = context;
        this.data = data;
    }

    public void setOnActionListener(OnActionListener listener) {
        this.listener = listener;
    }

    @Override
    public int getCount() {
        return data.size();
    }

    @Override
    public Object getItem(int position) {
        return data.get(position);
    }

    @Override
    public long getItemId(int position) {
        return data.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder h;
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_vehicle, parent, false);
            h = new ViewHolder();
            h.plate = convertView.findViewById(R.id.tv_plate);
            h.defaultTag = convertView.findViewById(R.id.tv_default);
            h.info = convertView.findViewById(R.id.tv_info);
            h.setDefault = convertView.findViewById(R.id.btn_set_default);
            h.edit = convertView.findViewById(R.id.btn_edit);
            h.delete = convertView.findViewById(R.id.btn_delete);
            convertView.setTag(h);
        } else {
            h = (ViewHolder) convertView.getTag();
        }

        final Vehicle v = data.get(position);
        h.plate.setText(v.getPlate());
        h.defaultTag.setVisibility(v.isDefaultCar() ? View.VISIBLE : View.GONE);
        h.info.setText(v.getBrand() + "  |  " + v.getColor() + "  |  车主：" + v.getOwner()
                + "\n车架号：" + v.getVin() + "\n发动机号：" + v.getEngine());
        h.setDefault.setText(v.isDefaultCar() ? "默认车辆" : "设为默认");
        h.setDefault.setEnabled(!v.isDefaultCar());

        h.setDefault.setOnClickListener(view -> {
            if (listener != null) {
                listener.onSetDefault(v, position);
            }
        });
        h.edit.setOnClickListener(view -> {
            if (listener != null) {
                listener.onEdit(v, position);
            }
        });
        h.delete.setOnClickListener(view -> {
            if (listener != null) {
                listener.onDelete(v, position);
            }
        });
        return convertView;
    }

    private static class ViewHolder {
        TextView plate;
        TextView defaultTag;
        TextView info;
        Button setDefault;
        Button edit;
        Button delete;
    }
}
