package edu.uga.cs.ugarideshare;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

/**
 * A {@link Fragment} that displays a list of offers or requests, and creates and edits them.
 */
public class ListOffersRequestsFragment extends Fragment {

    private FloatingActionButton addButton;
    private RecyclerView recyclerView;
    private OfferRecyclerAdapter offerRecyclerAdapter;
    private RequestRecyclerAdapter requestRecyclerAdapter;

    private List<RidesDatabase> requestList;
    private List<RidesDatabase> offerList;

    private int offers = 1;

    /**
     * Creates an empty fragment.
     */
    public ListOffersRequestsFragment() {
        // Required empty public constructor
    }

    /**
     * Creates a fragment for offers or requests.
     *
     * @param offers 0 for offers, otherwise requests
     * @return created fragment
     */
    public static ListOffersRequestsFragment newInstance(int offers) {
        ListOffersRequestsFragment fragment = new ListOffersRequestsFragment();
        Bundle args = new Bundle();
        args.putInt("offers", offers);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            offers = getArguments().getInt("offers");
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_list_offers_requests, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        addButton = view.findViewById(R.id.floatingActionButton);

        addButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (offers == 0) {
                    AddOfferDialogFragment newFragment = new AddOfferDialogFragment();
                    newFragment.setHostFragment(ListOffersRequestsFragment.this);
                    newFragment.show(getParentFragmentManager(), null);
                } else {
                    AddRequestDialogFragment newFragment = new AddRequestDialogFragment();
                    newFragment.setHostFragment(ListOffersRequestsFragment.this);
                    newFragment.show(getParentFragmentManager(), null);
                }
            }
        });

        recyclerView = view.findViewById(R.id.recyclerView);
        RecyclerView.LayoutManager layoutManager = new LinearLayoutManager(getActivity());
        recyclerView.setLayoutManager(layoutManager);

        offerList = new ArrayList<>();
        requestList = new ArrayList<>();

        if (offers == 0) {
            offerRecyclerAdapter = new OfferRecyclerAdapter(
                    requireContext(),
                    offerList,
                    (rideId, isOffer, start, end, date, time) -> {
                        EditDialogFragment dialog =
                                EditDialogFragment.newInstance(rideId, isOffer, start, end, date, time);
                        dialog.setHostFragment(ListOffersRequestsFragment.this);
                        dialog.show(getChildFragmentManager(), "EditRideDialog");
                    }
            );

            recyclerView.setAdapter(offerRecyclerAdapter);

        } else {
            requestRecyclerAdapter = new RequestRecyclerAdapter(
                    requireContext(),
                    requestList,
                    (rideId, isOffer, start, end, date, time) -> {
                        EditDialogFragment dialog =
                                EditDialogFragment.newInstance(rideId, isOffer, start, end, date, time);
                        dialog.setHostFragment(ListOffersRequestsFragment.this);
                        dialog.show(getChildFragmentManager(), "EditRideDialog");
                    }
            );

            recyclerView.setAdapter(requestRecyclerAdapter);
        }

        loadRidesData();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadRidesData();
    }

    /**
     * Loads created rides.
     */
    public void loadRidesData() {
        RidesDatabase ridesDb = new RidesDatabase();
        if (offers == 0) {
            ridesDb.loadOffers(new RidesDatabase.Callback<List<RidesDatabase>>() {
                @Override
                public void onSuccess(List<RidesDatabase> result) {
                    if (!isAdded()) return;
                    offerList.clear();
                    if (result != null) {
                        offerList.addAll(result);
                    }
                    if (offerRecyclerAdapter != null) {
                        offerRecyclerAdapter.notifyDataSetChanged();
                    }
                }

                @Override
                public void onError(Exception exception) {
                    if (isAdded()) {
                        Toast.makeText(requireContext(), "Error loading offers: " + exception.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }
            });
        } else {
            ridesDb.loadRequests(new RidesDatabase.Callback<List<RidesDatabase>>() {
                @Override
                public void onSuccess(List<RidesDatabase> result) {
                    if (!isAdded()) return;
                    requestList.clear();
                    if (result != null) {
                        requestList.addAll(result);
                    }
                    if (requestRecyclerAdapter != null) {
                        requestRecyclerAdapter.notifyDataSetChanged();
                    }
                }

                @Override
                public void onError(Exception exception) {
                    if (isAdded()) {
                        Toast.makeText(requireContext(), "Error loading requests: " + exception.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }
    }

    /**
     * Saves new ride offer and refreshes list.
     *
     * @param startingPoint initial location
     * @param endingPoint destination
     * @param date ride date
     * @param time ride time
     */
    public void saveNewRideOffer(String startingPoint, String endingPoint, String date, String time) {
        RidesDatabase ridesDb = new RidesDatabase();
        ridesDb.postRideOffer(startingPoint, endingPoint, date, time, 0.0, new RidesDatabase.Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
                if (isAdded()) {
                    Toast.makeText(requireContext(), "Ride offer posted successfully.", Toast.LENGTH_SHORT).show();
                    loadRidesData();
                }
            }

            @Override
            public void onError(Exception exception) {
                if (isAdded()) {
                    Toast.makeText(requireContext(), "Failed to post offer: " + exception.getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    /**
     * Saves new ride request and refreshes list.
     *
     * @param startingPoint initial location
     * @param endingPoint destination
     * @param date ride date
     * @param time ride time
     */
    public void saveNewRideRequest(String startingPoint, String endingPoint, String date, String time) {
        RidesDatabase ridesDb = new RidesDatabase();
        ridesDb.postRideRequest(startingPoint, endingPoint, date, time, 0.0, new RidesDatabase.Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
                if (isAdded()) {
                    Toast.makeText(requireContext(), "Ride request posted successfully.", Toast.LENGTH_SHORT).show();
                    loadRidesData();
                }
            }

            @Override
            public void onError(Exception exception) {
                if (isAdded()) {
                    Toast.makeText(requireContext(), "Failed to post request: " + exception.getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        });
    }
}
