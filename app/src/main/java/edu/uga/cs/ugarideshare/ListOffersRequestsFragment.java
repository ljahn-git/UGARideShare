package edu.uga.cs.ugarideshare;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link ListOffersRequestsFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class ListOffersRequestsFragment extends Fragment {

    private FloatingActionButton addButton;
    private RecyclerView recyclerView;
    private OfferRecyclerAdapter offerRecyclerAdapter;
    private RequestRecyclerAdapter requestRecyclerAdapter;

    private List<RidesDatabase> requestList;
    private List<RidesDatabase> offerList;

    private int offers = 1;

    public ListOffersRequestsFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @return A new instance of fragment ListOffersRequestsFragment.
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

        if (offers == 0) {
            offerList = new ArrayList<>();

            offerRecyclerAdapter = new OfferRecyclerAdapter(
                    requireContext(),
                    offerList,
                    (start, end, date, time) -> {
                        EditDialogFragment dialog =
                                EditDialogFragment.newInstance(start, end, date, time);

                        dialog.show(getChildFragmentManager(), "EditRideDialog");
                    }
            );

            recyclerView.setAdapter(offerRecyclerAdapter);

        } else {
            requestList = new ArrayList<>();

            requestRecyclerAdapter = new RequestRecyclerAdapter(
                    requireContext(),
                    requestList,
                    (start, end, date, time) -> {
                        EditDialogFragment dialog =
                                EditDialogFragment.newInstance(start, end, date, time);

                        dialog.show(getChildFragmentManager(), "EditRideDialog");
                    }
            );

            recyclerView.setAdapter(requestRecyclerAdapter);
        }


        loadRidesData();

//        if (offers == 0) {
//            offerRecyclerAdapter = new OfferRecyclerAdapter(requireContext(), offerList,);
//            recyclerView.setAdapter(offerRecyclerAdapter);
//        }
    }

    public void loadRidesData() {
        RidesDatabase ridesDb = new RidesDatabase();
        if (offers == 0) {
            ridesDb.loadOffers(new RidesDatabase.Callback<List<RidesDatabase>>() {
                @Override
                public void onSuccess(List<RidesDatabase> result) {
                    if (!isAdded()) return;
                    offerList = result;

                    Log.d("RIDE_DEBUG", "Offers returned: " + (result == null ? "null" : result.size()));

//                    offerRecyclerAdapter = new OfferRecyclerAdapter(requireContext(), offerList, new OfferRecyclerAdapter.OnEditClickListener() {
//                        @Override
//                        public void onEditClick(String start, String end, String date, String time) {
//                            EditDialogFragment dialog = EditDialogFragment.newInstance(start, end, date, time);
//                            dialog.show(getChildFragmentManager(), "EditRideDialog");
//                        }
//                    });
                    //recyclerView.setAdapter(offerRecyclerAdapter);

                    offerList.clear();
                    offerList.addAll(result);
                    offerRecyclerAdapter.notifyDataSetChanged();
                    recyclerView.setAdapter(offerRecyclerAdapter);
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
                    requestList = result;

                    Log.d("RIDE_DEBUG", "Requests returned: " + (result == null ? "null" : result.size()));

//                    requestRecyclerAdapter = new RequestRecyclerAdapter(requireContext(), requestList, new RequestRecyclerAdapter.OnEditClickListener() {
//                        @Override
//                        public void onEditClick(String start, String end, String date, String time) {
//                            EditDialogFragment dialog = EditDialogFragment.newInstance(start, end, date, time);
//                            dialog.show(getChildFragmentManager(), "EditRideDialog");
//                        }
//                    });

                    requestList.clear();
                    requestList.addAll(result);
                    requestRecyclerAdapter.notifyDataSetChanged();
                    recyclerView.setAdapter(requestRecyclerAdapter);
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

    public void saveNewRideOffer(String startingPoint, String endingPoint, String date) {
        RidesDatabase ridesDb = new RidesDatabase();
        ridesDb.postRideOffer(startingPoint, endingPoint, date, "12:00 PM", 0.0, new RidesDatabase.Callback<Void>() {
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

    public void saveNewRideRequest(String startingPoint, String endingPoint, String date) {
        RidesDatabase ridesDb = new RidesDatabase();
        ridesDb.postRideRequest(startingPoint, endingPoint, date, "12:00 PM", 0.0, new RidesDatabase.Callback<Void>() {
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
