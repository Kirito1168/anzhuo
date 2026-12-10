package com.example.violationquery.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.example.violationquery.R;
import com.example.violationquery.model.QueryRecord;

import java.util.List;

/** 查询历史适配器 */
public class QueryRecordAdapter extends BaseAdapter {

    private final Context context;
    private final List<QueryRecord> data;

    public QueryRecordAdapter(Context context, List<QueryRecord> data) {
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
            convertView = LayoutInflater.from(context).inflate(R.layout.item_query, parent, false);
            h = new ViewHolder();
            h.keyword = convertView.findViewById(R.id.tv_keyword);
            h.time = convertView.findViewById(R.id.tv_time);
            h.type = convertView.findViewById(R.id.tv_type);
            convertView.setTag(h);
        } else {
            h = (ViewHolder) convertView.getTag();
        }
        QueryRecord r = data.get(position);
        h.keyword.setText(r.getKeyword());
        h.time.setText(r.getQueryTime() + "  |  查到 " + r.getResultCount() + " 条");
        h.type.setText(r.getTypeName() + " 查询");
        return convertView;
    }

    private static class ViewHolder {
        TextView keyword;
        TextView time;
        TextView type;
    }
}
