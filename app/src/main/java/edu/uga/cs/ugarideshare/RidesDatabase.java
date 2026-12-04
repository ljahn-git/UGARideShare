package edu.uga.cs.ugarideshare;

import androidx.annotation.NonNull;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.Exclude;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.MutableData;
import com.google.firebase.database.Transaction;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Class to control the rides database
 */
public class RidesDatabase {

    public static final String COLLECTION_NAME = "rides";
    public static final String OFFERS_NODE = "offers";
    public static final String REQUESTS_NODE = "requests";
    public static final String STATUS_OPEN = "open";
    public static final String STATUS_ACCEPTED = "accepted";
    public static final String STATUS_COMPLETED = "completed";

    public static final String USER_POSTED = "userPosted";
    public static final String DATE_POSTED = "datePosted";
    public static final String TIME_POSTED = "timePosted";
    public static final String PICKUP_LOCATION = "pickupLocation";
    public static final String DROPOFF_LOCATION = "dropoffLocation";
    public static final String RIDE_DATE = "rideDate";
    public static final String RIDE_TIME = "rideTime";
    public static final String COST = "cost";
    public static final String CURRENT_STATUS = "currentStatus";
    public static final String USER_ACCEPTED = "userAccepted";

    private String id;
    private String userPosted;
    private String datePosted;
    private String timePosted;
    private String pickupLocation;
    private String dropoffLocation;
    private String rideDate;
    private String rideTime;
    private double cost;
    private String currentStatus;
    private String userAccepted;

    /**
     * Interface to ensure implementation of onSuccess and onError
     * @param <T>
     */
    public interface Callback<T> {
        void onSuccess(T result);

        void onError(Exception exception);
    }

    public RidesDatabase() {
    }

    private static DatabaseReference offersReference() {
        return FirebaseDatabase.getInstance().getReference(COLLECTION_NAME).child(OFFERS_NODE);
    }

    private static DatabaseReference requestsReference() {
        return FirebaseDatabase.getInstance().getReference(COLLECTION_NAME).child(REQUESTS_NODE);
    }

    @Exclude
    public String getId() {
        return id;
    }

    @Exclude
    public void setId(String id) {
        this.id = id;
    }

    public String getUserPosted() {
        return userPosted;
    }

    public void setUserPosted(String userPosted) {
        this.userPosted = userPosted;
    }

    public String getDatePosted() {
        return datePosted;
    }

    public void setDatePosted(String datePosted) {
        this.datePosted = datePosted;
    }

    public String getTimePosted() {
        return timePosted;
    }

    public void setTimePosted(String timePosted) {
        this.timePosted = timePosted;
    }

    public String getPickupLocation() {
        return pickupLocation;
    }

    public void setPickupLocation(String pickupLocation) {
        this.pickupLocation = pickupLocation;
    }

    public String getDropoffLocation() {
        return dropoffLocation;
    }

    public void setDropoffLocation(String dropoffLocation) {
        this.dropoffLocation = dropoffLocation;
    }

    public String getRideDate() {
        return rideDate;
    }

    public void setRideDate(String rideDate) {
        this.rideDate = rideDate;
    }

    public String getRideTime() {
        return rideTime;
    }

    public void setRideTime(String rideTime) {
        this.rideTime = rideTime;
    }

    public double getCost() {
        return cost;
    }

    public void setCost(double cost) {
        this.cost = cost;
    }

    public String getCurrentStatus() {
        return currentStatus;
    }

    public void setCurrentStatus(String currentStatus) {
        this.currentStatus = currentStatus;
    }

    public String getUserAccepted() {
        return userAccepted;
    }

    public void setUserAccepted(String userAccepted) {
        this.userAccepted = userAccepted;
    }

