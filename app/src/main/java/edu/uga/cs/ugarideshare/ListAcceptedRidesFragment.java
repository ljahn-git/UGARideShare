package edu.uga.cs.ugarideshare;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;
import java.util.List;

/**
 * A {@link Fragment} that displays the user's accepted or posted rides.
 */
public class ListAcceptedRidesFragment extends Fragment {

    private RecyclerView recyclerView;
    private AcceptedRideRecyclerAdapter recyclerAdapter;
    private List<RidesDatabase> acceptedRidesList;

    /**
     * Creates an empty accepted rides fragment.
     */
    public ListAcceptedRidesFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_list_accepted_rides, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        recyclerView = view.findViewById(R.id.recyclerView);
        RecyclerView.LayoutManager layoutManager = new LinearLayoutManager(getActivity());
        recyclerView.setLayoutManager(layoutManager);

        acceptedRidesList = new ArrayList<>();
        recyclerAdapter = new AcceptedRideRecyclerAdapter(requireContext(), acceptedRidesList);
        recyclerView.setAdapter(recyclerAdapter);

        loadAcceptedRides();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadAcceptedRides();
    }

    /**
     * Loads user's accepted rides.
     */
    public void loadAcceptedRides() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) return;
        String currentUserId = currentUser.getUid();

        RidesDatabase ridesDb = new RidesDatabase();
        acceptedRidesList.clear();

        ridesDb.loadOffers(new RidesDatabase.Callback<List<RidesDatabase>>() {
            @Override
            public void onSuccess(List<RidesDatabase> offers) {
                if (!isAdded()) return;
                for (RidesDatabase ride : offers) {
                    if (RidesDatabase.STATUS_ACCEPTED.equals(ride.getCurrentStatus()) &&
                            (currentUserId.equals(ride.getUserPosted()) || currentUserId.equals(ride.getUserAccepted()))) {
                        acceptedRidesList.add(ride);
                    }
                }
                loadAcceptedRequests(currentUserId, ridesDb);
            }

            @Override
            public void onError(Exception exception) {
                if (isAdded()) {
                    Toast.makeText(requireContext(), "Error loading accepted offers: " + exception.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    /**
     * Loads user's accepted requests.
     *
     * @param currentUserId current user's identifier
     * @param ridesDb database wrapper to load requests
     */
    private void loadAcceptedRequests(String currentUserId, RidesDatabase ridesDb) {
        ridesDb.loadRequests(new RidesDatabase.Callback<List<RidesDatabase>>() {
            @Override
            public void onSuccess(List<RidesDatabase> requests) {
                if (!isAdded()) return;
                for (RidesDatabase ride : requests) {
                    if (RidesDatabase.STATUS_ACCEPTED.equals(ride.getCurrentStatus()) &&
                            (currentUserId.equals(ride.getUserPosted()) || currentUserId.equals(ride.getUserAccepted()))) {
                        acceptedRidesList.add(ride);
                    }
                }
                if (recyclerAdapter != null) {
                    recyclerAdapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onError(Exception exception) {
                if (isAdded()) {
                    Toast.makeText(requireContext(), "Error loading accepted requests: " + exception.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
