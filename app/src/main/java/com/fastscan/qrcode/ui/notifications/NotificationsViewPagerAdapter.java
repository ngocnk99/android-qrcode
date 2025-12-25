package com.fastscan.qrcode.ui.notifications;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class NotificationsViewPagerAdapter extends FragmentStateAdapter {
    public NotificationsViewPagerAdapter(Fragment fragment) {
        super(fragment);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return position == 0 ? new CreatedHistoryFragment() : new ScannedHistoryFragment();
    }

    @Override
    public int getItemCount() {
        return 2;
    }
}