/*
 * Copyright (c) 2026 Alwin Ibba
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package net.ibbaa.keepitup.ui;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isRoot;
import static org.junit.Assert.fail;

import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.widget.GridLayout;
import android.widget.NumberPicker;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.IdlingRegistry;
import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;
import androidx.test.espresso.action.ViewActions;
import androidx.test.espresso.matcher.ViewMatchers;
import androidx.test.platform.app.InstrumentationRegistry;

import net.ibbaa.keepitup.db.AccessTypeDataDAO;
import net.ibbaa.keepitup.db.HeaderDAO;
import net.ibbaa.keepitup.db.IntervalDAO;
import net.ibbaa.keepitup.db.LogDAO;
import net.ibbaa.keepitup.db.NetworkTaskDAO;
import net.ibbaa.keepitup.db.ResolveDAO;
import net.ibbaa.keepitup.db.SNMPItemDAO;
import net.ibbaa.keepitup.db.SchedulerIdHistoryDAO;
import net.ibbaa.keepitup.db.SchedulerStateDAO;
import net.ibbaa.keepitup.logging.Dump;
import net.ibbaa.keepitup.logging.Log;
import net.ibbaa.keepitup.model.SchedulerState;
import net.ibbaa.keepitup.resources.NoBackupPreferenceManager;
import net.ibbaa.keepitup.resources.PreferenceManager;
import net.ibbaa.keepitup.resources.encryption.MainKeyAccess;
import net.ibbaa.keepitup.service.IFileManager;
import net.ibbaa.keepitup.service.NetworkTaskProcessServiceScheduler;
import net.ibbaa.keepitup.service.SystemFileManager;
import net.ibbaa.keepitup.service.SystemThemeManager;
import net.ibbaa.keepitup.service.alarm.AlarmService;
import net.ibbaa.keepitup.test.idling.WindowFocusIdlingResource;
import net.ibbaa.keepitup.test.matcher.ChildDescendantAtPositionMatcher;
import net.ibbaa.keepitup.test.matcher.DrawableMatcher;
import net.ibbaa.keepitup.test.matcher.EllipsizedMatcher;
import net.ibbaa.keepitup.test.matcher.FontSizeMatcher;
import net.ibbaa.keepitup.test.matcher.GridLayoutPositionMatcher;
import net.ibbaa.keepitup.test.matcher.GridLayoutRowColumnPositionMatcher;
import net.ibbaa.keepitup.test.matcher.ListSizeMatcher;
import net.ibbaa.keepitup.test.matcher.NumberPickerColorMatcher;
import net.ibbaa.keepitup.test.matcher.NumberPickerValueMatcher;
import net.ibbaa.keepitup.test.matcher.PasswordVisibilityMatcher;
import net.ibbaa.keepitup.test.matcher.RecyclerViewMatcher;
import net.ibbaa.keepitup.test.matcher.TextColorMatcher;
import net.ibbaa.keepitup.test.mock.MockTimeService;
import net.ibbaa.keepitup.test.mock.TestNetworkTaskProcessServiceScheduler;
import net.ibbaa.keepitup.test.mock.TestRegistry;
import net.ibbaa.keepitup.test.mock.TestTimeBasedSuspensionScheduler;
import net.ibbaa.keepitup.test.mock.TestUtil;
import net.ibbaa.keepitup.test.viewaction.TogglePasswordViewAction;
import net.ibbaa.keepitup.test.viewaction.WaitForViewAction;
import net.ibbaa.keepitup.util.BundleUtil;

import org.hamcrest.Matcher;
import org.junit.After;
import org.junit.Before;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicReference;

public abstract class BaseUITest {

    private static final long WINDOW_FOCUS_TIMEOUT = 2000;
    private static final long WINDOW_FOCUS_SETTLED_TIMEOUT = 4000;
    private static final long WINDOW_FOCUS_POLL_INTERVAL = 50;
    private static final long WINDOW_FOCUS_FALLBACK_WAIT = 500;
    private static final long WINDOW_SETTLE_TIME = 150;
    private static final long WINDOW_SETTLE_TIMEOUT = 2000;
    private static final long WINDOW_SETTLE_POLL_INTERVAL = 25;

    private NetworkTaskDAO networkTaskDAO;
    private LogDAO logDAO;
    private SchedulerIdHistoryDAO schedulerIdHistoryDAO;
    private IntervalDAO intervalDAO;
    private SchedulerStateDAO schedulerStateDAO;
    private AccessTypeDataDAO accessTypeDataDAO;
    private ResolveDAO resolveDAO;
    private HeaderDAO headerDAO;
    private SNMPItemDAO snmpItemDAO;
    private TestNetworkTaskProcessServiceScheduler networkTaskProcessServiceScheduler;
    private TestTimeBasedSuspensionScheduler timeBasedSuspensionScheduler;
    private PreferenceManager preferenceManager;
    private NoBackupPreferenceManager noBackupPreferenceManager;
    private IFileManager fileManager;
    private MockTimeService timeService;
    private WindowFocusIdlingResource windowFocusIdlingResource;

    @Before
    public void beforeEachTestMethod() {
        Log.initialize(null);
        Dump.initialize(null);
        MainKeyAccess mainKeyAccess = new MainKeyAccess(TestRegistry.getContext());
        mainKeyAccess.resetMainKey();
        networkTaskProcessServiceScheduler = new TestNetworkTaskProcessServiceScheduler(TestRegistry.getContext());
        timeBasedSuspensionScheduler = new TestTimeBasedSuspensionScheduler(TestRegistry.getContext());
        timeBasedSuspensionScheduler.setNetworkTaskScheduler(networkTaskProcessServiceScheduler);
        networkTaskProcessServiceScheduler.setTimeBasedSuspensionScheduler(timeBasedSuspensionScheduler);
        networkTaskProcessServiceScheduler.cancelAll();
        networkTaskProcessServiceScheduler.reset();
        timeBasedSuspensionScheduler.reset();
        timeBasedSuspensionScheduler.resetIsSuspended();
        timeBasedSuspensionScheduler.resetWasRestartedFlag();
        timeBasedSuspensionScheduler.stop();
        NetworkTaskProcessServiceScheduler.getNetworkTaskProcessPool().reset();
        logDAO = new LogDAO(TestRegistry.getContext());
        logDAO.deleteAllLogs();
        networkTaskDAO = new NetworkTaskDAO(TestRegistry.getContext());
        networkTaskDAO.deleteAllNetworkTasks();
        schedulerIdHistoryDAO = new SchedulerIdHistoryDAO(TestRegistry.getContext());
        schedulerIdHistoryDAO.deleteAllSchedulerIds();
        intervalDAO = new IntervalDAO(TestRegistry.getContext());
        intervalDAO.deleteAllIntervals();
        schedulerStateDAO = new SchedulerStateDAO(TestRegistry.getContext());
        schedulerStateDAO.insertSchedulerState(new SchedulerState(0, false, 0));
        accessTypeDataDAO = new AccessTypeDataDAO(TestRegistry.getContext());
        accessTypeDataDAO.deleteAllAccessTypeData();
        resolveDAO = new ResolveDAO(TestRegistry.getContext());
        resolveDAO.deleteAllResolves();
        headerDAO = new HeaderDAO(TestRegistry.getContext());
        headerDAO.deleteAllHeaders();
        snmpItemDAO = new SNMPItemDAO(TestRegistry.getContext());
        snmpItemDAO.deleteAllSNMPItems();
        setLocale(Locale.US);
        preferenceManager = new PreferenceManager(TestRegistry.getContext());
        preferenceManager.removeAllPreferences();
        preferenceManager.setPreferenceAllowArbitraryFileLocation(false);
        noBackupPreferenceManager = new NoBackupPreferenceManager(TestRegistry.getContext());
        noBackupPreferenceManager.removeAllPreferences();
        noBackupPreferenceManager.setPreferenceAskedNotificationPermission(true);
        noBackupPreferenceManager.setPreferenceAskedLocalNetworkPermission(true);
        fileManager = new SystemFileManager(TestRegistry.getContext());
        fileManager.delete(fileManager.getInternalDownloadDirectory());
        fileManager.delete(fileManager.getExternalRootDirectory(0));
        fileManager.delete(fileManager.getExternalRootDirectory(1));
        SystemThemeManager themeManager = new SystemThemeManager();
        themeManager.setThemeByCode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        timeService = (MockTimeService) timeBasedSuspensionScheduler.getTimeService();
        windowFocusIdlingResource = new WindowFocusIdlingResource();
        IdlingRegistry.getInstance().register(windowFocusIdlingResource);
    }

    @After
    public void afterEachTestMethod() {
        if (windowFocusIdlingResource != null) {
            IdlingRegistry.getInstance().unregister(windowFocusIdlingResource);
            windowFocusIdlingResource = null;
        }
        Log.initialize(null);
        Dump.initialize(null);
        MainKeyAccess mainKeyAccess = new MainKeyAccess(TestRegistry.getContext());
        mainKeyAccess.resetMainKey();
        networkTaskProcessServiceScheduler.cancelAll();
        networkTaskProcessServiceScheduler.reset();
        timeBasedSuspensionScheduler.reset();
        timeBasedSuspensionScheduler.resetIsSuspended();
        timeBasedSuspensionScheduler.resetWasRestartedFlag();
        timeBasedSuspensionScheduler.stop();
        NetworkTaskProcessServiceScheduler.getNetworkTaskProcessPool().reset();
        logDAO.deleteAllLogs();
        networkTaskDAO.deleteAllNetworkTasks();
        schedulerIdHistoryDAO.deleteAllSchedulerIds();
        intervalDAO.deleteAllIntervals();
        schedulerStateDAO.insertSchedulerState(new SchedulerState(0, false, 0));
        accessTypeDataDAO.deleteAllAccessTypeData();
        resolveDAO.deleteAllResolves();
        headerDAO.deleteAllHeaders();
        snmpItemDAO.deleteAllSNMPItems();
        preferenceManager.removeAllPreferences();
        noBackupPreferenceManager.removeAllPreferences();
        fileManager = new SystemFileManager(TestRegistry.getContext());
        fileManager.delete(fileManager.getInternalDownloadDirectory());
        fileManager.delete(fileManager.getExternalRootDirectory(0));
        fileManager.delete(fileManager.getExternalRootDirectory(1));
    }

    public IFileManager getFileManager() {
        return fileManager;
    }

    public FragmentActivity getActivity(ActivityScenario<?> scenario) {
        final AtomicReference<FragmentActivity> reference = new AtomicReference<>();
        scenario.onActivity(activity -> reference.set((FragmentActivity) activity));
        return reference.get();
    }

    public ActivityScenario<? extends SettingsInputActivity> launchSettingsInputActivity(Class<? extends SettingsInputActivity> clazz) {
        return launchSettingsInputActivity(clazz, null);
    }

    public ActivityScenario<? extends SettingsInputActivity> launchSettingsInputActivity(Class<? extends SettingsInputActivity> clazz, Bundle extras) {
        Intent intent = new Intent(TestRegistry.getContext(), clazz);
        if (extras != null) {
            intent.putExtras(extras);
        }
        return launchSettingsInputActivity(intent);
    }

    public ActivityScenario<? extends SettingsInputActivity> launchSettingsInputActivity(Intent intent) {
        ActivityScenario<? extends SettingsInputActivity> activityScenario = ActivityScenario.launch(intent);
        activityScenario.onActivity(activity -> activity.injectResources(TestRegistry.getContext().getResources()));
        activityScenario.onActivity(activity -> activity.setRequestedOrientation(Configuration.ORIENTATION_PORTRAIT));
        return activityScenario;
    }

    public ActivityScenario<? extends RecyclerViewBaseActivity> launchRecyclerViewBaseActivity(Class<? extends RecyclerViewBaseActivity> clazz) {
        return launchRecyclerViewBaseActivity(clazz, null);
    }

    public ActivityScenario<? extends RecyclerViewBaseActivity> launchRecyclerViewBaseActivity(Class<? extends RecyclerViewBaseActivity> clazz, Bundle extras) {
        Intent intent = new Intent(TestRegistry.getContext(), clazz);
        if (extras != null) {
            intent.putExtras(extras);
        }
        return launchRecyclerViewBaseActivity(intent);
    }

    public ActivityScenario<? extends RecyclerViewBaseActivity> launchRecyclerViewBaseActivity(Intent intent) {
        ActivityScenario<? extends RecyclerViewBaseActivity> activityScenario = ActivityScenario.launch(intent);
        activityScenario.onActivity(activity -> activity.injectResources(TestRegistry.getContext().getResources()));
        activityScenario.onActivity(activity -> activity.setRequestedOrientation(Configuration.ORIENTATION_PORTRAIT));
        return activityScenario;
    }

    public void rotateScreen(ActivityScenario<?> activityScenario) {
        int orientation = TestRegistry.getContext().getResources().getConfiguration().orientation;
        activityScenario.onActivity(activity -> activity.setRequestedOrientation((orientation == Configuration.ORIENTATION_PORTRAIT) ? ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE : ActivityInfo.SCREEN_ORIENTATION_PORTRAIT));
        InstrumentationRegistry.getInstrumentation().waitForIdleSync();
        SystemClock.sleep(1000);
        waitUntilTopWindowFocused();
    }

    public void waitUntilTopWindowFocused(long minimumWait) {
        long start = SystemClock.uptimeMillis();
        while (SystemClock.uptimeMillis() - start < minimumWait) {
            InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            SystemClock.sleep(WINDOW_FOCUS_POLL_INTERVAL);
        }
        waitUntilTopWindowFocused();
    }

    public void waitUntilTopWindowFocused() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            SystemClock.sleep(WINDOW_FOCUS_FALLBACK_WAIT);
            return;
        }
        long start = SystemClock.uptimeMillis();
        while (SystemClock.uptimeMillis() - start < WINDOW_FOCUS_SETTLED_TIMEOUT) {
            InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            final boolean[] done = {false};
            InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> done[0] = isTopWindowSettled());
            if (done[0]) {
                return;
            }
            SystemClock.sleep(WINDOW_FOCUS_POLL_INTERVAL);
        }
        Log.d(BaseUITest.class.getName(), "Top window did not get focus within " + WINDOW_FOCUS_SETTLED_TIMEOUT + " ms");
    }

    public static void waitUntilTopWindowFocused(UiController uiController) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            uiController.loopMainThreadForAtLeast(WINDOW_FOCUS_FALLBACK_WAIT);
            return;
        }
        long start = SystemClock.uptimeMillis();
        while (SystemClock.uptimeMillis() - start < WINDOW_FOCUS_TIMEOUT) {
            uiController.loopMainThreadUntilIdle();
            if (WindowFocusIdlingResource.isTopWindowFocused()) {
                return;
            }
            uiController.loopMainThreadForAtLeast(WINDOW_FOCUS_POLL_INTERVAL);
        }
        Log.d(BaseUITest.class.getName(), "Top window did not get focus within " + WINDOW_FOCUS_TIMEOUT + " ms");
    }

    private boolean isTopWindowSettled() {
        if (windowFocusIdlingResource != null) {
            return windowFocusIdlingResource.checkIdle();
        }
        return WindowFocusIdlingResource.isTopWindowFocused();
    }

    public void waitUntilAllDialogsClosed(ActivityScenario<?> scenario) {
        int waits = 20;
        while (waits > 0) {
            if (Lifecycle.State.DESTROYED.equals(scenario.getState())) {
                return;
            }
            final boolean[] hasDialogs = {false};
            try {
                scenario.onActivity(activity -> {
                    if (activity instanceof FragmentActivity fragmentActivity) {
                        if (!fragmentActivity.isFinishing() && !fragmentActivity.isDestroyed()) {
                            hasDialogs[0] = !fragmentActivity.getSupportFragmentManager().getFragments().isEmpty();
                        }
                    }
                });
            } catch (Exception exc) {
                return;
            }
            if (!hasDialogs[0]) {
                return;
            }
            waits--;
            onView(isRoot()).perform(waitFor(500));
        }
    }

    public void waitUntilActivityFocused(ActivityScenario<?> scenario) {
        int waits = 20;
        while (waits > 0) {
            final boolean[] hasFocus = {false};
            scenario.onActivity(activity -> hasFocus[0] = activity.hasWindowFocus());
            if (hasFocus[0]) {
                return;
            }
            waits--;
            InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            SystemClock.sleep(500);
        }
        fail("Activity has no window focus");
    }

    public DialogFragment getDialog(ActivityScenario<?> scenario, Class<? extends DialogFragment> clazz) {
        List<Fragment> fragments = getActivity(scenario).getSupportFragmentManager().getFragments();
        int size = fragments.size();
        for (int ii = size - 1; ii >= 0; ii--) {
            if (clazz.isInstance(fragments.get(ii))) {
                return (DialogFragment) fragments.get(ii);
            }
        }
        return null;
    }

    public void stopAlarmService() {
        if (!AlarmService.isRunning()) {
            return;
        }
        TestRegistry.getContext().stopService(new Intent(TestRegistry.getContext(), AlarmService.class));
        TestUtil.waitUntil(() -> !AlarmService.isRunning(), 100);
    }

    public Bundle getBypassSystemSAFBundle() {
        Bundle bundle = BundleUtil.booleanToBundle(SystemActivity.getBypassSystemSAFKey(), true);
        bundle.putBoolean(GlobalSettingsActivity.getBypassSystemSAFKey(), true);
        bundle.putBoolean(NetworkTaskMainActivity.getBypassSystemSAFKey(), true);
        return bundle;
    }

    public NetworkTaskDAO getNetworkTaskDAO() {
        return networkTaskDAO;
    }

    public LogDAO getLogDAO() {
        return logDAO;
    }

    public SchedulerIdHistoryDAO getSchedulerIdHistoryDAO() {
        return schedulerIdHistoryDAO;
    }

    public IntervalDAO getIntervalDAO() {
        return intervalDAO;
    }

    public SchedulerStateDAO getSchedulerStateDAO() {
        return schedulerStateDAO;
    }

    public AccessTypeDataDAO getAccessTypeDataDAO() {
        return accessTypeDataDAO;
    }

    public ResolveDAO getResolveDAO() {
        return resolveDAO;
    }

    public HeaderDAO getHeaderDAO() {
        return headerDAO;
    }

    public SNMPItemDAO getSnmpItemDAO() {
        return snmpItemDAO;
    }

    public NetworkTaskProcessServiceScheduler getNetworkTaskProcessServiceScheduler() {
        return networkTaskProcessServiceScheduler;
    }

    public TestTimeBasedSuspensionScheduler getTimeBasedSuspensionScheduler() {
        return timeBasedSuspensionScheduler;
    }

    public MockTimeService getTimeService() {
        return timeService;
    }

    public PreferenceManager getPreferenceManager() {
        return preferenceManager;
    }

    public NoBackupPreferenceManager getNoBackupPreferenceManager() {
        return noBackupPreferenceManager;
    }

    public void setLocale(Locale locale) {
        InstrumentationRegistry.getInstrumentation().getTargetContext().getResources().getConfiguration().setLocale(locale);
    }

    public static Matcher<View> withListSize(int size) {
        return new ListSizeMatcher(size);
    }

    public static Matcher<View> withChildDescendantAtPosition(Matcher<View> parentMatcher, int childPosition) {
        return new ChildDescendantAtPositionMatcher(parentMatcher, childPosition);
    }

    public static Matcher<View> withGridLayoutRowColumnPosition(int row, int column) {
        return new GridLayoutRowColumnPositionMatcher(row, column);
    }

    public static Matcher<View> withGridLayoutPosition(int row, int column) {
        return new GridLayoutPositionMatcher(row, 1, GridLayout.LEFT, column, 1, GridLayout.LEFT);
    }

    public static Matcher<View> withGridLayoutPositionAndSpan(int row, int rowSpan, GridLayout.Alignment rowAlignment, int column, int columnSpan, GridLayout.Alignment columnAlignment) {
        return new GridLayoutPositionMatcher(row, rowSpan, rowAlignment, column, columnSpan, columnAlignment);
    }

    public static Matcher<View> withDrawable(int resourceId) {
        return new DrawableMatcher(resourceId);
    }

    public static Matcher<View> withTextColor(int expectedId) {
        return new TextColorMatcher(expectedId);
    }

    public static Matcher<View> withNumberPickerColor(int expectedId) {
        return new NumberPickerColorMatcher(expectedId);
    }

    public static Matcher<View> withPasswordVisibility(boolean hidden) {
        return new PasswordVisibilityMatcher(hidden);
    }

    public static Matcher<View> withFontSize(float expectedSize) {
        return new FontSizeMatcher(expectedSize);
    }

    public static ViewAction waitFor(long time) {
        return new WaitForViewAction(time);
    }

    public static ViewAction togglePassword() {
        return new TogglePasswordViewAction();
    }

    public static Matcher<View> withValue(int value) {
        return new NumberPickerValueMatcher(value);
    }

    public static RecyclerViewMatcher withRecyclerView(final int recyclerViewId) {
        return new RecyclerViewMatcher(recyclerViewId);
    }

    public static String getText(final Matcher<View> matcher) {
        final String[] stringHolder = {null};
        onView(matcher).perform(new ViewAction() {
            @Override
            public Matcher<View> getConstraints() {
                return isAssignableFrom(TextView.class);
            }

            @Override
            public String getDescription() {
                return "getting text from a TextView";
            }

            @Override
            public void perform(UiController uiController, View view) {
                TextView textView = (TextView) view;
                stringHolder[0] = textView.getText().toString();
            }
        });
        return stringHolder[0];
    }

    public static ViewAction setNumber(int number) {
        return new ViewAction() {
            @Override
            public void perform(UiController uiController, View view) {
                NumberPicker numberPicker = (NumberPicker) view;
                numberPicker.setValue(number);
            }

            @Override
            public String getDescription() {
                return "Set the passed number into the NumberPicker";
            }

            @Override
            public Matcher<View> getConstraints() {
                return ViewMatchers.isAssignableFrom(NumberPicker.class);
            }
        };
    }

    public static ViewAction forceClick() {
        return new ViewAction() {
            @Override
            public Matcher<View> getConstraints() {
                return isDisplayed();
            }

            @Override
            public String getDescription() {
                return "force click";
            }

            @Override
            public void perform(UiController uiController, View view) {
                view.performClick();
                waitUntilTopWindowFocused(uiController);
            }
        };
    }

    public static ViewAction performClickIgnoringVisibility() {
        return new ViewAction() {
            @Override
            public Matcher<View> getConstraints() {
                return ViewMatchers.isEnabled();
            }

            @Override
            public String getDescription() {
                return "perform click ignoring visibility constraints";
            }

            @Override
            public void perform(UiController uiController, View view) {
                view.performClick();
                waitUntilTopWindowFocused(uiController);
            }
        };
    }

    public static ViewAction requestFocus() {
        return new ViewAction() {
            @Override
            public Matcher<View> getConstraints() {
                return isDisplayed();
            }

            @Override
            public String getDescription() {
                return "request focus";
            }

            @Override
            public void perform(UiController uiController, View view) {
                view.requestFocus();
                uiController.loopMainThreadUntilIdle();
            }
        };
    }

    public static ViewAction clickAfterWindowSettled() {
        ViewAction click = ViewActions.click();
        return new ViewAction() {
            @Override
            public Matcher<View> getConstraints() {
                return click.getConstraints();
            }

            @Override
            public String getDescription() {
                return "click after window settled";
            }

            @Override
            public void perform(UiController uiController, View view) {
                waitUntilWindowSettled(uiController, view);
                click.perform(uiController, view);
            }
        };
    }

    private static void waitUntilWindowSettled(UiController uiController, View view) {
        View rootView = view.getRootView();
        long start = SystemClock.uptimeMillis();
        long quietSince = start;
        long lastDrawingTime = rootView.getDrawingTime();
        String lastGeometry = getWindowGeometry(rootView);
        while (SystemClock.uptimeMillis() - start < WINDOW_SETTLE_TIMEOUT) {
            uiController.loopMainThreadUntilIdle();
            long now = SystemClock.uptimeMillis();
            long drawingTime = rootView.getDrawingTime();
            String geometry = getWindowGeometry(rootView);
            if (!rootView.hasWindowFocus() || drawingTime != lastDrawingTime || !geometry.equals(lastGeometry)) {
                quietSince = now;
            } else if (now - quietSince >= WINDOW_SETTLE_TIME) {
                return;
            }
            lastDrawingTime = drawingTime;
            lastGeometry = geometry;
            uiController.loopMainThreadForAtLeast(WINDOW_SETTLE_POLL_INTERVAL);
        }
        Log.d(BaseUITest.class.getName(), "Window did not settle within " + WINDOW_SETTLE_TIMEOUT + " ms");
    }

    private static String getWindowGeometry(View rootView) {
        int[] location = new int[2];
        rootView.getLocationOnScreen(location);
        return location[0] + "," + location[1] + "," + rootView.getWidth() + "," + rootView.getHeight();
    }

    public static Matcher<View> isEllipsized() {
        return new EllipsizedMatcher();
    }
}