    /**
     * Maps data via a hash map
     * @return
     */
    private Map<String, Object> toMap() {
        Map<String, Object> data = new HashMap<>();
        data.put(USER_POSTED, userPosted);
        data.put(DATE_POSTED, datePosted);
        data.put(TIME_POSTED, timePosted);
        data.put(PICKUP_LOCATION, pickupLocation);
        data.put(DROPOFF_LOCATION, dropoffLocation);
        data.put(RIDE_DATE, rideDate);
        data.put(RIDE_TIME, rideTime);
        data.put(COST, cost);
        data.put(CURRENT_STATUS, currentStatus);
        data.put(USER_ACCEPTED, userAccepted);
        return data;
    }

    /**
     * Adds a ride offer to the database
     * @param pickupLocation
     * @param dropoffLocation
     * @param rideDate
     * @param rideTime
     * @param cost
     * @param callback
     */
    public void postRideOffer(String pickupLocation, String dropoffLocation,
                              String rideDate, String rideTime, double cost,
                              Callback<Void> callback) {
        createRide(true, pickupLocation, dropoffLocation, rideDate, rideTime, cost, callback);
    }

    /**
     * Adds a ride request to the database
     * @param pickupLocation
     * @param dropoffLocation
     * @param rideDate
     * @param rideTime
     * @param cost
     * @param callback
     */
    public void postRideRequest(String pickupLocation, String dropoffLocation,
                                String rideDate, String rideTime, double cost,
                                Callback<Void> callback) {
        createRide(false, pickupLocation, dropoffLocation, rideDate, rideTime, cost, callback);
    }

    /**
     * Updates a ride in the database
     * @param rideId
     * @param isOffer
     * @param pickupLocation
     * @param dropoffLocation
     * @param rideDate
     * @param rideTime
     * @param cost
     * @param callback
     */
    public void updateRide(String rideId, boolean isOffer, String pickupLocation,
                           String dropoffLocation, String rideDate, String rideTime,
                           double cost, Callback<Void> callback) {
        String userId = getCurrentUserId();
        if (userId == null) {
            callback.onError(new IllegalStateException("Sign in before updating a ride."));
            return;
        }
        if (isBlank(rideId)) {
            callback.onError(new IllegalArgumentException("Ride ID is required."));
            return;
        }
        if (isBlank(pickupLocation) || isBlank(dropoffLocation)
                || isBlank(rideDate) || isBlank(rideTime)) {
            callback.onError(new IllegalArgumentException(
                    "Pickup, dropoff, ride date, and ride time are required."));
            return;
        }
        if (Double.isNaN(cost) || Double.isInfinite(cost) || cost < 0) {
            callback.onError(new IllegalArgumentException("Cost must be a nonnegative number."));
            return;
        }

        DatabaseReference ref = isOffer ? offersReference().child(rideId) : requestsReference().child(rideId);
        ref.runTransaction(new Transaction.Handler() {
            @NonNull
            @Override
            public Transaction.Result doTransaction(@NonNull MutableData currentData) {
                RidesDatabase ride = currentData.getValue(RidesDatabase.class);
                if (ride == null) {
                    return Transaction.abort();
                }
                if (!userId.equals(ride.getUserPosted())) {
                    return Transaction.abort();
                }
                if (!STATUS_OPEN.equals(ride.getCurrentStatus())) {
                    return Transaction.abort();
                }

                ride.setPickupLocation(pickupLocation.trim());
                ride.setDropoffLocation(dropoffLocation.trim());
                ride.setRideDate(rideDate.trim());
                ride.setRideTime(rideTime.trim());
                ride.setCost(cost);
                currentData.setValue(ride);
                return Transaction.success(currentData);
            }

            @Override
            public void onComplete(DatabaseError error, boolean committed, DataSnapshot snapshot) {
                if (error != null) {
                    callback.onError(error.toException());
                } else if (!committed) {
                    callback.onError(new IllegalStateException("Could not update ride."));
                } else {
                    callback.onSuccess(null);
                }
            }
        });
    }

