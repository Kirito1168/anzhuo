package com.example.violationquery.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.example.violationquery.R;
import com.example.violationquery.model.Reminder;

import java.util.List;

/** 提醒消息适配器：按级别显示不同颜色标签，已读消息淡化未读标记 */
public class ReminderAdapter extends BaseAdapter {

    private final Context context;
    private final List<Reminder> data;

    public ReminderAdapter(Context context, List<Reminder> data) {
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
            convertView = LayoutInflater.from(context).inflate(R.layout.item_reminder, parent, false);
            h = new ViewHolder();
            h.title = convertView.findViewById(R.id.tv_title);
            h.level = convertView.findViewById(R.id.tv_level);
            h.content = convertView.findViewById(R.id.tv_content);
            h.date = convertView.findViewById(R.id.tv_date);
            h.unread = convertView.findViewById(R.id.tv_unread);
            convertView.setTag(h);
        } else {
            h = (ViewHolder) convertView.getTag();
        }

        Reminder r = data.get(position);
        h.title.setText(r.getTitle());
        h.level.setText(r.getLevelText());
        h.content.setText(r.getContent());
        h.date.setText("提醒日期：" + r.getRemindDate());
        h.unread.setVisibility(r.isRead() ? View.GONE : View.VISIBLE);
        if (r.getLevel() == Reminder.LEVEL_URGENT) {
            h.level.setBackgroundResource(R.drawable.bg_tag_red);
            h.level.setTextColor(context.getResources().getColor(R.color.errorColor));
        } else if (r.getLevel() == Reminder.LEVEL_IMPORTANT) {
            h.level.setBackgroundResource(R.drawable.bg_tag_orange);
            h.level.setTextColor(context.getResources().getColor(R.color.warningColor));
        } else {
            h.level.setBackgroundResource(R.drawable.bg_tag_blue);
            h.level.setTextColor(context.getResources().getColor(R.color.brandColor));
        }
        return convertView;
    }

    private static class ViewHolder {
        TextView title;
        TextView level;
        TextView content;
        TextView date;
        TextView unread;
    }
}
