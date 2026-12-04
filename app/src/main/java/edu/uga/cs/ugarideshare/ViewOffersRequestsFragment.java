package edu.uga.cs.ugarideshare;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

/**
 * A simple {@link Fragment} subclass.
 * Holds the tabs for the UI
 */
public class ViewOffersRequestsFragment extends Fragment {


    private final String[] tabTitles = new String[] {"Offers", "Requests"};

    ViewPager2 viewPager;
    TabLayout tabLayout;
    ViewPagerAdapter adapter;

    public ViewOffersRequestsFragment() {
        // Required empty public constructor
    }



    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    /**
     * Inflates the layout of the fragment
     * @param inflater The LayoutInflater object that can be used to inflate
     * any views in the fragment,
     * @param container If non-null, this is the parent view that the fragment's
     * UI should be attached to.  The fragment should not add the view itself,
     * but this can be used to generate the LayoutParams of the view.
     * @param savedInstanceState If non-null, this fragment is being re-constructed
     * from a previous saved state as given here.
     *
     * @return
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_view_offers_requests, container, false);
    }

    /**
     * Sets up the tab layout
     * @param view The View returned by {@link #onCreateView(LayoutInflater, ViewGroup, Bundle)}.
     * @param savedInstanceState If non-null, this fragment is being re-constructed
     * from a previous saved state as given here.
     */
    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        tabLayout = view.findViewById(R.id.tab_layout);
        viewPager = view.findViewById(R.id.view_pager);

        adapter = new ViewPagerAdapter(this);
        viewPager.setAdapter(adapter);

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            tab.setText(tabTitles[position]);
        }).attach();
    }

    /**
     * Class to define the ViewPagerAdapter for use with the tabs
     */
    public class ViewPagerAdapter extends FragmentStateAdapter {
        /**
         * Constructor for the ViewPagerAdapter
         * @param fragment
         */
        public ViewPagerAdapter(@NonNull Fragment fragment) {
            super(fragment);
        }

        /**
         * Returns a ListOffersRequestsFragment with either offers or requests
         * @param position
         * @return
         */
        @NonNull
        @Override
        public Fragment createFragment(int position) {


            return ListOffersRequestsFragment.newInstance(position);
        }

        /**
         * Returns the number of tabs (2)
         * @return
         */
        @Override
        public int getItemCount() {
            return 2;
        }
    }
}