package edu.uga.cs.ugarideshare;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;

import java.util.HashMap;
import java.util.Map;

/**
 * Class to control the user database
 */
public final class UserDatabase {

    public static final String COLLECTION_NAME = "users";
    public static final String USERNAME = "username";
    public static final String EMAIL = "email";
    public static final String CREDITS = "credits";

    private final DatabaseReference database;
    private final FirebaseAuth auth;

    /**
     * Interface for use with database calls
     * @param <T>
     */
    public interface Callback<T> {
        void onSuccess(T result);

        void onError(Exception exception);
    }

    /**
     * Interface for ensuring implementation of onComplete method for authorization
     */
    public interface AuthCallback {
        void onComplete(boolean successful, Exception error);
    }

    /**
     * Public constructor for user database
     */
    public UserDatabase() {
        database = FirebaseDatabase.getInstance().getReference(COLLECTION_NAME);
        auth = FirebaseAuth.getInstance();
    }

    /**
     * Returnss database user reference based on userId
     * @param userId
     * @return
     */
    private DatabaseReference user(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID is required.");
        }
        return database.child(userId);
    }

    /**
     * Database call to register a user
     * @param username
     * @param email
     * @param password
     * @param callback
     */
    public void register(String username, String email, String password, AuthCallback callback) {
        String cleanUsername = username == null ? "" : username.trim();
        String cleanEmail = email == null ? "" : email.trim();
        if (cleanUsername.isEmpty() || cleanEmail.isEmpty() || password == null || password.isEmpty()) {
            callback.onComplete(false,
                    new IllegalArgumentException("Username, email, and password are required."));
            return;
        }

        auth.createUserWithEmailAndPassword(cleanEmail, password)
                .addOnSuccessListener(result -> {
                    FirebaseUser firebaseUser = result.getUser();
                    if (firebaseUser == null) {
                        callback.onComplete(false,
                                new IllegalStateException("Firebase did not return the new user."));
                        return;
                    }

                    Map<String, Object> profile = new HashMap<>();
                    profile.put(USERNAME, cleanUsername);
                    profile.put(EMAIL, firebaseUser.getEmail());
                    profile.put(CREDITS, 0.0);

                    user(firebaseUser.getUid())
                            .setValue(profile)
                            .addOnSuccessListener(unused -> callback.onComplete(true, null))
                            .addOnFailureListener(profileError ->
                                    firebaseUser.delete().addOnCompleteListener(deleteTask -> {
                                        if (deleteTask.isSuccessful()) {
                                            callback.onComplete(false, profileError);
                                        } else {
                                            callback.onComplete(false, new IllegalStateException(
                                                    "Could not save the user profile or remove the incomplete account.",
                                                    profileError));
                                        }
                                    }));
                })
                .addOnFailureListener(error -> callback.onComplete(false, error));
    }

    /**
     * Database call to login a registered user
     * @param email
     * @param password
     * @param callback
     */
    public void login(String email, String password, AuthCallback callback) {
        String cleanEmail = email == null ? "" : email.trim();
        if (cleanEmail.isEmpty() || password == null || password.isEmpty()) {
            callback.onComplete(false, new IllegalArgumentException("Email and password are required."));
            return;
        }

        auth.signInWithEmailAndPassword(cleanEmail, password)
                .addOnSuccessListener(result -> {
                    FirebaseUser firebaseUser = result.getUser();
                    if (firebaseUser == null) {
                        callback.onComplete(false,
                                new IllegalStateException("Firebase did not return the signed-in user."));
                        return;
                    }
                    callback.onComplete(true, null);
                })
                .addOnFailureListener(error -> callback.onComplete(false, error));
    }

    /**
     * Logs out the user
     */
    public void logout() {
        auth.signOut();
    }

    /**
     * Add credits to a user's account
     * @param userId
     * @param amount
     * @param callback
     */
    public void addCredits(String userId, double amount, Callback<Void> callback) {
        changeCredits(userId, amount, true, callback);
    }

    /**
     * Subtract credits from a user's account
     * @param userId
     * @param amount
     * @param callback
     */
    public void subtractCredits(String userId, double amount, Callback<Void> callback) {
        changeCredits(userId, amount, false, callback);
    }

    /**
     * Change the amount of credits in a user's account
     * @param userId
     * @param amount
     * @param add
     * @param callback
     */
    private void changeCredits(String userId, double amount, boolean add,
                               Callback<Void> callback) {
        if (userId == null || userId.trim().isEmpty()) {
            callback.onError(new IllegalArgumentException("User ID is required."));
            return;
        }
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
            callback.onError(new IllegalArgumentException("Credit amount must be a positive number."));
            return;
        }

        double adjustment = add ? amount : -amount;
        user(userId.trim())
                .child(CREDITS)
                .setValue(ServerValue.increment(adjustment))
                .addOnSuccessListener(unused -> callback.onSuccess(null))
                .addOnFailureListener(callback::onError);
    }

}
