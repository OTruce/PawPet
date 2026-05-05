package com.example.pawpet;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

public class VetPagerAdapter extends FragmentPagerAdapter {

    int tabcount;

    public VetPagerAdapter(@NonNull FragmentManager fm, int behavior) {
        super(fm, behavior);
        tabcount=behavior;

    }

    @NonNull
    @Override
    public Fragment getItem(int position) {

        switch (position){
            case 0:
                return new chatfragvet();

            case 1:
                return new callsfragvet();

            default:
                return null;

        }
    }

    @Override
    public int getCount() {
        return tabcount;
    }
}
