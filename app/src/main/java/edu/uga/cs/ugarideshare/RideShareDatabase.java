package edu.uga.cs.ugarideshare;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.sqlite.SQLiteStatement;
import android.util.Base64;

import java.security.GeneralSecurityException;
import java.security.SecureRandom;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class RideShareDatabase extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "uga_rideshare.db";
    public static final int DATABASE_VERSION = 3;
    private static final int PASSWORD_HASH_ITERATIONS = 120_000;
    private static final int PASSWORD_SALT_BYTES = 16;
    private static final int PASSWORD_HASH_BITS = 256;

    public static final String USERS_TABLE = "users";
    public static final String RIDES_TABLE = "rides";

    public static final String USER_ID = "user_id";
    public static final String USERNAME = "username";
    public static final String EMAIL = "email";
    public static final String PASSWORD = "password";
    public static final String CREDITS = "credits";

    public static final String RIDE_ID = "ride_id";
    public static final String USER_POSTED = "user_posted";
    public static final String TYPE = "type";
    public static final String PICKUP_LOCATION = "pickup_location";
    public static final String DROPOFF_LOCATION = "dropoff_location";
    public static final String RIDE_DATE = "ride_date";
    public static final String RIDE_TIME = "ride_time";
    public static final String COST = "cost";
    public static final String STATUS = "status";
    public static final String USER_ACCEPTED = "user_accepted";

    private static final String RIDE_TYPE_OFFER = "offer";
    private static final String RIDE_TYPE_REQUEST = "request";
    private static final String RIDE_STATUS_OPEN = "open";
    private static final String RIDE_STATUS_ACCEPTED = "accepted";

    private static final String CREATE_USERS_TABLE =
            "CREATE TABLE " + USERS_TABLE + " (" +
                    USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    USERNAME + " TEXT NOT NULL UNIQUE CHECK(length(trim(" + USERNAME + ")) > 0), " +
                    EMAIL + " TEXT NOT NULL UNIQUE CHECK(length(trim(" + EMAIL + ")) > 0), " +
                    PASSWORD + " TEXT NOT NULL CHECK(length(" + PASSWORD + ") > 0), " +
                    CREDITS + " REAL NOT NULL DEFAULT 0 CHECK(" + CREDITS + " >= 0)" +
                    ")";

    private static final String CREATE_RIDES_TABLE =
            "CREATE TABLE " + RIDES_TABLE + " (" +
                    RIDE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    USER_POSTED + " INTEGER NOT NULL REFERENCES " + USERS_TABLE + "(" + USER_ID + ") ON DELETE CASCADE, " +
                    TYPE + " TEXT NOT NULL CHECK(" + TYPE + " IN ('offer', 'request')), " +
                    PICKUP_LOCATION + " TEXT NOT NULL CHECK(length(trim(" + PICKUP_LOCATION + ")) > 0), " +
                    DROPOFF_LOCATION + " TEXT NOT NULL CHECK(length(trim(" + DROPOFF_LOCATION + ")) > 0), " +
                    RIDE_DATE + " TEXT NOT NULL CHECK(length(trim(" + RIDE_DATE + ")) > 0), " +
                    RIDE_TIME + " TEXT NOT NULL CHECK(length(trim(" + RIDE_TIME + ")) > 0), " +
                    COST + " REAL NOT NULL DEFAULT 0 CHECK(" + COST + " >= 0), " +
                    STATUS + " TEXT NOT NULL DEFAULT 'open' CHECK(" + STATUS + " IN ('accepted', 'open')), " +
                    USER_ACCEPTED + " INTEGER REFERENCES " + USERS_TABLE + "(" + USER_ID + "), " +
                    "CHECK((" + STATUS + " = 'open' AND " + USER_ACCEPTED + " IS NULL) OR " +
                    "(" + STATUS + " = 'accepted' AND " + USER_ACCEPTED + " IS NOT NULL))" +
                    ")";

    public RideShareDatabase(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    public long registerUser(String username, String email, String password) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username must not be empty");
        }
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email must not be empty");
        }
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password must not be empty");
        }

        ContentValues values = new ContentValues();
        values.put(USERNAME, username.trim());
        values.put(EMAIL, email.trim());
        values.put(PASSWORD, hashPassword(password));
        return getWritableDatabase().insertOrThrow(USERS_TABLE, null, values);
    }

    public long postRideOffer(long userPosted, String pickupLocation, String dropoffLocation,
                              String rideDate, String rideTime) {
        return postRideOffer(userPosted, pickupLocation, dropoffLocation, rideDate, rideTime, 0);
    }

    public long postRideOffer(long userPosted, String pickupLocation, String dropoffLocation,
                              String rideDate, String rideTime, double cost) {
        return insertRide(userPosted, RIDE_TYPE_OFFER, pickupLocation, dropoffLocation,
                rideDate, rideTime, cost);
    }

    public long postRideOffer(long userPosted, String pickupLocation, String dropoffLocation) {
        return postRideOffer(userPosted, pickupLocation, dropoffLocation, "Not specified", "Not specified");
    }

    public long postRideRequest(long userPosted, String pickupLocation, String dropoffLocation,
                                String rideDate, String rideTime) {
        return postRideRequest(userPosted, pickupLocation, dropoffLocation, rideDate, rideTime, 0);
    }

    public long postRideRequest(long userPosted, String pickupLocation, String dropoffLocation,
                                String rideDate, String rideTime, double cost) {
        return insertRide(userPosted, RIDE_TYPE_REQUEST, pickupLocation, dropoffLocation,
                rideDate, rideTime, cost);
    }

    public long postRideRequest(long userPosted, String pickupLocation, String dropoffLocation) {
        return postRideRequest(userPosted, pickupLocation, dropoffLocation, "Not specified", "Not specified");
    }

    public int updateRideOffer(long rideId, long userPosted, String pickupLocation,
                               String dropoffLocation, String rideDate, String rideTime) {
        return updateUnacceptedRide(rideId, userPosted, RIDE_TYPE_OFFER,
                pickupLocation, dropoffLocation, rideDate, rideTime, null);
    }

    public int updateRideOffer(long rideId, long userPosted, String pickupLocation,
                               String dropoffLocation, String rideDate, String rideTime,
                               double cost) {
        return updateUnacceptedRide(rideId, userPosted, RIDE_TYPE_OFFER,
                pickupLocation, dropoffLocation, rideDate, rideTime, cost);
    }

    public int updateRideRequest(long rideId, long userPosted, String pickupLocation,
                                 String dropoffLocation, String rideDate, String rideTime) {
        return updateUnacceptedRide(rideId, userPosted, RIDE_TYPE_REQUEST,
                pickupLocation, dropoffLocation, rideDate, rideTime, null);
    }

    public int updateRideRequest(long rideId, long userPosted, String pickupLocation,
                                 String dropoffLocation, String rideDate, String rideTime,
                                 double cost) {
        return updateUnacceptedRide(rideId, userPosted, RIDE_TYPE_REQUEST,
                pickupLocation, dropoffLocation, rideDate, rideTime, cost);
    }

    public int addUserCredits(long userId, double amount) {
        validateCreditAmount(amount);
        return adjustUserCredits(userId, amount);
    }

    public int subtractUserCredits(long userId, double amount) {
        validateCreditAmount(amount);
        return adjustUserCredits(userId, -amount);
    }

    private static void validateCreditAmount(double amount) {
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("Credit amount must be a finite positive value");
        }
    }

    private int adjustUserCredits(long userId, double amount) {
        if (userId <= 0) {
            throw new IllegalArgumentException("User ID must be positive");
        }

        SQLiteStatement statement = getWritableDatabase().compileStatement(
                "UPDATE " + USERS_TABLE +
                        " SET " + CREDITS + " = " + CREDITS + " + ?" +
                        " WHERE " + USER_ID + " = ? AND " + CREDITS + " + ? >= 0");
        statement.bindDouble(1, amount);
        statement.bindLong(2, userId);
        statement.bindDouble(3, amount);
        return statement.executeUpdateDelete();
    }

    public int deleteRideOffer(long rideId, long userPosted) {
        return deleteUnacceptedRide(rideId, userPosted, RIDE_TYPE_OFFER);
    }

    public int deleteRideRequest(long rideId, long userPosted) {
        return deleteUnacceptedRide(rideId, userPosted, RIDE_TYPE_REQUEST);
    }

    public int acceptRideOffer(long rideId, long userAccepted) {
        return acceptRide(rideId, userAccepted, RIDE_TYPE_OFFER);
    }

    public int acceptRideRequest(long rideId, long userAccepted) {
        return acceptRide(rideId, userAccepted, RIDE_TYPE_REQUEST);
    }

    private int acceptRide(long rideId, long userAccepted, String type) {
        if (rideId <= 0) {
            throw new IllegalArgumentException("Ride ID must be positive");
        }
        if (userAccepted <= 0) {
            throw new IllegalArgumentException("Accepting user ID must be positive");
        }

        ContentValues values = new ContentValues();
        values.put(STATUS, RIDE_STATUS_ACCEPTED);
        values.put(USER_ACCEPTED, userAccepted);

        return getWritableDatabase().update(
                RIDES_TABLE,
                values,
                RIDE_ID + " = ? AND " +
                        TYPE + " = ? AND " +
                        STATUS + " = ? AND " +
                        USER_ACCEPTED + " IS NULL AND " +
                        USER_POSTED + " != ?",
                new String[]{
                        String.valueOf(rideId),
                        type,
                        RIDE_STATUS_OPEN,
                        String.valueOf(userAccepted)
                });
    }

    private int deleteUnacceptedRide(long rideId, long userPosted, String type) {
        if (rideId <= 0) {
            throw new IllegalArgumentException("Ride ID must be positive");
        }
        if (userPosted <= 0) {
            throw new IllegalArgumentException("Posting user ID must be positive");
        }

        return getWritableDatabase().delete(
                RIDES_TABLE,
                RIDE_ID + " = ? AND " +
                        USER_POSTED + " = ? AND " +
                        TYPE + " = ? AND " +
                        STATUS + " = ? AND " +
                        USER_ACCEPTED + " IS NULL",
                new String[]{
                        String.valueOf(rideId),
                        String.valueOf(userPosted),
                        type,
                        RIDE_STATUS_OPEN
                });
    }

    private int updateUnacceptedRide(long rideId, long userPosted, String type,
                                     String pickupLocation, String dropoffLocation,
                                     String rideDate, String rideTime, Double cost) {
        if (rideId <= 0) {
            throw new IllegalArgumentException("Ride ID must be positive");
        }
        if (userPosted <= 0) {
            throw new IllegalArgumentException("Posting user ID must be positive");
        }
        if (pickupLocation == null || pickupLocation.trim().isEmpty()) {
            throw new IllegalArgumentException("Pickup location must not be empty");
        }
        if (dropoffLocation == null || dropoffLocation.trim().isEmpty()) {
            throw new IllegalArgumentException("Dropoff location must not be empty");
        }
        if (rideDate == null || rideDate.trim().isEmpty()) {
            throw new IllegalArgumentException("Ride date must not be empty");
        }
        if (rideTime == null || rideTime.trim().isEmpty()) {
            throw new IllegalArgumentException("Ride time must not be empty");
        }
        if (cost != null) {
            validateCost(cost);
        }

        ContentValues values = new ContentValues();
        values.put(PICKUP_LOCATION, pickupLocation.trim());
        values.put(DROPOFF_LOCATION, dropoffLocation.trim());
        values.put(RIDE_DATE, rideDate.trim());
        values.put(RIDE_TIME, rideTime.trim());
        if (cost != null) {
            values.put(COST, cost);
        }

        return getWritableDatabase().update(
                RIDES_TABLE,
                values,
                RIDE_ID + " = ? AND " +
                        USER_POSTED + " = ? AND " +
                        TYPE + " = ? AND " +
                        STATUS + " = ? AND " +
                        USER_ACCEPTED + " IS NULL",
                new String[]{
                        String.valueOf(rideId),
                        String.valueOf(userPosted),
                        type,
                        RIDE_STATUS_OPEN
                });
    }

    private long insertRide(long userPosted, String type, String pickupLocation,
                            String dropoffLocation, String rideDate, String rideTime,
                            double cost) {
        if (userPosted <= 0) {
            throw new IllegalArgumentException("Posting user ID must be positive");
        }
        if (pickupLocation == null || pickupLocation.trim().isEmpty()) {
            throw new IllegalArgumentException("Pickup location must not be empty");
        }
        if (dropoffLocation == null || dropoffLocation.trim().isEmpty()) {
            throw new IllegalArgumentException("Dropoff location must not be empty");
        }
        if (rideDate == null || rideDate.trim().isEmpty()) {
            throw new IllegalArgumentException("Ride date must not be empty");
        }
        if (rideTime == null || rideTime.trim().isEmpty()) {
            throw new IllegalArgumentException("Ride time must not be empty");
        }
        validateCost(cost);

        ContentValues values = new ContentValues();
        values.put(USER_POSTED, userPosted);
        values.put(TYPE, type);
        values.put(PICKUP_LOCATION, pickupLocation.trim());
        values.put(DROPOFF_LOCATION, dropoffLocation.trim());
        values.put(RIDE_DATE, rideDate.trim());
        values.put(RIDE_TIME, rideTime.trim());
        values.put(COST, cost);
        values.put(STATUS, RIDE_STATUS_OPEN);
        values.putNull(USER_ACCEPTED);
        return getWritableDatabase().insertOrThrow(RIDES_TABLE, null, values);
    }

    private static void validateCost(double cost) {
        if (Double.isNaN(cost) || Double.isInfinite(cost) || cost < 0) {
            throw new IllegalArgumentException("Ride cost must be a finite nonnegative value");
        }
    }

    private static String hashPassword(String password) {
        byte[] salt = new byte[PASSWORD_SALT_BYTES];
        new SecureRandom().nextBytes(salt);

        PBEKeySpec keySpec = new PBEKeySpec(
                password.toCharArray(), salt, PASSWORD_HASH_ITERATIONS, PASSWORD_HASH_BITS);
        try {
            byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1")
                    .generateSecret(keySpec)
                    .getEncoded();
            return "pbkdf2_sha1$" + PASSWORD_HASH_ITERATIONS + "$" +
                    Base64.encodeToString(salt, Base64.NO_WRAP) + "$" +
                    Base64.encodeToString(hash, Base64.NO_WRAP);
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Unable to hash the user password", exception);
        } finally {
            keySpec.clearPassword();
        }
    }

    @Override
    public void onConfigure(SQLiteDatabase database) {
        database.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase database) {
        database.execSQL(CREATE_USERS_TABLE);
        database.execSQL(CREATE_RIDES_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase database, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            database.execSQL("ALTER TABLE " + RIDES_TABLE +
                    " ADD COLUMN " + RIDE_DATE +
                    " TEXT NOT NULL DEFAULT ''");
            database.execSQL("ALTER TABLE " + RIDES_TABLE +
                    " ADD COLUMN " + RIDE_TIME +
                    " TEXT NOT NULL DEFAULT ''");
        }
        if (oldVersion < 3) {
            database.execSQL("ALTER TABLE " + USERS_TABLE +
                    " ADD COLUMN " + CREDITS +
                    " REAL NOT NULL DEFAULT 0 CHECK(" + CREDITS + " >= 0)");
            database.execSQL("ALTER TABLE " + RIDES_TABLE +
                    " ADD COLUMN " + COST +
                    " REAL NOT NULL DEFAULT 0 CHECK(" + COST + " >= 0)");
        }
    }
}