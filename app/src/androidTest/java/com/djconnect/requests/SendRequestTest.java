package com.djconnect.requests;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.contrib.RecyclerViewActions.actionOnItemAtPosition;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.djconnect.R;
import com.djconnect.ui.discover.MainActivity;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class SendRequestTest {

    @Rule
    public ActivityScenarioRule<MainActivity> activityRule = 
            new ActivityScenarioRule<>(MainActivity.class);

    @Test
    public void testSendRequestFlow() {
        // Assume user is already logged in for this test (or handles it)
        // Click on the first DJ in the list
        onView(withId(R.id.rvDjs))
                .perform(actionOnItemAtPosition(0, click()));

        // Click FAB to open send request dialog/fragment
        onView(withId(R.id.fabSendRequest)).perform(click());

        // Type song title
        onView(withId(R.id.etSongTitle))
                .perform(typeText("Espresso"), closeSoftKeyboard());

        // Type artist name
        onView(withId(R.id.etArtistName))
                .perform(typeText("Sabrina Carpenter"), closeSoftKeyboard());

        // Click send button
        onView(withId(R.id.btnSubmitRequest)).perform(click());

        // Assert that the request appears in the detail list
        onView(withText("Espresso")).check(matches(isDisplayed()));
    }
}
