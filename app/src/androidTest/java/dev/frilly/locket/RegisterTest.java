package dev.frilly.locket;

import androidx.test.espresso.contrib.PickerActions;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.rule.GrantPermissionRule;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.*;

import android.os.SystemClock;
import android.widget.DatePicker;

import org.hamcrest.Matchers;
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
public class RegisterTest {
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
     * Test Case 1: User register successfully
     */
    @Test
    public void test01_registrationSuccess() {
        onView(withId(R.id.button_register)).perform(click());
        
        onView(withId(R.id.field_username)).perform(typeText("testuser5"), closeSoftKeyboard());
        onView(withId(R.id.field_email)).perform(typeText("testuser5@example.com"), closeSoftKeyboard());
        onView(withId(R.id.field_password)).perform(typeText("password123"), closeSoftKeyboard());
        onView(withId(R.id.field_confirm)).perform(typeText("password123"), closeSoftKeyboard());

        onView(withId(R.id.button_continue)).perform(click());
        SystemClock.sleep(2000);

        onView(withId(R.id.field_dob)).check(matches(isDisplayed()));
        onView(withContentDescription("DOB")).perform(click());
        onView(withClassName(Matchers.equalTo(DatePicker.class.getName())))
                .perform(PickerActions.setDate(2000, 10, 21));
        onView(withId(android.R.id.button1)).perform(click());
        
        onView(withId(R.id.button_continue)).perform(click());
        SystemClock.sleep(2000);

        onView(withId(R.id.camera_screen_btn)).check(matches(isDisplayed()));
        SystemClock.sleep(2000);
    }

    /**
     * Test Case 2: User fails to register when using existing username
     */
    @Test
    public void test02_registrationDuplicateUsername() {
        onView(withId(R.id.button_register)).perform(click());
        
        onView(withId(R.id.field_username)).perform(typeText("testuser5"), closeSoftKeyboard());
        onView(withId(R.id.field_email)).perform(typeText("testuser5@example.com"), closeSoftKeyboard());
        onView(withId(R.id.field_password)).perform(typeText("anotherPass!"), closeSoftKeyboard());
        onView(withId(R.id.field_confirm)).perform(typeText("anotherPass!"), closeSoftKeyboard());
        
        onView(withId(R.id.button_continue)).perform(click());
        SystemClock.sleep(2000);

        onView(withId(R.id.text_error)).check(matches(withText(R.string.error_username_taken)));
        SystemClock.sleep(2000);
    }

    /**
     * Test Case 3: User fails to register when not entering the username
     */
    @Test
    public void test03_registrationMissingUsername() {
        onView(withId(R.id.button_register)).perform(click());
        
        onView(withId(R.id.field_email)).perform(typeText("someone@example.com"), closeSoftKeyboard());
        onView(withId(R.id.field_password)).perform(typeText("Pass123!"), closeSoftKeyboard());
        onView(withId(R.id.field_confirm)).perform(typeText("Pass123!"), closeSoftKeyboard());
        
        onView(withId(R.id.button_continue)).perform(click());
        SystemClock.sleep(2000);
        
        onView(withId(R.id.text_error)).check(matches(withText(R.string.error_username_empty)));
        SystemClock.sleep(2000);
    }

    /**
     * Test Case 4: User fails to register when not entering the email
     */
    @Test
    public void test04_registrationMissingEmail() {
        onView(withId(R.id.button_register)).perform(click());
        
        onView(withId(R.id.field_username)).perform(typeText("newuser"), closeSoftKeyboard());
        onView(withId(R.id.field_password)).perform(typeText("Password!1"), closeSoftKeyboard());
        onView(withId(R.id.field_confirm)).perform(typeText("Password!1"), closeSoftKeyboard());
        
        onView(withId(R.id.button_continue)).perform(click());
        SystemClock.sleep(2000);
        
        onView(withId(R.id.text_error)).check(matches(withText(R.string.error_email_empty)));
        SystemClock.sleep(2000);
    }

    /**
     * Test Case 5: User fails to register when not entering the password
     */
    @Test
    public void test05_registrationMissingPassword() {
        onView(withId(R.id.button_register)).perform(click());
        
        onView(withId(R.id.field_username)).perform(typeText("nopassworduser"), closeSoftKeyboard());
        onView(withId(R.id.field_email)).perform(typeText("nopass@example.com"), closeSoftKeyboard());
        
        onView(withId(R.id.button_continue)).perform(click());
        SystemClock.sleep(2000);
        
        onView(withId(R.id.text_error)).check(matches(withText(R.string.error_password_empty)));
        SystemClock.sleep(2000);
    }

    /**
     * Test Case 6: User fails to register when entering different password and confirm password
     */
    @Test
    public void test06_registrationPasswordMismatch() {
        onView(withId(R.id.button_register)).perform(click());

        onView(withId(R.id.field_username)).perform(typeText("mismatchuser"), closeSoftKeyboard());
        onView(withId(R.id.field_email)).perform(typeText("mismatch@example.com"), closeSoftKeyboard());
        onView(withId(R.id.field_password)).perform(typeText("Password123"), closeSoftKeyboard());
        onView(withId(R.id.field_confirm)).perform(typeText("Password321"), closeSoftKeyboard());

        onView(withId(R.id.button_continue)).perform(click());
        SystemClock.sleep(2000);

        onView(withId(R.id.text_error)).check(matches(withText(R.string.error_password_different)));
        SystemClock.sleep(2000);
    }
}
