package edu.uga.cs.ugarideshare;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;


public class EditDialogFragment extends DialogFragment {

    String startF;
    String endF;
    String dateF;
    String timeF;

    private EditText startField;
    private EditText endField;
    private EditText dateField;
    private EditText timeField;

    private ListOffersRequestsFragment hostFragment;

    public static EditDialogFragment newInstance(String rideId, boolean isOffer, String start, String end, String date, String time) {
        EditDialogFragment fragment = new EditDialogFragment();
        Bundle args = new Bundle();
        args.putString("rideId", rideId);
        args.putBoolean("isOffer", isOffer);
        args.putString("start", start);
        args.putString("end", end);
        args.putString("date", date);
        args.putString("time", time);
        fragment.setArguments(args);
        return fragment;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        LayoutInflater inflater = (LayoutInflater) getActivity().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        final View layout = inflater.inflate(R.layout.fragment_edit_dialog, getActivity().findViewById(R.id.root));
        startField = layout.findViewById(R.id.editText1);
        endField = layout.findViewById(R.id.editText2);
        dateField = layout.findViewById(R.id.editText3);
        timeField = layout.findViewById(R.id.editText4);

        //Get values from bundle
        startF = getArguments() != null ? getArguments().getString("start"): "";
        endF = getArguments() != null ? getArguments().getString("end"): "";
        dateF = getArguments() != null ? getArguments().getString("date"): "";
        timeF = getArguments() != null ? getArguments().getString("time"): "";

        if (startField != null) startField.setText(startF);
        if (endField != null) endField.setText(endF);
        if (dateField != null) dateField.setText(dateF);
        if (timeField != null) timeField.setText(timeF);

        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setView(layout);

        builder.setTitle("Edit Ride");
        builder.setNegativeButton(android.R.string.cancel, (dialog, whichButton) -> {
            dialog.dismiss();
        });
        builder.setPositiveButton(android.R.string.ok, new ButtonClickListener());

        return builder.create();
    }

    private class ButtonClickListener implements DialogInterface.OnClickListener {
        @Override
        public void onClick(DialogInterface dialog, int which) {
            String start = startField.getText().toString();
            String end = endField.getText().toString();
            String date = dateField.getText().toString();
            String time = timeField.getText().toString();

            editRide(start, end, date, time);
            dismiss();
        }
    }

    public void editRide(String start, String end, String date, String time) {
        String rideId = getArguments() != null ? getArguments().getString("rideId") : null;
        boolean isOffer = getArguments() != null && getArguments().getBoolean("isOffer", true);
        if (rideId != null) {
            RidesDatabase ridesDb = new RidesDatabase();
            ridesDb.updateRide(rideId, isOffer, start, end, date, time, 0.0, new RidesDatabase.Callback<Void>() {
                @Override
                public void onSuccess(Void result) {
                    if (isAdded() && getContext() != null) {
                        Toast.makeText(requireContext(), "Ride updated successfully.", Toast.LENGTH_SHORT).show();
                        if (hostFragment != null) {
                            hostFragment.loadRidesData();
                        }
                    }
                }

                @Override
                public void onError(Exception exception) {
                    if (isAdded() && getContext() != null) {
                        Toast.makeText(requireContext(), "Failed to update ride: " + exception.getMessage(), Toast.LENGTH_LONG).show();
                    }
                }
            });
        }
    }

    public void setHostFragment(ListOffersRequestsFragment hostFragment) {
        this.hostFragment = hostFragment;
    }
}
