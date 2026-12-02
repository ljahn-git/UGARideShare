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
 * A simple {@link Fragment} subclass.
 * Use the {} factory method to
 * create an instance of this fragment.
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
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     *
     */
//    public static LoginRegisterFragment newInstance(String param1, String param2) {
//        LoginRegisterFragment fragment = new LoginRegisterFragment();
//        Bundle args = new Bundle();
//        args.putString(ARG_PARAM1, param1);
//        args.putString(ARG_PARAM2, param2);
//        fragment.setArguments(args);
//        return fragment;
//    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        userDatabase = new UserDatabase();
//        if (getArguments() != null) {
//            mParam1 = getArguments().getString(ARG_PARAM1);
//            mParam2 = getArguments().getString(ARG_PARAM2);
//        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_login_register, container, false);
    }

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