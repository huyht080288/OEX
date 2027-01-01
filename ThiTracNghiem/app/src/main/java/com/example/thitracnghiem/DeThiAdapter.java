package com.example.thitracnghiem;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.List;

// Đưa danh sách đề thi lên ListView (giống CityAdapter trong bài ListView nâng cao)
public class DeThiAdapter extends BaseAdapter {

    private Context context;
    private int layout;
    private List<DeThi> dsDeThi;

    public DeThiAdapter(Context context, int layout, List<DeThi> dsDeThi) {
        this.context = context;
        this.layout = layout;
        this.dsDeThi = dsDeThi;
    }

    @Override
    public int getCount() {
        return dsDeThi.size();
    }

    @Override
    public Object getItem(int position) {
        return dsDeThi.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        convertView = inflater.inflate(layout, null);

        ImageView imgHinh = convertView.findViewById(R.id.imgHinh);
        TextView txtTenDe = convertView.findViewById(R.id.txtTenDe);
        TextView txtThongTin = convertView.findViewById(R.id.txtThongTin);

        DeThi deThi = dsDeThi.get(position);

        imgHinh.setImageResource(R.drawable.ic_de_thi);
        txtTenDe.setText(deThi.getTenDe());
        txtThongTin.setText(deThi.getThongTin());

        return convertView;
    }
}
