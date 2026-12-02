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

public class RequestRecyclerAdapter extends RecyclerView.Adapter<RequestRecyclerAdapter.RequestHolder>
{
    private final Context context;
    private final List<RidesDatabase> requestList;
    private final RequestRecyclerAdapter.OnEditClickListener listener;

    public interface OnEditClickListener {
        void onEditClick(String rideId, boolean isOffer, String start, String end, String date, String time);
    }

    public RequestRecyclerAdapter(Context context, List<RidesDatabase> rideList, RequestRecyclerAdapter.OnEditClickListener listener) {
        this.context = context;
        this.requestList= rideList;
        this.listener = listener;
    }


    public static class RequestHolder extends RecyclerView.ViewHolder {
        public TextView value1;
        public TextView value2;
        public TextView value3;
        public TextView value4;

        public Button editButton;
        public Button deleteButton;
        public Button acceptButton;

        public RequestHolder(View itemView) {
            super(itemView);
            value1 = itemView.findViewById(R.id.requestValue1);
            value2 = itemView.findViewById(R.id.requestValue2);
            value3 = itemView.findViewById(R.id.requestValue3);
            value4 = itemView.findViewById(R.id.requestValue4);
            editButton = itemView.findViewById(R.id.editRequestButton);
            deleteButton = itemView.findViewById(R.id.deleteRequestButton);
            acceptButton = itemView.findViewById(R.id.requestAcceptButton);

        }
    }

    @NonNull
    @Override
    public RequestHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.request_card, parent, false);
        return new RequestHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RequestHolder holder, int position) {
        if (requestList == null || position >= requestList.size()) return;
        RidesDatabase ride = requestList.get(position);

        holder.value1.setText("From: " + (ride.getPickupLocation() != null ? ride.getPickupLocation() : ""));
        holder.value2.setText("To: " + (ride.getDropoffLocation() != null ? ride.getDropoffLocation() : ""));
        holder.value3.setText("Date: " + (ride.getRideDate() != null ? ride.getRideDate() : ""));
        holder.value4.setText("Time: " + (ride.getRideTime() != null ? ride.getRideTime() : ""));

        holder.editButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    listener.onEditClick(ride.getId(), false, ride.getPickupLocation(), ride.getDropoffLocation(), ride.getRideDate(), ride.getRideTime());
                }
            }
        });

        holder.deleteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                RidesDatabase ridesDb = new RidesDatabase();
                ridesDb.deleteRideRequest(ride.getId(), new RidesDatabase.Callback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        if (context != null) {
                            Toast.makeText(context, "Ride request deleted.", Toast.LENGTH_SHORT).show();
                            int currentPos = holder.getAdapterPosition();
                            if (currentPos != RecyclerView.NO_POSITION && currentPos < requestList.size()) {
                                requestList.remove(currentPos);
                                notifyItemRemoved(currentPos);
                                notifyItemRangeChanged(currentPos, requestList.size());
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
                ridesDb.acceptRideRequest(ride.getId(), new RidesDatabase.Callback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        if (context != null) {
                            Toast.makeText(context, "Ride request accepted successfully.", Toast.LENGTH_SHORT).show();
                            int currentPos = holder.getAdapterPosition();
                            if (currentPos != RecyclerView.NO_POSITION && currentPos < requestList.size()) {
                                requestList.remove(currentPos);
                                notifyItemRemoved(currentPos);
                                notifyItemRangeChanged(currentPos, requestList.size());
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

    @Override
    public int getItemCount() {
        return requestList != null ? requestList.size() : 0;
    }
}
