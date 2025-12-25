package com.fastscan.qrcode.qrcode;

import com.google.mlkit.vision.barcode.common.Barcode;
import android.os.Parcel;
import android.os.Parcelable;
import android.util.Log;
import java.util.ArrayList;
import java.util.List;

public class QRCode  implements Parcelable {
    private static final String TAG = "HomeFragment.qrcode";

    private CustomType customType;
    private int barcodeType;
    private String titleView;
    private QRCodeData qrCodeData;  // Thay đổi kiểu dữ liệu

    // Constructor
    public QRCode(Barcode barcode) {
        this.qrCodeData = new QRCodeData();
        processBarcode(barcode);
    }

     protected QRCode(Parcel in) {
        customType = CustomType.valueOf(in.readString());
        barcodeType = in.readInt();
        titleView = in.readString();
        qrCodeData = in.readParcelable(QRCodeData.class.getClassLoader());
    }


    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(customType.name());
        dest.writeInt(barcodeType);
        dest.writeString(titleView);
        dest.writeParcelable(qrCodeData, flags);
    }

    public QRCodeData getQrCodeData() {
        return qrCodeData;
    }
    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<QRCode> CREATOR = new Creator<QRCode>() {
        @Override
        public QRCode createFromParcel(Parcel in) {
            return new QRCode(in);
        }

        @Override
        public QRCode[] newArray(int size) {
            return new QRCode[size];
        }
    };




    public QRCode(CustomType customType, int barcodeType, String titleView, QRCodeData data) {
        this.customType = customType;
        this.barcodeType = barcodeType;
        this.titleView = titleView;
        this.qrCodeData = data;
    }

    private void processBarcode(Barcode barcode) {
        // Set basic info
        this.barcodeType = barcode.getValueType();

        qrCodeData.setRawValue(barcode.getRawValue());
        qrCodeData.setFormat(barcode.getFormat());
        qrCodeData.setValueType(this.barcodeType);

        Log.d(TAG, "barcode.getValueType()2: " + barcode.getValueType());

        // Process based on barcode type
        switch (barcode.getValueType()) {
            case Barcode.TYPE_PHONE:
                processPhoneBarcode(barcode);
                break;
            case Barcode.TYPE_URL:
                processUrlBarcode(barcode);
                break;
            case Barcode.TYPE_CONTACT_INFO:
                processContactBarcode(barcode);
                break;
            case Barcode.TYPE_WIFI:
                processWifiBarcode(barcode);
                break;
            case Barcode.TYPE_SMS:
                processSmsBarcode(barcode);
                break;
            case Barcode.TYPE_CALENDAR_EVENT:
                processCalendarBarcode(barcode);
                break;
            case Barcode.TYPE_TEXT:
            default:
                processTextBarcode(barcode);
                break;
        }

        determineCustomType();
        generateTitleView();
    }

    private void processUrlBarcode(Barcode barcode) {
        Barcode.UrlBookmark urlBookmark = barcode.getUrl();
        qrCodeData.setUrl(urlBookmark.getUrl());
        qrCodeData.setUrlTitle(urlBookmark.getTitle());

        // Determine if it's a special URL
        String url = urlBookmark.getUrl().toLowerCase();
        if (url.contains("youtube.com")) {
            customType = CustomType.YOUTUBE;
        } else if (url.contains("paypal.me")) {
            customType = CustomType.PAYPAL;
        } else {
            customType = CustomType.WEB;
        }
    }

    private void processTextBarcode(Barcode barcode) {
        String rawValue = barcode.getRawValue().toLowerCase();
        
        if (rawValue.startsWith("fb://") || rawValue.contains("facebook.com")) {
            customType = CustomType.FACEBOOK;
        } else if (rawValue.startsWith("whatsapp://")) {
            customType = CustomType.WHATSAPP;
        } else if (rawValue.startsWith("instagram://")) {
            customType = CustomType.INSTAGRAM;
        } else if (rawValue.startsWith("viber://")) {
            customType = CustomType.VIBER;
        } else if (rawValue.startsWith("twitter://")) {
            customType = CustomType.TWITTER;
        } else if (rawValue.startsWith("spotify:")) {
            customType = CustomType.SPOTIFY;
        } else {
            customType = CustomType.NOTE;
        }
    }

    private void processWifiBarcode(Barcode barcode) {
        Barcode.WiFi wifi = barcode.getWifi();
        qrCodeData.setSsid(wifi.getSsid());
        qrCodeData.setPassword(wifi.getPassword());
        qrCodeData.setEncryptionType(wifi.getEncryptionType());
        customType = CustomType.WIFI;
    }

    private void processPhoneBarcode(Barcode barcode) {
        String phoneNumber = barcode.getPhone().getNumber();
        qrCodeData.setPhoneNumber(phoneNumber);
        customType = CustomType.PHONE;
    }

    private void processContactBarcode(Barcode barcode) {
        Barcode.ContactInfo contact = barcode.getContactInfo();
        
        // Lưu raw value
        qrCodeData.setRawValue(barcode.getRawValue());
        qrCodeData.setFormat(barcode.getFormat());
        qrCodeData.setValueType(barcode.getValueType());

        // Gán tên và tổ chức
        if (contact.getName() != null) {
            qrCodeData.setName(contact.getName().getFormattedName());
        }
        qrCodeData.setOrganization(contact.getOrganization() != null ? 
            contact.getOrganization() : "");

        // Xử lý emails 
        List<String> emailList = new ArrayList<>();
        if (contact.getEmails() != null) {
            for (Barcode.Email email : contact.getEmails()) {
                String emailAddress = email.getAddress();
                if (emailAddress != null && !emailAddress.isEmpty()) {
                    emailList.add(emailAddress);
                }
            }
        }
        qrCodeData.setEmails(emailList);

        // Xử lý phones
        List<String> phoneList = new ArrayList<>();
        if (contact.getPhones() != null) {
            for (Barcode.Phone phone : contact.getPhones()) {
                String number = phone.getNumber();
                if (number != null && !number.isEmpty()) {
                    phoneList.add(number);
                }
            }
        }
        qrCodeData.setPhones(phoneList);

        // Xử lý addresses
        List<String> addressList = new ArrayList<>();
        if (contact.getAddresses() != null) {
            for (Barcode.Address address : contact.getAddresses()) {
                String addressText = address.getAddressLines() != null ? 
                    String.join(", ", address.getAddressLines()) : "";
                if (!addressText.isEmpty()) {
                    addressList.add(addressText);
                }
            }
        }
        qrCodeData.setAddresses(addressList);

        // Xử lý birthday nếu có trong vCard
        String vcardContent = barcode.getRawValue();
        if (vcardContent != null && vcardContent.contains("BDAY:")) {
            String[] lines = vcardContent.split("\n");
            for (String line : lines) {
                if (line.startsWith("BDAY:")) {
                    qrCodeData.setBirthday(line.substring(5).trim());
                    break;
                }
            }
        }

        // Xử lý note nếu có
        if (vcardContent != null && vcardContent.contains("NOTE:")) {
            String[] lines = vcardContent.split("\n");
            for (String line : lines) {
                if (line.startsWith("NOTE:")) {
                    qrCodeData.setNote(line.substring(5).trim());
                    break;
                }
            }
        }

        // Gán CustomType dựa vào organization
        customType = qrCodeData.getOrganization().isEmpty() ? 
            CustomType.CONTACT : CustomType.CARD;
    }
    private void generateTitleView() {
        switch (customType) {
            case PHONE:
                titleView = qrCodeData.getPhoneNumber();
                break;
            case WIFI:
                titleView = qrCodeData.getSsid();
                break;
            case CONTACT:
            case CARD:
                titleView = qrCodeData.getName();
                break;
            case YOUTUBE:
            case PAYPAL:
            case WEB:
                titleView = qrCodeData.getUrlTitle();
                break;
            default:
                titleView = qrCodeData.getRawValue();
        }
    }

    private void processCalendarBarcode(Barcode barcode) {
        Barcode.CalendarEvent event = barcode.getCalendarEvent();
        
        // Lưu raw value và thông tin cơ bản
        qrCodeData.setRawValue(barcode.getRawValue());
        qrCodeData.setFormat(barcode.getFormat());
        qrCodeData.setValueType(barcode.getValueType());

        if (event != null) {
            // Xử lý thông tin cơ bản
            qrCodeData.setSummary(event.getSummary() != null ? 
                event.getSummary() : "");
            qrCodeData.setDescription(event.getDescription() != null ? 
                event.getDescription() : "");
            qrCodeData.setLocation(event.getLocation() != null ? 
                event.getLocation() : "");

            // Xử lý thời gian bắt đầu
            if (event.getStart() != null) {
                Barcode.CalendarDateTime start = event.getStart();
                String startDate = formatCalendarDateTime(start);
                qrCodeData.setStartDate(startDate);
            }

            // Xử lý thời gian kết thúc
            if (event.getEnd() != null) {
                Barcode.CalendarDateTime end = event.getEnd();
                String endDate = formatCalendarDateTime(end);
                qrCodeData.setEndDate(endDate);
            }
        }

        // Set custom type
        customType = CustomType.CALENDAR;

        // Set title view là summary của event
        titleView = qrCodeData.getSummary();
    }

    private void processSmsBarcode(Barcode barcode) {
        Barcode.Sms sms = barcode.getSms();
        
        // Lưu raw value và thông tin cơ bản
        qrCodeData.setRawValue(barcode.getRawValue());
        qrCodeData.setFormat(barcode.getFormat());
        qrCodeData.setValueType(barcode.getValueType());

        // Xử lý số điện thoại và tin nhắn
        if (sms != null) {
            qrCodeData.setPhoneNumber(sms.getPhoneNumber() != null ? 
                sms.getPhoneNumber() : "");
            qrCodeData.setMessage(sms.getMessage() != null ? 
                sms.getMessage() : "");
        }

        // Set custom type
        customType = CustomType.SMS;

        // Set title view là số điện thoại
        titleView = qrCodeData.getPhoneNumber();
    }
    private String formatCalendarDateTime(Barcode.CalendarDateTime dateTime) {
        StringBuilder dateTimeStr = new StringBuilder();
        
        // Format: YYYY-MM-DD HH:mm
        if (dateTime.getYear() > 0) {
            dateTimeStr.append(String.format("%04d", dateTime.getYear()));
        }
        if (dateTime.getMonth() > 0) {
            dateTimeStr.append("-")
                    .append(String.format("%02d", dateTime.getMonth()));
        }
        if (dateTime.getDay() > 0) {
            dateTimeStr.append("-")
                    .append(String.format("%02d", dateTime.getDay()));
        }
        if (dateTime.getHours() >= 0) {
            dateTimeStr.append(" ")
                    .append(String.format("%02d", dateTime.getHours()));
        }
        if (dateTime.getMinutes() >= 0) {
            dateTimeStr.append(":")
                    .append(String.format("%02d", dateTime.getMinutes()));
        }

        return dateTimeStr.toString();
    }

    // Getters and Setters
    public CustomType getCustomType() {
        return customType;
    }

    public int getBarcodeType() {
        return barcodeType;
    }

    public String getTitleView() {
        return titleView;
    }


    private void determineCustomType() {



        switch (qrCodeData.getValueType()) {
            case Barcode.TYPE_URL:
                String url = qrCodeData.getUrl().toLowerCase();
                if (url.contains("youtube.com") || url.contains("youtu.be")) {
                    this.customType = CustomType.YOUTUBE;
                } else if (url.contains("paypal.me")) {
                    this.customType = CustomType.PAYPAL;
                } else {
                    this.customType = CustomType.WEB;
                }
                break;

            case Barcode.TYPE_WIFI:
                this.customType = CustomType.WIFI;
                break;

            case Barcode.TYPE_CONTACT_INFO:
                this.customType = qrCodeData.getOrganization() != null && 
                                !qrCodeData.getOrganization().isEmpty() ? 
                                CustomType.CARD : CustomType.CONTACT;
                break;

            case Barcode.TYPE_PHONE:
                this.customType = CustomType.PHONE;
                break;

            case Barcode.TYPE_SMS:
                this.customType = CustomType.SMS;
                break;

            case Barcode.TYPE_CALENDAR_EVENT:
                this.customType = CustomType.CALENDAR;
                break;

            case Barcode.TYPE_TEXT:
                String rawValue = qrCodeData.getRawValue().toLowerCase();
                if (rawValue.startsWith("fb://") || rawValue.contains("facebook.com")) {
                    this.customType = CustomType.FACEBOOK;
                } else if (rawValue.startsWith("whatsapp://")) {
                    this.customType = CustomType.WHATSAPP;
                } else if (rawValue.startsWith("instagram://")) {
                    this.customType = CustomType.INSTAGRAM;
                } else if (rawValue.startsWith("viber://")) {
                    this.customType = CustomType.VIBER;
                } else if (rawValue.startsWith("twitter://")) {
                    this.customType = CustomType.TWITTER;
                } else if (rawValue.startsWith("spotify:")) {
                    this.customType = CustomType.SPOTIFY;
                } else {
                    this.customType = CustomType.NOTE;
                }
                break;

            default:
                this.customType = CustomType.OTHER;
                break;
        }


    }
}