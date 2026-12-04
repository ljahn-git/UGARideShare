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
 * Class to implement a pop-up dialog for registering users
 */
public class RegisterDialogFragment extends DialogFragment {

    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER

    private EditText usernameField;

    private EditText emailField;
    private EditText passwordField;



    private LoginRegisterFragment hostFragment;

//    public interface LoginDialogListener {
//        void login(String username, String password);
//    }


    /**
     * Inflates the layout of the dialog and sets the dialog's title, negative/positive buttons,
     * and retrieves its text fields.
     * @param savedInstanceState The last saved instance state of the Fragment,
     * or null if this is a freshly created Fragment.
     *
     * @return
     */
    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        LayoutInflater inflater = (LayoutInflater) getActivity().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        final View layout = inflater.inflate(R.layout.fragment_register_dialog, getActivity().findViewById(R.id.root));

        usernameField = layout.findViewById(R.id.usernameField);
        emailField = layout.findViewById(R.id.emailField);
        passwordField = layout.findViewById(R.id.passwordField);

        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setView(layout);

        builder.setTitle("Register");
        builder.setNegativeButton(android.R.string.cancel, (dialog, whichButton) -> {
            dialog.dismiss();
        });
        builder.setPositiveButton(android.R.string.ok, new ButtonClickListener());

        return builder.create();
    }

    /**
     * Registers a user when the "ok" button is clicked
     */
    private class ButtonClickListener implements DialogInterface.OnClickListener {
        @Override
        public void onClick(DialogInterface dialog, int which) {
            String username = usernameField.getText().toString();
            String email = emailField.getText().toString();
            String password = passwordField.getText().toString();

            hostFragment.register(username, email, password);
            dismiss();
        }
    }

    /**
     * Sets a LoginRegisterFragment as its host fragment
     * @param hostFragment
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