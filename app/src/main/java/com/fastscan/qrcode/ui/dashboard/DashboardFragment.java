package com.fastscan.qrcode.ui.dashboard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;

import com.fastscan.qrcode.databinding.FragmentDashboardBinding;
import com.fastscan.qrcode.qrcode.CustomType;
import com.fastscan.qrcode.ui.dashboard.adapter.QRTypeAdapter;
import com.fastscan.qrcode.R;

public class DashboardFragment extends Fragment implements QRTypeAdapter.OnQRTypeClickListener {
   
   private FragmentDashboardBinding binding;
   private DashboardViewModel viewModel;
   private QRTypeAdapter adapter;

   @Override
   public View onCreateView(@NonNull LayoutInflater inflater,
                           ViewGroup container, Bundle savedInstanceState) {
       binding = FragmentDashboardBinding.inflate(inflater, container, false);
       viewModel = new ViewModelProvider(this).get(DashboardViewModel.class);

       setupRecyclerView();
       
       return binding.getRoot();
   }

   private void setupRecyclerView() {
       adapter = new QRTypeAdapter(this);
       binding.qrTypesRecyclerView.setAdapter(adapter);
       binding.qrTypesRecyclerView.setLayoutManager(new GridLayoutManager(requireContext(), 2));
   }

   @Override
   public void onQRTypeClick(CustomType type) {
       // Navigate to create QR screen with selected type
       Bundle args = new Bundle();
       args.putParcelable("type", type);
       Navigation.findNavController(requireView())
               .navigate(R.id.action_dashboard_to_create_qr, args);
   }

   @Override
   public void onDestroyView() {
       super.onDestroyView();
       binding = null;
   }
}