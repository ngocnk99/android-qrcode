package com.fastscan.qrcode.ui.qr;


import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewStub;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.fastscan.qrcode.R;
import com.fastscan.qrcode.databinding.FragmentCreateQrBinding;
import com.fastscan.qrcode.qrcode.CustomType;
import com.fastscan.qrcode.qrcode.QRCode;
import com.fastscan.qrcode.qrcode.QRCodeData;
import com.google.android.material.textfield.TextInputEditText;
import android.widget.ImageView;
import android.widget.TextView;
import com.fastscan.qrcode.utils.QRCodeUtils;
import android.util.Log;
import com.fastscan.qrcode.storage.GlobalVariables;
import com.google.mlkit.vision.barcode.common.Barcode;
import android.widget.RadioGroup;
import android.widget.Spinner;
import java.util.Collections;
import com.google.android.material.textfield.TextInputLayout;

public class CreateQRFragment extends Fragment {
    private FragmentCreateQrBinding binding;
    private CustomType type;
    private View typeSpecificView;
    private static final String TAG = "HomeFragment.qrcode";

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentCreateQrBinding.inflate(inflater, container, false);

        // Get QR type from arguments
        if (getArguments() != null) {
            type = getArguments().getParcelable("type");
            setupViews();
        }

        return binding.getRoot();
    }

    private void setupViews() {
        // Setup header
        binding.backButton.setOnClickListener(v -> 
            Navigation.findNavController(requireView()).popBackStack()
        );

        // Inflate type-specific layout
        ViewStub inputContainer = binding.inputContainer;
        inputContainer.setLayoutResource(getLayoutForType(type));
        typeSpecificView = inputContainer.inflate();


        RadioGroup securityTypeGroup = typeSpecificView.findViewById(R.id.securityTypeGroup);
        TextInputLayout passwordLayout = typeSpecificView.findViewById(R.id.passwordLayout);

        if(securityTypeGroup!=null){
            securityTypeGroup.setOnCheckedChangeListener((group, checkedId) -> {
                if (checkedId == R.id.noneRadio) {
                    passwordLayout.setVisibility(View.GONE);
                } else {
                    passwordLayout.setVisibility(View.VISIBLE);
                }
            });
        }

        // Setup create button
        binding.createButton.setOnClickListener(v -> {
            QRCode qrCode = createQRCode();
            if (qrCode != null) {
                navigateToResult(qrCode);
            }
        });

        ImageView headerIcon = binding.getRoot().findViewById(R.id.headerIcon);
        TextView headerTitle = binding.getRoot().findViewById(R.id.headerTitle);
        if (headerIcon != null) {
            headerIcon.setImageResource(type.getLogoResId());
        }
           if (headerTitle != null) {
            headerTitle.setText(QRCodeUtils.getStringResourceForType(type));

        }

    }
    private int getLayoutForType(CustomType type) {
        switch (type) {
            case NOTE:
                return R.layout.layout_create_note;
            case FACEBOOK:
                return R.layout.layout_create_facebook;
            case WHATSAPP:
                return R.layout.layout_create_whatsapp;
            case INSTAGRAM:
                return R.layout.layout_create_instagram;
            case VIBER:
                return R.layout.layout_create_viber;
            case TWITTER:
                return R.layout.layout_create_twitter;
            case SPOTIFY:
                return R.layout.layout_create_spotify;
            case WEB:
                return R.layout.layout_create_web;
            case YOUTUBE:
                return R.layout.layout_create_youtube;
            case PAYPAL:
                return R.layout.layout_create_paypal;
            case WIFI:
                return R.layout.layout_create_wifi;
            case CONTACT:
                return R.layout.layout_create_contact;
            case CARD:
                return R.layout.layout_create_card;
            case PHONE:
                return R.layout.layout_create_phone;
            case SMS:
                return R.layout.layout_create_sms;
            case CALENDAR:
                return R.layout.layout_create_calendar;
            default:
                return R.layout.layout_create_note;
        }
    }
    private QRCode createQRCode() {
        QRCodeData data = new QRCodeData();
        boolean isValid = false;

        switch (type) {
            case NOTE:
                isValid = createNoteQR(data);
                break;
            case FACEBOOK:
                isValid = createFacebookQR(data);
                break;
            case WHATSAPP:
                isValid = createWhatsAppQR(data);
                break;
            case INSTAGRAM:
                isValid = createInstagramQR(data);
                break;
            case VIBER:
                isValid = createViberQR(data);
                break;
            case TWITTER:
                isValid = createTwitterQR(data);
                break;
            case SPOTIFY:
                isValid = createSpotifyQR(data);
                break;
            case WEB:
                isValid = createWebQR(data);
                break;
            case YOUTUBE:
                isValid = createYoutubeQR(data);
                break;
            case PAYPAL:
                isValid = createPaypalQR(data);
                break;
            case WIFI:
                isValid = createWifiQR(data);
                break;
            case CONTACT:
                isValid = createContactQR(data);
                break;
            case CARD:
                isValid = createCardQR(data);
                break;
            case PHONE:
                isValid = createPhoneQR(data);
                break;
            case SMS:
                isValid = createSmsQR(data);
                break;
            case CALENDAR:
                isValid = createCalendarQR(data);
                break;
            default:
                isValid = createNoteQR(data);
                break;
        }

        if (!isValid) {
            Toast.makeText(requireContext(), R.string.invalid_input, Toast.LENGTH_SHORT).show();
            return null;
        }
        
        QRCode qrCode = new QRCode(type, data.getValueType(), generateTitleView(data), data);
        GlobalVariables.getInstance().addCreatedQRCode(qrCode);
        return qrCode;
    }
    // Các hàm create cụ thể cho từng loại
    private boolean createNoteQR(QRCodeData data) {
        TextInputEditText noteInput = typeSpecificView.findViewById(R.id.noteInput);
        String note = noteInput.getText().toString().trim();
        
        if (note.isEmpty()) return false;
        
        data.setRawValue(note);
        data.setValueType(Barcode.TYPE_TEXT);
        return true;
    }
    private boolean createFacebookQR(QRCodeData data) {
        RadioGroup inputType = typeSpecificView.findViewById(R.id.inputTypeGroup);
        TextInputEditText inputField = typeSpecificView.findViewById(R.id.inputField);
        String input = inputField.getText().toString().trim();
        
        if (input.isEmpty()) return false;

        String fbUrl;
        if (inputType.getCheckedRadioButtonId() == R.id.idRadio) {
            fbUrl = "fb://profile/" + input;
        } else {
            if (input.contains("facebook.com/")) {
                fbUrl = input;
            } else {
                fbUrl = "fb://profile/" + input;
            }
        }
        
        data.setRawValue(fbUrl);
        data.setValueType(Barcode.TYPE_TEXT);
        return true;
    }

    private boolean createWhatsAppQR(QRCodeData data) {
        TextInputEditText phoneInput = typeSpecificView.findViewById(R.id.phoneInput);
        String phone = phoneInput.getText().toString().trim();
        
        if (phone.isEmpty()) return false;
        
        // Format: whatsapp://send?phone=+10963735967
        String whatsappUrl = "whatsapp://send?phone=" + phone;
        data.setRawValue(whatsappUrl);
        data.setValueType(Barcode.TYPE_TEXT);
        return true;
    }

    private boolean createInstagramQR(QRCodeData data) {
        RadioGroup inputType = typeSpecificView.findViewById(R.id.inputTypeGroup);
        TextInputEditText inputField = typeSpecificView.findViewById(R.id.inputField);
        String input = inputField.getText().toString().trim();
        
        if (input.isEmpty()) return false;

        String instaUrl;
        if (inputType.getCheckedRadioButtonId() == R.id.usernameRadio) {
            instaUrl = "instagram://user?username=" + input;
        } else {
            if (input.contains("instagram.com/")) {
                String username = input.substring(input.lastIndexOf("/") + 1);
                instaUrl = "instagram://user?username=" + username;
            } else {
                instaUrl = "instagram://user?username=" + input;
            }
        }
        
        data.setRawValue(instaUrl);
        data.setValueType(Barcode.TYPE_TEXT);
        return true;
    }

    private boolean createViberQR(QRCodeData data) {
        TextInputEditText phoneInput = typeSpecificView.findViewById(R.id.phoneInput);
        String phone = phoneInput.getText().toString().trim();
        
        if (phone.isEmpty()) return false;
        
        // Format: viber://add?number=+10963735967
        String viberUrl = "viber://add?number=" + phone;
        data.setRawValue(viberUrl);
        data.setValueType(Barcode.TYPE_TEXT);
        return true;
    }

    private boolean createTwitterQR(QRCodeData data) {
        RadioGroup inputType = typeSpecificView.findViewById(R.id.inputTypeGroup);
        TextInputEditText inputField = typeSpecificView.findViewById(R.id.inputField);
        String input = inputField.getText().toString().trim();
        
        if (input.isEmpty()) return false;

        String twitterUrl;
        if (inputType.getCheckedRadioButtonId() == R.id.usernameRadio) {
            twitterUrl = "twitter://user?screen_name=" + input;
        } else {
            if (input.contains("twitter.com/")) {
                String username = input.substring(input.lastIndexOf("/") + 1);
                twitterUrl = "twitter://user?screen_name=" + username;
            } else {
                twitterUrl = "twitter://user?screen_name=" + input;
            }
        }
        
        data.setRawValue(twitterUrl);
        data.setValueType(Barcode.TYPE_TEXT);
        return true;
    }

    private boolean createSpotifyQR(QRCodeData data) {
        TextInputEditText searchInput = typeSpecificView.findViewById(R.id.searchInput);
        String search = searchInput.getText().toString().trim();
        
        if (search.isEmpty()) return false;
        
        // Format: spotify:search:artist;song
        String spotifyUrl = "spotify:search:" + search;
        data.setRawValue(spotifyUrl);
        data.setValueType(Barcode.TYPE_TEXT);
        return true;
    }

    private boolean createWebQR(QRCodeData data) {
        TextInputEditText urlInput = typeSpecificView.findViewById(R.id.urlInput);
        String url = urlInput.getText().toString().trim();
        
        if (url.isEmpty()) return false;
        
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "https://" + url;
        }
        
        data.setRawValue(url);
        data.setValueType(Barcode.TYPE_URL);
        data.setUrl(url);
        return true;
    }

    private boolean createYoutubeQR(QRCodeData data) {
        Spinner typeSpinner = typeSpecificView.findViewById(R.id.youtubeTypeSpinner);
        TextInputEditText youtubeInput = typeSpecificView.findViewById(R.id.youtubeInput);
        String input = youtubeInput.getText().toString().trim();
        
        if (input.isEmpty()) return false;

        String youtubeUrl;
        int selectedType = typeSpinner.getSelectedItemPosition();
        
        switch (selectedType) {
            case 0: // URL
                if (!input.contains("youtube.com/")) {
                    input = "https://www.youtube.com/watch?v=" + input;
                }
                youtubeUrl = input;
                break;
            case 1: // Video ID
                youtubeUrl = "https://www.youtube.com/watch?v=" + input;
                break;
            case 2: // Channel ID
                youtubeUrl = "https://www.youtube.com/channel/" + input;
                break;
            default:
                return false;
        }
        
        data.setRawValue(youtubeUrl);
        data.setValueType(Barcode.TYPE_URL);
        data.setUrl(youtubeUrl);
        return true;
    }

    // Tiếp tục với các hàm còn lại...
    private boolean createPaypalQR(QRCodeData data) {
        RadioGroup paypalTypeGroup = typeSpecificView.findViewById(R.id.paypalTypeGroup);
        TextInputEditText paypalInput = typeSpecificView.findViewById(R.id.paypalInput);
        String input = paypalInput.getText().toString().trim();
        
        if (input.isEmpty()) return false;

        String paypalUrl;
        if (paypalTypeGroup.getCheckedRadioButtonId() == R.id.meRadio) {
            paypalUrl = "https://www.paypal.me/" + input;
        } else {
            paypalUrl = "https://www.paypal.com/paypalme/" + input;
        }
        
        data.setRawValue(paypalUrl);
        data.setValueType(Barcode.TYPE_URL);
        data.setUrl(paypalUrl);
        return true;
    }

    private boolean createWifiQR(QRCodeData data) {
        TextInputEditText ssidInput = typeSpecificView.findViewById(R.id.ssidInput);
        TextInputEditText passwordInput = typeSpecificView.findViewById(R.id.passwordInput);
        RadioGroup securityTypeGroup = typeSpecificView.findViewById(R.id.securityTypeGroup);
        
        String ssid = ssidInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();
        
        if (ssid.isEmpty()) return false;

        // Xác định loại bảo mật từ RadioGroup
        int selectedId = securityTypeGroup.getCheckedRadioButtonId();
        String securityType;
        int encryptionType;
        boolean needPassword = false;

        if (selectedId == R.id.wepRadio) {
            securityType = "WEP";
            encryptionType = 1; // WEP
            needPassword = true;
        } else if (selectedId == R.id.wpaRadio) {
            securityType = "WPA";
            encryptionType = 2; // WPA
            needPassword = true;
        } else {
            securityType = "nopass";
            encryptionType = 0; // None
        }

        // Kiểm tra mật khẩu nếu cần
        if (needPassword && password.isEmpty()) {
            return false;
        }

        // Format: WIFI:S:<SSID>;T:<WPA|WEP|>;P:<password>;;
        StringBuilder wifiString = new StringBuilder();
        wifiString.append("WIFI:S:").append(ssid).append(";");
        wifiString.append("T:").append(securityType).append(";");
        
        if (needPassword) {
            wifiString.append("P:").append(password).append(";");
        }
        wifiString.append(";");
        
        data.setRawValue(wifiString.toString());
        data.setValueType(Barcode.TYPE_WIFI);
        data.setSsid(ssid);
        data.setPassword(password);
        data.setEncryptionType(encryptionType);
        
        return true;
    }

    private boolean createCardQR(QRCodeData data) {
        TextInputEditText nameInput = typeSpecificView.findViewById(R.id.nameInput);
        TextInputEditText organizationInput = typeSpecificView.findViewById(R.id.organizationInput);
        TextInputEditText phoneInput = typeSpecificView.findViewById(R.id.phoneInput);
        TextInputEditText emailInput = typeSpecificView.findViewById(R.id.emailInput);
        TextInputEditText addressInput = typeSpecificView.findViewById(R.id.addressInput);
        TextInputEditText birthdayInput = typeSpecificView.findViewById(R.id.birthdayInput);
        TextInputEditText noteInput = typeSpecificView.findViewById(R.id.noteInput);
        
        String name = nameInput.getText().toString().trim();
        String org = organizationInput.getText().toString().trim();
        String phone = phoneInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String address = addressInput.getText().toString().trim();
        String birthday = birthdayInput.getText().toString().trim();
        String note = noteInput.getText().toString().trim();
        
        if (name.isEmpty() && phone.isEmpty() && email.isEmpty()) return false;
        
        // Tạo vCard format
        StringBuilder vcard = new StringBuilder();
        vcard.append("BEGIN:VCARD\n");
        vcard.append("VERSION:3.0\n");
        
        if (!name.isEmpty()) {
            vcard.append("N:").append(name).append("\n");
            vcard.append("FN:").append(name).append("\n");
        }
        
        if (!org.isEmpty()) {
            vcard.append("ORG:").append(org).append("\n");
        }
        
        if (!phone.isEmpty()) {
            vcard.append("TEL;TYPE=CELL:").append(phone).append("\n");
        }
        
        if (!email.isEmpty()) {
            vcard.append("EMAIL:").append(email).append("\n");
        }
        
        if (!address.isEmpty()) {
            vcard.append("ADR:;;").append(address).append("\n");
        }
        
        if (!birthday.isEmpty()) {
            vcard.append("BDAY:").append(birthday).append("\n");
        }
        
        if (!note.isEmpty()) {
            vcard.append("NOTE:").append(note).append("\n");
        }
        
        vcard.append("END:VCARD");
        
        data.setRawValue(vcard.toString());
        data.setValueType(Barcode.TYPE_CONTACT_INFO);
        data.setName(name);
        data.setOrganization(org);
        if (!phone.isEmpty()) {
            data.setPhones(Collections.singletonList(phone));
        }
        if (!email.isEmpty()) {
            data.setEmails(Collections.singletonList(email));
        }
        if (!address.isEmpty()) {
            data.setAddresses(Collections.singletonList(address));
        }
        data.setBirthday(birthday);
        data.setNote(note);
        return true;
    }

    private boolean createCalendarQR(QRCodeData data) {
        TextInputEditText titleInput = typeSpecificView.findViewById(R.id.titleInput);
        TextInputEditText descriptionInput = typeSpecificView.findViewById(R.id.descriptionInput);
        TextInputEditText locationInput = typeSpecificView.findViewById(R.id.locationInput);
        
        String title = titleInput.getText().toString().trim();
        String description = descriptionInput.getText().toString().trim();
        String location = locationInput.getText().toString().trim();
        String startDate = "2024-01-01 00:00:00"; // Giả sử đã lưu từ DatePicker
        String endDate = "2024-01-01 12:00:00";   // Giả sử đã lưu từ DatePicker
        
        if (title.isEmpty() || startDate == null) return false;
        
        // Format iCalendar
        StringBuilder calendar = new StringBuilder();
        calendar.append("BEGIN:VEVENT\n");
        calendar.append("SUMMARY:").append(title).append("\n");
        
        if (!description.isEmpty()) {
            calendar.append("DESCRIPTION:").append(description).append("\n");
        }
        
        if (!location.isEmpty()) {
            calendar.append("LOCATION:").append(location).append("\n");
        }
        
        calendar.append("DTSTART:").append(startDate).append("\n");
        
        if (endDate != null) {
            calendar.append("DTEND:").append(endDate).append("\n");
        }
        
        calendar.append("END:VEVENT");
        
        data.setRawValue(calendar.toString());
        data.setValueType(Barcode.TYPE_CALENDAR_EVENT);
        data.setSummary(title);
        data.setDescription(description);
        data.setLocation(location);
        data.setStartDate(startDate);
        data.setEndDate(endDate);
        return true;
    }

    private boolean createPhoneQR(QRCodeData data) {
        TextInputEditText phoneInput = typeSpecificView.findViewById(R.id.phoneInput);
        String phone = phoneInput.getText().toString().trim();
        
        if (phone.isEmpty()) return false;
        
        String phoneUri = "tel:" + phone;
        data.setRawValue(phoneUri);
        data.setValueType(Barcode.TYPE_PHONE);
        data.setPhoneNumber(phone);
        return true;
    }

    private boolean createSmsQR(QRCodeData data) {
        TextInputEditText phoneInput = typeSpecificView.findViewById(R.id.phoneInput);
        TextInputEditText messageInput = typeSpecificView.findViewById(R.id.messageInput);
        
        String phone = phoneInput.getText().toString().trim();
        String message = messageInput.getText().toString().trim();
        
        if (phone.isEmpty()) return false;
        
        // Format: smsto:phone:message
        String smsUri = "smsto:" + phone;
        if (!message.isEmpty()) {
            smsUri += ":" + message;
        }
        
        data.setRawValue(smsUri);
        data.setValueType(Barcode.TYPE_SMS);
        data.setPhoneNumber(phone);
        data.setMessage(message);
        return true;
    }
    private boolean createContactQR(QRCodeData data) {
        // Find views from type-specific layout
        TextInputEditText nameInput = typeSpecificView.findViewById(R.id.nameInput);
        TextInputEditText phoneInput = typeSpecificView.findViewById(R.id.phoneInput);
        TextInputEditText emailInput = typeSpecificView.findViewById(R.id.emailInput);
        TextInputEditText addressInput = typeSpecificView.findViewById(R.id.addressInput);

        String name = nameInput.getText().toString().trim();
        String phone = phoneInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String address = addressInput.getText().toString().trim();
        //     Log.d(TAG, "name" + name);
        //     Log.d(TAG, "phone" + phone);
        //             Log.d(TAG, "email" + email);
        //    Log.d(TAG, "address" + address);
        // Validate inputs
        if (name.isEmpty() && phone.isEmpty() && email.isEmpty() && address.isEmpty()) {
            return false;
        }

        // Create vCard format string
        StringBuilder vcard = new StringBuilder();
        vcard.append("BEGIN:VCARD\n");
        vcard.append("VERSION:3.0\n");
        if (!name.isEmpty()) {
            vcard.append("N:").append(name).append("\n");
            vcard.append("FN:").append(name).append("\n");
        }
        if (!phone.isEmpty()) {
            vcard.append("TEL;TYPE=CELL:").append(phone).append("\n");
        }
        if (!email.isEmpty()) {
            vcard.append("EMAIL:").append(email).append("\n");
        }
        if (!address.isEmpty()) {
            vcard.append("ADR:;;").append(address).append("\n");
        }
        vcard.append("END:VCARD");

        data.setRawValue(vcard.toString());
        data.setName(name);
        data.setPhones(phone.isEmpty() ? new java.util.ArrayList<>() : 
            java.util.Collections.singletonList(phone));
        data.setEmails(email.isEmpty() ? new java.util.ArrayList<>() : 
            java.util.Collections.singletonList(email));
        data.setAddresses(address.isEmpty() ? new java.util.ArrayList<>() : 
            java.util.Collections.singletonList(address));

        return true;
    }

    private String generateTitleView(QRCodeData data) {
        switch (type) {
            case CONTACT:
            case CARD:
                return data.getName();
            case YOUTUBE:
            case PAYPAL:
            case WEB:
                return  data.getRawValue();
            case PHONE:
               return data.getPhoneNumber();
            case WIFI:
                 return data.getSsid();
         
            default:
                return data.getRawValue();
        }
    }


    private void navigateToResult(QRCode qrCode) {
        Bundle args = new Bundle();
        args.putParcelable("qrCode", qrCode);
        Navigation.findNavController(requireView())
            .navigate(R.id.action_create_qr_to_result, args);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}