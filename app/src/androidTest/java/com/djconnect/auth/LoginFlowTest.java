package com.djconnect.auth;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.hasDescendant;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static com.djconnect.util.UiTestHelpers.waitUntilDisplayed;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.MediumTest;

import com.djconnect.R;
import com.djconnect.ui.discover.MainActivity;
import com.djconnect.util.FirebaseTestEnv;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Authentication screen behaviour that needs no backend: startup destination,
 * client-side validation and navigation between login and registration.
 *
 * Kept free of network calls so it stays fast and cannot flake — the
 * journey tests cover the Firebase-dependent paths.
 */
@RunWith(AndroidJUnit4.class)
@MediumTest
public class LoginFlowTest {

    @Before
    public void signOutFirst() {
        // A cached session would route past the login screen by design.
        FirebaseTestEnv.signOut();
    }

    @Test
    public void appStartsOnLoginScreen() {
        try (ActivityScenario<MainActivity> ignored = ActivityScenario.launch(MainActivity.class)) {
            waitUntilDisplayed(withId(R.id.loginTitle));
            onView(withId(R.id.emailEditText)).check(matches(isDisplayed()));
            onView(withId(R.id.passwordEditText)).check(matches(isDisplayed()));
            onView(withId(R.id.loginButton)).check(matches(isDisplayed()));
            onView(withId(R.id.googleLoginButton)).check(matches(isDisplayed()));
        }
    }

    @Test
    public void emptyFieldsShowInlineErrors() {
        try (ActivityScenario<MainActivity> ignored = ActivityScenario.launch(MainActivity.class)) {
            waitUntilDisplayed(withId(R.id.loginButton));
            onView(withId(R.id.loginButton)).perform(click());

            onView(withId(R.id.emailLayout))
                    .check(matches(hasDescendant(withText(R.string.error_email_required))));
            onView(withId(R.id.passwordLayout))
                    .check(matches(hasDescendant(withText(R.string.error_password_required))));
        }
    }

    @Test
    public void malformedEmailIsRejected() {
        try (ActivityScenario<MainActivity> ignored = ActivityScenario.launch(MainActivity.class)) {
            waitUntilDisplayed(withId(R.id.emailEditText));
            onView(withId(R.id.emailEditText))
                    .perform(replaceText("not-an-email"), closeSoftKeyboard());
            onView(withId(R.id.passwordEditText))
                    .perform(replaceText("Test123456"), closeSoftKeyboard());
            onView(withId(R.id.loginButton)).perform(click());

            onView(withId(R.id.emailLayout))
                    .check(matches(hasDescendant(withText(R.string.error_email_invalid))));
        }
    }

    @Test
    public void shortPasswordIsRejected() {
        try (ActivityScenario<MainActivity> ignored = ActivityScenario.launch(MainActivity.class)) {
            waitUntilDisplayed(withId(R.id.emailEditText));
            onView(withId(R.id.emailEditText))
                    .perform(replaceText("someone@example.com"), closeSoftKeyboard());
            onView(withId(R.id.passwordEditText))
                    .perform(replaceText("123"), closeSoftKeyboard());
            onView(withId(R.id.loginButton)).perform(click());

            onView(withId(R.id.passwordLayout))
                    .check(matches(hasDescendant(withText(R.string.error_password_short))));
        }
    }

    @Test
    public void canNavigateToRegistrationAndBack() {
        try (ActivityScenario<MainActivity> ignored = ActivityScenario.launch(MainActivity.class)) {
            waitUntilDisplayed(withId(R.id.registerButtonLink));
            onView(withId(R.id.registerButtonLink)).perform(click());

            waitUntilDisplayed(withId(R.id.confirmPasswordEditText));
            onView(withId(R.id.registerButton)).check(matches(isDisplayed()));

            onView(withId(R.id.loginButtonLink)).perform(click());
            waitUntilDisplayed(withId(R.id.loginTitle));
        }
    }

    @Test
    public void registrationRejectsMismatchedPasswords() {
        try (ActivityScenario<MainActivity> ignored = ActivityScenario.launch(MainActivity.class)) {
            waitUntilDisplayed(withId(R.id.registerButtonLink));
            onView(withId(R.id.registerButtonLink)).perform(click());
            waitUntilDisplayed(withId(R.id.confirmPasswordEditText));

            onView(withId(R.id.emailEditText))
                    .perform(replaceText("someone@example.com"), closeSoftKeyboard());
            onView(withId(R.id.passwordEditText))
                    .perform(replaceText("Test123456"), closeSoftKeyboard());
            onView(withId(R.id.confirmPasswordEditText))
                    .perform(replaceText("Different999"), closeSoftKeyboard());
            onView(withId(R.id.registerButton)).perform(click());

            onView(withId(R.id.confirmPasswordLayout))
                    .check(matches(hasDescendant(withText(R.string.error_password_mismatch))));
        }
    }
}
