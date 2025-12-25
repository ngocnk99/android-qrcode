package com.fastscan.qrcode.ui.qr;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.fastscan.qrcode.R;
import com.fastscan.qrcode.databinding.FragmentQrResultCreateBinding;
import com.fastscan.qrcode.qrcode.QRCode;
import com.fastscan.qrcode.utils.QRCodeUtils;

import java.io.ByteArrayOutputStream;

public class QRCreateResultFragment extends Fragment {
    private FragmentQrResultCreateBinding binding;
    private QRCode qrCode;
    private Bitmap qrBitmap;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentQrResultCreateBinding.inflate(inflater, container, false);

        if (getArguments() != null) {
            qrCode = getArguments().getParcelable("qrCode");
            setupViews();
        }

        return binding.getRoot();
    }

    private void setupViews() {
        // Setup header
        binding.backButton.setOnClickListener(v -> 
            Navigation.findNavController(requireView()).popBackStack()
        );

        // Setup type info
        binding.typeIcon.setImageResource(qrCode.getCustomType().getLogoResId());
        binding.type.setText(QRCodeUtils.getStringResourceForType(qrCode.getCustomType()));


        binding.typeTitle.setText(qrCode.getTitleView());

        // Generate and display QR code
        int size = (int) getResources().getDimension(R.dimen.qr_code_size);
        qrBitmap = QRCodeUtils.generateQRCode(qrCode.getQrCodeData().getRawValue(), size, size);
        if (qrBitmap != null) {
            binding.qrCodeImage.setImageBitmap(qrBitmap);
        }

        // Setup action buttons
        binding.saveButton.setOnClickListener(v -> saveQRCode());
        binding.shareButton.setOnClickListener(v -> shareQRCode());
    }

    private void saveQRCode() {
        if (qrBitmap == null) return;

        String title = qrCode.getTitleView();
        String description = "QR Code - " + title;

        try {
            String savedImageURL = MediaStore.Images.Media.insertImage(
                requireContext().getContentResolver(),
                qrBitmap,
                title,
                description
            );

            if (savedImageURL != null) {
                Toast.makeText(requireContext(), R.string.qr_saved, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(requireContext(), R.string.save_failed, Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(requireContext(), R.string.save_failed, Toast.LENGTH_SHORT).show();
        }
    }

    private void shareQRCode() {
        if (qrBitmap == null) return;

        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            qrBitmap.compress(Bitmap.CompressFormat.PNG, 100, bytes);
            String path = MediaStore.Images.Media.insertImage(
                requireContext().getContentResolver(), 
                qrBitmap,
                "QR Code",
                null
            );
            Uri imageUri = Uri.parse(path);

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("image/png");
            shareIntent.putExtra(Intent.EXTRA_STREAM, imageUri);
            startActivity(Intent.createChooser(shareIntent, getString(R.string.share_qr)));
        } catch (Exception e) {
            Toast.makeText(requireContext(), R.string.share_failed, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}