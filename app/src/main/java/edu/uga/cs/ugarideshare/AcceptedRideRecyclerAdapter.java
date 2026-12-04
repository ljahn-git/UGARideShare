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
 * An {@link Adapter} that places accepted rides data into {@link RecyclerView} cards and handles them.
 */
public class AcceptedRideRecyclerAdapter extends RecyclerView.Adapter<AcceptedRideRecyclerAdapter.AcceptedRideHolder>
{
    private final Context context;
    private final List<RidesDatabase> acceptedRideList;

    /**
     * Creates an adapter for accepted rides.
     *
     * @param context Android context
     * @param acceptedRideList accepted rides data
     */
    public AcceptedRideRecyclerAdapter(Context context, List<RidesDatabase> acceptedRideList) {
        this.context = context;
        this.acceptedRideList= acceptedRideList;
    }

    /**
     * Holds the views for an accepted ride.
     */
    public static class AcceptedRideHolder extends RecyclerView.ViewHolder {
        public TextView value1;
        public TextView value2;
        public TextView value3;
        public TextView value4;
        public Button confirmButton;
        public Button denyButton;

        /**
         * Creates a view holder.
         *
         * @param itemView the card view
         */
        public AcceptedRideHolder(View itemView) {
            super(itemView);
            value1 = itemView.findViewById(R.id.offerValue1);
            value2 = itemView.findViewById(R.id.offerValue2);
            value3 = itemView.findViewById(R.id.offerValue3);
            value4 = itemView.findViewById(R.id.offerValue4);
            confirmButton = itemView.findViewById(R.id.deleteOfferButton);
            denyButton = itemView.findViewById(R.id.offerAcceptButton);
        }
    }

    /**
     * Creates and inflates a card view holder.
     *
     * @param parent The ViewGroup into which the new View will be added after it is bound to
     *               an adapter position.
     * @param viewType The view type of the new View.
     * @return new accepted ride view holder
     */
    @NonNull
    @Override
    public AcceptedRideHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.offer_card, parent, false);
        return new AcceptedRideHolder(view);
    }

    /**
     * Displays an accepted ride.
     *
     * @param holder The ViewHolder which should be updated to represent the contents of the
     *        item at the given position in the data set.
     * @param position The position of the item within the adapter's data set.
     */
    @Override
    public void onBindViewHolder(@NonNull AcceptedRideHolder holder, int position) {
        if (acceptedRideList == null || position >= acceptedRideList.size()) return;
        RidesDatabase ride = acceptedRideList.get(position);

        holder.value1.setText("From: " + (ride.getPickupLocation() != null ? ride.getPickupLocation() : ""));
        holder.value2.setText("To: " + (ride.getDropoffLocation() != null ? ride.getDropoffLocation() : ""));
        holder.value3.setText("Date: " + (ride.getRideDate() != null ? ride.getRideDate() : ""));
        holder.value4.setText("Time: " + (ride.getRideTime() != null ? ride.getRideTime() : ""));

        holder.confirmButton.setText("Complete");
        holder.denyButton.setText("Cancel");

        holder.confirmButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                RidesDatabase ridesDb = new RidesDatabase();
                ridesDb.confirmRide(ride.getId(), true, new RidesDatabase.Callback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        if (context != null) {
                            Toast.makeText(context, "Ride completed successfully.", Toast.LENGTH_SHORT).show();
                            int currentPos = holder.getAdapterPosition();
                            if (currentPos != RecyclerView.NO_POSITION && currentPos < acceptedRideList.size()) {
                                acceptedRideList.remove(currentPos);
                                notifyItemRemoved(currentPos);
                                notifyItemRangeChanged(currentPos, acceptedRideList.size());
                            }
                        }
                    }

                    @Override
                    public void onError(Exception exception) {
                        if (context != null) {
                            ridesDb.confirmRide(ride.getId(), false, new RidesDatabase.Callback<Void>() {
                                @Override
                                public void onSuccess(Void result) {
                                    Toast.makeText(context, "Ride completed successfully.", Toast.LENGTH_SHORT).show();
                                    int currentPos = holder.getAdapterPosition();
                                    if (currentPos != RecyclerView.NO_POSITION && currentPos < acceptedRideList.size()) {
                                        acceptedRideList.remove(currentPos);
                                        notifyItemRemoved(currentPos);
                                        notifyItemRangeChanged(currentPos, acceptedRideList.size());
                                    }
                                }

                                @Override
                                public void onError(Exception e2) {
                                    Toast.makeText(context, "Failed to complete ride: " + e2.getMessage(), Toast.LENGTH_SHORT).show();
                                }
                            });
                        }
                    }
                });
            }
        });

        holder.denyButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(context, "Action not available.", Toast.LENGTH_SHORT).show();
            }
        });

    }

    /**
     * Gets the number of accepted rides.
     *
     * @return number of accepted rides
     */
    @Override
    public int getItemCount() {
        return acceptedRideList != null ? acceptedRideList.size() : 0;
    }
}
