package com.example.violationquery.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.example.violationquery.R;
import com.example.violationquery.model.Violation;
import com.example.violationquery.util.TimeUtil;

import java.util.List;

/** 违章记录列表适配器 */
public class ViolationAdapter extends BaseAdapter {

    private final Context context;
    private final List<Violation> data;

    public ViolationAdapter(Context context, List<Violation> data) {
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
        ViewHolder h;
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_violation, parent, false);
            h = new ViewHolder();
            h.type = convertView.findViewById(R.id.tv_type);
            h.status = convertView.findViewById(R.id.tv_status);
            h.location = convertView.findViewById(R.id.tv_location);
            h.time = convertView.findViewById(R.id.tv_time);
            h.fine = convertView.findViewById(R.id.tv_fine);
            h.points = convertView.findViewById(R.id.tv_points);
            h.deadline = convertView.findViewById(R.id.tv_deadline);
            convertView.setTag(h);
        } else {
            h = (ViewHolder) convertView.getTag();
        }

        Violation v = data.get(position);
        h.type.setText(v.getType());
        h.status.setText(v.getStatusText());
        h.location.setText(v.getLocation());
        h.time.setText("违章时间：" + v.getTime());
        h.fine.setText("罚款 " + TimeUtil.money(v.getFine()) + " 元");
        h.points.setText("扣分 " + v.getPoints());
        h.deadline.setText(TimeUtil.deadlineText(v.getDeadline()));

        if (v.isPaid()) {
            h.status.setBackgroundResource(R.drawable.bg_tag_green);
            h.status.setTextColor(context.getResources().getColor(R.color.successColor));
        } else if (v.isHandled()) {
            h.status.setBackgroundResource(R.drawable.bg_tag_orange);
            h.status.setTextColor(context.getResources().getColor(R.color.warningColor));
        } else {
            h.status.setBackgroundResource(R.drawable.bg_tag_red);
            h.status.setTextColor(context.getResources().getColor(R.color.errorColor));
        }
        return convertView;
    }

    private static class ViewHolder {
        TextView type;
        TextView status;
        TextView location;
        TextView time;
        TextView fine;
        TextView points;
        TextView deadline;
    }
}
