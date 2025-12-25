package com.fastscan.qrcode.ui.setting;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.fastscan.qrcode.databinding.FragmentSettingBinding;
import com.fastscan.qrcode.language.LanguageAdapter;
import com.fastscan.qrcode.language.Language;

public class SettingFragment extends Fragment {

    private FragmentSettingBinding binding;
    private SettingViewModel settingViewModel;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        settingViewModel = new ViewModelProvider(this).get(SettingViewModel.class);
        settingViewModel.setContext(requireContext());

        binding = FragmentSettingBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        // Hiển thị ngôn ngữ hiện tại
        settingViewModel.getText().observe(getViewLifecycleOwner(), text -> binding.textSetting.setText(text));

        // Thiết lập RecyclerView
        // tương tự truyền callback trong js
        // khi click thì gọi hàm settingViewModel.changeLanguage
        LanguageAdapter languageAdapter = new LanguageAdapter(language -> {
            settingViewModel.changeLanguage(language.getCode());
        });

        binding.recyclerLanguages.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerLanguages.setAdapter(languageAdapter);

        // Cập nhật danh sách ngôn ngữ trong adapter
        settingViewModel.getLanguages().observe(getViewLifecycleOwner(), languages -> {
            languageAdapter.setLanguages(languages);
        });

        return root;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
