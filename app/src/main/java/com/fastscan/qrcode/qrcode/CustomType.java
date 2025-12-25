package com.fastscan.qrcode.qrcode;

import android.os.Parcel;
import android.os.Parcelable;
import com.fastscan.qrcode.R;

public enum CustomType implements Parcelable {
    BAR_CODE(R.drawable.ic_barcode),
    NOTE(R.drawable.ic_note),
    FACEBOOK(R.drawable.ic_facebook),
    WHATSAPP(R.drawable.ic_whatsapp),
    INSTAGRAM(R.drawable.ic_instagram),
    VIBER(R.drawable.ic_viber),
    TWITTER(R.drawable.ic_twitter),
    SPOTIFY(R.drawable.ic_spotify),
    WEB(R.drawable.ic_web),
    YOUTUBE(R.drawable.ic_youtube),
    PAYPAL(R.drawable.ic_paypal),
    WIFI(R.drawable.ic_wifi),
    CONTACT(R.drawable.ic_contact),
    CARD(R.drawable.ic_card),
    PHONE(R.drawable.ic_phone),
    SMS(R.drawable.ic_sms),
    CALENDAR(R.drawable.ic_calendar),
    OTHER(R.drawable.ic_other);

    private final int logoResId;

    CustomType(int logoResId) {
        this.logoResId = logoResId;
    }

    public int getLogoResId() {
        return logoResId;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(name());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<CustomType> CREATOR = new Creator<CustomType>() {
        @Override
        public CustomType createFromParcel(Parcel in) {
            return CustomType.valueOf(in.readString());
        }

        @Override
        public CustomType[] newArray(int size) {
            return new CustomType[size];
        }
    };
}