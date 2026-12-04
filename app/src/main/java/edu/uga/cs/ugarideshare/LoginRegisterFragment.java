package edu.uga.cs.ugarideshare;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

/**
 * Creates the initial screen of the app, with buttons to login and register
 */
public class LoginRegisterFragment extends Fragment implements LoginDialogFragment.DialogListener{
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER

    UserDatabase userDatabase;

    private Button loginButton;
    private Button registerButton;

    public LoginRegisterFragment() {
        // Required empty public constructor
    }



    /**
     * Creates a new database object
     * @param savedInstanceState If the fragment is being re-created from
     * a previous saved state, this is the state.
     */
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        userDatabase = new UserDatabase();
//        if (getArguments() != null) {
//            mParam1 = getArguments().getString(ARG_PARAM1);
//            mParam2 = getArguments().getString(ARG_PARAM2);
//        }
    }

    /**
     * Inflates the layout
     * @param inflater The LayoutInflater object that can be used to inflate
     * any views in the fragment,
     * @param container If non-null, this is the parent view that the fragment's
     * UI should be attached to.  The fragment should not add the view itself,
     * but this can be used to generate the LayoutParams of the view.
     * @param savedInstanceState If non-null, this fragment is being re-constructed
     * from a previous saved state as given here.
     *
     * @return
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_login_register, container, false);
    }

    /**
     * Implements listeners for the login and register buttons in the UI
     * @param view The View returned by {@link #onCreateView(LayoutInflater, ViewGroup, Bundle)}.
     * @param savedInstanceState If non-null, this fragment is being re-constructed
     * from a previous saved state as given here.
     */
    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        loginButton = view.findViewById(R.id.loginButton);
        registerButton = view.findViewById(R.id.registerButton);

        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                LoginDialogFragment newFragment = new LoginDialogFragment();
                newFragment.setHostFragment(LoginRegisterFragment.this);
                newFragment.show(getParentFragmentManager(), null);
            }
        });

        registerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                RegisterDialogFragment newFragment = new RegisterDialogFragment();
                newFragment.setHostFragment(LoginRegisterFragment.this);
                newFragment.show(getParentFragmentManager(), null);
            }
        });
    }

    /**
     * Called by the login dialog fragment. Calls the login method for the user database.
     * @param email
     * @param password
     */
    @Override
    public void login(String email, String password) {
        userDatabase.login(email, password, (successful, error) -> {
            if (!isAdded()) {
                return;
            }
            if (successful) {
                startActivity(new Intent(requireContext(), HomeActivity.class));
            } else {
                Toast.makeText(requireContext(), error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Called by the register dialog fragment. Calls the register method for the user database.
     * @param username
     * @param email
     * @param password
     */
    @Override
    public void register(String username, String email, String password) {
        userDatabase.register(username, email, password, (successful, error) -> {
            if (!isAdded()) {
                return;
            }
            if (successful) {
                Toast.makeText(requireContext(), "Registration successful.", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(requireContext(), HomeActivity.class));
            } else {
                Toast.makeText(requireContext(), error != null ? error.getMessage() : "Registration failed.", Toast.LENGTH_LONG).show();
            }
        });
    }
}