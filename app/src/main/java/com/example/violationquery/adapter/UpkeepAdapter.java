package com.example.violationquery.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.example.violationquery.R;
import com.example.violationquery.model.UpkeepRecord;
import com.example.violationquery.util.TimeUtil;

import java.util.List;

/** 用车记录列表适配器 */
public class UpkeepAdapter extends BaseAdapter {

    private final Context context;
    private final List<UpkeepRecord> data;

    public UpkeepAdapter(Context context, List<UpkeepRecord> data) {
        this.context = context;
        this.data = data;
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
        View view = convertView != null ? convertView
                : LayoutInflater.from(context).inflate(R.layout.item_upkeep, parent, false);
        UpkeepRecord item = data.get(position);

        TextView tvType = view.findViewById(R.id.tv_type);
        TextView tvPlate = view.findViewById(R.id.tv_plate);
        TextView tvRemark = view.findViewById(R.id.tv_remark);
        TextView tvAmount = view.findViewById(R.id.tv_amount);
        TextView tvDate = view.findViewById(R.id.tv_date);

        tvType.setText(item.getType());
        tvPlate.setText(item.getPlate() + "  ·  " + item.getMileage() + " km");
        String remark = item.getRemark();
        if (remark == null || remark.trim().isEmpty()) {
            tvRemark.setText(R.string.hint_note);
        } else {
            tvRemark.setText(remark);
        }
        tvAmount.setText(TimeUtil.money(item.getAmount()));
        tvDate.setText(item.getRecordDate());

        return view;
    }
}
