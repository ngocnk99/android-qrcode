package com.fastscan.qrcode.ui.notifications;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.fastscan.qrcode.databinding.LayoutHistoryListBinding;
import com.fastscan.qrcode.storage.GlobalVariables;
import com.fastscan.qrcode.R;

public class CreatedHistoryFragment extends Fragment implements HistoryAdapter.OnHistoryItemClickListener {
    private LayoutHistoryListBinding binding;
    private HistoryAdapter adapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = LayoutHistoryListBinding.inflate(inflater, container, false);
        setupRecyclerView();
        return binding.getRoot();
    }

    private void setupRecyclerView() {
        adapter = new HistoryAdapter(true, this);
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerView.setAdapter(adapter);

        // Update data
        adapter.setItems(GlobalVariables.getInstance().getCreatedList());
        updateEmptyView();
    }

    private void updateEmptyView() {
        binding.emptyText.setVisibility(adapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onHistoryItemClick(int position) {
        Bundle args = new Bundle();
        args.putParcelable("qrCode", GlobalVariables.getInstance().getCreatedList().get(position).getQrCode());
        Navigation.findNavController(requireView())
            .navigate(R.id.action_notifications_to_qr_create_result, args);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}