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

import edu.uga.cs.ugarideshare.R;

public class AcceptedRideRecyclerAdapter extends RecyclerView.Adapter<AcceptedRideRecyclerAdapter.AcceptedRideHolder>
{

    //TODO: implement all instances of RideShareData.Offer with whatever final object class is
    private final Context context;
    private final List<RideShareData.Ride> acceptedRideList;


    public AcceptedRideRecyclerAdapter(Context context, List<RideShareData.Ride> acceptedRideList) {
        this.context = context;
        this.acceptedRideList= acceptedRideList;
    }



    public static class AcceptedRideHolder extends RecyclerView.ViewHolder {
        //Requires enough variables for both card types
        public TextView value1;
        public TextView value2;
        public TextView value3;
        public TextView value4;
        public Button confirmButton;
        public Button denyButton;

        public AcceptedRideHolder(View itemView) {
            super(itemView);
            value1 = itemView.findViewById(R.id.offerValue1);
            value2 = itemView.findViewById(R.id.offerValue2); //TODO: change all of these
            value3 = itemView.findViewById(R.id.offerValue3);
            value4 = itemView.findViewById(R.id.offerValue4);
            confirmButton = itemView.findViewById(R.id.deleteOfferButton);
            denyButton = itemView.findViewById(R.id.offerAcceptButton);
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
    public AcceptedRideHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.offer_card, parent, false);


        return new AcceptedRideHolder(view);
    }

    /**
     *
     * @param holder   The ViewHolder which should be updated to represent the contents of the
     *                 item at the given position in the data set.
     * @param position The position of the item within the adapter's data set.
     */
    @Override
    public void onBindViewHolder(@NonNull AcceptedRideHolder holder, int position) {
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

        //TODO: Get values from the database

        holder.value1.setText("Offer test 1");
        holder.value2.setText("Offer test 2");
        holder.value3.setText("Offer test 3");
        holder.value4.setText("Offer test 4");


        holder.confirmButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //TODO: confirm ride
            }
        });

        holder.denyButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //TODO: deny ride
            }
        });

    }

    @Override
    public int getItemCount() {
        return acceptedRideList != null ? acceptedRideList.size() : 0;
    }
}