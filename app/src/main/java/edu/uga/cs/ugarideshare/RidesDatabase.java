package edu.uga.cs.ugarideshare;

import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.Exclude;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class RidesDatabase {

    public static final String COLLECTION_NAME = "rides";
    public static final String TYPE_OFFER = "offer";
    public static final String TYPE_REQUEST = "request";
    public static final String STATUS_OPEN = "open";
    public static final String STATUS_ACCEPTED = "accepted";
    public static final String STATUS_COMPLETED = "completed";

    public static final String USER_POSTED = "userPosted";
    public static final String DATE_POSTED = "datePosted";
    public static final String TIME_POSTED = "timePosted";
    public static final String TYPE = "type";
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
    private String type;
    private String pickupLocation;
    private String dropoffLocation;
    private String rideDate;
    private String rideTime;
    private double cost;
    private String currentStatus;
    private String userAccepted;

    public interface Callback<T> {
        void onSuccess(T result);

        void onError(Exception exception);
    }

    public RidesDatabase() {
    }

    private static CollectionReference collection() {
        return FirebaseFirestore.getInstance().collection(COLLECTION_NAME);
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

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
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

    private Map<String, Object> toMap() {
        Map<String, Object> data = new HashMap<>();
        data.put(USER_POSTED, userPosted);
        data.put(DATE_POSTED, datePosted);
        data.put(TIME_POSTED, timePosted);
        data.put(TYPE, type);
        data.put(PICKUP_LOCATION, pickupLocation);
        data.put(DROPOFF_LOCATION, dropoffLocation);
        data.put(RIDE_DATE, rideDate);
        data.put(RIDE_TIME, rideTime);
        data.put(COST, cost);
        data.put(CURRENT_STATUS, currentStatus);
        data.put(USER_ACCEPTED, userAccepted);
        return data;
    }

    public void postRideOffer(String pickupLocation, String dropoffLocation,
                              String rideDate, String rideTime, double cost,
                              Callback<Void> callback) {
        createRide(TYPE_OFFER, pickupLocation, dropoffLocation, rideDate, rideTime, cost, callback);
    }

    public void postRideRequest(String pickupLocation, String dropoffLocation,
                                String rideDate, String rideTime, double cost,
                                Callback<Void> callback) {
        createRide(TYPE_REQUEST, pickupLocation, dropoffLocation, rideDate, rideTime, cost, callback);
    }

    public void updateRide(String rideId, String type, String pickupLocation,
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
        if (!TYPE_OFFER.equals(type) && !TYPE_REQUEST.equals(type)) {
            callback.onError(new IllegalArgumentException("Ride type must be offer or request."));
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

        DocumentReference rideReference = collection().document(rideId);
        FirebaseFirestore.getInstance().runTransaction(transaction -> {
                    DocumentSnapshot ride = transaction.get(rideReference);
                    if (!ride.exists()) {
                        throw new IllegalStateException("Ride not found.");
                    }
                    if (!userId.equals(ride.getString(USER_POSTED))) {
                        throw new IllegalStateException("Only the ride owner can update it.");
                    }
                    if (!type.equals(ride.getString(TYPE))) {
                        throw new IllegalStateException("Ride type does not match.");
                    }
                    if (!STATUS_OPEN.equals(ride.getString(CURRENT_STATUS))) {
                        throw new IllegalStateException("Only open rides can be updated.");
                    }

                    transaction.update(rideReference,
                            PICKUP_LOCATION, pickupLocation.trim(),
                            DROPOFF_LOCATION, dropoffLocation.trim(),
                            RIDE_DATE, rideDate.trim(),
                            RIDE_TIME, rideTime.trim(),
                            COST, cost);
                    return null;
                })
                .addOnSuccessListener(unused -> callback.onSuccess(null))
                .addOnFailureListener(callback::onError);
    }

    private void createRide(String type, String pickupLocation, String dropoffLocation,
                            String rideDate, String rideTime, double cost, Callback<Void> callback) {
        String userId = getCurrentUserId();
        if (userId == null) {
            callback.onError(new IllegalStateException("Sign in before posting a ride."));
            return;
        }
        if (!TYPE_OFFER.equals(type) && !TYPE_REQUEST.equals(type)) {
            callback.onError(new IllegalArgumentException("Ride type must be offer or request."));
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
        ride.setType(type);
        ride.setPickupLocation(pickupLocation.trim());
        ride.setDropoffLocation(dropoffLocation.trim());
        ride.setRideDate(rideDate.trim());
        ride.setRideTime(rideTime.trim());
        ride.setCost(cost);
        ride.setCurrentStatus(STATUS_OPEN);
        ride.setUserAccepted(null);

        collection()
                .add(ride.toMap())
                .addOnSuccessListener(documentReference -> callback.onSuccess(null))
                .addOnFailureListener(callback::onError);
    }

    public void loadRides(String type, Callback<List<RidesDatabase>> callback) {
        if (!TYPE_OFFER.equals(type) && !TYPE_REQUEST.equals(type)) {
            callback.onError(new IllegalArgumentException("Ride type must be offer or request."));
            return;
        }
        if (getCurrentUserId() == null) {
            callback.onError(new IllegalStateException("Sign in to view rides."));
            return;
        }

        collection()
                .whereEqualTo(TYPE, type)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<RidesDatabase> rides = new ArrayList<>();
                    for (QueryDocumentSnapshot document : querySnapshot) {
                        RidesDatabase ride = document.toObject(RidesDatabase.class);
                        ride.setId(document.getId());
                        rides.add(ride);
                    }
                    callback.onSuccess(rides);
                })
                .addOnFailureListener(callback::onError);
    }

    public void acceptRideOffer(String rideId, Callback<Void> callback) {
        updateRideStatus(rideId, STATUS_ACCEPTED, TYPE_OFFER, callback);
    }

    public void acceptRideRequest(String rideId, Callback<Void> callback) {
        updateRideStatus(rideId, STATUS_ACCEPTED, TYPE_REQUEST, callback);
    }

    public void confirmRide(String rideId, Callback<Void> callback) {
        updateRideStatus(rideId, STATUS_COMPLETED, null, callback);
    }

    private void updateRideStatus(String rideId, String newStatus, String type,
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
        if (type != null && !TYPE_OFFER.equals(type) && !TYPE_REQUEST.equals(type)) {
            callback.onError(new IllegalArgumentException("Ride type must be offer or request."));
            return;
        }

        DocumentReference rideReference = collection().document(rideId);
        FirebaseFirestore.getInstance().runTransaction(transaction -> {
                    DocumentSnapshot ride = transaction.get(rideReference);
                    if (!ride.exists()) {
                        throw new IllegalStateException("Ride not found.");
                    }
                    if (type != null && !type.equals(ride.getString(TYPE))) {
                        throw new IllegalStateException("Ride type does not match.");
                    }

                    String ownerId = ride.getString(USER_POSTED);
                    String acceptedUserId = ride.getString(USER_ACCEPTED);
                    String currentStatus = ride.getString(CURRENT_STATUS);

                    if (STATUS_ACCEPTED.equals(newStatus)) {
                        if (!STATUS_OPEN.equals(currentStatus)) {
                            throw new IllegalStateException("Only open rides can be accepted.");
                        }
                        if (userId.equals(ownerId)) {
                            throw new IllegalStateException("You cannot accept your own ride.");
                        }
                        transaction.update(rideReference,
                                CURRENT_STATUS, STATUS_ACCEPTED,
                                USER_ACCEPTED, userId);
                    } else {
                        if (!STATUS_ACCEPTED.equals(currentStatus)) {
                            throw new IllegalStateException("Only accepted rides can be completed.");
                        }
                        if (!userId.equals(ownerId) && !userId.equals(acceptedUserId)) {
                            throw new IllegalStateException("Only ride participants can complete a ride.");
                        }
                        transaction.update(rideReference, CURRENT_STATUS, STATUS_COMPLETED);
                    }
                    return null;
                })
                .addOnSuccessListener(unused -> callback.onSuccess(null))
                .addOnFailureListener(callback::onError);
    }

    public void deleteRideOffer(String rideId, Callback<Void> callback) {
        deleteRide(rideId, TYPE_OFFER, callback);
    }

    public void deleteRideRequest(String rideId, Callback<Void> callback) {
        deleteRide(rideId, TYPE_REQUEST, callback);
    }

    private void deleteRide(String rideId, String type, Callback<Void> callback) {
        String userId = getCurrentUserId();
        if (userId == null) {
            callback.onError(new IllegalStateException("Sign in before deleting a ride."));
            return;
        }
        if (isBlank(rideId)) {
            callback.onError(new IllegalArgumentException("Ride ID is required."));
            return;
        }
        if (type != null && !TYPE_OFFER.equals(type) && !TYPE_REQUEST.equals(type)) {
            callback.onError(new IllegalArgumentException("Ride type must be offer or request."));
            return;
        }

        DocumentReference rideReference = collection().document(rideId);
        FirebaseFirestore.getInstance().runTransaction(transaction -> {
                    DocumentSnapshot ride = transaction.get(rideReference);
                    if (!ride.exists()) {
                        throw new IllegalStateException("Ride not found.");
                    }
                    if (!userId.equals(ride.getString(USER_POSTED))) {
                        throw new IllegalStateException("Only the ride owner can delete it.");
                    }
                    if (!STATUS_OPEN.equals(ride.getString(CURRENT_STATUS))) {
                        throw new IllegalStateException("Only open rides can be deleted.");
                    }
                    if (type != null && !type.equals(ride.getString(TYPE))) {
                        throw new IllegalStateException("Ride type does not match.");
                    }

                    transaction.delete(rideReference);
                    return null;
                })
                .addOnSuccessListener(unused -> callback.onSuccess(null))
                .addOnFailureListener(callback::onError);
    }

    private static String getCurrentUserId() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        return currentUser == null ? null : currentUser.getUid();
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
