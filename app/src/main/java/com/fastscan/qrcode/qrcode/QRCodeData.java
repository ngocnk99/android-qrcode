package com.fastscan.qrcode.qrcode;

import android.os.Parcel;
import android.os.Parcelable;

import java.util.ArrayList;
import java.util.List;
import android.content.Context;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.fastscan.qrcode.R;

public class QRCodeData implements Parcelable {
    // Common fields
    private String rawValue;
    private int format;
    private int valueType;

    // URL fields
    private String url;
    private String urlTitle;

    // Contact/Card fields
    private String name;
    private String organization;
    private List<String> emails;
    private List<String> phones;
    private List<String> addresses;
    private String birthday;
    private String note;

    // WiFi fields
    private String ssid;
    private String password;
    private int encryptionType;

    // SMS fields
    private String message;
    private String phoneNumber;

    // Calendar fields
    private String summary;
    private String description;
    private String location;
    private String startDate;
    private String endDate;

    // Social media fields
    private String username;
    private String userId;
    private String socialMediaUrl;

    // Constructor
    public QRCodeData() {
        this.emails = new ArrayList<>();
        this.phones = new ArrayList<>();
        this.addresses = new ArrayList<>();
    }

    // Parcelable implementation
    protected QRCodeData(Parcel in) {
        rawValue = in.readString();
        format = in.readInt();
        valueType = in.readInt();
        url = in.readString();
        urlTitle = in.readString();
        name = in.readString();
        organization = in.readString();
        emails = in.createStringArrayList();
        phones = in.createStringArrayList();
        addresses = in.createStringArrayList();
        birthday = in.readString();
        note = in.readString();
        ssid = in.readString();
        password = in.readString();
        encryptionType = in.readInt();
        message = in.readString();
        phoneNumber = in.readString();
        summary = in.readString();
        description = in.readString();
        location = in.readString();
        startDate = in.readString();
        endDate = in.readString();
        username = in.readString();
        userId = in.readString();
        socialMediaUrl = in.readString();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(rawValue);
        dest.writeInt(format);
        dest.writeInt(valueType);
        dest.writeString(url);
        dest.writeString(urlTitle);
        dest.writeString(name);
        dest.writeString(organization);
        dest.writeStringList(emails);
        dest.writeStringList(phones);
        dest.writeStringList(addresses);
        dest.writeString(birthday);
        dest.writeString(note);
        dest.writeString(ssid);
        dest.writeString(password);
        dest.writeInt(encryptionType);
        dest.writeString(message);
        dest.writeString(phoneNumber);
        dest.writeString(summary);
        dest.writeString(description);
        dest.writeString(location);
        dest.writeString(startDate);
        dest.writeString(endDate);
        dest.writeString(username);
        dest.writeString(userId);
        dest.writeString(socialMediaUrl);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<QRCodeData> CREATOR = new Creator<QRCodeData>() {
        @Override
        public QRCodeData createFromParcel(Parcel in) {
            return new QRCodeData(in);
        }

        @Override
        public QRCodeData[] newArray(int size) {
            return new QRCodeData[size];
        }
    };

    // Getters and Setters
    public String getRawValue() {
        return rawValue;
    }

    public void setRawValue(String rawValue) {
        this.rawValue = rawValue;
    }

    public int getFormat() {
        return format;
    }

    public void setFormat(int format) {
        this.format = format;
    }

    public int getValueType() {
        return valueType;
    }

    public void setValueType(int valueType) {
        this.valueType = valueType;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getUrlTitle() {
        return urlTitle;
    }

    public void setUrlTitle(String urlTitle) {
        this.urlTitle = urlTitle;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getOrganization() {
        return organization;
    }

    public void setOrganization(String organization) {
        this.organization = organization;
    }

    public List<String> getEmails() {
        return emails;
    }

    public void setEmails(List<String> emails) {
        this.emails = emails;
    }

    public List<String> getPhones() {
        return phones;
    }

    public void setPhones(List<String> phones) {
        this.phones = phones;
    }

    public List<String> getAddresses() {
        return addresses;
    }

    public void setAddresses(List<String> addresses) {
        this.addresses = addresses;
    }

    public String getBirthday() {
        return birthday;
    }

    public void setBirthday(String birthday) {
        this.birthday = birthday;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getSsid() {
        return ssid;
    }

    public void setSsid(String ssid) {
        this.ssid = ssid;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public int getEncryptionType() {
        return encryptionType;
    }

    public void setEncryptionType(int encryptionType) {
        this.encryptionType = encryptionType;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getSocialMediaUrl() {
        return socialMediaUrl;
    }

    public void setSocialMediaUrl(String socialMediaUrl) {
        this.socialMediaUrl = socialMediaUrl;
    }
    
   // Helper method to convert object to string
   @Override
   public String toString() {
       StringBuilder sb = new StringBuilder();
       sb.append("QRCodeData{\n");
       sb.append("  rawValue='").append(rawValue).append("'\n");
       sb.append("  format=").append(format).append("\n");
       sb.append("  valueType=").append(valueType).append("\n");
       
       // Add other fields based on valueType
       switch (valueType) {
           case Barcode.TYPE_URL:
               sb.append("  url='").append(url).append("'\n");
               sb.append("  urlTitle='").append(urlTitle).append("'\n");
               break;
           case Barcode.TYPE_CONTACT_INFO:
               sb.append("  name='").append(name).append("'\n");
               sb.append("  organization='").append(organization).append("'\n");
               // Add other contact fields
               break;
           // Add other cases as needed
       }
       
       sb.append("}");
       return sb.toString();
   }


    public String toShareString(Context context) {
        StringBuilder sb = new StringBuilder();

        switch (valueType) {
            case Barcode.TYPE_CONTACT_INFO:
                addIfNotEmpty(sb, context.getString(R.string.name), name);
                addIfNotEmpty(sb, context.getString(R.string.organization), organization);
                
                // Handle emails
                if (emails != null && !emails.isEmpty()) {
                    for (String email : emails) {
                        addIfNotEmpty(sb, context.getString(R.string.email), email);
                    }
                }
                
                // Handle phones
                if (phones != null && !phones.isEmpty()) {
                    for (String phone : phones) {
                        addIfNotEmpty(sb, context.getString(R.string.phone), phone);
                    }
                }
                
                // Handle addresses
                if (addresses != null && !addresses.isEmpty()) {
                    for (String address : addresses) {
                        addIfNotEmpty(sb, context.getString(R.string.address), address);
                    }
                }
                
                addIfNotEmpty(sb, context.getString(R.string.birthday), birthday);
                addIfNotEmpty(sb, context.getString(R.string.note), note);
                break;

            case Barcode.TYPE_WIFI:
                addIfNotEmpty(sb, context.getString(R.string.wifi_name), ssid);
                addIfNotEmpty(sb, context.getString(R.string.wifi_password), password);
                if (encryptionType > 0) {
                    String encryption = getEncryptionTypeString(encryptionType);
                    addIfNotEmpty(sb, context.getString(R.string.wifi_encryption), encryption);
                }
                break;

            case Barcode.TYPE_SMS:
                addIfNotEmpty(sb, context.getString(R.string.sms_number), phoneNumber);
                addIfNotEmpty(sb, context.getString(R.string.sms_message), message);
                break;

            case Barcode.TYPE_CALENDAR_EVENT:
                addIfNotEmpty(sb, context.getString(R.string.calendar_summary), summary);
                addIfNotEmpty(sb, context.getString(R.string.calendar_description), description);
                addIfNotEmpty(sb, context.getString(R.string.calendar_location), location);
                addIfNotEmpty(sb, context.getString(R.string.calendar_start), startDate);
                addIfNotEmpty(sb, context.getString(R.string.calendar_end), endDate);
                break;
            case Barcode.TYPE_PHONE:
                return phoneNumber;

            case Barcode.TYPE_TEXT:
            case Barcode.TYPE_URL:
            default:
                return rawValue;
        }

        return sb.toString();
    }

    private void addIfNotEmpty(StringBuilder sb, String key, String value) {
        if (value != null && !value.trim().isEmpty()) {
            if (sb.length() > 0) {
                sb.append("\n");
            }
            sb.append(key).append(": ").append(value);
        }
    }

    public String getEncryptionTypeString(int type) {
        switch (type) {
            case 2:  // Barcode.WiFi.TYPE_WPA
                return "WPA";
            case 1:  // Barcode.WiFi.TYPE_WEP
                return "WEP";
            case 3:  // Barcode.WiFi.TYPE_OPEN
                return "OPEN";
            default:
                return "Unknown";
        }
    }
}
