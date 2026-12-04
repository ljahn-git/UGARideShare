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

/**
 * A {@link DialogFragment} for login authentication.
 */
public class LoginDialogFragment extends DialogFragment {

    private EditText emailField;
    private EditText passwordField;

    private LoginRegisterFragment hostFragment;

    /**
     * Interface for authentication callback methods.
     */
    public interface DialogListener {
        void login(String username, String password);
        void register(String username, String email, String password);
    }

//    /**
//     * Use this factory method to create a new instance of
//     * this fragment using the provided parameters.
//     *
//     * @return A new instance of fragment LoginDialogFragment.
//     */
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

    /**
     * Creates login dialog.
     *
     * @param savedInstanceState The last saved instance state of the Fragment,
     * or null if this is a freshly created Fragment.
     * @return created login dialog
     */
    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        LayoutInflater inflater = (LayoutInflater) getActivity().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        final View layout = inflater.inflate(R.layout.fragment_login_dialog, getActivity().findViewById(R.id.root));
        emailField = layout.findViewById(R.id.emailField);
        passwordField = layout.findViewById(R.id.passwordField);

        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setView(layout);

        builder.setTitle("Login");
        builder.setNegativeButton(android.R.string.cancel, (dialog, whichButton) -> {
            dialog.dismiss();
        });
        builder.setPositiveButton(android.R.string.ok, new ButtonClickListener());

        return builder.create();
    }

    /**
     * Handles login form submission.
     */
    private class ButtonClickListener implements DialogInterface.OnClickListener {
        @Override
        public void onClick(DialogInterface dialog, int which) {
            String email = emailField.getText().toString();
            String password = passwordField.getText().toString();

            hostFragment.login(email, password);
            dismiss();
        }
    }

    /**
     * Sets the fragment that owns this dialog.
     *
     * @param hostFragment login and registration fragment
     */
    public void setHostFragment(LoginRegisterFragment hostFragment) {
        this.hostFragment = hostFragment;
    }

//    @Override
//    public View onCreateView(LayoutInflater inflater, ViewGroup container,
//                             Bundle savedInstanceState) {
//        // Inflate the layout for this fragment
//        return inflater.inflate(R.layout.fragment_login_dialog, container, false);
//    }
}