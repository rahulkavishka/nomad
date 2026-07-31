package com.example.travelplannerapp;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import android.os.Bundle;

public class ViewPagerAdapter extends FragmentStateAdapter {

    private long tripId;

    public ViewPagerAdapter(@NonNull FragmentActivity fragmentActivity, long tripId) {
        super(fragmentActivity);
        this.tripId = tripId;
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        Bundle args = new Bundle();
        args.putLong("TRIP_ID", tripId);

        Fragment fragment;
        switch (position) {
            case 0:
                fragment = new ItineraryFragment();
                break;
            case 1:
                fragment = new ExpensesFragment();
                break;
            case 2:
                fragment = new PackingFragment();
                break;
            case 3:
                fragment = new WeatherFragment();
                break;
            // TODO: Create ExpensesFragment, PackingFragment, etc.
            default:
                fragment = new PlaceholderFragment();
                break;
        }
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public int getItemCount() {
        return 4; // We have 4 tabs
    }
}