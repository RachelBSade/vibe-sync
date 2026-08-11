package com.djconnect.dj;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static com.djconnect.util.UiTestHelpers.clickChildViewWithId;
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
 * End-to-end journey for the DJ persona.
 *
 * Login → role-based routing to the live request queue → accept an incoming
 * song request → open the analytics dashboard.
 *
 * The DJ account already has role "dj" in Firestore, so the app must skip
 * role selection entirely and land on the queue — this is the regression test
 * for the routing bug that used to send every user to the clubber screen.
 */
@RunWith(AndroidJUnit4.class)
@LargeTest
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class DjJourneyTest {

    private static String djUid;
    private static String clubberUid;

    @Rule
    public GrantPermissionRule permissionRule = GrantPermissionRule.grant(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION);

    @BeforeClass
    public static void provisionBackend() throws Exception {
        // The clubber account is created first only to own the seeded request.
        clubberUid = FirebaseTestEnv.ensureAccount(
                FirebaseTestEnv.CLUBBER_EMAIL, FirebaseTestEnv.PASSWORD, "partygoer");
        djUid = FirebaseTestEnv.ensureAccount(
                FirebaseTestEnv.DJ_EMAIL, FirebaseTestEnv.PASSWORD, "dj");

        FirebaseTestEnv.seedCatalogue(djUid);
        FirebaseTestEnv.clearQueue(djUid);
        FirebaseTestEnv.seedPendingRequest(djUid, clubberUid);

        // Start every run from a signed-out state so the login screen is shown.
        FirebaseTestEnv.signOut();
    }

    @AfterClass
    public static void tearDown() {
        FirebaseTestEnv.signOut();
    }

    @Test
    public void step1_appLaunchesOnLoginScreen() {
        try (ActivityScenario<MainActivity> ignored = ActivityScenario.launch(MainActivity.class)) {
            // The original bug: the app never reached this screen.
            waitUntilDisplayed(withId(R.id.loginTitle));
            onView(withId(R.id.emailEditText)).check(matches(isDisplayed()));
            onView(withId(R.id.passwordEditText)).check(matches(isDisplayed()));
            onView(withId(R.id.loginButton)).check(matches(isDisplayed()));
        }
    }

    @Test
    public void step2_djLoginRoutesStraightToRequestQueue() {
        try (ActivityScenario<MainActivity> ignored = ActivityScenario.launch(MainActivity.class)) {
            login(FirebaseTestEnv.DJ_EMAIL, FirebaseTestEnv.PASSWORD);

            // Role "dj" in Firestore must bypass role selection.
            waitUntilDisplayed(withId(R.id.rvRequests));
            onView(withId(R.id.btnCheckIn)).check(matches(isDisplayed()));
            // Bottom navigation becomes visible once the auth flow is over.
            onView(withId(R.id.bottom_nav)).check(matches(isDisplayed()));
        }
    }

    @Test
    public void step3_djSeesAndAcceptsIncomingRequest() {
        try (ActivityScenario<MainActivity> ignored = ActivityScenario.launch(MainActivity.class)) {
            login(FirebaseTestEnv.DJ_EMAIL, FirebaseTestEnv.PASSWORD);
            waitUntilDisplayed(withId(R.id.rvRequests));

            // The seeded request must stream in over the Realtime Database.
            waitUntilDisplayed(withText(FirebaseTestEnv.SEEDED_SONG));
            onView(withText(FirebaseTestEnv.SEEDED_ARTIST)).check(matches(isDisplayed()));

            onView(withId(R.id.rvRequests)).perform(
                    RecyclerViewActions.actionOnItemAtPosition(0,
                            clickChildViewWithId(R.id.btnAccept)));

            // Status flips PENDING → ACCEPTED and is pushed back down to the UI.
            waitUntilDisplayed(withText("ACCEPTED"));
        }
    }

    @Test
    public void step4_djOpensAnalyticsDashboard() {
        try (ActivityScenario<MainActivity> ignored = ActivityScenario.launch(MainActivity.class)) {
            login(FirebaseTestEnv.DJ_EMAIL, FirebaseTestEnv.PASSWORD);
            waitUntilDisplayed(withId(R.id.rvRequests));

            onView(withId(R.id.analyticsFragment)).perform(click());

            waitUntilDisplayed(withId(R.id.tvAnalyticsTitle));
            onView(withId(R.id.pieChartGenres)).check(matches(isDisplayed()));
            onView(withId(R.id.barChartRequests)).check(matches(isDisplayed()));
        }
    }

    // ------------------------------------------------------------- helpers

    private void login(String email, String password) {
        waitUntilDisplayed(withId(R.id.emailEditText));
        onView(withId(R.id.emailEditText)).perform(replaceText(email), closeSoftKeyboard());
        onView(withId(R.id.passwordEditText)).perform(replaceText(password), closeSoftKeyboard());
        onView(withId(R.id.loginButton)).perform(click());
    }
}
