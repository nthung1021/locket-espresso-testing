package dev.frilly.locket;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.rule.GrantPermissionRule;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.*;

import android.os.SystemClock;

import org.junit.Before;
import org.junit.After;
import org.junit.FixMethodOrder;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.RuleChain;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;

import dev.frilly.locket.activities.CameraActivity;

@RunWith(AndroidJUnit4.class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class LoginTest {
    @Rule
    public ActivityScenarioRule<MainActivity> activityRule =
            new ActivityScenarioRule<>(MainActivity.class);

    @Rule
    public RuleChain ruleChain = RuleChain
            .outerRule(GrantPermissionRule.grant(android.Manifest.permission.CAMERA))
            .around(new ActivityScenarioRule<>(CameraActivity.class));

    @Before
    public void setUp() {
        // Ensure no user is authenticated before each test
        Authentication.unauthenticate(ApplicationProvider.getApplicationContext());
    }

    @After
    public void tearDown() {
        // Clean up authentication after each test
        Authentication.unauthenticate(ApplicationProvider.getApplicationContext());
    }

    /**
     * Test Case 1: User logs in successfully
     */
    @Test
    public void test07_loginSuccess() {
        onView(withId(R.id.button_login)).perform(click());

        onView(withId(R.id.field_username)).perform(typeText("testuser5"), closeSoftKeyboard());
        onView(withId(R.id.field_password)).perform(typeText("password123"), closeSoftKeyboard());

        onView(withId(R.id.button_login)).perform(click());
        SystemClock.sleep(2000);

        onView(withId(R.id.camera_screen_btn)).check(matches(isDisplayed()));
        SystemClock.sleep(2000);
    }

    /**
     * Test Case 2: User fails to log in when entering wrong password
     */
    @Test
    public void test08_loginWrongPassword() {
        onView(withId(R.id.button_login)).perform(click());

        onView(withId(R.id.field_username)).perform(typeText("testuser5"), closeSoftKeyboard());
        onView(withId(R.id.field_password)).perform(typeText("wrongPassword"), closeSoftKeyboard());
        onView(withId(R.id.button_login)).perform(click());
        SystemClock.sleep(2000);

        onView(withId(R.id.text_error)).check(matches(withText(R.string.error_password_incorrect)));
        SystemClock.sleep(2000);
    }

    /**
     * Test Case 3: User fails to log in when entering username that is not found
     */
    @Test
    public void test09_loginUserNotFound() {
        onView(withId(R.id.button_login)).perform(click());

        onView(withId(R.id.field_username)).perform(typeText("unknownuser"), closeSoftKeyboard());
        onView(withId(R.id.field_password)).perform(typeText("somePassword"), closeSoftKeyboard());
        onView(withId(R.id.button_login)).perform(click());
        SystemClock.sleep(2000);

        onView(withId(R.id.text_error)).check(matches(withText(R.string.error_username_not_found)));
        SystemClock.sleep(2000);
    }

    /**
     * Test Case 4: User fails to log in when not entering the username
     */
    @Test
    public void test10_loginMissingUsername() {
        onView(withId(R.id.button_login)).perform(click());

        onView(withId(R.id.field_password)).perform(typeText("irrelevantPass"), closeSoftKeyboard());

        onView(withId(R.id.button_login)).perform(click());
        SystemClock.sleep(2000);

        onView(withId(R.id.text_error)).check(matches(withText(R.string.error_username_empty)));
        SystemClock.sleep(2000);
    }

    /**
     * Test Case 11: User fails to log in when not entering the password
     */
    @Test
    public void test11_loginMissingPassword() {
        onView(withId(R.id.button_login)).perform(click());

        onView(withId(R.id.field_username)).perform(typeText("testuser5"), closeSoftKeyboard());

        onView(withId(R.id.button_login)).perform(click());
        SystemClock.sleep(2000);

        onView(withId(R.id.text_error)).check(matches(withText(R.string.error_password_empty)));
        SystemClock.sleep(2000);
    }
}
