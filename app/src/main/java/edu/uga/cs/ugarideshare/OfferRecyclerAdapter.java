package edu.uga.cs.ugarideshare;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class OfferRecyclerAdapter extends RecyclerView.Adapter<OfferRecyclerAdapter.OfferHolder>
{

    private final Context context;
    private final List<RidesDatabase> offerList;

    private final OnEditClickListener listener;


    public interface OnEditClickListener {
        void onEditClick(String start, String end, String date, String time);
    }
    public OfferRecyclerAdapter(Context context, List<RidesDatabase> offerList, OnEditClickListener listener) {
        this.context = context;
        this.offerList= offerList;
        this.listener = listener;
    }



    public static class OfferHolder extends RecyclerView.ViewHolder {
        //Requires enough variables for both card types
        public TextView value1;
        public TextView value2;
        public TextView value3;
        public TextView value4;
        public Button editButton;
        public Button deleteButton;
        public Button acceptButton;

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
     *
     * @param parent   The ViewGroup into which the new View will be added after it is bound to
     *                 an adapter position.
     * @param viewType The view type of the new View.
     * @return
     */
    @NonNull
    @Override
    public OfferHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.offer_card, parent, false);


        return new OfferHolder(view);
    }

    /**
     *
     * @param holder   The ViewHolder which should be updated to represent the contents of the
     *                 item at the given position in the data set.
     * @param position The position of the item within the adapter's data set.
     */
    @Override
    public void onBindViewHolder(@NonNull OfferHolder holder, int position) {
        //StateQuizData.Quiz quiz = quizList.get(position);
//        String quizDateTime = quiz.getQuizDate();
//        String datePart;
//        String timePart;
//        if (quizDateTime != null && quizDateTime.contains(" ")) {
//            String[] parts = quizDateTime.split(" ");
//            datePart = parts[0];
//            timePart = parts.length > 1 ? parts[1] : "";
//        } else {
//            datePart = quizDateTime;
//            timePart = "";
//        }
//        holder.quizValue1.setText("Date: " + datePart);
//        holder.quizValue2.setText("Time: " + timePart);
//        holder.quizValue3.setVisibility(View.VISIBLE);
//        holder.quizValue3.setText("Score: " + quiz.getCorrectAnswers() + " / 6");

        if (offerList == null || position >= offerList.size()) return;
        RidesDatabase ride = offerList.get(position);

        holder.value1.setText("From: " + (ride.getPickupLocation() != null ? ride.getPickupLocation() : ""));
        holder.value2.setText("To: " + (ride.getDropoffLocation() != null ? ride.getDropoffLocation() : ""));
        holder.value3.setText("Date: " + (ride.getRideDate() != null ? ride.getRideDate() : ""));
        holder.value4.setText("Time: " + (ride.getRideTime() != null ? ride.getRideTime() : ""));

        holder.editButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //TODO: call edit dialogue fragment(s?)

                if (listener != null) {
                    listener.onEditClick(holder.value1.getText().toString(), holder.value2.getText().toString(), holder.value3.getText().toString(), holder.value4.getText().toString());
                }

//                EditDialogFragment newFragment = new EditDialogFragment();
//                newFragment.setHostFragment(ListOffersRequestsFragment.this);
//                newFragment.show(getParentFragmentManager(), null);
            }
        });

        holder.deleteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //TODO: delete ride offer from database
            }
        });

        holder.acceptButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //TODO: accept ride offer
            }
        });

    }

    @Override
    public int getItemCount() {
        return offerList != null ? offerList.size() : 0;
    }
}