package dev.frilly.locket;

import static android.view.InputDevice.SOURCE_UNKNOWN;
import static android.view.MotionEvent.BUTTON_PRIMARY;
import static androidx.test.espresso.action.GeneralLocation.CENTER;
import static androidx.test.espresso.action.Press.FINGER;
import static androidx.test.espresso.action.Tap.SINGLE;

import androidx.recyclerview.widget.RecyclerView;
import androidx.test.espresso.action.GeneralClickAction;
import androidx.test.espresso.contrib.RecyclerViewActions;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.rule.GrantPermissionRule;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.*;

import android.Manifest;
import android.os.SystemClock;

import org.junit.Before;
import org.junit.After;
import org.junit.FixMethodOrder;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;

import java.util.concurrent.atomic.AtomicInteger;

@RunWith(AndroidJUnit4.class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class PostTest {
    private final String TEST_USER = "testuser5";
    private final String TEST_USER_2 = "testuser2";
    private final String TEST_USER_PASS = "password123";

    @Rule
    public ActivityScenarioRule<MainActivity> activityRule =
            new ActivityScenarioRule<>(MainActivity.class);

    @Rule
    public GrantPermissionRule cameraPermissionRule =
            GrantPermissionRule.grant(android.Manifest.permission.CAMERA);

    @Rule
    public GrantPermissionRule readMediaPermissionRule =
            GrantPermissionRule.grant(android.Manifest.permission.READ_MEDIA_IMAGES);

    @Rule
    public GrantPermissionRule fineLocationPermissionRule =
            GrantPermissionRule.grant(android.Manifest.permission.ACCESS_FINE_LOCATION);

    @Rule
    public GrantPermissionRule coarseLocationPermissionRule =
            GrantPermissionRule.grant(Manifest.permission.ACCESS_COARSE_LOCATION);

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
     * Test Case 1: User sent a post and watch it in their own history
     * Steps:
     * 1. User logs in to the app
     * 2. User takes a photo and send it
     * 3. User goes to Post History to see the post
     * Expected result: The post should appear in the history
     * and the username should be displayed under the post
     */
    @Test
    public void test01_personalPostSuccess() {
        // 1. Click the login button on WelcomeActivity to go to LoginActivity
        onView(withId(R.id.button_login)).perform(click());

        // 2. In LoginActivity, enter username and password, then click login
        onView(withId(R.id.field_username)).perform(typeText(TEST_USER), closeSoftKeyboard());
        onView(withId(R.id.field_password)).perform(typeText(TEST_USER_PASS), closeSoftKeyboard());
        onView(withId(R.id.button_login)).perform(click());
        SystemClock.sleep(4000);

        // 3. In CameraActivity, simulate clicking the capture button to take a photo
        onView(withId(R.id.camera_screen_btn)).perform(
            new GeneralClickAction(SINGLE, CENTER, FINGER, SOURCE_UNKNOWN, BUTTON_PRIMARY)
        );
        SystemClock.sleep(4000);

        // 4. After photo is captured, ConfirmPostActivity should open.
        // 5. Click the send button to post the image
        onView(withId(R.id.send_button)).perform(click());
        SystemClock.sleep(4000);

        // 6. Verify the success message dialog is displayed and click OK
        onView(withText("File uploaded successfully!")).inRoot(isDialog()).check(matches(isDisplayed()));
        onView(withText("OK")).inRoot(isDialog()).perform(click());
        SystemClock.sleep(4000);

        // 7. Back in CameraActivity, click the history button to open HistoryActivity
        onView(withId(R.id.history_button)).perform(click());
        SystemClock.sleep(4000);

        // 8. In HistoryActivity, click on the latest image in the grid
        AtomicInteger itemCount = new AtomicInteger();
        onView(withId(R.id.image_recycler_view))
            .check((view, e) -> {
                if (e != null) throw e;
                RecyclerView rv = (RecyclerView) view;
                itemCount.set(rv.getAdapter().getItemCount());
            });
        int lastPos = itemCount.get() - 1;

        onView(withId(R.id.image_recycler_view)).perform(RecyclerViewActions.actionOnItemAtPosition(lastPos, click()));
        SystemClock.sleep(4000);

        // 9. In FriendsPostActivity, check that the current username is displayed
        onView(withId(R.id.poster)).check(matches(withText(TEST_USER)));
        SystemClock.sleep(4000);
    }

    /**
     * Test Case 2: User send a post to and their friends see that in their post history
     * Steps:
     * 1. User 1 logs in to the app
     * 2. User 1 sends a friend request to user 2
     * 3. User 1 logs out and let user 2 log in
     * 4. User 2 accepts the friend request
     * 5. User 2 takes a photo and send it
     * 6. User 2 logs out and let user 1 log in
     * 7. User 1 goes to the post history and see the post from their friend
     * Expected result: The post from their friend (user 2) should appear in the post history (of user 1)
     * and the username of their friend (user 2) should be appear
     */
    @Test
    public void test02_friendPostSuccess() {
        // 1. [User 1] Click the login button on WelcomeActivity to go to LoginActivity
        onView(withId(R.id.button_login)).perform(click());

        // 2. [User 1] In LoginActivity, enter username and password, then click login
        onView(withId(R.id.field_username)).perform(typeText(TEST_USER), closeSoftKeyboard());
        onView(withId(R.id.field_password)).perform(typeText(TEST_USER_PASS), closeSoftKeyboard());
        onView(withId(R.id.button_login)).perform(click());
        SystemClock.sleep(4000);

        // 3. [User 1] From CameraActivity, go to FriendActivity and create a friend request
        onView(withId(R.id.friends)).perform(click());
        SystemClock.sleep(3000);
        
        onView(withId(R.id.field_username)).perform(typeText(TEST_USER_2), closeSoftKeyboard());
        onView(withId(R.id.button_send_request)).perform(click());
        SystemClock.sleep(2000);
        
        // 4. [User 1] Log out
        onView(withId(R.id.button_back)).perform(click());
        SystemClock.sleep(1000);

        onView(withId(R.id.main_user_avatar)).perform(click());
        SystemClock.sleep(1000);

        onView(withId(R.id.button_logout)).perform(click());
        SystemClock.sleep(1000);
        
        // 5. [User 2] Log in
        onView(withId(R.id.button_login)).perform(click());
        SystemClock.sleep(3000);

        onView(withId(R.id.field_username)).perform(typeText(TEST_USER_2), closeSoftKeyboard());
        onView(withId(R.id.field_password)).perform(typeText(TEST_USER_PASS), closeSoftKeyboard());
        onView(withId(R.id.button_login)).perform(click());
        SystemClock.sleep(4000);

        // 6. [User 2] From CameraActivity, go to FriendActivity and accept the friend request
        onView(withId(R.id.friends)).perform(click());
        SystemClock.sleep(3000);

        onView(withId(R.id.button_accept)).perform(click());
        SystemClock.sleep(3000);

        // 7. [User 2] Back to CameraActivity, simulate clicking the capture button to take a photo
        onView(withId(R.id.button_back)).perform(click());
        SystemClock.sleep(3000);

        onView(withId(R.id.camera_screen_btn)).perform(
                new GeneralClickAction(SINGLE, CENTER, FINGER, SOURCE_UNKNOWN, BUTTON_PRIMARY)
        );
        SystemClock.sleep(4000);

        // 8. [User 2] After photo is captured, ConfirmPostActivity should open.
        // 9. [User 2] Click the send button to post the image
        onView(withId(R.id.send_button)).perform(click());
        SystemClock.sleep(4000);

        // 10. [User 2] Verify the success message dialog is displayed and click OK
        onView(withText("File uploaded successfully!")).inRoot(isDialog()).check(matches(isDisplayed()));
        onView(withText("OK")).inRoot(isDialog()).perform(click());
        SystemClock.sleep(4000);

        // 11. [User 2] Log out
        onView(withId(R.id.main_user_avatar)).perform(click());
        SystemClock.sleep(1000);

        onView(withId(R.id.button_logout)).perform(click());
        SystemClock.sleep(1000);

        // 12. [User 1] Log in
        onView(withId(R.id.button_login)).perform(click());
        SystemClock.sleep(3000);

        onView(withId(R.id.field_username)).perform(typeText(TEST_USER), closeSoftKeyboard());
        onView(withId(R.id.field_password)).perform(typeText(TEST_USER_PASS), closeSoftKeyboard());
        onView(withId(R.id.button_login)).perform(click());
        SystemClock.sleep(4000);

        // 13. [User 1] In CameraActivity, click the history button to open HistoryActivity
        onView(withId(R.id.history_button)).perform(click());
        SystemClock.sleep(4000);

        // 14. [User 1] In HistoryActivity, click on the latest image in the grid
        AtomicInteger itemCount = new AtomicInteger();
        onView(withId(R.id.image_recycler_view))
                .check((view, e) -> {
                    if (e != null) throw e;
                    RecyclerView rv = (RecyclerView) view;
                    itemCount.set(rv.getAdapter().getItemCount());
                });
        int lastPos = itemCount.get() - 1;

        onView(withId(R.id.image_recycler_view)).perform(RecyclerViewActions.actionOnItemAtPosition(lastPos, click()));
        SystemClock.sleep(4000);

        // 15. [User 1] In FriendsPostActivity, check that the username of their friend [User 2] is displayed
        onView(withId(R.id.poster)).check(matches(withText(TEST_USER_2)));
        SystemClock.sleep(2000);
    }
}
