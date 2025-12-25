package com.fastscan.qrcode.ui.qr;


import android.graphics.Bitmap;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import com.fastscan.qrcode.databinding.FragmentQrResultBinding;
import com.fastscan.qrcode.utils.BrowserUtils;
import com.fastscan.qrcode.utils.QRCodeUtils;
import com.fastscan.qrcode.utils.ClipboardUtils;


import com.fastscan.qrcode.qrcode.QRCodeData;
import com.fastscan.qrcode.qrcode.QRCode;

import com.fastscan.qrcode.qrcode.CustomType;
import com.fastscan.qrcode.R;
import android.util.Log;

import androidx.annotation.Nullable;
import android.widget.TextView;
import android.view.ViewStub;
import android.widget.ImageView;
import android.widget.LinearLayout;
import androidx.navigation.Navigation;
import android.content.Intent;
import com.fastscan.qrcode.utils.QRCodeUtils;

public class QrResultFragment extends Fragment {
    private FragmentQrResultBinding binding;
    private QRCode qrCode;
        private static final String TAG = "HomeFragment.qrcode";


    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate called");
        
        if (getArguments() != null) {
            Log.d(TAG, "Arguments bundle: " + getArguments().toString());
            try {
                QrResultFragmentArgs args = QrResultFragmentArgs.fromBundle(getArguments());
                qrCode = args.getQrCode();
                if (qrCode != null) {
                    Log.d(TAG, "QR Code type: " + qrCode.getCustomType());
                    Log.d(TAG, "QR Code data: " + qrCode.getQrCodeData().toString());
                    Log.d(TAG, "QR Code title: " + qrCode.getTitleView());
                } else {
                    Log.e(TAG, "QR Code is null");
                }
            } catch (Exception e) {
                Log.e(TAG, "Error getting arguments: ", e);
                e.printStackTrace();
            }
        } else {
            Log.e(TAG, "Arguments bundle is null");
        }
    }
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentQrResultBinding.inflate(inflater, container, false);
        setupViews();
        setupClickListeners();
        return binding.getRoot();
    }

    private void setupClickListeners() {
        // Handle back button
        binding.backButton.setOnClickListener(v -> {
            Navigation.findNavController(requireView()).popBackStack();
        });
    
        

        // Handle like buttons
        binding.likeButton.setOnClickListener(v -> {
            // TODO: Handle like action
        });
        
        // sharebutton
        binding.shareButton.setOnClickListener(v -> {
             if (qrCode != null) {
                String shareContent = qrCode.getQrCodeData().toShareString(requireContext());
                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("text/plain");
                shareIntent.putExtra(Intent.EXTRA_TEXT, shareContent);
                startActivity(Intent.createChooser(shareIntent, getString(R.string.share_title)));
            }
        });
    }
    
    private void setupViews() {
        //Inflate layout tương ứng với loại QR
       ViewStub contentStub = binding.contentContainer;
       contentStub.setLayoutResource(getLayoutForType(qrCode.getCustomType()));
       View contentView = contentStub.inflate();
        
        // Cập nhật header icon và title
        ImageView headerIcon = binding.getRoot().findViewById(R.id.headerIcon);
        TextView headerTitle = binding.getRoot().findViewById(R.id.headerTitle);

        // Set lại icon
        if (headerIcon != null) {
            headerIcon.setImageResource(qrCode.getCustomType().getLogoResId());
        }

        // Set lại title
        
        if (headerTitle != null) {
            headerTitle.setText(QRCodeUtils.getStringResourceForType(qrCode.getCustomType()));

        }

        //Setup content theo loại
        setupContentForType(contentView, qrCode);
        
        // Tạo và hiển thị QR code
        setupQRCodeImage();
    }

    private void setupQRCodeImage() {
       int size = (int) TypedValue.applyDimension(
           TypedValue.COMPLEX_UNIT_DIP,
           200, // kích thước 200dp
           requireContext().getResources().getDisplayMetrics()
       );

       String qrContent = qrCode.getQrCodeData().getRawValue();
       if (qrContent != null && !qrContent.isEmpty()) {
           Bitmap qrBitmap = QRCodeUtils.generateQRCode(qrContent, size, size);
           if (qrBitmap != null) {
               binding.qrCodeImage.setImageBitmap(qrBitmap);
               binding.qrCodeImage.setVisibility(View.VISIBLE);
           } else {
               binding.qrCodeImage.setVisibility(View.GONE);
           }
       } else {
           binding.qrCodeImage.setVisibility(View.GONE);
       }
    }

    private void setupContentForType(View contentView, QRCode qrCode) {
        switch (qrCode.getCustomType()) {
            case BAR_CODE:
                setupPhoneView(contentView, qrCode);
                break;
            case PHONE:
                setupBarcodeView(contentView, qrCode);
                break;
            case WEB:
            case YOUTUBE:
            case PAYPAL:
                setupUrlView(contentView, qrCode);
                break;
            case WIFI:
                setupWifiView(contentView, qrCode);
                break;
            case CONTACT:
            case CARD:
                setupContactView(contentView, qrCode);
                break;
            case SMS:
                setupSmsView(contentView, qrCode);
                break;
            case CALENDAR:
                setupCalendarView(contentView, qrCode);
                break;
            default:
                setupOtherView(contentView, qrCode);
                break;
        }
    }

    private int getLayoutForType(CustomType type) {
        switch (type) {
            case WEB:
            case YOUTUBE:
            case PAYPAL:
                return R.layout.view_result_url;
            case PHONE:
                return R.layout.view_result_phone;
            case BAR_CODE:
                return R.layout.view_result_barcode;
            case WIFI:
                return R.layout.view_result_wifi;
            case CONTACT:
            case CARD:
                return R.layout.view_result_contact;
            case SMS:
                return R.layout.view_result_sms;
            case CALENDAR:
                return R.layout.view_result_calendar;

            default:
                return R.layout.view_result_other;
        }
    }



    // view khi quét PHONE
    private void setupPhoneView(View view, QRCode qrCode) {
        TextView barcodeValue = view.findViewById(R.id.barcodeValue);
        String searchValue = qrCode.getTitleView();
        barcodeValue.setText(searchValue);

        LinearLayout copyButton = view.findViewById(R.id.copyButton);

        if (copyButton != null) {
            copyButton.setOnClickListener(v -> {
                if (!searchValue.isEmpty()) {
                ClipboardUtils.copyToClipboard(requireContext(), searchValue);
                }
            });
        }

    
    }
    // view khi quét barcode
    private void setupBarcodeView(View view, QRCode qrCode) {
        TextView barcodeValue = view.findViewById(R.id.barcodeValue);
        String searchValue = qrCode.getTitleView();
        barcodeValue.setText(searchValue);


        // Tìm kiếm LinearLayout searchButton trong view
        LinearLayout searchButton = view.findViewById(R.id.searchButton);
        
        if (searchButton != null) {
            searchButton.setOnClickListener(v -> {
                if (!searchValue.isEmpty()) {
                    BrowserUtils.searchInBrowser(requireContext(), searchValue);
                }
            });
        }

        LinearLayout copyButton = view.findViewById(R.id.copyButton);

        if (copyButton != null) {
            copyButton.setOnClickListener(v -> {
                if (!searchValue.isEmpty()) {
                ClipboardUtils.copyToClipboard(requireContext(), searchValue);
                }
            });
        }

    
    }
    // view khi quét qrcode dạng khác
    private void setupOtherView(View view, QRCode qrCode) {
        TextView barcodeValue = view.findViewById(R.id.barcodeValue);
        String searchValue = qrCode.getTitleView();
        barcodeValue.setText(searchValue);


 

        LinearLayout copyButton = view.findViewById(R.id.copyButton);

        if (copyButton != null) {
            copyButton.setOnClickListener(v -> {
                if (!searchValue.isEmpty()) {
                      ClipboardUtils.copyToClipboard(requireContext(), searchValue);
                }
            });
        }

    
    }


    private void setupContactView(View view, QRCode qrCode) {
        TextView nameText = view.findViewById(R.id.nameText);
        TextView orgText = view.findViewById(R.id.orgText);
        TextView emailText = view.findViewById(R.id.emailText);
        TextView phoneText = view.findViewById(R.id.phoneText);
        TextView addressText = view.findViewById(R.id.addressText);
        TextView birthdayText = view.findViewById(R.id.birthdayText);
        TextView noteText = view.findViewById(R.id.noteText);

        QRCodeData data = qrCode.getQrCodeData();

        // Set texts with labels from strings.xml
        if (data.getName() != null) nameText.setText(getString(R.string.name) + ": " + data.getName());
        if (data.getOrganization() != null) orgText.setText(getString(R.string.organization) + ": " + data.getOrganization());
        if (data.getEmails() != null && !data.getEmails().isEmpty()) {
            emailText.setText(getString(R.string.email) + ": " + data.getEmails().get(0));
        } else {
            emailText.setVisibility(View.GONE);
        }
        if (data.getPhones() != null && !data.getPhones().isEmpty()) {
            phoneText.setText(getString(R.string.phone) + ": " + data.getPhones().get(0));
        } else {
            phoneText.setVisibility(View.GONE);
        }     
        if (data.getAddresses() != null && !data.getAddresses().isEmpty()) {
            addressText.setText(getString(R.string.address) + ": " + data.getAddresses().get(0));
        } else {
            addressText.setVisibility(View.GONE);
        }    
        
        if (data.getBirthday() != null) birthdayText.setText(getString(R.string.birthday) + ": " + data.getBirthday());
        if (data.getNote() != null) noteText.setText(getString(R.string.note) + ": " + data.getNote());

        setupCopyButton(view, data.toShareString(requireContext()));
    }

    private void setupWifiView(View view, QRCode qrCode) {
        TextView ssidText = view.findViewById(R.id.ssidText);
        TextView passwordText = view.findViewById(R.id.passwordText);
        TextView encryptionText = view.findViewById(R.id.encryptionText);

        QRCodeData data = qrCode.getQrCodeData();

        ssidText.setText(getString(R.string.wifi_name) + ": " + data.getSsid());
        if (data.getPassword() != null) {
            passwordText.setText(getString(R.string.wifi_password) + ": " + data.getPassword());
        }
        encryptionText.setText(getString(R.string.wifi_encryption) + ": " + data.getEncryptionTypeString(data.getEncryptionType()));

        setupCopyButton(view, data.toShareString(requireContext()));
    }

    private void setupSmsView(View view, QRCode qrCode) {
        TextView phoneText = view.findViewById(R.id.phoneText);
        TextView messageText = view.findViewById(R.id.messageText);

        QRCodeData data = qrCode.getQrCodeData();

        phoneText.setText(getString(R.string.sms_number) + ": " + data.getPhoneNumber());
        if (data.getMessage() != null) {
            messageText.setText(getString(R.string.sms_message) + ": " + data.getMessage());
        }

        setupCopyButton(view, data.toShareString(requireContext()));
    }

    private void setupCalendarView(View view, QRCode qrCode) {
        TextView summaryText = view.findViewById(R.id.summaryText);
        TextView descriptionText = view.findViewById(R.id.descriptionText);
        TextView locationText = view.findViewById(R.id.locationText);
        TextView startDateText = view.findViewById(R.id.startDateText);
        TextView endDateText = view.findViewById(R.id.endDateText);

        QRCodeData data = qrCode.getQrCodeData();

        if (data.getSummary() != null) summaryText.setText(getString(R.string.calendar_summary) + ": " + data.getSummary());
        if (data.getDescription() != null) descriptionText.setText(getString(R.string.calendar_description) + ": " + data.getDescription());
        if (data.getLocation() != null) locationText.setText(getString(R.string.calendar_location) + ": " + data.getLocation());
        if (data.getStartDate() != null) startDateText.setText(getString(R.string.calendar_start) + ": " + data.getStartDate());
        if (data.getEndDate() != null) endDateText.setText(getString(R.string.calendar_end) + ": " + data.getEndDate());

        setupCopyButton(view, data.toShareString(requireContext()));
    }

    private void setupUrlView(View view, QRCode qrCode) {
        TextView barcodeValue = view.findViewById(R.id.barcodeValue);
  
        QRCodeData data = qrCode.getQrCodeData();
        String searchValue = qrCode.getTitleView();
        barcodeValue.setText(searchValue);
      

        setupCopyButton(view, data.getUrl());
    }

    // Helper method for copy button setup
    private void setupCopyButton(View view, String textToCopy) {
        LinearLayout copyButton = view.findViewById(R.id.copyButton);
        if (copyButton != null) {
            copyButton.setOnClickListener(v -> {
                if (!textToCopy.isEmpty()) {
                    ClipboardUtils.copyToClipboard(requireContext(), textToCopy);
                }
            });
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
    
}