    /**
     * Creates a ride in the database
     * @param isOffer
     * @param pickupLocation
     * @param dropoffLocation
     * @param rideDate
     * @param rideTime
     * @param cost
     * @param callback
     */
    private void createRide(boolean isOffer, String pickupLocation, String dropoffLocation,
                            String rideDate, String rideTime, double cost, Callback<Void> callback) {
        String userId = getCurrentUserId();
        if (userId == null) {
            callback.onError(new IllegalStateException("Sign in before posting a ride."));
            return;
        }
        if (isBlank(pickupLocation) || isBlank(dropoffLocation)
                || isBlank(rideDate) || isBlank(rideTime)) {
            callback.onError(new IllegalArgumentException(
                    "Pickup, dropoff, ride date, and ride time are required."));
            return;
        }
        if (Double.isNaN(cost) || Double.isInfinite(cost) || cost < 0) {
            callback.onError(new IllegalArgumentException("Cost must be a nonnegative number."));
            return;
        }

        Date now = new Date();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss", Locale.US);
        RidesDatabase ride = new RidesDatabase();
        ride.setUserPosted(userId);
        ride.setDatePosted(dateFormat.format(now));
        ride.setTimePosted(timeFormat.format(now));
        ride.setPickupLocation(pickupLocation.trim());
        ride.setDropoffLocation(dropoffLocation.trim());
        ride.setRideDate(rideDate.trim());
        ride.setRideTime(rideTime.trim());
        ride.setCost(cost);
        ride.setCurrentStatus(STATUS_OPEN);
        ride.setUserAccepted(null);

        DatabaseReference newRef = isOffer ? offersReference().push() : requestsReference().push();
        newRef.setValue(ride.toMap())
                .addOnSuccessListener(unused -> callback.onSuccess(null))
                .addOnFailureListener(callback::onError);
    }

    public void loadOffers(Callback<List<RidesDatabase>> callback) {
        loadRides(true, callback);
    }

    public void loadRequests(Callback<List<RidesDatabase>> callback) {
        loadRides(false, callback);
    }

