package com.djconnect.requests;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static com.djconnect.util.UiTestHelpers.waitUntilDisplayed;

import android.Manifest;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.contrib.RecyclerViewActions;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;
import androidx.test.rule.GrantPermissionRule;

import com.djconnect.R;
import com.djconnect.ui.discover.MainActivity;
import com.djconnect.util.FirebaseTestEnv;

import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.FixMethodOrder;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;

/**
 * End-to-end journey for the clubber (partygoer) persona.
 *
 * Login → role-based routing to DJ discovery → open a DJ profile →
 * send a song request through the bottom-sheet form.
 *
 * Mirrors {@code DjJourneyTest} from the other side of the app: the request
 * this test sends is the same kind of record the DJ queue consumes.
 */
@RunWith(AndroidJUnit4.class)
@LargeTest
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class SendRequestTest {

    private static final String SONG = "One More Time";
    private static final String ARTIST = "Daft Punk";

    private static String djUid;

    @Rule
    public GrantPermissionRule permissionRule = GrantPermissionRule.grant(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION);

    @BeforeClass
    public static void provisionBackend() throws Exception {
        djUid = FirebaseTestEnv.ensureAccount(
                FirebaseTestEnv.DJ_EMAIL, FirebaseTestEnv.PASSWORD, "dj");
        FirebaseTestEnv.seedCatalogue(djUid);

        FirebaseTestEnv.ensureAccount(
                FirebaseTestEnv.CLUBBER_EMAIL, FirebaseTestEnv.PASSWORD, "partygoer");

        FirebaseTestEnv.signOut();
    }

    @AfterClass
    public static void tearDown() {
        FirebaseTestEnv.signOut();
    }

    @Test
    public void step1_clubberLoginRoutesToDjDiscovery() {
        try (ActivityScenario<MainActivity> ignored = ActivityScenario.launch(MainActivity.class)) {
            login();

            // Role "partygoer" must route here, not to the DJ queue.
            waitUntilDisplayed(withId(R.id.rvDjs));
            onView(withId(R.id.bottom_nav)).check(matches(isDisplayed()));
        }
    }

    @Test
    public void step2_clubberOpensDjProfile() {
        try (ActivityScenario<MainActivity> ignored = ActivityScenario.launch(MainActivity.class)) {
            login();
            openFirstDj();

            waitUntilDisplayed(withId(R.id.tvDjDetailName));
            onView(withId(R.id.tvDjBio)).check(matches(isDisplayed()));
            onView(withId(R.id.fabSendRequest)).check(matches(isDisplayed()));
        }
    }

    @Test
    public void step3_clubberSendsSongRequest() {
        try (ActivityScenario<MainActivity> ignored = ActivityScenario.launch(MainActivity.class)) {
            login();
            openFirstDj();

            waitUntilDisplayed(withId(R.id.fabSendRequest));
            onView(withId(R.id.fabSendRequest)).perform(click());

            // Bottom-sheet request form.
            waitUntilDisplayed(withId(R.id.etSongTitle));
            onView(withId(R.id.etSongTitle)).perform(replaceText(SONG), closeSoftKeyboard());
            onView(withId(R.id.etArtistName)).perform(replaceText(ARTIST), closeSoftKeyboard());
            onView(withId(R.id.actvGenre)).perform(replaceText("House"), closeSoftKeyboard());
            onView(withId(R.id.etMessage))
                    .perform(replaceText("For my friend's birthday"), closeSoftKeyboard());

            onView(withId(R.id.btnSubmitRequest)).perform(click());

            // The sheet dismisses on success and the new request appears in the
            // DJ's public queue on the profile screen.
            waitUntilDisplayed(withText(SONG));
        }
    }

    @Test
    public void step4_requestFormRejectsEmptyFields() {
        try (ActivityScenario<MainActivity> ignored = ActivityScenario.launch(MainActivity.class)) {
            login();
            openFirstDj();

            waitUntilDisplayed(withId(R.id.fabSendRequest));
            onView(withId(R.id.fabSendRequest)).perform(click());

            waitUntilDisplayed(withId(R.id.btnSubmitRequest));
            onView(withId(R.id.btnSubmitRequest)).perform(click());

            // Nothing was submitted, so the form is still on screen.
            onView(withId(R.id.etSongTitle)).check(matches(isDisplayed()));
        }
    }

    // ------------------------------------------------------------- helpers

    private void login() {
        waitUntilDisplayed(withId(R.id.emailEditText));
        onView(withId(R.id.emailEditText))
                .perform(replaceText(FirebaseTestEnv.CLUBBER_EMAIL), closeSoftKeyboard());
        onView(withId(R.id.passwordEditText))
                .perform(replaceText(FirebaseTestEnv.PASSWORD), closeSoftKeyboard());
        onView(withId(R.id.loginButton)).perform(click());
    }

    private void openFirstDj() {
        // Waits for the Firestore → Room → LiveData chain to populate the list.
        waitUntilDisplayed(withId(R.id.rvDjs));
        waitUntilDisplayed(withId(R.id.tvDjName));
        onView(withId(R.id.rvDjs))
                .perform(RecyclerViewActions.actionOnItemAtPosition(0, click()));
    }
}
