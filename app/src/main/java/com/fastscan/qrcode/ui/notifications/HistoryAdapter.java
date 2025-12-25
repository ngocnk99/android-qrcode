package com.fastscan.qrcode.ui.notifications;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.fastscan.qrcode.R;
import com.fastscan.qrcode.qrcode.QRCode;
import com.fastscan.qrcode.storage.CreatedQRCodeResult;
import com.fastscan.qrcode.storage.ScannedQRCodeResult;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {
   private final boolean isCreated;
   private final OnHistoryItemClickListener listener;
   private List<?> items = new ArrayList<>(); // Can be List<CreatedQRCodeResult> or List<ScannedQRCodeResult>
   private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

   public interface OnHistoryItemClickListener {
       void onHistoryItemClick(int position);
   }

   public HistoryAdapter(boolean isCreated, OnHistoryItemClickListener listener) {
       this.isCreated = isCreated;
       this.listener = listener;
   }

   public void setItems(List<?> items) {
       this.items = items;
       notifyDataSetChanged();
   }

   @NonNull
   @Override
   public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
       View view = LayoutInflater.from(parent.getContext())
               .inflate(R.layout.item_history, parent, false);
       return new ViewHolder(view);
   }

   @Override
   public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
       if (isCreated) {
           CreatedQRCodeResult item = (CreatedQRCodeResult) items.get(position);
           holder.bind(item);
       } else {
           ScannedQRCodeResult item = (ScannedQRCodeResult) items.get(position);
           holder.bind(item);
       }
   }

   @Override
   public int getItemCount() {
       return items.size();
   }

   class ViewHolder extends RecyclerView.ViewHolder {
       private final ImageView typeIcon;
       private final TextView titleView;
       private final TextView typeText;
       private final TextView timeText;

       ViewHolder(View itemView) {
           super(itemView);
           typeIcon = itemView.findViewById(R.id.typeIcon);
           titleView = itemView.findViewById(R.id.titleView);
           typeText = itemView.findViewById(R.id.typeText);
           timeText = itemView.findViewById(R.id.timeText);

           itemView.setOnClickListener(v -> {
               int position = getAdapterPosition();
               if (position != RecyclerView.NO_POSITION) {
                   listener.onHistoryItemClick(position);
               }
           });
       }

       void bind(CreatedQRCodeResult item) {
           bindQRCode(item.getQrCode(), item.getScanTime());
       }

       void bind(ScannedQRCodeResult item) {
           bindQRCode(item.getQrCode(), item.getScanTime());
       }

       private void bindQRCode(QRCode qrCode, long time) {
           typeIcon.setImageResource(qrCode.getCustomType().getLogoResId());
           titleView.setText(qrCode.getTitleView());
           // Lấy tên của CustomType
           typeText.setText(qrCode.getCustomType().name());
           timeText.setText(dateFormat.format(new Date(time)));
       }
   }
}