    /**
     * Loads rides from the database
     * @param isOffer
     * @param callback
     */
    private void loadRides(boolean isOffer, Callback<List<RidesDatabase>> callback) {
        if (getCurrentUserId() == null) {
            callback.onError(new IllegalStateException("Sign in to view rides."));
            return;
        }

        DatabaseReference ref = isOffer ? offersReference() : requestsReference();
        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<RidesDatabase> rides = new ArrayList<>();
                for (DataSnapshot child : snapshot.getChildren()) {
                    RidesDatabase ride = new RidesDatabase();
                    ride.setId(child.getKey());
                    ride.setUserPosted(child.child(USER_POSTED).getValue(String.class));
                    ride.setDatePosted(child.child(DATE_POSTED).getValue(String.class));
                    ride.setTimePosted(child.child(TIME_POSTED).getValue(String.class));
                    ride.setPickupLocation(child.child(PICKUP_LOCATION).getValue(String.class));
                    ride.setDropoffLocation(child.child(DROPOFF_LOCATION).getValue(String.class));
                    ride.setRideDate(child.child(RIDE_DATE).getValue(String.class));
                    ride.setRideTime(child.child(RIDE_TIME).getValue(String.class));
                    Double costVal = child.child(COST).getValue(Double.class);
                    ride.setCost(costVal != null ? costVal : 0.0);
                    ride.setCurrentStatus(child.child(CURRENT_STATUS).getValue(String.class));
                    ride.setUserAccepted(child.child(USER_ACCEPTED).getValue(String.class));
                    rides.add(ride);
                }
                callback.onSuccess(rides);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onError(error.toException());
            }
        });
    }

    public void acceptRideOffer(String rideId, Callback<Void> callback) {
        updateRideStatus(rideId, STATUS_ACCEPTED, true, callback);
    }

    public void acceptRideRequest(String rideId, Callback<Void> callback) {
        updateRideStatus(rideId, STATUS_ACCEPTED, false, callback);
    }

    public void confirmRide(String rideId, boolean isOffer, Callback<Void> callback) {
        updateRideStatus(rideId, STATUS_COMPLETED, isOffer, callback);
    }

    /**
     * Updates the ride status of a ride in the database
     * @param rideId
     * @param newStatus
     * @param isOffer
     * @param callback
     */
    private void updateRideStatus(String rideId, String newStatus, boolean isOffer,
                                  Callback<Void> callback) {
        String userId = getCurrentUserId();
        if (userId == null) {
            callback.onError(new IllegalStateException("Sign in before changing a ride."));
            return;
        }
        if (isBlank(rideId)) {
            callback.onError(new IllegalArgumentException("Ride ID is required."));
            return;
        }

        DatabaseReference ref = isOffer ? offersReference().child(rideId) : requestsReference().child(rideId);
        ref.runTransaction(new Transaction.Handler() {
            @NonNull
            @Override
            public Transaction.Result doTransaction(@NonNull MutableData currentData) {
                RidesDatabase ride = currentData.getValue(RidesDatabase.class);
                if (ride == null) {
                    return Transaction.abort();
                }

                String ownerId = ride.getUserPosted();
                String acceptedUserId = ride.getUserAccepted();
                String currentStatus = ride.getCurrentStatus();

                if (STATUS_ACCEPTED.equals(newStatus)) {
                    if (!STATUS_OPEN.equals(currentStatus)) {
                        return Transaction.abort();
                    }
                    if (userId.equals(ownerId)) {
                        return Transaction.abort();
                    }
                    ride.setCurrentStatus(STATUS_ACCEPTED);
                    ride.setUserAccepted(userId);
                } else {
                    if (!STATUS_ACCEPTED.equals(currentStatus)) {
                        return Transaction.abort();
                    }
                    if (!userId.equals(ownerId) && !userId.equals(acceptedUserId)) {
                        return Transaction.abort();
                    }
                    ride.setCurrentStatus(STATUS_COMPLETED);
                }
                currentData.setValue(ride);
                return Transaction.success(currentData);
            }

            @Override
            public void onComplete(DatabaseError error, boolean committed, DataSnapshot snapshot) {
                if (error != null) {
                    callback.onError(error.toException());
                } else if (!committed) {
                    callback.onError(new IllegalStateException("Could not update ride status."));
                } else {
                    callback.onSuccess(null);
                }
            }
        });
    }

    public void deleteRideOffer(String rideId, Callback<Void> callback) {
        deleteRide(rideId, true, callback);
    }

    public void deleteRideRequest(String rideId, Callback<Void> callback) {
        deleteRide(rideId, false, callback);
    }

    /**
     * Deletes a ride in the database
     * @param rideId
     * @param isOffer
     * @param callback
     */
    private void deleteRide(String rideId, boolean isOffer, Callback<Void> callback) {
        String userId = getCurrentUserId();
        if (userId == null) {
            callback.onError(new IllegalStateException("Sign in before deleting a ride."));
            return;
        }
        if (isBlank(rideId)) {
            callback.onError(new IllegalArgumentException("Ride ID is required."));
            return;
        }

        DatabaseReference ref = isOffer ? offersReference().child(rideId) : requestsReference().child(rideId);
        ref.runTransaction(new Transaction.Handler() {
            @NonNull
            @Override
            public Transaction.Result doTransaction(@NonNull MutableData currentData) {
                RidesDatabase ride = currentData.getValue(RidesDatabase.class);
                if (ride == null) {
                    return Transaction.abort();
                }
                if (!userId.equals(ride.getUserPosted())) {
                    return Transaction.abort();
                }
                if (!STATUS_OPEN.equals(ride.getCurrentStatus())) {
                    return Transaction.abort();
                }

                currentData.setValue(null);
                return Transaction.success(currentData);
            }

            @Override
            public void onComplete(DatabaseError error, boolean committed, DataSnapshot snapshot) {
                if (error != null) {
                    callback.onError(error.toException());
                } else if (!committed) {
                    callback.onError(new IllegalStateException("Could not delete ride."));
                } else {
                    callback.onSuccess(null);
                }
            }
        });
    }

    /**
     * Returns the current user ID
     * @return
     */
    private static String getCurrentUserId() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        return currentUser == null ? null : currentUser.getUid();
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
