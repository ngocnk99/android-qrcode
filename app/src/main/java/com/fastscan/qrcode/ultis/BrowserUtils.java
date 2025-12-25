package com.fastscan.qrcode.utils;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;

public class BrowserUtils {
    public static void searchInBrowser(Context context, String query) {
        String searchUrl = "https://www.google.com/search?q=" + Uri.encode(query);
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(searchUrl));
        context.startActivity(intent);
    }
}