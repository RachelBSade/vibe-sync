package com.djconnect.util;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;

import android.view.View;

import androidx.annotation.NonNull;
import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;
import androidx.test.espresso.matcher.ViewMatchers;

import org.hamcrest.Matcher;

/**
 * Espresso helpers for a Firebase-backed app.
 *
 * Every screen in VibeSync waits on a network round-trip (Auth, Firestore or
 * Realtime Database), so plain Espresso assertions race the data. Espresso's
 * IdlingResource mechanism cannot see Firebase's own threads, so we poll
 * instead: retry the assertion until it passes or the timeout expires.
 */
public final class UiTestHelpers {

    /** Firebase round-trips on a cold device can be slow; be generous. */
    public static final long DEFAULT_TIMEOUT_MS = 30_000;

    private UiTestHelpers() {
    }

    /**
     * Polls until the view matched by {@code viewMatcher} is displayed.
     * Throws with the last failure if the timeout expires.
     */
    public static void waitUntilDisplayed(@NonNull Matcher<View> viewMatcher, long timeoutMs) {
        long deadline = System.currentTimeMillis() + timeoutMs;
        Throwable last = null;

        while (System.currentTimeMillis() < deadline) {
            try {
                onView(viewMatcher).check(matches(isDisplayed()));
                return;
            } catch (Throwable t) {
                last = t;
                sleep(500);
            }
        }
        throw new AssertionError(
                "Timed out after " + timeoutMs + "ms waiting for: " + viewMatcher, last);
    }

    public static void waitUntilDisplayed(@NonNull Matcher<View> viewMatcher) {
        waitUntilDisplayed(viewMatcher, DEFAULT_TIMEOUT_MS);
    }

    /**
     * Clicks a child view inside a RecyclerView row — needed because
     * RecyclerViewActions.actionOnItemAtPosition() clicks the whole row,
     * but the DJ queue needs the Accept/Decline button specifically.
     */
    public static ViewAction clickChildViewWithId(final int id) {
        return new ViewAction() {
            @Override
            public Matcher<View> getConstraints() {
                return ViewMatchers.isAssignableFrom(View.class);
            }

            @Override
            public String getDescription() {
                return "Click on a child view with id " + id;
            }

            @Override
            public void perform(UiController uiController, View view) {
                View child = view.findViewById(id);
                if (child == null) {
                    throw new IllegalStateException("No child view with id " + id);
                }
                child.performClick();
                uiController.loopMainThreadUntilIdle();
            }
        };
    }

    public static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
