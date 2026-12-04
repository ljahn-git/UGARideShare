package edu.uga.cs.ugarideshare;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * Class to help display a list of ride offers
 */
public class OfferRecyclerAdapter extends RecyclerView.Adapter<OfferRecyclerAdapter.OfferHolder>
{

    private final Context context;
    private final List<RidesDatabase> offerList;

    private final OnEditClickListener listener;


    /**
     * Interface to implement update ride functionality
     */
    public interface OnEditClickListener {
        void onEditClick(String rideId, boolean isOffer, String start, String end, String date, String time);
    }
    public OfferRecyclerAdapter(Context context, List<RidesDatabase> offerList, OnEditClickListener listener) {
        this.context = context;
        this.offerList= offerList;
        this.listener = listener;
    }


    /**
     * Class that holds the values of the ride offer card
     */
    public static class OfferHolder extends RecyclerView.ViewHolder {
        public TextView value1;
        public TextView value2;
        public TextView value3;
        public TextView value4;
        public Button editButton;
        public Button deleteButton;
        public Button acceptButton;

        /**
         * Public constructor for an offer holder
         * @param itemView
         */
        public OfferHolder(View itemView) {
            super(itemView);
            value1 = itemView.findViewById(R.id.offerValue1);
            value2 = itemView.findViewById(R.id.offerValue2);
            value3 = itemView.findViewById(R.id.offerValue3);
            value4 = itemView.findViewById(R.id.offerValue4);
            editButton = itemView.findViewById(R.id.editOfferButton);
            deleteButton = itemView.findViewById(R.id.deleteOfferButton);
            acceptButton = itemView.findViewById(R.id.offerAcceptButton);
        }
    }

    /**
     * Inflates the layout of an offer card
     * @param parent The ViewGroup into which the new View will be added after it is bound to
     *               an adapter position.
     * @param viewType The view type of the new View.
     *
     * @return
     */
    @NonNull
    @Override
    public OfferHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.offer_card, parent, false);
        return new OfferHolder(view);
    }

    /**
     * Sets the values of the card's text fields and adds listeners to the buttons
     * @param holder The ViewHolder which should be updated to represent the contents of the
     *        item at the given position in the data set.
     * @param position The position of the item within the adapter's data set.
     */
    @Override
    public void onBindViewHolder(@NonNull OfferHolder holder, int position) {
        if (offerList == null || position >= offerList.size()) return;
        RidesDatabase ride = offerList.get(position);

        holder.value1.setText("From: " + (ride.getPickupLocation() != null ? ride.getPickupLocation() : ""));
        holder.value2.setText("To: " + (ride.getDropoffLocation() != null ? ride.getDropoffLocation() : ""));
        holder.value3.setText("Date: " + (ride.getRideDate() != null ? ride.getRideDate() : ""));
        holder.value4.setText("Time: " + (ride.getRideTime() != null ? ride.getRideTime() : ""));

        holder.editButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    listener.onEditClick(ride.getId(), true, ride.getPickupLocation(), ride.getDropoffLocation(), ride.getRideDate(), ride.getRideTime());
                }
            }
        });

        holder.deleteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                RidesDatabase ridesDb = new RidesDatabase();
                ridesDb.deleteRideOffer(ride.getId(), new RidesDatabase.Callback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        if (context != null) {
                            Toast.makeText(context, "Ride offer deleted.", Toast.LENGTH_SHORT).show();
                            int currentPos = holder.getAdapterPosition();
                            if (currentPos != RecyclerView.NO_POSITION && currentPos < offerList.size()) {
                                offerList.remove(currentPos);
                                notifyItemRemoved(currentPos);
                                notifyItemRangeChanged(currentPos, offerList.size());
                            }
                        }
                    }

                    @Override
                    public void onError(Exception exception) {
                        if (context != null) {
                            Toast.makeText(context, "Failed to delete: " + exception.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            }
        });

        holder.acceptButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                RidesDatabase ridesDb = new RidesDatabase();
                ridesDb.acceptRideOffer(ride.getId(), new RidesDatabase.Callback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        if (context != null) {
                            Toast.makeText(context, "Ride offer accepted successfully.", Toast.LENGTH_SHORT).show();
                            int currentPos = holder.getAdapterPosition();
                            if (currentPos != RecyclerView.NO_POSITION && currentPos < offerList.size()) {
                                offerList.remove(currentPos);
                                notifyItemRemoved(currentPos);
                                notifyItemRangeChanged(currentPos, offerList.size());
                            }
                        }
                    }

                    @Override
                    public void onError(Exception exception) {
                        if (context != null) {
                            Toast.makeText(context, "Failed to accept: " + exception.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            }
        });

    }

    /**
     * Returns the number of offers displayed
     * @return
     */
    @Override
    public int getItemCount() {
        return offerList != null ? offerList.size() : 0;
    }
}
