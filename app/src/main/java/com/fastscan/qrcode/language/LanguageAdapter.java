package com.fastscan.qrcode.language;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.fastscan.qrcode.R;
import java.util.ArrayList;
import java.util.List;
import com.fastscan.qrcode.storage.GlobalVariables;
import android.util.Log;

public class LanguageAdapter extends RecyclerView.Adapter<LanguageAdapter.LanguageViewHolder> {

    private final List<Language> languages = new ArrayList<>();
    private final OnLanguageClickListener listener;
    private String selectedLanguageCode;

    public interface OnLanguageClickListener {
        void onLanguageClick(Language language);
    }

    public LanguageAdapter(OnLanguageClickListener listener) {
        this.listener = listener;
        this.selectedLanguageCode = GlobalVariables.getInstance().getLanguage();
    }

    public void setLanguages(List<Language> newLanguages) {
        languages.clear();
        languages.addAll(newLanguages);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public LanguageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_language, parent, false);
        return new LanguageViewHolder(view, listener);
    }

    @Override
    public void onBindViewHolder(@NonNull LanguageViewHolder holder, int position) {
        Language language = languages.get(position);
        holder.bind(language, selectedLanguageCode);
    }

    @Override
    public int getItemCount() {
        return languages.size();
    }

    static class LanguageViewHolder extends RecyclerView.ViewHolder {
        private final TextView languageName;
        private final TextView languageLocal;
        private Language language;

        public LanguageViewHolder(@NonNull View itemView, OnLanguageClickListener listener) {
            super(itemView);
            languageName = itemView.findViewById(R.id.text_language_name);
            languageLocal = itemView.findViewById(R.id.text_language_local);

            itemView.setOnClickListener(v -> {
                if (language != null && listener != null) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        // Cập nhật ngôn ngữ trong GlobalVariables
                        GlobalVariables.getInstance().setLanguage(language.getCode());
                        Log.d("LanguageAdapter", "Language selected: " + language.getCode());

                        // Gọi callback
                        listener.onLanguageClick(language);
                    }
                }
            });
        }

        void bind(Language language, String selectedLanguageCode) {
            this.language = language;
            languageName.setText(language.getName());
            languageLocal.setText(language.getLocalName());

            // Cập nhật trạng thái selected
            boolean isSelected = language.getCode().equals(selectedLanguageCode);
            itemView.setSelected(isSelected);

            if (isSelected) {
                Log.d("LanguageAdapter", "Selected position: " + getAdapterPosition());
            }
        }
    }

    // Phương thức để cập nhật ngôn ngữ được chọn
    public void updateSelectedLanguage(String languageCode) {
        String oldSelectedCode = this.selectedLanguageCode;
        this.selectedLanguageCode = languageCode;

        // Cập nhật UI cho các items bị ảnh hưởng
        for (int i = 0; i < languages.size(); i++) {
            if (languages.get(i).getCode().equals(oldSelectedCode) ||
                    languages.get(i).getCode().equals(languageCode)) {
                notifyItemChanged(i);
            }
        }
    }
}