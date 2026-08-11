package com.djconnect.util;

import android.util.Log;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Creates the accounts and seed data the UI journeys depend on.
 *
 * The tests are written to be self-contained: they provision their own DJ and
 * partygoer accounts, their own club, DJ profiles and pending song requests.
 * That means the suite can run on a clean Test Lab device with no manual
 * console setup, and it re-runs safely (every write is idempotent).
 *
 * All calls block with Tasks.await(), which is safe here because
 * instrumentation @BeforeClass/@Before run off the main thread.
 */
public final class FirebaseTestEnv {

    private static final String TAG = "FirebaseTestEnv";
    private static final long OP_TIMEOUT_SECONDS = 45;

    // Fixed credentials so runs are reproducible and reviewable in the console.
    public static final String DJ_EMAIL = "dj.test@vibesync.app";
    public static final String CLUBBER_EMAIL = "clubber.test@vibesync.app";
    public static final String PASSWORD = "Test123456";

    public static final String CLUB_ID = "club_neon_garden";
    public static final String CLUB_NAME = "Neon Garden";

    public static final String SEEDED_SONG = "Strobe";
    public static final String SEEDED_ARTIST = "Deadmau5";

    private FirebaseTestEnv() {
    }

    // ------------------------------------------------------------- accounts

    /**
     * Signs in as the given account, creating it first if it does not exist,
     * then makes sure users/{uid} carries the expected role.
     *
     * @return the account's UID
     */
    public static String ensureAccount(String email, String password, String role)
            throws Exception {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        auth.signOut();

        FirebaseUser user;
        try {
            AuthResult result = await(auth.signInWithEmailAndPassword(email, password));
            user = result.getUser();
        } catch (Exception signInFailed) {
            Log.i(TAG, "Sign-in failed for " + email + ", creating account", signInFailed);
            AuthResult result = await(auth.createUserWithEmailAndPassword(email, password));
            user = result.getUser();
        }

        if (user == null) {
            throw new IllegalStateException("Authentication returned no user for " + email
                    + ". Check that Email/Password is enabled in Firebase Console "
                    + "→ Authentication → Sign-in method.");
        }

        Map<String, Object> profile = new HashMap<>();
        profile.put("user_id", user.getUid());
        profile.put("email", email);
        profile.put("role", role);
        await(FirebaseFirestore.getInstance()
                .collection("users").document(user.getUid())
                .set(profile, SetOptions.merge()));

        return user.getUid();
    }

    /** Clears any cached session so the app always starts on the login screen. */
    public static void signOut() {
        FirebaseAuth.getInstance().signOut();
    }

    // ----------------------------------------------------------- seed data

    /**
     * Writes the DJ profile for the account under test.
     *
     * Deliberately written to satisfy the production security rules rather
     * than requiring them to be relaxed:
     *
     *  - djs/{djId} allows a write only when request.auth.uid == djId, so we
     *    only ever write the signed-in DJ's own document (the caller must be
     *    signed in as the DJ).
     *  - clubs/* is admin-only (allow write: if false), so the club is a
     *    best-effort write: if the rules reject it the tests carry on, since
     *    no assertion depends on a club existing.
     */
    public static void seedCatalogue(String djUid) throws Exception {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        FirebaseUser current = FirebaseAuth.getInstance().getCurrentUser();
        if (current == null || !current.getUid().equals(djUid)) {
            throw new IllegalStateException(
                    "seedCatalogue() must run while signed in as the DJ account, "
                            + "because djs/{djId} is writable only by that DJ.");
        }

        await(db.collection("djs").document(djUid)
                .set(dj(djUid, "DJ Test Pilot",
                        "Headline resident at Neon Garden. Deep house and melodic techno.",
                        4.8, true)));

        // Admin-only under the production rules — nice to have, never required.
        try {
            Map<String, Object> club = new LinkedHashMap<>();
            club.put("club_id", CLUB_ID);
            club.put("name", CLUB_NAME);
            club.put("address", "12 Rothschild Blvd, Tel Aviv");
            club.put("latitude", 32.0631);
            club.put("longitude", 34.7708);
            club.put("image_url", "");
            await(db.collection("clubs").document(CLUB_ID).set(club));
        } catch (Exception adminOnly) {
            Log.i(TAG, "Skipping club seed — clubs/ is admin-only, which is expected.");
        }
    }

    private static Map<String, Object> dj(String id, String name, String bio,
                                          double rating, boolean live) {
        Map<String, Object> dj = new LinkedHashMap<>();
        dj.put("dj_id", id);
        dj.put("name", name);
        dj.put("bio", bio);
        dj.put("genres", Arrays.asList("House", "Techno", "Trance"));
        dj.put("rating", rating);
        dj.put("is_live", live);
        dj.put("current_club_id", CLUB_ID);
        dj.put("profile_image_url", "");
        return dj;
    }

    /**
     * Puts one PENDING request in the DJ's live queue so the DJ journey has
     * something to accept. Written to the same Realtime Database path the app
     * uses: requests/{djId}/{requestId}.
     */
    public static void seedPendingRequest(String djUid, String clubberUid) throws Exception {
        String requestId = "seeded_request_1";

        Map<String, Object> request = new LinkedHashMap<>();
        request.put("request_id", requestId);
        request.put("clubber_id", clubberUid);
        request.put("dj_id", djUid);
        request.put("song_title", SEEDED_SONG);
        request.put("artist_name", SEEDED_ARTIST);
        request.put("timestamp", System.currentTimeMillis());
        request.put("status", "PENDING");
        request.put("vote_count", 3);
        request.put("genre", "Techno");
        request.put("message", "Please play this one!");

        await(FirebaseDatabase.getInstance()
                .getReference("requests").child(djUid).child(requestId)
                .setValue(request));
    }

    /** Removes the seeded queue entry so re-runs start from a known state. */
    public static void clearQueue(String djUid) {
        try {
            await(FirebaseDatabase.getInstance()
                    .getReference("requests").child(djUid).removeValue());
        } catch (Exception e) {
            Log.w(TAG, "Could not clear queue for " + djUid, e);
        }
    }

    // --------------------------------------------------------------- utils

    private static <T> T await(@NonNull Task<T> task) throws Exception {
        try {
            return Tasks.await(task, OP_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (Exception e) {
            throw new IllegalStateException(
                    "Firebase operation failed. If this is a PERMISSION_DENIED, relax the "
                            + "Firestore/Realtime Database rules for the test collections "
                            + "(users, djs, clubs, requests) to allow authenticated writes. "
                            + "Cause: " + e, e);
        }
    }
}
