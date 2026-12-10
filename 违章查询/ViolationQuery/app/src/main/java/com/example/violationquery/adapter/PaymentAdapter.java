package com.example.violationquery.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.example.violationquery.R;
import com.example.violationquery.model.PaymentRecord;
import com.example.violationquery.util.TimeUtil;

import java.util.List;

/** 缴费记录适配器 */
public class PaymentAdapter extends BaseAdapter {

    private final Context context;
    private final List<PaymentRecord> data;

    public PaymentAdapter(Context context, List<PaymentRecord> data) {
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
            convertView = LayoutInflater.from(context).inflate(R.layout.item_payment, parent, false);
            h = new ViewHolder();
            h.plate = convertView.findViewById(R.id.tv_plate);
            h.amount = convertView.findViewById(R.id.tv_amount);
            h.type = convertView.findViewById(R.id.tv_type);
            h.trade = convertView.findViewById(R.id.tv_trade);
            h.time = convertView.findViewById(R.id.tv_time);
            convertView.setTag(h);
        } else {
            h = (ViewHolder) convertView.getTag();
        }
        PaymentRecord p = data.get(position);
        h.plate.setText(p.getPlate());
        h.amount.setText("-" + TimeUtil.money(p.getAmount()) + " 元");
        h.type.setText(p.getViolationType() + "  |  " + p.getMethod() + "  |  " + p.getStatus());
        h.trade.setText("交易流水号：" + p.getTradeNo());
        h.time.setText("支付时间：" + p.getPayTime());
        return convertView;
    }

    private static class ViewHolder {
        TextView plate;
        TextView amount;
        TextView type;
        TextView trade;
        TextView time;
    }
}
