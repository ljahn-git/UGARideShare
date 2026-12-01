package edu.uga.cs.ugarideshare;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;


public class EditDialogFragment extends DialogFragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    String startF;
    String endF;
    String dateF;
    String timeF;

    private EditText startField;
    private EditText endField;
    private EditText dateField;
    private EditText timeField;

    private ListOffersRequestsFragment hostFragment;

    public interface EditDialogListener {

    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @return A new instance of fragment LoginDialogFragment.
     */
//    public static LoginDialogFragment newInstance(String param1, String param2) {
//        LoginDialogFragment fragment = new LoginDialogFragment();
//        Bundle args = new Bundle();
//        args.putString(ARG_PARAM1, param1);
//        args.putString(ARG_PARAM2, param2);
//        fragment.setArguments(args);
//        return fragment;
//    }

//    @Override
//    public void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        if (getArguments() != null) {
//            mParam1 = getArguments().getString(ARG_PARAM1);
//            mParam2 = getArguments().getString(ARG_PARAM2);
//        }
//    }

    public static EditDialogFragment newInstance(String start, String end, String date, String time) {
        EditDialogFragment fragment = new EditDialogFragment();
        Bundle args = new Bundle();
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
        //TODO: Update ride in database
    }

//    public void setHostFragment(ListOffersRequestsFragment hostFragment) {
//        this.hostFragment = hostFragment;
//    }

//    @Override
//    public View onCreateView(LayoutInflater inflater, ViewGroup container,
//                             Bundle savedInstanceState) {
//        // Inflate the layout for this fragment
//        return inflater.inflate(R.layout.fragment_login_dialog, container, false);
//    }
}