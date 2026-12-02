package edu.uga.cs.ugarideshare;

import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.HashMap;
import java.util.Map;

public final class UserDatabase {

    public static final String COLLECTION_NAME = "users";
    public static final String USERNAME = "username";
    public static final String EMAIL = "email";
    public static final String CREDITS = "credits";

    private final CollectionReference collection;
    private final FirebaseAuth auth;

    public interface Callback<T> {
        void onSuccess(T result);

        void onError(Exception exception);
    }

    public interface AuthCallback {
        void onComplete(boolean successful, Exception error);
    }

    public UserDatabase() {
        collection = FirebaseFirestore.getInstance().collection(COLLECTION_NAME);
        auth = FirebaseAuth.getInstance();
    }

    private DocumentReference user(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID is required.");
        }
        return collection.document(userId);
    }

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
                            .set(profile)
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

    public void logout() {
        auth.signOut();
    }

    public void addCredits(String userId, double amount, Callback<Void> callback) {
        changeCredits(userId, amount, true, callback);
    }

    public void subtractCredits(String userId, double amount, Callback<Void> callback) {
        changeCredits(userId, amount, false, callback);
    }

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
                .update(CREDITS, FieldValue.increment(adjustment))
                .addOnSuccessListener(unused -> callback.onSuccess(null))
                .addOnFailureListener(callback::onError);
    }

}
