package com.fastscan.qrcode.ui.dashboard.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.fastscan.qrcode.R;
import com.fastscan.qrcode.qrcode.CustomType;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import com.fastscan.qrcode.utils.QRCodeUtils;

public class QRTypeAdapter extends RecyclerView.Adapter<QRTypeAdapter.ViewHolder> {
    private final List<CustomType> types;
    private final OnQRTypeClickListener listener;

    public interface OnQRTypeClickListener {
        void onQRTypeClick(CustomType type);
    }

    public QRTypeAdapter(OnQRTypeClickListener listener) {
        this.listener = listener;
        // Lọc ra các loại QR có thể tạo
        this.types = Arrays.stream(CustomType.values())
                .filter(type -> type != CustomType.BAR_CODE && type != CustomType.OTHER)
                .collect(Collectors.toList());
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_qr_type, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CustomType type = types.get(position);
        holder.bind(type);
    }

    @Override
    public int getItemCount() {
        return types.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ImageView typeIcon;
        private final TextView typeTitle;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            typeIcon = itemView.findViewById(R.id.typeIcon);
            typeTitle = itemView.findViewById(R.id.typeTitle);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    listener.onQRTypeClick(types.get(position));
                }
            });
        }

        void bind(CustomType type) {
            typeIcon.setImageResource(type.getLogoResId());
            typeTitle.setText(QRCodeUtils.getStringResourceForType(type));
        }

    }
}