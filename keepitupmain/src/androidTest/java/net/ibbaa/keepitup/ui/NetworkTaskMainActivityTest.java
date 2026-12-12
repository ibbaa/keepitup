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

import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.openActionBarOverflowOrOptionsMenu;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isPlatformPopup;
import static androidx.test.espresso.matcher.ViewMatchers.isChecked;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isNotChecked;
import static androidx.test.espresso.matcher.ViewMatchers.isRoot;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withSpinnerText;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.CoreMatchers.startsWith;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.action.ViewActions;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.MediumTest;
import androidx.test.platform.app.InstrumentationRegistry;

import net.ibbaa.keepitup.R;
import net.ibbaa.keepitup.db.DBSetup;
import net.ibbaa.keepitup.model.AccessType;
import net.ibbaa.keepitup.model.AccessTypeData;
import net.ibbaa.keepitup.model.Header;
import net.ibbaa.keepitup.model.HeaderType;
import net.ibbaa.keepitup.model.LogEntry;
import net.ibbaa.keepitup.model.NetworkTask;
import net.ibbaa.keepitup.model.Resolve;
import net.ibbaa.keepitup.model.SNMPAuthAlgorithm;
import net.ibbaa.keepitup.model.SNMPItem;
import net.ibbaa.keepitup.model.SNMPItemType;
import net.ibbaa.keepitup.model.SNMPPrivAlgorithm;
import net.ibbaa.keepitup.model.SNMPTransport;
import net.ibbaa.keepitup.model.SNMPVersion;
import net.ibbaa.keepitup.model.SchedulerState;
import net.ibbaa.keepitup.resources.JSONSystemSetup;
import net.ibbaa.keepitup.resources.SystemSetupResult;
import net.ibbaa.keepitup.resources.encryption.EncryptionSetupResult;
import net.ibbaa.keepitup.resources.encryption.JSONEncryptSetup;
import net.ibbaa.keepitup.service.alarm.AlarmService;
import net.ibbaa.keepitup.test.mock.MockPermissionManager;
import net.ibbaa.keepitup.test.mock.TestHeaderDAO;
import net.ibbaa.keepitup.test.mock.TestRegistry;
import net.ibbaa.keepitup.test.mock.TestUtil;
import net.ibbaa.keepitup.ui.adapter.NetworkTaskAdapter;
import net.ibbaa.keepitup.ui.adapter.NetworkTaskUIWrapper;
import net.ibbaa.keepitup.ui.dialog.PermissionExplainDialog;
import net.ibbaa.keepitup.ui.sync.HeaderSyncHandler;
import net.ibbaa.keepitup.util.StreamUtil;
import net.ibbaa.keepitup.util.StringUtil;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.io.FileInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Map;

@MediumTest
@SuppressWarnings({"SameParameterValue", "SequencedCollectionMethodCanBeUsed"})
@RunWith(AndroidJUnit4.class)
public class NetworkTaskMainActivityTest extends BaseUITest {

    private MockPermissionManager permissionManager;

    @Before
    public void beforeEachTestMethod() {
        super.beforeEachTestMethod();
        permissionManager = new MockPermissionManager();
    }

    @After
    public void afterEachTestMethod() {
        super.afterEachTestMethod();
        stopAlarmService();
    }

    @Test
    public void testInitializeActivity() {
        NetworkTask task1 = getNetworkTask1();
        task1 = getNetworkTaskDAO().insertNetworkTask(task1);
        LogEntry logEntry = getLogEntryWithNetworkTaskId(task1.getId());
        getLogDAO().insertAndDeleteLog(logEntry);
        AccessTypeData data1 = getAccessTypeDataWithNetworkTaskId(task1.getId());
        data1.setStopOnSuccess(false);
        getAccessTypeDataDAO().insertAccessTypeData(data1);
        NetworkTask task2 = getNetworkTask2();
        task2 = getNetworkTaskDAO().insertNetworkTask(task2);
        AccessTypeData data2 = getAccessTypeDataWithNetworkTaskId(task2.getId());
        getAccessTypeDataDAO().insertAccessTypeData(data2);
        NetworkTask task3 = getNetworkTask3();
        task3 = getNetworkTaskDAO().insertNetworkTask(task3);
        AccessTypeData data3 = getAccessTypeDataWithNetworkTaskId(task3.getId());
        getAccessTypeDataDAO().insertAccessTypeData(data3);
        NetworkTask task4 = getNetworkTask4();
        task4 = getNetworkTaskDAO().insertNetworkTask(task4);
        AccessTypeData data4 = getAccessTypeDataWithNetworkTaskId(task4.getId());
        getAccessTypeDataDAO().insertAccessTypeData(data4);
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        rebindNetworkTasks(activityScenario);
        onView(withId(R.id.listview_activity_main_network_tasks)).check(matches(withListSize(4)));
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Network task 1")));
        onView(allOf(withId(R.id.textview_list_item_network_task_status), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Status: Stopped")));
        onView(allOf(withId(R.id.textview_list_item_network_task_instances), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Instances: 0 active")));
        onView(allOf(withId(R.id.textview_list_item_network_task_accesstype), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Type: Connect")));
        onView(allOf(withId(R.id.textview_list_item_network_task_address), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Host: 127.0.0.1 Port: 80")));
        onView(allOf(withId(R.id.textview_list_item_network_task_interval), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Interval: 15 minutes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_stop_on_success), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Stop on success: no")));
        onView(allOf(withId(R.id.textview_list_item_network_task_only_wifi), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Only on WiFi: no")));
        onView(allOf(withId(R.id.textview_list_item_network_task_notification), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Notifications (high priority): yes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_last_exec_timestamp), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Last execution: successful, Mar 17, 1980 12:00:00 AM")));
        onView(allOf(withId(R.id.textview_list_item_network_task_last_exec_message), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Last execution message: TestMessage")));
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Network task 2")));
        onView(allOf(withId(R.id.textview_list_item_network_task_status), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Status: Stopped")));
        onView(allOf(withId(R.id.textview_list_item_network_task_instances), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Instances: 0 active")));
        onView(allOf(withId(R.id.textview_list_item_network_task_accesstype), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Type: Ping, package size: 1234")));
        onView(allOf(withId(R.id.textview_list_item_network_task_address), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Host: localhost")));
        onView(allOf(withId(R.id.textview_list_item_network_task_interval), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Interval: 40 minutes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_stop_on_success), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Stop on success: yes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_only_wifi), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Only on WiFi: yes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_notification), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Notifications: no")));
        onView(allOf(withId(R.id.textview_list_item_network_task_last_exec_timestamp), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Last execution: not executed")));
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("Network task 3")));
        onView(allOf(withId(R.id.textview_list_item_network_task_status), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("Status: Stopped")));
        onView(allOf(withId(R.id.textview_list_item_network_task_instances), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("Instances: 0 active")));
        onView(allOf(withId(R.id.textview_list_item_network_task_accesstype), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("Type: Download")));
        onView(allOf(withId(R.id.textview_list_item_network_task_address), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("URL: https://localhost")));
        onView(allOf(withId(R.id.textview_list_item_network_task_resolve_rules), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("Resolve rules: 0 defined")));
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("Headers: default")));
        onView(allOf(withId(R.id.textview_list_item_network_task_interval), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("Interval: 40 minutes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_ignore_ssl_error), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("Ignore certificate errors: yes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_only_wifi), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("Only on WiFi: yes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_notification), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("Notifications: no")));
        onView(allOf(withId(R.id.textview_list_item_network_task_last_exec_timestamp), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("Last execution: not executed")));
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 3))).check(matches(withText("Network task 4")));
        onView(allOf(withId(R.id.textview_list_item_network_task_status), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 3))).check(matches(withText("Status: Stopped")));
        onView(allOf(withId(R.id.textview_list_item_network_task_instances), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 3))).check(matches(withText("Instances: 0 active")));
        onView(allOf(withId(R.id.textview_list_item_network_task_accesstype), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 3))).check(matches(withText("Type: SNMPv2c (TCP)")));
        onView(allOf(withId(R.id.textview_list_item_network_task_address), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 3))).check(matches(withText("Host: 192.168.1.1 Port: 161")));
        onView(allOf(withId(R.id.textview_list_item_network_task_interval), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 3))).check(matches(withText("Interval: 15 minutes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_stop_on_success), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 3))).check(matches(withText("Stop on success: yes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_only_wifi), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 3))).check(matches(withText("Only on WiFi: no")));
        onView(allOf(withId(R.id.textview_list_item_network_task_notification), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 3))).check(matches(withText("Notifications: no")));
        onView(allOf(withId(R.id.textview_list_item_network_task_last_exec_timestamp), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 3))).check(matches(withText("Last execution: not executed")));
        onView(allOf(withId(R.id.textview_list_item_network_task_snmp_community), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 3))).check(matches(not(isDisplayed())));
        onView(allOf(withId(R.id.textview_list_item_network_task_snmp_interfaces), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 3))).check(matches(withText("Interfaces: 0 configured, 0 monitored")));
        activityScenario.close();
    }

    @Test
    public void testSAFNoticeSAFDisabled() {
        getNetworkTaskDAO().insertNetworkTask(getNetworkTask1());
        getPreferenceManager().setPreferenceAllowArbitraryFileLocation(false);
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class);
        waitUntilTopWindowFocused(500);
        onView(withId(R.id.textview_dialog_general_message_title)).check(matches(withText("Important: next update requires reinstallation")));
        onView(withId(R.id.textview_dialog_general_message_message)).check(matches(withText(getExpectedSAFNoticeMessage(getExpectedSAFNoticeMessageDisabled()))));
        onView(withId(R.id.checkbox_dialog_general_message_donotshowagain)).check(matches(withText("Do not show again")));
        onView(withId(R.id.checkbox_dialog_general_message_donotshowagain)).check(matches(isDisplayed()));
        onView(withId(R.id.checkbox_dialog_general_message_donotshowagain)).check(matches(not(isChecked())));
        onView(withId(R.id.imageview_dialog_general_message_ok)).perform(clickAfterWindowSettled());
        assertFalse(getPreferenceManager().getPreferenceSAFNoticeShown());
        activityScenario.close();
    }

    @Test
    public void testSAFNoticeSAFEnabled() {
        getNetworkTaskDAO().insertNetworkTask(getNetworkTask1());
        getPreferenceManager().setPreferenceAllowArbitraryFileLocation(true);
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class);
        waitUntilTopWindowFocused(500);
        onView(withId(R.id.textview_dialog_general_message_title)).check(matches(withText("Important: next update requires reinstallation")));
        onView(withId(R.id.textview_dialog_general_message_message)).check(matches(withText(getExpectedSAFNoticeMessage(getExpectedSAFNoticeMessageEnabled()))));
        onView(withId(R.id.checkbox_dialog_general_message_donotshowagain)).check(matches(withText("Do not show again")));
        onView(withId(R.id.imageview_dialog_general_message_ok)).perform(clickAfterWindowSettled());
        assertFalse(getPreferenceManager().getPreferenceSAFNoticeShown());
        activityScenario.close();
    }

    @Test
    public void testSAFNoticeNoNetworkTasks() {
        getPreferenceManager().setPreferenceAllowArbitraryFileLocation(false);
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class);
        waitUntilTopWindowFocused(500);
        onView(withId(R.id.textview_dialog_general_message_title)).check(matches(withText("Important: next update requires reinstallation")));
        onView(withId(R.id.textview_dialog_general_message_message)).check(matches(withText(getExpectedSAFNoticeMessage(getExpectedSAFNoticeMessageDisabled()))));
        onView(withId(R.id.imageview_dialog_general_message_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.listview_activity_main_network_tasks)).check(matches(withListSize(0)));
        activityScenario.close();
    }

    @Test
    public void testSAFNoticeDoNotShowAgain() {
        getNetworkTaskDAO().insertNetworkTask(getNetworkTask1());
        getPreferenceManager().setPreferenceAllowArbitraryFileLocation(false);
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class);
        waitUntilTopWindowFocused(500);
        onView(withId(R.id.textview_dialog_general_message_title)).check(matches(withText("Important: next update requires reinstallation")));
        onView(withId(R.id.imageview_dialog_general_message_ok)).perform(clickAfterWindowSettled());
        assertFalse(getPreferenceManager().getPreferenceSAFNoticeShown());
        activityScenario.onActivity(Activity::recreate);
        waitUntilTopWindowFocused(500);
        onView(withId(R.id.textview_dialog_general_message_title)).check(matches(withText("Important: next update requires reinstallation")));
        onView(withId(R.id.checkbox_dialog_general_message_donotshowagain)).perform(clickAfterWindowSettled());
        onView(withId(R.id.checkbox_dialog_general_message_donotshowagain)).check(matches(isChecked()));
        onView(withId(R.id.imageview_dialog_general_message_ok)).perform(clickAfterWindowSettled());
        assertTrue(getPreferenceManager().getPreferenceSAFNoticeShown());
        activityScenario.onActivity(Activity::recreate);
        waitUntilTopWindowFocused(500);
        onView(withId(R.id.textview_dialog_general_message_title)).check(doesNotExist());
        onView(withId(R.id.listview_activity_main_network_tasks)).check(matches(withListSize(1)));
        activityScenario.close();
    }

    @Test
    public void testInitializeActivityWithInconsistentIndex() {
        NetworkTask task1 = getNetworkTask1();
        task1.setIndex(5);
        task1 = getNetworkTaskDAO().insertNetworkTask(task1);
        LogEntry logEntry = getLogEntryWithNetworkTaskId(task1.getId());
        getLogDAO().insertAndDeleteLog(logEntry);
        AccessTypeData data1 = getAccessTypeDataWithNetworkTaskId(task1.getId());
        data1.setStopOnSuccess(false);
        getAccessTypeDataDAO().insertAccessTypeData(data1);
        NetworkTask task2 = getNetworkTask2();
        task2.setIndex(3);
        task2 = getNetworkTaskDAO().insertNetworkTask(task2);
        AccessTypeData data2 = getAccessTypeDataWithNetworkTaskId(task2.getId());
        getAccessTypeDataDAO().insertAccessTypeData(data2);
        NetworkTask task3 = getNetworkTask3();
        task3.setIndex(1);
        task3 = getNetworkTaskDAO().insertNetworkTask(task3);
        AccessTypeData data3 = getAccessTypeDataWithNetworkTaskId(task3.getId());
        getAccessTypeDataDAO().insertAccessTypeData(data3);
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        rebindNetworkTasks(activityScenario);
        onView(withId(R.id.listview_activity_main_network_tasks)).check(matches(withListSize(3)));
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Network task 1")));
        onView(allOf(withId(R.id.textview_list_item_network_task_status), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Status: Stopped")));
        onView(allOf(withId(R.id.textview_list_item_network_task_instances), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Instances: 0 active")));
        onView(allOf(withId(R.id.textview_list_item_network_task_accesstype), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Type: Download")));
        onView(allOf(withId(R.id.textview_list_item_network_task_address), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("URL: https://localhost")));
        onView(allOf(withId(R.id.textview_list_item_network_task_resolve_rules), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Resolve rules: 0 defined")));
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Headers: default")));
        onView(allOf(withId(R.id.textview_list_item_network_task_interval), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Interval: 40 minutes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_ignore_ssl_error), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Ignore certificate errors: yes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_only_wifi), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Only on WiFi: yes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_notification), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Notifications: no")));
        onView(allOf(withId(R.id.textview_list_item_network_task_last_exec_timestamp), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Last execution: not executed")));
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Network task 2")));
        onView(allOf(withId(R.id.textview_list_item_network_task_status), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Status: Stopped")));
        onView(allOf(withId(R.id.textview_list_item_network_task_instances), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Instances: 0 active")));
        onView(allOf(withId(R.id.textview_list_item_network_task_accesstype), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Type: Ping, package size: 1234")));
        onView(allOf(withId(R.id.textview_list_item_network_task_address), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Host: localhost")));
        onView(allOf(withId(R.id.textview_list_item_network_task_interval), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Interval: 40 minutes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_stop_on_success), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Stop on success: yes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_only_wifi), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Only on WiFi: yes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_notification), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Notifications: no")));
        onView(allOf(withId(R.id.textview_list_item_network_task_last_exec_timestamp), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Last execution: not executed")));
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("Network task 3")));
        onView(allOf(withId(R.id.textview_list_item_network_task_status), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("Status: Stopped")));
        onView(allOf(withId(R.id.textview_list_item_network_task_instances), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("Instances: 0 active")));
        onView(allOf(withId(R.id.textview_list_item_network_task_accesstype), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("Type: Connect")));
        onView(allOf(withId(R.id.textview_list_item_network_task_address), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("Host: 127.0.0.1 Port: 80")));
        onView(allOf(withId(R.id.textview_list_item_network_task_interval), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("Interval: 15 minutes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_stop_on_success), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("Stop on success: no")));
        onView(allOf(withId(R.id.textview_list_item_network_task_only_wifi), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("Only on WiFi: no")));
        onView(allOf(withId(R.id.textview_list_item_network_task_notification), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("Notifications (high priority): yes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_last_exec_timestamp), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("Last execution: successful, Mar 17, 1980 12:00:00 AM")));
        onView(allOf(withId(R.id.textview_list_item_network_task_last_exec_message), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("Last execution message: TestMessage")));
        List<NetworkTask> readTasks = getNetworkTaskDAO().readAllNetworkTasks();
        NetworkTask readTask0 = readTasks.get(0);
        NetworkTask readTask1 = readTasks.get(1);
        NetworkTask readTask2 = readTasks.get(2);
        assertEquals(0, readTask0.getIndex());
        assertEquals(1, readTask1.getIndex());
        assertEquals(2, readTask2.getIndex());
        assertTrue(readTask0.isTechnicallyEqual(getNetworkTask3()));
        assertTrue(readTask1.isTechnicallyEqual(getNetworkTask2()));
        assertTrue(readTask2.isTechnicallyEqual(getNetworkTask1()));
        activityScenario.close();
    }

    @Test
    public void testDismissAlarmDialogOk() {
        NetworkTask task = getNetworkTask1();
        startAlarmService(task);
        assertTrue(AlarmService.isRunning());
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.imageview_dialog_confirm_ok)).perform(clickAfterWindowSettled());
        TestUtil.waitUntil(() -> !AlarmService.isRunning(), 50);
        assertFalse(AlarmService.isRunning());
    }

    @Test
    public void testDismissAlarmDialogCancel() {
        NetworkTask task = getNetworkTask1();
        startAlarmService(task);
        assertTrue(AlarmService.isRunning());
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.imageview_dialog_confirm_cancel)).perform(clickAfterWindowSettled());
        assertTrue(AlarmService.isRunning());
        stopAlarmService();
    }

    @Test
    public void testDismissAlarmOnStop() throws Exception {
        getPreferenceManager().setPreferenceAlarmOnHighPrio(true);
        NetworkTask task = getNetworkTask1();
        task.setRunning(true);
        task.setNotification(true);
        task.setHighPrio(true);
        task = getNetworkTaskDAO().insertNetworkTask(task);
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        startAlarmService(task);
        assertTrue(AlarmService.isRunning());
        assertTrue(AlarmService.isPlayingAlarm(task));
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Network task 1 (alarm playing)")));
        onView(allOf(withId(R.id.imageview_list_item_network_task_start_stop), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        TestUtil.waitUntil(() -> !AlarmService.isRunning(), 50);
        assertFalse(AlarmService.isRunning());
        Thread.sleep(1000);
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Network task 1")));
    }

    @Test
    public void testAddDeleteNetworkTask() {
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(withId(R.id.listview_activity_main_network_tasks)).check(matches(withListSize(0)));
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.listview_activity_main_network_tasks)).check(matches(withListSize(1)));
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.listview_activity_main_network_tasks)).check(matches(withListSize(2)));
        assertEquals(2, getAdapter(activityScenario).getItemCount());
        assertEquals(0, getAdapter(activityScenario).getItem(0).getNetworkTask().getIndex());
        assertEquals(1, getAdapter(activityScenario).getItem(1).getNetworkTask().getIndex());
        onView(allOf(withId(R.id.imageview_list_item_network_task_delete), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).perform(click());
        onView(withId(R.id.imageview_dialog_confirm_cancel)).perform(clickAfterWindowSettled());
        onView(withId(R.id.listview_activity_main_network_tasks)).check(matches(withListSize(2)));
        assertEquals(2, getAdapter(activityScenario).getItemCount());
        assertEquals(0, getAdapter(activityScenario).getItem(0).getNetworkTask().getIndex());
        assertEquals(1, getAdapter(activityScenario).getItem(1).getNetworkTask().getIndex());
        onView(allOf(withId(R.id.imageview_list_item_network_task_delete), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).perform(click());
        onView(withId(R.id.imageview_dialog_confirm_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.listview_activity_main_network_tasks)).check(matches(withListSize(1)));
        assertEquals(1, getAdapter(activityScenario).getItemCount());
        assertEquals(0, getAdapter(activityScenario).getItem(0).getNetworkTask().getIndex());
        activityScenario.close();
    }

    @Test
    public void testSwipeDeleteNetworkTask() {
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.listview_activity_main_network_tasks)).check(matches(withListSize(3)));
        assertEquals(0, getAdapter(activityScenario).getItem(0).getNetworkTask().getIndex());
        assertEquals(1, getAdapter(activityScenario).getItem(1).getNetworkTask().getIndex());
        assertEquals(2, getAdapter(activityScenario).getItem(2).getNetworkTask().getIndex());
        onView(withRecyclerView(R.id.listview_activity_main_network_tasks).atPosition(1)).perform(ViewActions.swipeRight());
        onView(withId(R.id.imageview_dialog_confirm_cancel)).perform(clickAfterWindowSettled());
        onView(withId(R.id.listview_activity_main_network_tasks)).check(matches(withListSize(3)));
        onView(withRecyclerView(R.id.listview_activity_main_network_tasks).atPosition(1)).perform(ViewActions.swipeRight());
        onView(withId(R.id.imageview_dialog_confirm_ok)).perform(clickAfterWindowSettled());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.listview_activity_main_network_tasks)).check(matches(withListSize(2)));
        assertEquals(0, getAdapter(activityScenario).getItem(0).getNetworkTask().getIndex());
        assertEquals(1, getAdapter(activityScenario).getItem(1).getNetworkTask().getIndex());
        onView(withRecyclerView(R.id.listview_activity_main_network_tasks).atPosition(1)).perform(ViewActions.swipeRight());
        onView(withId(R.id.imageview_dialog_confirm_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.listview_activity_main_network_tasks)).check(matches(withListSize(1)));
        assertEquals(0, getAdapter(activityScenario).getItem(0).getNetworkTask().getIndex());
        activityScenario.close();
    }

    @Test
    public void testAddDeleteNetworkTaskIndex() {
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Network task 1")));
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Network task 1")));
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Network task 2")));
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Network task 1")));
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Network task 2")));
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("Network task 3")));
        onView(allOf(withId(R.id.imageview_list_item_network_task_delete), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).perform(click());
        onView(withId(R.id.imageview_dialog_confirm_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Network task 1")));
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Network task 2")));
        onView(allOf(withId(R.id.imageview_list_item_network_task_delete), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.imageview_dialog_confirm_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Network task 1")));
        activityScenario.close();
    }

    @Test
    public void testSwipeDeleteNetworkTaskIndex() {
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Network task 1")));
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Network task 1")));
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Network task 2")));
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Network task 1")));
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Network task 2")));
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("Network task 3")));
        onView(withRecyclerView(R.id.listview_activity_main_network_tasks).atPosition(1)).perform(ViewActions.swipeRight());
        onView(withId(R.id.imageview_dialog_confirm_ok)).perform(clickAfterWindowSettled());
        onView(isRoot()).perform(waitFor(500));
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Network task 1")));
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Network task 2")));
        onView(withRecyclerView(R.id.listview_activity_main_network_tasks).atPosition(0)).perform(ViewActions.swipeRight());
        onView(withId(R.id.imageview_dialog_confirm_ok)).perform(clickAfterWindowSettled());
        onView(isRoot()).perform(waitFor(500));
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Network task 1")));
        activityScenario.close();
    }

    @Test
    public void testNetworkTaskItemText() {
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Network task 1")));
        onView(allOf(withId(R.id.textview_list_item_network_task_status), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Status: Stopped")));
        onView(allOf(withId(R.id.imageview_list_item_network_task_start_stop), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withDrawable(R.drawable.icon_start_shadow)));
        onView(allOf(withId(R.id.textview_list_item_network_task_instances), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Instances: 0 active")));
        onView(allOf(withId(R.id.textview_list_item_network_task_accesstype), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Type: Ping, package size: 56")));
        onView(allOf(withId(R.id.textview_list_item_network_task_address), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Host: 192.168.178.1")));
        onView(allOf(withId(R.id.textview_list_item_network_task_interval), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Interval: 15 minutes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_stop_on_success), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Stop on success: no")));
        onView(allOf(withId(R.id.textview_list_item_network_task_only_wifi), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Only on WiFi: no")));
        onView(allOf(withId(R.id.textview_list_item_network_task_notification), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Notifications: no")));
        onView(allOf(withId(R.id.textview_list_item_network_task_last_exec_timestamp), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Last execution: not executed")));
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("Connect")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("localhost"));
        onView(withId(R.id.edittext_dialog_network_task_edit_port)).perform(replaceText("80"));
        onView(withId(R.id.edittext_dialog_network_task_edit_interval)).perform(replaceText("60"));
        onView(withId(R.id.switch_dialog_network_task_edit_stop_on_success)).perform(clickAfterWindowSettled());
        onView(withId(R.id.switch_dialog_network_task_edit_only_wifi)).perform(clickAfterWindowSettled());
        onView(withId(R.id.switch_dialog_network_task_edit_notification)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        setTaskInstances(activityScenario, 1, 1);
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Network task 2")));
        onView(allOf(withId(R.id.textview_list_item_network_task_status), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Status: Stopped")));
        onView(allOf(withId(R.id.imageview_list_item_network_task_start_stop), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withDrawable(R.drawable.icon_start_shadow)));
        onView(allOf(withId(R.id.textview_list_item_network_task_instances), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Instances: 1 active")));
        onView(allOf(withId(R.id.textview_list_item_network_task_accesstype), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Type: Connect")));
        onView(allOf(withId(R.id.textview_list_item_network_task_address), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Host: localhost Port: 80")));
        onView(allOf(withId(R.id.textview_list_item_network_task_interval), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Interval: 60 minutes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_stop_on_success), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Stop on success: yes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_only_wifi), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Only on WiFi: yes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_notification), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Notifications: yes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_last_exec_timestamp), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Last execution: not executed")));
        setTaskExecuted(activityScenario, 1, new GregorianCalendar(1980, Calendar.MARCH, 17), true, "Success");
        onView(allOf(withId(R.id.textview_list_item_network_task_last_exec_timestamp), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Last execution: successful, Mar 17, 1980 12:00:00 AM")));
        onView(allOf(withId(R.id.textview_list_item_network_task_failure_count), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Failures since last success: 0")));
        onView(allOf(withId(R.id.textview_list_item_network_task_last_exec_message), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Last execution message: Success")));
        setTaskExecuted(activityScenario, 1, new GregorianCalendar(2020, Calendar.DECEMBER, 1), false, "connection failed");
        setTaskInstances(activityScenario, 1, 2);
        setTaskFailureCount(activityScenario, 1, 1);
        onView(allOf(withId(R.id.textview_list_item_network_task_instances), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Instances: 2 active")));
        onView(allOf(withId(R.id.textview_list_item_network_task_last_exec_timestamp), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Last execution: failed, Dec 1, 2020 12:00:00 AM")));
        onView(allOf(withId(R.id.textview_list_item_network_task_failure_count), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Failures since last success: 1")));
        onView(allOf(withId(R.id.textview_list_item_network_task_last_exec_message), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Last execution message: connection failed")));
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("Download")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("http://test"));
        onView(withId(R.id.edittext_dialog_network_task_edit_interval)).perform(replaceText("60"));
        onView(withId(R.id.linearlayout_dialog_network_task_edit_certificate_settings)).perform(performClickIgnoringVisibility());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.switch_dialog_certificate_settings_allow_legacy_tls)).perform(click());
        onView(withId(R.id.switch_dialog_certificate_settings_failure_on_certificate_expiry)).perform(click());
        onView(withId(R.id.edittext_dialog_certificate_settings_expiry_days)).perform(replaceText("45"));
        onView(withId(R.id.switch_dialog_certificate_settings_ignore_ssl_error)).perform(click());
        onView(withId(R.id.imageview_dialog_certificate_settings_ok)).perform(click());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.switch_dialog_network_task_edit_only_wifi)).perform(clickAfterWindowSettled());
        onView(withId(R.id.switch_dialog_network_task_edit_notification)).perform(clickAfterWindowSettled());
        onView(withId(R.id.switch_dialog_network_task_edit_high_prio)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("Network task 3")));
        onView(allOf(withId(R.id.textview_list_item_network_task_status), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("Status: Stopped")));
        onView(allOf(withId(R.id.imageview_list_item_network_task_start_stop), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withDrawable(R.drawable.icon_start_shadow)));
        onView(allOf(withId(R.id.textview_list_item_network_task_instances), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("Instances: 0 active")));
        onView(allOf(withId(R.id.textview_list_item_network_task_accesstype), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("Type: Download")));
        onView(allOf(withId(R.id.textview_list_item_network_task_address), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("URL: http://test")));
        onView(allOf(withId(R.id.textview_list_item_network_task_resolve_rules), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("Resolve rules: 0 defined")));
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("Headers: default")));
        onView(allOf(withId(R.id.textview_list_item_network_task_interval), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("Interval: 60 minutes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_ignore_ssl_error), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("Ignore certificate errors: yes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_only_wifi), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("Only on WiFi: yes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_notification), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("Notifications (high priority): yes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_last_exec_timestamp), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("Last execution: not executed")));
        NetworkTask downloadTask = getNetworkTaskDAO().readAllNetworkTasks().get(2);
        AccessTypeData downloadData = getAccessTypeDataDAO().readAccessTypeDataForNetworkTask(downloadTask.getId());
        assertTrue(downloadData.isAllowLegacyTLS());
        assertTrue(downloadData.isIgnoreSSLError());
        assertTrue(downloadData.isFailureOnCertificateExpiry());
        assertEquals(45, downloadData.getFailureOnCertificateExpiryDays());
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("SNMP")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("192.168.1.1"));
        onView(withId(R.id.edittext_dialog_network_task_edit_interval)).perform(replaceText("30"));
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 3))).check(matches(withText("Network task 4")));
        onView(allOf(withId(R.id.textview_list_item_network_task_status), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 3))).check(matches(withText("Status: Stopped")));
        onView(allOf(withId(R.id.imageview_list_item_network_task_start_stop), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 3))).check(matches(withDrawable(R.drawable.icon_start_shadow)));
        onView(allOf(withId(R.id.textview_list_item_network_task_instances), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 3))).check(matches(withText("Instances: 0 active")));
        onView(allOf(withId(R.id.textview_list_item_network_task_accesstype), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 3))).check(matches(withText("Type: SNMPv2c")));
        onView(allOf(withId(R.id.textview_list_item_network_task_address), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 3))).check(matches(withText("Host: 192.168.1.1 Port: 161")));
        onView(allOf(withId(R.id.textview_list_item_network_task_interval), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 3))).check(matches(withText("Interval: 30 minutes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_stop_on_success), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 3))).check(matches(withText("Stop on success: no")));
        onView(allOf(withId(R.id.textview_list_item_network_task_only_wifi), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 3))).check(matches(withText("Only on WiFi: no")));
        onView(allOf(withId(R.id.textview_list_item_network_task_notification), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 3))).check(matches(withText("Notifications: no")));
        onView(allOf(withId(R.id.textview_list_item_network_task_last_exec_timestamp), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 3))).check(matches(withText("Last execution: not executed")));
        onView(allOf(withId(R.id.textview_list_item_network_task_snmp_community), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 3))).check(matches(not(isDisplayed())));
        onView(allOf(withId(R.id.textview_list_item_network_task_snmp_interfaces), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 3))).check(matches(withText("Interfaces: 0 configured, 0 monitored")));
        activityScenario.close();
    }

    @Test
    public void testNetworkTaskItemTextWithoutNotificationPermission() {
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withId(R.id.switch_dialog_network_task_edit_notification)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_notification), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Notifications: yes")));
        permissionManager.setHasPostNotificationsPermission(false);
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_notification), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Notifications: no")));
        activityScenario.close();
    }

    @Test
    public void testLocalNetworkPermissionRequestedAfterNotificationPermission() {
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        getNoBackupPreferenceManager().setPreferenceAskedLocalNetworkPermission(false);
        permissionManager.setHasLocalNetworkPermission(false);
        NetworkTaskMainActivity activity = (NetworkTaskMainActivity) getActivity(activityScenario);
        activity.onPermissionRequestFinished(PermissionExplainDialog.Permission.POST_NOTIFICATIONS);
        assertEquals(1, permissionManager.getRequestLocalNetworkPermissionCalls());
        assertTrue(getNoBackupPreferenceManager().getPreferenceAskedLocalNetworkPermission());
        activity.onPermissionRequestFinished(PermissionExplainDialog.Permission.POST_NOTIFICATIONS);
        assertEquals(1, permissionManager.getRequestLocalNetworkPermissionCalls());
        assertEquals(0, permissionManager.getRequestPostNotificationsPermissionCalls());
        activityScenario.close();
    }

    @Test
    public void testLocalNetworkPermissionNotRequestedIfGranted() {
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        getNoBackupPreferenceManager().setPreferenceAskedLocalNetworkPermission(false);
        permissionManager.setHasLocalNetworkPermission(true);
        NetworkTaskMainActivity activity = (NetworkTaskMainActivity) getActivity(activityScenario);
        activity.onPermissionRequestFinished(PermissionExplainDialog.Permission.POST_NOTIFICATIONS);
        assertEquals(0, permissionManager.getRequestLocalNetworkPermissionCalls());
        assertFalse(getNoBackupPreferenceManager().getPreferenceAskedLocalNetworkPermission());
        activityScenario.close();
    }

    @Test
    public void testLocalNetworkPermissionNotRequestedAfterLocalNetworkPermission() {
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        getNoBackupPreferenceManager().setPreferenceAskedLocalNetworkPermission(false);
        permissionManager.setHasLocalNetworkPermission(false);
        NetworkTaskMainActivity activity = (NetworkTaskMainActivity) getActivity(activityScenario);
        activity.onPermissionRequestFinished(PermissionExplainDialog.Permission.LOCAL_NETWORK);
        assertEquals(0, permissionManager.getRequestLocalNetworkPermissionCalls());
        assertFalse(getNoBackupPreferenceManager().getPreferenceAskedLocalNetworkPermission());
        activityScenario.close();
    }

    @Test
    public void testNetworkTaskItemTextPingPackageSize() {
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withId(R.id.edittext_dialog_network_task_edit_ping_package_size)).perform(replaceText("1"));
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Network task 1")));
        onView(allOf(withId(R.id.textview_list_item_network_task_status), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Status: Stopped")));
        onView(allOf(withId(R.id.imageview_list_item_network_task_start_stop), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withDrawable(R.drawable.icon_start_shadow)));
        onView(allOf(withId(R.id.textview_list_item_network_task_instances), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Instances: 0 active")));
        onView(allOf(withId(R.id.textview_list_item_network_task_accesstype), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Type: Ping, package size: 1")));
        onView(allOf(withId(R.id.textview_list_item_network_task_address), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Host: 192.168.178.1")));
        onView(allOf(withId(R.id.textview_list_item_network_task_interval), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Interval: 15 minutes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_stop_on_success), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Stop on success: no")));
        onView(allOf(withId(R.id.textview_list_item_network_task_only_wifi), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Only on WiFi: no")));
        onView(allOf(withId(R.id.textview_list_item_network_task_notification), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Notifications: no")));
        onView(allOf(withId(R.id.textview_list_item_network_task_last_exec_timestamp), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Last execution: not executed")));
        openActionBarOverflowOrOptionsMenu(TestRegistry.getContext());
        onView(withText("Settings")).perform(click());
        onView(withId(R.id.switch_activity_global_settings_enforce_ping_package_size_enabled)).perform(click());
        onView(isRoot()).perform(ViewActions.pressBack());
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Network task 1")));
        onView(allOf(withId(R.id.textview_list_item_network_task_status), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Status: Stopped")));
        onView(allOf(withId(R.id.imageview_list_item_network_task_start_stop), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withDrawable(R.drawable.icon_start_shadow)));
        onView(allOf(withId(R.id.textview_list_item_network_task_instances), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Instances: 0 active")));
        onView(allOf(withId(R.id.textview_list_item_network_task_accesstype), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Type: Ping, package size: default")));
        onView(allOf(withId(R.id.textview_list_item_network_task_address), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Host: 192.168.178.1")));
        onView(allOf(withId(R.id.textview_list_item_network_task_interval), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Interval: 15 minutes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_stop_on_success), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Stop on success: no")));
        onView(allOf(withId(R.id.textview_list_item_network_task_only_wifi), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Only on WiFi: no")));
        onView(allOf(withId(R.id.textview_list_item_network_task_notification), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Notifications: no")));
        onView(allOf(withId(R.id.textview_list_item_network_task_last_exec_timestamp), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Last execution: not executed")));
        openActionBarOverflowOrOptionsMenu(TestRegistry.getContext());
        onView(withText("Settings")).perform(click());
        onView(withId(R.id.switch_activity_global_settings_enforce_ping_package_size_enabled)).perform(click());
        onView(isRoot()).perform(ViewActions.pressBack());
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Network task 1")));
        onView(allOf(withId(R.id.textview_list_item_network_task_status), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Status: Stopped")));
        onView(allOf(withId(R.id.imageview_list_item_network_task_start_stop), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withDrawable(R.drawable.icon_start_shadow)));
        onView(allOf(withId(R.id.textview_list_item_network_task_instances), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Instances: 0 active")));
        onView(allOf(withId(R.id.textview_list_item_network_task_accesstype), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Type: Ping, package size: 1")));
        onView(allOf(withId(R.id.textview_list_item_network_task_address), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Host: 192.168.178.1")));
        onView(allOf(withId(R.id.textview_list_item_network_task_interval), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Interval: 15 minutes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_stop_on_success), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Stop on success: no")));
        onView(allOf(withId(R.id.textview_list_item_network_task_only_wifi), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Only on WiFi: no")));
        onView(allOf(withId(R.id.textview_list_item_network_task_notification), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Notifications: no")));
        onView(allOf(withId(R.id.textview_list_item_network_task_last_exec_timestamp), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Last execution: not executed")));
        activityScenario.close();
    }

    @Test
    public void testNetworkTaskChangeTitleTextOk() {
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Network task 1")));
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Network task 2")));
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("Network task 3")));
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).perform(click());
        onView(withId(R.id.textview_dialog_settings_input_title)).check(matches(withText("Network task name")));
        onView(withId(R.id.edittext_dialog_settings_input_value)).perform(replaceText("test name"));
        onView(withId(R.id.imageview_dialog_settings_input_ok)).perform(click());
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("test name")));
        onView(isRoot()).perform(waitFor(500));
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).perform(click());
        onView(withId(R.id.textview_dialog_settings_input_title)).check(matches(withText("Network task name")));
        onView(withId(R.id.edittext_dialog_settings_input_value)).perform(replaceText("Network task"));
        onView(withId(R.id.imageview_dialog_settings_input_ok)).perform(click());
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Network task 2")));
        onView(isRoot()).perform(waitFor(500));
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).perform(click());
        onView(withId(R.id.textview_dialog_settings_input_title)).check(matches(withText("Network task name")));
        onView(withId(R.id.edittext_dialog_settings_input_value)).perform(replaceText(""));
        onView(withId(R.id.imageview_dialog_settings_input_ok)).perform(click());
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Network task 2")));
        activityScenario.close();
    }

    @Test
    public void testNetworkTaskChangeTitleTextDatabase() {
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Network task 1")));
        NetworkTask task = getNetworkTaskDAO().readAllNetworkTasks().get(0);
        assertEquals("Network task", task.getName());
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.edittext_dialog_settings_input_value)).perform(replaceText("test name"));
        onView(withId(R.id.imageview_dialog_settings_input_ok)).perform(click());
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("test name")));
        task = getNetworkTaskDAO().readAllNetworkTasks().get(0);
        assertEquals("test name", task.getName());
        onView(isRoot()).perform(waitFor(500));
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.edittext_dialog_settings_input_value)).perform(replaceText(""));
        onView(withId(R.id.imageview_dialog_settings_input_ok)).perform(click());
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Network task 1")));
        task = getNetworkTaskDAO().readAllNetworkTasks().get(0);
        assertEquals("Network task", task.getName());
    }

    @Test
    public void testNetworkTaskChangeTitleTextCancel() {
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Network task 1")));
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.edittext_dialog_settings_input_value)).perform(replaceText("testname"));
        onView(withId(R.id.imageview_dialog_settings_input_cancel)).perform(click());
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Network task 1")));
        activityScenario.close();
    }

    @Test
    public void testEditNetworkTask() {
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("localhost"));
        onView(withId(R.id.edittext_dialog_network_task_edit_interval)).perform(replaceText("60"));
        onView(withId(R.id.switch_dialog_network_task_edit_stop_on_success)).perform(clickAfterWindowSettled());
        onView(withId(R.id.switch_dialog_network_task_edit_only_wifi)).perform(clickAfterWindowSettled());
        onView(withId(R.id.switch_dialog_network_task_edit_notification)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_network_task_edit_cancel)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_accesstype), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Type: Ping, package size: 56")));
        onView(allOf(withId(R.id.textview_list_item_network_task_address), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Host: 192.168.178.1")));
        onView(allOf(withId(R.id.textview_list_item_network_task_interval), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Interval: 15 minutes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_stop_on_success), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Stop on success: no")));
        onView(allOf(withId(R.id.textview_list_item_network_task_only_wifi), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Only on WiFi: no")));
        onView(allOf(withId(R.id.textview_list_item_network_task_notification), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Notifications: no")));
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("localhost"));
        onView(withId(R.id.edittext_dialog_network_task_edit_interval)).perform(replaceText("60"));
        onView(withId(R.id.edittext_dialog_network_task_edit_ping_package_size)).perform(replaceText("5678"));
        onView(withId(R.id.switch_dialog_network_task_edit_stop_on_success)).perform(clickAfterWindowSettled());
        onView(withId(R.id.switch_dialog_network_task_edit_only_wifi)).perform(clickAfterWindowSettled());
        onView(withId(R.id.switch_dialog_network_task_edit_notification)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_accesstype), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Type: Ping, package size: 5678")));
        onView(allOf(withId(R.id.textview_list_item_network_task_address), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Host: localhost")));
        onView(allOf(withId(R.id.textview_list_item_network_task_interval), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Interval: 60 minutes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_stop_on_success), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Stop on success: yes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_only_wifi), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Only on WiFi: yes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_notification), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Notifications: yes")));
        activityScenario.close();
    }

    @Test
    public void testCopyNetworkTask() {
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.listview_activity_main_network_tasks)).check(matches(withListSize(1)));
        onView(allOf(withId(R.id.imageview_list_item_network_task_copy), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("localhost"));
        onView(withId(R.id.edittext_dialog_network_task_edit_interval)).perform(replaceText("60"));
        onView(withId(R.id.switch_dialog_network_task_edit_stop_on_success)).perform(clickAfterWindowSettled());
        onView(withId(R.id.switch_dialog_network_task_edit_only_wifi)).perform(clickAfterWindowSettled());
        onView(withId(R.id.switch_dialog_network_task_edit_notification)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.listview_activity_main_network_tasks)).check(matches(withListSize(2)));
        onView(allOf(withId(R.id.textview_list_item_network_task_accesstype), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Type: Ping, package size: 56")));
        onView(allOf(withId(R.id.textview_list_item_network_task_address), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Host: 192.168.178.1")));
        onView(allOf(withId(R.id.textview_list_item_network_task_interval), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Interval: 15 minutes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_stop_on_success), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Stop on success: no")));
        onView(allOf(withId(R.id.textview_list_item_network_task_only_wifi), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Only on WiFi: no")));
        onView(allOf(withId(R.id.textview_list_item_network_task_notification), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Notifications: no")));
        onView(allOf(withId(R.id.textview_list_item_network_task_accesstype), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Type: Ping, package size: 56")));
        onView(allOf(withId(R.id.textview_list_item_network_task_address), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Host: localhost")));
        onView(allOf(withId(R.id.textview_list_item_network_task_interval), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Interval: 60 minutes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_stop_on_success), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Stop on success: yes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_only_wifi), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Only on WiFi: yes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_notification), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Notifications: yes")));
        onView(allOf(withId(R.id.imageview_list_item_network_task_copy), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_cancel)).perform(clickAfterWindowSettled());
        onView(withId(R.id.listview_activity_main_network_tasks)).check(matches(withListSize(2)));
        onView(allOf(withId(R.id.imageview_list_item_network_task_copy), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withText("Connect")).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.listview_activity_main_network_tasks)).check(matches(withListSize(3)));
        onView(allOf(withId(R.id.textview_list_item_network_task_accesstype), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Type: Ping, package size: 56")));
        onView(allOf(withId(R.id.textview_list_item_network_task_address), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Host: 192.168.178.1")));
        onView(allOf(withId(R.id.textview_list_item_network_task_interval), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Interval: 15 minutes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_stop_on_success), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Stop on success: no")));
        onView(allOf(withId(R.id.textview_list_item_network_task_only_wifi), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Only on WiFi: no")));
        onView(allOf(withId(R.id.textview_list_item_network_task_notification), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Notifications: no")));
        onView(allOf(withId(R.id.textview_list_item_network_task_accesstype), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Type: Ping, package size: 56")));
        onView(allOf(withId(R.id.textview_list_item_network_task_address), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Host: localhost")));
        onView(allOf(withId(R.id.textview_list_item_network_task_interval), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Interval: 60 minutes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_stop_on_success), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Stop on success: yes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_only_wifi), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Only on WiFi: yes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_notification), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Notifications: yes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_accesstype), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("Type: Connect")));
        onView(allOf(withId(R.id.textview_list_item_network_task_address), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("Host: 192.168.178.1 Port: 22")));
        onView(allOf(withId(R.id.textview_list_item_network_task_interval), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("Interval: 15 minutes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_stop_on_success), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("Stop on success: no")));
        onView(allOf(withId(R.id.textview_list_item_network_task_only_wifi), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("Only on WiFi: no")));
        onView(allOf(withId(R.id.textview_list_item_network_task_notification), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 2))).check(matches(withText("Notifications: no")));
        List<NetworkTask> readTasks = getNetworkTaskDAO().readAllNetworkTasks();
        assertEquals(3, readTasks.size());
        NetworkTask readTask0 = readTasks.get(0);
        NetworkTask readTask1 = readTasks.get(1);
        NetworkTask readTask2 = readTasks.get(2);
        assertEquals(0, readTask0.getIndex());
        assertEquals(1, readTask1.getIndex());
        assertEquals(2, readTask2.getIndex());
        assertEquals(AccessType.PING, readTask0.getAccessType());
        assertEquals(AccessType.PING, readTask1.getAccessType());
        assertEquals(AccessType.CONNECT, readTask2.getAccessType());
        activityScenario.close();
    }

    @Test
    public void testNetworkTaskAddressTrimmed() {
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("  localhost  "));
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_address), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Host: localhost")));
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("Download")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("  http://localhost  "));
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_address), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("URL: http://localhost")));
        activityScenario.close();
    }

    @Test
    public void testEditNetworkTaskHighPrioNotification() {
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.switch_dialog_network_task_edit_notification)).perform(clickAfterWindowSettled());
        onView(withId(R.id.switch_dialog_network_task_edit_high_prio)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_notification), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Notifications (high priority): yes")));
        onView(isRoot()).perform(waitFor(500));
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.switch_dialog_network_task_edit_notification)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_notification), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Notifications: no")));
        activityScenario.close();
    }

    @Test
    public void testEditNetworkTaskValueChanged() {
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        NetworkTask taskBefore = getNetworkTaskDAO().readAllNetworkTasks().get(0);
        AccessTypeData dataBefore = getAccessTypeDataDAO().readAccessTypeDataForNetworkTask(taskBefore.getId());
        List<Resolve> resolvesBefore = getResolveDAO().readAllResolvesForNetworkTask(taskBefore.getId());
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("localhost"));
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        NetworkTask taskAfter = getNetworkTaskDAO().readAllNetworkTasks().get(0);
        AccessTypeData dataAfter = getAccessTypeDataDAO().readAccessTypeDataForNetworkTask(taskAfter.getId());
        List<Resolve> resolvesAfter = getResolveDAO().readAllResolvesForNetworkTask(taskAfter.getId());
        assertEquals(taskBefore.getAccessType(), taskAfter.getAccessType());
        assertNotEquals(taskBefore.getAddress(), taskAfter.getAddress());
        assertEquals(taskBefore.getPort(), taskAfter.getPort());
        assertEquals(taskBefore.getInterval(), taskAfter.getInterval());
        assertEquals(taskBefore.isNotification(), taskAfter.isNotification());
        assertEquals(taskBefore.isOnlyWifi(), taskAfter.isOnlyWifi());
        assertNotEquals(taskBefore.getSchedulerId(), taskAfter.getSchedulerId());
        assertTrue(dataBefore.isTechnicallyEqual(dataAfter));
        assertTrue(resolvesBefore.isEmpty());
        assertTrue(resolvesAfter.isEmpty());
        activityScenario.close();
    }

    @Test
    public void testEditAccessTypeDataValueChanged() {
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        NetworkTask taskBefore = getNetworkTaskDAO().readAllNetworkTasks().get(0);
        AccessTypeData dataBefore = getAccessTypeDataDAO().readAccessTypeDataForNetworkTask(taskBefore.getId());
        List<Resolve> resolvesBefore = getResolveDAO().readAllResolvesForNetworkTask(taskBefore.getId());
        onView(isRoot()).perform(waitFor(500));
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.switch_dialog_network_task_edit_stop_on_success)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        NetworkTask taskAfter = getNetworkTaskDAO().readAllNetworkTasks().get(0);
        AccessTypeData dataAfter = getAccessTypeDataDAO().readAccessTypeDataForNetworkTask(taskAfter.getId());
        List<Resolve> resolvesAfter = getResolveDAO().readAllResolvesForNetworkTask(taskAfter.getId());
        assertFalse(taskBefore.isEqual(taskAfter));
        assertTrue(taskBefore.isTechnicallyEqual(taskAfter));
        assertFalse(dataBefore.isTechnicallyEqual(dataAfter));
        assertTrue(resolvesBefore.isEmpty());
        assertTrue(resolvesAfter.isEmpty());
        activityScenario.close();
    }

    @Test
    public void testEditAccessTypeDataDownloadValueChanged() {
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        NetworkTask taskBefore = getNetworkTaskDAO().readAllNetworkTasks().get(0);
        AccessTypeData dataBefore = getAccessTypeDataDAO().readAccessTypeDataForNetworkTask(taskBefore.getId());
        List<Resolve> resolvesBefore = getResolveDAO().readAllResolvesForNetworkTask(taskBefore.getId());
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withText("Download")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("https://localhost"));
        onView(withId(R.id.linearlayout_dialog_network_task_edit_certificate_settings)).perform(performClickIgnoringVisibility());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.switch_dialog_certificate_settings_allow_legacy_tls)).perform(click());
        onView(withId(R.id.switch_dialog_certificate_settings_failure_on_certificate_expiry)).perform(click());
        onView(withId(R.id.edittext_dialog_certificate_settings_expiry_days)).perform(replaceText("60"));
        onView(withId(R.id.switch_dialog_certificate_settings_ignore_ssl_error)).perform(click());
        onView(withId(R.id.imageview_dialog_certificate_settings_ok)).perform(click());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        NetworkTask taskAfter = getNetworkTaskDAO().readAllNetworkTasks().get(0);
        AccessTypeData dataAfter = getAccessTypeDataDAO().readAccessTypeDataForNetworkTask(taskAfter.getId());
        List<Resolve> resolvesAfter = getResolveDAO().readAllResolvesForNetworkTask(taskAfter.getId());
        assertFalse(taskBefore.isEqual(taskAfter));
        assertFalse(taskBefore.isTechnicallyEqual(taskAfter));
        assertFalse(dataBefore.isTechnicallyEqual(dataAfter));
        assertFalse(dataBefore.isAllowLegacyTLS());
        assertTrue(dataAfter.isAllowLegacyTLS());
        assertFalse(dataBefore.isIgnoreSSLError());
        assertTrue(dataAfter.isIgnoreSSLError());
        assertFalse(dataBefore.isFailureOnCertificateExpiry());
        assertTrue(dataAfter.isFailureOnCertificateExpiry());
        assertEquals(30, dataBefore.getFailureOnCertificateExpiryDays());
        assertEquals(60, dataAfter.getFailureOnCertificateExpiryDays());
        assertTrue(resolvesBefore.isEmpty());
        assertTrue(resolvesAfter.isEmpty());
        activityScenario.close();
    }

    @Test
    public void testEditAccessTypeDataCertificateSettingsValueChanged() {
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("Download")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("https://localhost"));
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        NetworkTask taskBefore = getNetworkTaskDAO().readAllNetworkTasks().get(0);
        AccessTypeData dataBefore = getAccessTypeDataDAO().readAccessTypeDataForNetworkTask(taskBefore.getId());
        onView(isRoot()).perform(waitFor(500));
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.linearlayout_dialog_network_task_edit_certificate_settings)).perform(performClickIgnoringVisibility());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.switch_dialog_certificate_settings_allow_legacy_tls)).perform(click());
        onView(withId(R.id.switch_dialog_certificate_settings_failure_on_certificate_expiry)).perform(click());
        onView(withId(R.id.edittext_dialog_certificate_settings_expiry_days)).perform(replaceText("45"));
        onView(withId(R.id.switch_dialog_certificate_settings_ignore_ssl_error)).perform(click());
        onView(withId(R.id.imageview_dialog_certificate_settings_ok)).perform(click());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        NetworkTask taskAfter = getNetworkTaskDAO().readAllNetworkTasks().get(0);
        AccessTypeData dataAfter = getAccessTypeDataDAO().readAccessTypeDataForNetworkTask(taskAfter.getId());
        assertTrue(taskBefore.isTechnicallyEqual(taskAfter));
        assertFalse(dataBefore.isTechnicallyEqual(dataAfter));
        assertFalse(dataBefore.isAllowLegacyTLS());
        assertTrue(dataAfter.isAllowLegacyTLS());
        assertFalse(dataBefore.isIgnoreSSLError());
        assertTrue(dataAfter.isIgnoreSSLError());
        assertFalse(dataBefore.isFailureOnCertificateExpiry());
        assertTrue(dataAfter.isFailureOnCertificateExpiry());
        assertEquals(30, dataBefore.getFailureOnCertificateExpiryDays());
        assertEquals(45, dataAfter.getFailureOnCertificateExpiryDays());
        activityScenario.close();
    }

    @Test
    public void testEditAccessTypeDataSNMPValueChanged() {
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("SNMP")).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        NetworkTask taskBefore = getNetworkTaskDAO().readAllNetworkTasks().get(0);
        AccessTypeData dataBefore = getAccessTypeDataDAO().readAccessTypeDataForNetworkTask(taskBefore.getId());
        onView(isRoot()).perform(waitFor(500));
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.radiobutton_dialog_network_task_edit_snmp_version_v1)).perform(click());
        onView(withId(R.id.edittext_dialog_network_task_edit_snmp_community)).perform(clickAfterWindowSettled(), typeText("public"), closeSoftKeyboard());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        NetworkTask taskAfter = getNetworkTaskDAO().readAllNetworkTasks().get(0);
        AccessTypeData dataAfter = getAccessTypeDataDAO().readAccessTypeDataForNetworkTask(taskAfter.getId());
        assertTrue(taskBefore.isTechnicallyEqual(taskAfter));
        assertFalse(dataBefore.isTechnicallyEqual(dataAfter));
        assertEquals("", dataBefore.getSnmpCommunity());
        assertEquals("public", dataAfter.getSnmpCommunity());
        assertEquals(SNMPVersion.V2C, dataBefore.getSnmpVersion());
        assertEquals(SNMPVersion.V1, dataAfter.getSnmpVersion());
        activityScenario.close();
    }

    @Test
    public void testEditAccessTypeDataSNMPV3ValueChanged() {
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("SNMP")).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        NetworkTask taskBefore = getNetworkTaskDAO().readAllNetworkTasks().get(0);
        AccessTypeData dataBefore = getAccessTypeDataDAO().readAccessTypeDataForNetworkTask(taskBefore.getId());
        onView(isRoot()).perform(waitFor(500));
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.radiobutton_dialog_network_task_edit_snmp_version_v3)).perform(click());
        onView(withId(R.id.radiobutton_dialog_network_task_edit_snmp_transport_tcp)).perform(clickAfterWindowSettled());
        onView(withId(R.id.linearlayout_dialog_network_task_edit_snmp_auth)).perform(performClickIgnoringVisibility());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.edittext_dialog_snmp_auth_snmp_user_name)).perform(replaceText("testuser"));
        onView(withId(R.id.edittext_dialog_snmp_auth_snmp_auth_passphrase)).perform(replaceText("authpass"));
        onView(withId(R.id.spinner_dialog_snmp_auth_snmp_auth_algorithm)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("SHA-256"))).inRoot(isPlatformPopup()).perform(click());
        onView(withId(R.id.edittext_dialog_snmp_auth_snmp_priv_passphrase)).perform(replaceText("privpass"));
        onView(withId(R.id.spinner_dialog_snmp_auth_snmp_priv_algorithm)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("AES-256"))).inRoot(isPlatformPopup()).perform(click());
        onView(withId(R.id.imageview_dialog_snmp_auth_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        NetworkTask taskAfter = getNetworkTaskDAO().readAllNetworkTasks().get(0);
        AccessTypeData dataAfter = getAccessTypeDataDAO().readAccessTypeDataForNetworkTask(taskAfter.getId());
        assertTrue(taskBefore.isTechnicallyEqual(taskAfter));
        assertFalse(dataBefore.isTechnicallyEqual(dataAfter));
        assertEquals(SNMPVersion.V2C, dataBefore.getSnmpVersion());
        assertEquals(SNMPVersion.V3, dataAfter.getSnmpVersion());
        assertEquals(SNMPTransport.UDP, dataBefore.getSnmpTransport());
        assertEquals(SNMPTransport.TCP, dataAfter.getSnmpTransport());
        assertEquals("", dataBefore.getSnmpCommunity());
        assertEquals("", dataAfter.getSnmpCommunity());
        assertTrue(dataBefore.isSnmpCommunityValid());
        assertTrue(dataAfter.isSnmpCommunityValid());
        assertNull(dataBefore.getSnmpUserName());
        assertEquals("testuser", dataAfter.getSnmpUserName());
        assertEquals(getPreferenceManager().getPreferenceSNMPAuthAlgorithm(), dataBefore.getSnmpAuthAlgorithm());
        assertEquals(SNMPAuthAlgorithm.SHA256, dataAfter.getSnmpAuthAlgorithm());
        assertNull(dataBefore.getSnmpAuthPassphrase());
        assertEquals("authpass", dataAfter.getSnmpAuthPassphrase());
        assertTrue(dataAfter.isSnmpAuthPassphraseValid());
        assertEquals(getPreferenceManager().getPreferenceSNMPPrivAlgorithm(), dataBefore.getSnmpPrivAlgorithm());
        assertEquals(SNMPPrivAlgorithm.AES256, dataAfter.getSnmpPrivAlgorithm());
        assertNull(dataBefore.getSnmpPrivPassphrase());
        assertEquals("privpass", dataAfter.getSnmpPrivPassphrase());
        assertTrue(dataAfter.isSnmpPrivPassphraseValid());
        activityScenario.close();
    }

    @Test
    public void testSNMPAccessTypeTextTransport() {
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("SNMP")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("192.168.1.1"));
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_accesstype), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Type: SNMPv2c")));
        onView(isRoot()).perform(waitFor(500));
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.radiobutton_dialog_network_task_edit_snmp_transport_tcp)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_accesstype), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Type: SNMPv2c (TCP)")));
        onView(isRoot()).perform(waitFor(500));
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.radiobutton_dialog_network_task_edit_snmp_transport_udp)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_accesstype), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Type: SNMPv2c")));
        activityScenario.close();
    }

    @Test
    public void testSNMPNetworkTaskStoredAndRetrieved() {
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("SNMP")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("192.168.1.100"));
        onView(withId(R.id.edittext_dialog_network_task_edit_interval)).perform(replaceText("10"));
        onView(withId(R.id.radiobutton_dialog_network_task_edit_snmp_version_v1)).perform(click());
        onView(withId(R.id.edittext_dialog_network_task_edit_snmp_community)).perform(replaceText("public"));
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        List<NetworkTask> tasks = getNetworkTaskDAO().readAllNetworkTasks();
        assertEquals(1, tasks.size());
        NetworkTask task = tasks.get(0);
        assertEquals(AccessType.SNMP, task.getAccessType());
        assertEquals("192.168.1.100", task.getAddress());
        assertEquals(161, task.getPort());
        assertEquals(10, task.getInterval());
        AccessTypeData accessTypeData = getAccessTypeDataDAO().readAccessTypeDataForNetworkTask(task.getId());
        assertNotNull(accessTypeData);
        assertEquals(SNMPVersion.V1, accessTypeData.getSnmpVersion());
        assertEquals("public", accessTypeData.getSnmpCommunity());
        assertTrue(accessTypeData.isSnmpCommunityValid());
        activityScenario.close();
    }

    @Test
    public void testAccessTypeDataNotSNMPCommunityNull() {
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("Connect")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("192.168.1.100"));
        onView(withId(R.id.edittext_dialog_network_task_edit_interval)).perform(replaceText("10"));
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        List<NetworkTask> tasks = getNetworkTaskDAO().readAllNetworkTasks();
        assertEquals(1, tasks.size());
        NetworkTask task = tasks.get(0);
        AccessTypeData accessTypeData = getAccessTypeDataDAO().readAccessTypeDataForNetworkTask(task.getId());
        assertNull(accessTypeData.getSnmpCommunity());
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withText("SNMP")).perform(clickAfterWindowSettled());
        onView(withText("Connect")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_interval)).perform(replaceText("15"));
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        tasks = getNetworkTaskDAO().readAllNetworkTasks();
        assertEquals(1, tasks.size());
        task = tasks.get(0);
        accessTypeData = getAccessTypeDataDAO().readAccessTypeDataForNetworkTask(task.getId());
        assertNull(accessTypeData.getSnmpCommunity());
        activityScenario.close();
    }

    @Test
    public void testSNMPInterfacesInListWithDBItems() {
        NetworkTask task = getNetworkTask4();
        task = getNetworkTaskDAO().insertNetworkTask(task);
        AccessTypeData data = getAccessTypeDataWithNetworkTaskId(task.getId());
        getAccessTypeDataDAO().insertAccessTypeData(data);
        SNMPItem item1 = new SNMPItem();
        item1.setNetworkTaskId(task.getId());
        item1.setName("eth0");
        item1.setOid("1.3.6.1.2.1.2.2.1.2.1");
        item1.setSnmpItemType(SNMPItemType.INTERFACEDESCR);
        item1.setMonitored(true);
        getSnmpItemDAO().insertSNMPItem(item1);
        SNMPItem item2 = new SNMPItem();
        item2.setNetworkTaskId(task.getId());
        item2.setName("eth1");
        item2.setOid("1.3.6.1.2.1.2.2.1.2.2");
        item2.setSnmpItemType(SNMPItemType.INTERFACEDESCR);
        item2.setMonitored(false);
        getSnmpItemDAO().insertSNMPItem(item2);
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.textview_list_item_network_task_snmp_interfaces), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Interfaces: 2 configured, 1 monitored")));
        activityScenario.close();
    }

    @Test
    public void testSNMPInterfacesShownAfterEditSwitchToSNMP() {
        NetworkTask task = getNetworkTask1();
        task = getNetworkTaskDAO().insertNetworkTask(task);
        AccessTypeData data = getAccessTypeDataWithNetworkTaskId(task.getId());
        getAccessTypeDataDAO().insertAccessTypeData(data);
        SNMPItem item1 = new SNMPItem();
        item1.setNetworkTaskId(task.getId());
        item1.setName("eth0");
        item1.setOid("1.3.6.1.2.1.2.2.1.2.1");
        item1.setSnmpItemType(SNMPItemType.INTERFACEDESCR);
        item1.setMonitored(false);
        getSnmpItemDAO().insertSNMPItem(item1);
        SNMPItem item2 = new SNMPItem();
        item2.setNetworkTaskId(task.getId());
        item2.setName("eth1");
        item2.setOid("1.3.6.1.2.1.2.2.1.2.2");
        item2.setSnmpItemType(SNMPItemType.INTERFACEDESCR);
        item2.setMonitored(false);
        getSnmpItemDAO().insertSNMPItem(item2);
        SNMPItem item3 = new SNMPItem();
        item3.setNetworkTaskId(task.getId());
        item3.setName("wlan0");
        item3.setOid("1.3.6.1.2.1.2.2.1.2.3");
        item3.setSnmpItemType(SNMPItemType.INTERFACEDESCR);
        item3.setMonitored(false);
        getSnmpItemDAO().insertSNMPItem(item3);
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.textview_list_item_network_task_snmp_interfaces), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(not(isDisplayed())));
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withText("SNMP")).perform(clickAfterWindowSettled());
        onView(withId(R.id.textview_dialog_network_task_edit_snmp_interfaces_value)).check(matches(withText("Click here (3 interfaces)")));
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_snmp_interfaces), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Interfaces: 3 configured, 0 monitored")));
        onView(isRoot()).perform(waitFor(500));
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.textview_dialog_network_task_edit_snmp_interfaces_value)).check(matches(withText("Click here (3 interfaces)")));
        onView(withId(R.id.linearlayout_dialog_network_task_edit_snmp_interfaces)).perform(forceClick());
        onView(withId(R.id.listview_dialog_snmp_interfaces_items)).check(matches(withListSize(3)));
        onView(allOf(withId(R.id.textview_list_item_snmp_interface_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_snmp_interfaces_items), 0))).check(matches(withText("eth0")));
        onView(allOf(withId(R.id.textview_list_item_snmp_interface_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_snmp_interfaces_items), 1))).check(matches(withText("eth1")));
        onView(allOf(withId(R.id.textview_list_item_snmp_interface_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_snmp_interfaces_items), 2))).check(matches(withText("wlan0")));
        onView(allOf(withId(R.id.checkbox_list_item_snmp_interface_monitored), withChildDescendantAtPosition(withId(R.id.listview_dialog_snmp_interfaces_items), 0))).perform(forceClick());
        onView(allOf(withId(R.id.checkbox_list_item_snmp_interface_monitored), withChildDescendantAtPosition(withId(R.id.listview_dialog_snmp_interfaces_items), 1))).perform(forceClick());
        onView(withId(R.id.imageview_dialog_snmp_interfaces_ok)).perform(click());
        onView(withId(R.id.textview_dialog_network_task_edit_snmp_interfaces_value)).check(matches(withText("Click here (3 interfaces)")));
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_snmp_interfaces), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Interfaces: 3 configured, 2 monitored")));
        List<SNMPItem> dbItems = getSnmpItemDAO().readAllSNMPItemsForNetworkTask(task.getId());
        assertEquals(3, dbItems.size());
        assertEquals("eth0", dbItems.get(0).getName());
        assertTrue(dbItems.get(0).isMonitored());
        assertEquals("eth1", dbItems.get(1).getName());
        assertTrue(dbItems.get(1).isMonitored());
        assertEquals("wlan0", dbItems.get(2).getName());
        assertFalse(dbItems.get(2).isMonitored());
        activityScenario.close();
    }

    @Test
    public void testEditNetworkTaskValueNotChanged() {
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        NetworkTask taskBefore = getNetworkTaskDAO().readAllNetworkTasks().get(0);
        AccessTypeData dataBefore = getAccessTypeDataDAO().readAccessTypeDataForNetworkTask(taskBefore.getId());
        List<Resolve> resolvesBefore = getResolveDAO().readAllResolvesForNetworkTask(taskBefore.getId());
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        NetworkTask taskAfter = getNetworkTaskDAO().readAllNetworkTasks().get(0);
        AccessTypeData dataAfter = getAccessTypeDataDAO().readAccessTypeDataForNetworkTask(taskAfter.getId());
        List<Resolve> resolvesAfter = getResolveDAO().readAllResolvesForNetworkTask(taskBefore.getId());
        assertTrue(taskBefore.isEqual(taskAfter));
        assertTrue(dataBefore.isEqual(dataAfter));
        assertTrue(resolvesBefore.isEmpty());
        assertTrue(resolvesAfter.isEmpty());
        activityScenario.close();
    }

    @Test
    public void testDisplayLog() {
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        NetworkTask task = getAdapter(activityScenario).getItem(0).getNetworkTask();
        LogEntry logEntry = getLogEntryWithNetworkTaskId(task.getId());
        getLogDAO().insertAndDeleteLog(logEntry);
        onView(allOf(withId(R.id.imageview_list_item_network_task_log), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(allOf(withId(R.id.textview_list_item_log_entry_no_log), withChildDescendantAtPosition(withId(R.id.listview_activity_log_log_entries), 0))).check(matches(not(isDisplayed())));
        onView(allOf(withId(R.id.cardview_list_item_log_entry), withChildDescendantAtPosition(withId(R.id.listview_activity_log_log_entries), 0))).check(matches(isDisplayed()));
        onView(allOf(withId(R.id.textview_list_item_log_entry_title), withChildDescendantAtPosition(withId(R.id.listview_activity_log_log_entries), 0))).check(matches(withText("Log entry for network task 1")));
        onView(allOf(withId(R.id.textview_list_item_log_entry_success), withChildDescendantAtPosition(withId(R.id.listview_activity_log_log_entries), 0))).check(matches(withText("Execution successful")));
        onView(allOf(withId(R.id.textview_list_item_log_entry_timestamp), withChildDescendantAtPosition(withId(R.id.listview_activity_log_log_entries), 0))).check(matches(withText("Timestamp: Mar 17, 1980 12:00:00 AM")));
        onView(allOf(withId(R.id.textview_list_item_log_entry_message), withChildDescendantAtPosition(withId(R.id.listview_activity_log_log_entries), 0))).check(matches(withText("Message: TestMessage")));
        activityScenario.close();
    }

    @Test
    public void testStartStopNetworkTask() {
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.imageview_list_item_network_task_start_stop), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withDrawable(R.drawable.icon_start_shadow)));
        assertFalse(getAdapter(activityScenario).getItem(0).getNetworkTask().isRunning());
        onView(allOf(withId(R.id.imageview_list_item_network_task_start_stop), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(isRoot()).perform(waitFor(1000));
        onView(allOf(withId(R.id.imageview_list_item_network_task_start_stop), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withDrawable(R.drawable.icon_stop_shadow)));
        assertTrue(getAdapter(activityScenario).getItem(0).getNetworkTask().isRunning());
        onView(allOf(withId(R.id.imageview_list_item_network_task_start_stop), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(isRoot()).perform(waitFor(1000));
        onView(allOf(withId(R.id.imageview_list_item_network_task_start_stop), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withDrawable(R.drawable.icon_start_shadow)));
        assertFalse(getAdapter(activityScenario).getItem(0).getNetworkTask().isRunning());
        activityScenario.close();
    }

    @Test
    public void testStartStopNetworkTaskSuspended() {
        getSchedulerStateDAO().insertSchedulerState(new SchedulerState(0, true, 0));
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.imageview_list_item_network_task_start_stop), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withDrawable(R.drawable.icon_start_shadow)));
        assertFalse(getAdapter(activityScenario).getItem(0).getNetworkTask().isRunning());
        onView(allOf(withId(R.id.imageview_list_item_network_task_start_stop), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(isRoot()).perform(waitFor(1000));
        getTimeBasedSuspensionScheduler().resetIsSuspended();
        getSchedulerStateDAO().insertSchedulerState(new SchedulerState(0, true, 0));
        getActivity(activityScenario).runOnUiThread(() -> getNetworkTaskMainActivity(activityScenario).getAdapter().notifyDataSetChanged());
        onView(allOf(withId(R.id.imageview_list_item_network_task_start_stop), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withDrawable(R.drawable.icon_suspended_shadow)));
        assertTrue(getAdapter(activityScenario).getItem(0).getNetworkTask().isRunning());
        onView(allOf(withId(R.id.imageview_list_item_network_task_start_stop), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(isRoot()).perform(waitFor(1000));
        onView(allOf(withId(R.id.imageview_list_item_network_task_start_stop), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withDrawable(R.drawable.icon_start_shadow)));
        assertFalse(getAdapter(activityScenario).getItem(0).getNetworkTask().isRunning());
        activityScenario.close();
    }

    @Test
    public void testMenuOptions() {
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        openActionBarOverflowOrOptionsMenu(TestRegistry.getContext());
        onView(withText("Defaults")).perform(click());
        onView(withId(R.id.textview_activity_defaults_defaults_label)).check(matches(withText("Defaults")));
        onView(isRoot()).perform(ViewActions.pressBack());
        onView(withId(R.id.textview_activity_defaults_defaults_label)).check(doesNotExist());
        openActionBarOverflowOrOptionsMenu(TestRegistry.getContext());
        onView(withText("Settings")).perform(click());
        onView(withId(R.id.textview_activity_global_settings_global_label)).check(matches(withText("Global settings")));
        onView(isRoot()).perform(ViewActions.pressBack());
        onView(withId(R.id.textview_activity_global_settings_global_label)).check(doesNotExist());
        openActionBarOverflowOrOptionsMenu(TestRegistry.getContext());
        onView(withText("System")).perform(click());
        onView(withId(R.id.textview_activity_system_debug_label)).check(matches(withText("Debug settings")));
        onView(isRoot()).perform(ViewActions.pressBack());
        onView(withId(R.id.textview_activity_system_debug_label)).check(doesNotExist());
        openActionBarOverflowOrOptionsMenu(TestRegistry.getContext());
        onView(withText("Info")).perform(click());
        onView(withId(R.id.textview_dialog_info_title)).check(matches(withText("Keep it up")));
        onView(withId(R.id.imageview_dialog_info_ok)).perform(click());
        onView(withId(R.id.textview_dialog_info_title)).check(doesNotExist());
        activityScenario.close();
    }

    @Test
    public void testAddNetworkTaskScreenRotation() {
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("Ping")).check(matches(isChecked()));
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).check(matches(withText("192.168.178.1")));
        onView(withId(R.id.edittext_dialog_network_task_edit_interval)).check(matches(withText("15")));
        onView(withId(R.id.switch_dialog_network_task_edit_stop_on_success)).check(matches(isNotChecked()));
        onView(withId(R.id.textview_dialog_network_task_edit_stop_on_success_on_off)).check(matches(withText("no")));
        onView(withId(R.id.switch_dialog_network_task_edit_only_wifi)).check(matches(isNotChecked()));
        onView(withId(R.id.textview_dialog_network_task_edit_only_wifi_on_off)).check(matches(withText("no")));
        onView(withId(R.id.switch_dialog_network_task_edit_notification)).check(matches(isNotChecked()));
        onView(withId(R.id.textview_dialog_network_task_edit_notification_on_off)).check(matches(withText("no")));
        onView(withText("Connect")).perform(clickAfterWindowSettled());
        onView(withId(R.id.switch_dialog_network_task_edit_only_wifi)).perform(clickAfterWindowSettled());
        onView(withId(R.id.switch_dialog_network_task_edit_stop_on_success)).perform(clickAfterWindowSettled());
        rotateScreen(activityScenario);
        onView(withText("Connect")).check(matches(isChecked()));
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).check(matches(withText("192.168.178.1")));
        onView(withId(R.id.edittext_dialog_network_task_edit_port)).check(matches(withText("22")));
        onView(withId(R.id.edittext_dialog_network_task_edit_interval)).check(matches(withText("15")));
        onView(withId(R.id.switch_dialog_network_task_edit_stop_on_success)).check(matches(isChecked()));
        onView(withId(R.id.textview_dialog_network_task_edit_stop_on_success_on_off)).check(matches(withText("yes")));
        onView(withId(R.id.switch_dialog_network_task_edit_only_wifi)).check(matches(isChecked()));
        onView(withId(R.id.textview_dialog_network_task_edit_only_wifi_on_off)).check(matches(withText("yes")));
        onView(withId(R.id.switch_dialog_network_task_edit_notification)).check(matches(isNotChecked()));
        onView(withId(R.id.textview_dialog_network_task_edit_notification_on_off)).check(matches(withText("no")));
        rotateScreen(activityScenario);
        onView(withText("Connect")).check(matches(isChecked()));
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).check(matches(withText("192.168.178.1")));
        onView(withId(R.id.edittext_dialog_network_task_edit_port)).check(matches(withText("22")));
        onView(withId(R.id.edittext_dialog_network_task_edit_interval)).check(matches(withText("15")));
        onView(withId(R.id.switch_dialog_network_task_edit_stop_on_success)).check(matches(isChecked()));
        onView(withId(R.id.textview_dialog_network_task_edit_stop_on_success_on_off)).check(matches(withText("yes")));
        onView(withId(R.id.switch_dialog_network_task_edit_only_wifi)).check(matches(isChecked()));
        onView(withId(R.id.textview_dialog_network_task_edit_only_wifi_on_off)).check(matches(withText("yes")));
        onView(withId(R.id.switch_dialog_network_task_edit_notification)).check(matches(isNotChecked()));
        onView(withId(R.id.textview_dialog_network_task_edit_notification_on_off)).check(matches(withText("no")));
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Network task 1")));
        onView(allOf(withId(R.id.textview_list_item_network_task_status), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Status: Stopped")));
        onView(allOf(withId(R.id.imageview_list_item_network_task_start_stop), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withDrawable(R.drawable.icon_start_shadow)));
        onView(allOf(withId(R.id.textview_list_item_network_task_instances), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Instances: 0 active")));
        onView(allOf(withId(R.id.textview_list_item_network_task_accesstype), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Type: Connect")));
        onView(allOf(withId(R.id.textview_list_item_network_task_address), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Host: 192.168.178.1 Port: 22")));
        onView(allOf(withId(R.id.textview_list_item_network_task_interval), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Interval: 15 minutes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_stop_on_success), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Stop on success: yes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_only_wifi), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Only on WiFi: yes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_notification), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Notifications: no")));
        activityScenario.close();
    }

    @Test
    public void testDeleteNetworkTaskScreenRotation() {
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.listview_activity_main_network_tasks)).check(matches(withListSize(1)));
        onView(allOf(withId(R.id.imageview_list_item_network_task_delete), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        rotateScreen(activityScenario);
        onView(withId(R.id.imageview_dialog_confirm_ok)).perform(clickAfterWindowSettled());
        rotateScreen(activityScenario);
        onView(withId(R.id.listview_activity_main_network_tasks)).check(matches(withListSize(0)));
        activityScenario.close();
    }

    @Test
    public void testSwipeDeleteNetworkTaskScreenRotation() {
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.listview_activity_main_network_tasks)).check(matches(withListSize(1)));
        onView(withRecyclerView(R.id.listview_activity_main_network_tasks).atPosition(0)).perform(ViewActions.swipeRight());
        onView(isRoot()).perform(waitFor(500));
        rotateScreen(activityScenario);
        onView(withId(R.id.imageview_dialog_confirm_ok)).perform(clickAfterWindowSettled());
        rotateScreen(activityScenario);
        onView(withId(R.id.listview_activity_main_network_tasks)).check(matches(withListSize(0)));
        activityScenario.close();
    }

    @Test
    public void testSwipeDeleteNetworkTaskCancelScreenRotation() {
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.listview_activity_main_network_tasks)).check(matches(withListSize(1)));
        onView(withRecyclerView(R.id.listview_activity_main_network_tasks).atPosition(0)).perform(ViewActions.swipeRight());
        onView(isRoot()).perform(waitFor(500));
        rotateScreen(activityScenario);
        onView(withId(R.id.imageview_dialog_confirm_cancel)).perform(clickAfterWindowSettled());
        rotateScreen(activityScenario);
        onView(withId(R.id.listview_activity_main_network_tasks)).check(matches(withListSize(1)));
        activityScenario.close();
    }

    @Test
    public void testEditNetworkTaskScreenRotation() {
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withText("Ping")).check(matches(isChecked()));
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).check(matches(withText("192.168.178.1")));
        onView(withId(R.id.edittext_dialog_network_task_edit_interval)).check(matches(withText("15")));
        onView(withId(R.id.switch_dialog_network_task_edit_stop_on_success)).check(matches(isNotChecked()));
        onView(withId(R.id.textview_dialog_network_task_edit_stop_on_success_on_off)).check(matches(withText("no")));
        onView(withId(R.id.switch_dialog_network_task_edit_only_wifi)).check(matches(isNotChecked()));
        onView(withId(R.id.textview_dialog_network_task_edit_only_wifi_on_off)).check(matches(withText("no")));
        onView(withId(R.id.switch_dialog_network_task_edit_notification)).check(matches(isNotChecked()));
        onView(withId(R.id.textview_dialog_network_task_edit_notification_on_off)).check(matches(withText("no")));
        rotateScreen(activityScenario);
        onView(withId(R.id.edittext_dialog_network_task_edit_interval)).perform(replaceText("60"));
        onView(withText("Ping")).check(matches(isChecked()));
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).check(matches(withText("192.168.178.1")));
        onView(withId(R.id.edittext_dialog_network_task_edit_interval)).check(matches(withText("60")));
        onView(withId(R.id.switch_dialog_network_task_edit_stop_on_success)).check(matches(isNotChecked()));
        onView(withId(R.id.textview_dialog_network_task_edit_stop_on_success_on_off)).check(matches(withText("no")));
        onView(withId(R.id.switch_dialog_network_task_edit_only_wifi)).check(matches(isNotChecked()));
        onView(withId(R.id.textview_dialog_network_task_edit_only_wifi_on_off)).check(matches(withText("no")));
        onView(withId(R.id.switch_dialog_network_task_edit_notification)).check(matches(isNotChecked()));
        onView(withId(R.id.textview_dialog_network_task_edit_notification_on_off)).check(matches(withText("no")));
        rotateScreen(activityScenario);
        onView(withText("Ping")).check(matches(isChecked()));
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).check(matches(withText("192.168.178.1")));
        onView(withId(R.id.edittext_dialog_network_task_edit_interval)).check(matches(withText("60")));
        onView(withId(R.id.switch_dialog_network_task_edit_stop_on_success)).check(matches(isNotChecked()));
        onView(withId(R.id.textview_dialog_network_task_edit_stop_on_success_on_off)).check(matches(withText("no")));
        onView(withId(R.id.switch_dialog_network_task_edit_only_wifi)).check(matches(isNotChecked()));
        onView(withId(R.id.textview_dialog_network_task_edit_only_wifi_on_off)).check(matches(withText("no")));
        onView(withId(R.id.switch_dialog_network_task_edit_notification)).check(matches(isNotChecked()));
        onView(withId(R.id.textview_dialog_network_task_edit_notification_on_off)).check(matches(withText("no")));
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Network task 1")));
        onView(allOf(withId(R.id.textview_list_item_network_task_status), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Status: Stopped")));
        onView(allOf(withId(R.id.imageview_list_item_network_task_start_stop), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withDrawable(R.drawable.icon_start_shadow)));
        onView(allOf(withId(R.id.textview_list_item_network_task_instances), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Instances: 0 active")));
        onView(allOf(withId(R.id.textview_list_item_network_task_accesstype), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Type: Ping, package size: 56")));
        onView(allOf(withId(R.id.textview_list_item_network_task_address), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Host: 192.168.178.1")));
        onView(allOf(withId(R.id.textview_list_item_network_task_interval), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Interval: 60 minutes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_stop_on_success), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Stop on success: no")));
        onView(allOf(withId(R.id.textview_list_item_network_task_only_wifi), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Only on WiFi: no")));
        onView(allOf(withId(R.id.textview_list_item_network_task_notification), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Notifications: no")));
        activityScenario.close();
    }

    @Test
    public void testCopyNetworkTaskScreenRotation() {
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.imageview_list_item_network_task_copy), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.edittext_dialog_network_task_edit_interval)).check(matches(withText("15")));
        rotateScreen(activityScenario);
        onView(withId(R.id.edittext_dialog_network_task_edit_interval)).perform(replaceText("60"));
        rotateScreen(activityScenario);
        onView(withId(R.id.edittext_dialog_network_task_edit_interval)).check(matches(withText("60")));
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.listview_activity_main_network_tasks)).check(matches(withListSize(2)));
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Network task 1")));
        onView(allOf(withId(R.id.textview_list_item_network_task_interval), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Interval: 15 minutes")));
        onView(allOf(withId(R.id.textview_list_item_network_task_title), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Network task 2")));
        onView(allOf(withId(R.id.textview_list_item_network_task_interval), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Interval: 60 minutes")));
        activityScenario.close();
    }

    @Test
    public void testHeadersDialogTitleText() {
        resetGlobalHeaderHandler();
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("Download")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("https://www.test.com"));
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).perform(clickAfterWindowSettled());
        onView(withId(R.id.textview_dialog_headers_label)).check(matches(withText("Headers network task")));
        onView(withId(R.id.imageview_dialog_headers_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).perform(clickAfterWindowSettled());
        onView(withId(R.id.textview_dialog_headers_label)).check(matches(withText("Headers network task 1")));
        onView(withId(R.id.imageview_dialog_headers_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        activityScenario.close();
    }

    @Test
    public void testHeadersEmpty() {
        resetGlobalHeaderHandler();
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("Download")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("https://www.test.com"));
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Headers: 0 defined")));
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withTextColor(R.color.textColor)));
        NetworkTask task = getNetworkTaskDAO().readAllNetworkTasks().get(0);
        assertTrue(getHeaderDAO().readHeadersForNetworkTask(task.getId()).isEmpty());
        assertTrue(getHeaderDAO().readGlobalHeaders().isEmpty());
        addDefaultHeader();
        resetGlobalHeaderHandler();
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Headers: 0 defined")));
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withTextColor(R.color.textColor)));
        assertTrue(getHeaderDAO().readHeadersForNetworkTask(task.getId()).isEmpty());
        assertEquals(1, getHeaderDAO().readGlobalHeaders().size());
        activityScenario.close();
    }

    @Test
    public void testHeadersEmptyScreenRotation() {
        resetGlobalHeaderHandler();
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("Download")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("https://www.test.com"));
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Headers: 0 defined")));
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withTextColor(R.color.textColor)));
        NetworkTask task = getNetworkTaskDAO().readAllNetworkTasks().get(0);
        List<Header> headers = getHeaderDAO().readHeadersForNetworkTask(task.getId());
        assertTrue(headers.isEmpty());
        assertTrue(getHeaderDAO().readGlobalHeaders().isEmpty());
        addDefaultHeader();
        resetGlobalHeaderHandler();
        rotateScreen(activityScenario);
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        rotateScreen(activityScenario);
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Headers: 0 defined")));
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withTextColor(R.color.textColor)));
        assertTrue(getHeaderDAO().readHeadersForNetworkTask(task.getId()).isEmpty());
        assertEquals(1, getHeaderDAO().readGlobalHeaders().size());
        activityScenario.close();
    }

    @Test
    public void testHeadersEmptyNotUseDefaultHeaders() {
        resetGlobalHeaderHandler();
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("Download")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("https://www.test.com"));
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Headers: default")));
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withTextColor(R.color.textColor)));
        NetworkTask task = getNetworkTaskDAO().readAllNetworkTasks().get(0);
        assertTrue(getHeaderDAO().readHeadersForNetworkTask(task.getId()).isEmpty());
        assertTrue(getHeaderDAO().readGlobalHeaders().isEmpty());
        addDefaultHeader();
        resetGlobalHeaderHandler();
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Headers: 1 defined")));
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withTextColor(R.color.textColor)));
        List<Header> headers = getHeaderDAO().readHeadersForNetworkTask(task.getId());
        assertEquals(1, headers.size());
        assertEquals("User-Agent", headers.get(0).getName());
        assertEquals("Mozilla/5.0 (Linux; Android) KeepItUp/-", headers.get(0).getValue());
        assertEquals(HeaderType.GENERIC, headers.get(0).getHeaderType());
        assertTrue(headers.get(0).isValueValid());
        List<Header> globalHeaders = getHeaderDAO().readGlobalHeaders();
        assertEquals(1, globalHeaders.size());
        assertEquals("User-Agent", globalHeaders.get(0).getName());
        assertEquals("Mozilla/5.0 (Linux; Android) KeepItUp/-", globalHeaders.get(0).getValue());
        assertEquals(HeaderType.GENERIC, globalHeaders.get(0).getHeaderType());
        assertTrue(globalHeaders.get(0).isValueValid());
        activityScenario.close();
    }

    @Test
    public void testHeadersEmptyNotUseDefaultHeadersScreenRotation() {
        resetGlobalHeaderHandler();
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("Download")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("https://www.test.com"));
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Headers: default")));
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withTextColor(R.color.textColor)));
        NetworkTask task = getNetworkTaskDAO().readAllNetworkTasks().get(0);
        assertTrue(getHeaderDAO().readHeadersForNetworkTask(task.getId()).isEmpty());
        assertTrue(getHeaderDAO().readGlobalHeaders().isEmpty());
        addDefaultHeader();
        resetGlobalHeaderHandler();
        rotateScreen(activityScenario);
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        rotateScreen(activityScenario);
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Headers: 1 defined")));
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withTextColor(R.color.textColor)));
        List<Header> headers = getHeaderDAO().readHeadersForNetworkTask(task.getId());
        assertEquals(1, headers.size());
        assertEquals("User-Agent", headers.get(0).getName());
        assertEquals("Mozilla/5.0 (Linux; Android) KeepItUp/-", headers.get(0).getValue());
        assertEquals(HeaderType.GENERIC, headers.get(0).getHeaderType());
        assertTrue(headers.get(0).isValueValid());
        List<Header> globalHeaders = getHeaderDAO().readGlobalHeaders();
        assertEquals(1, globalHeaders.size());
        assertEquals("User-Agent", globalHeaders.get(0).getName());
        assertEquals("Mozilla/5.0 (Linux; Android) KeepItUp/-", globalHeaders.get(0).getValue());
        assertEquals(HeaderType.GENERIC, globalHeaders.get(0).getHeaderType());
        assertTrue(globalHeaders.get(0).isValueValid());
        activityScenario.close();
    }

    @Test
    public void testAddHeaderNotUseDefaultHeader() {
        addDefaultHeader();
        resetGlobalHeaderHandler();
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("Download")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("https://www.test.com"));
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_headers_add)).perform(click());
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("AName"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("AValue"));
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_headers_ok)).perform(click());
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Headers: default")));
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withTextColor(R.color.textColor)));
        NetworkTask task = getNetworkTaskDAO().readAllNetworkTasks().get(0);
        assertTrue(getHeaderDAO().readHeadersForNetworkTask(task.getId()).isEmpty());
        assertEquals(1, getHeaderDAO().readGlobalHeaders().size());
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_headers_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Headers: 1 defined")));
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withTextColor(R.color.textColor)));
        List<Header> headers = getHeaderDAO().readHeadersForNetworkTask(task.getId());
        assertEquals(1, headers.size());
        assertEquals("User-Agent", headers.get(0).getName());
        assertEquals("Mozilla/5.0 (Linux; Android) KeepItUp/-", headers.get(0).getValue());
        assertEquals(HeaderType.GENERIC, headers.get(0).getHeaderType());
        assertTrue(headers.get(0).isValueValid());
        List<Header> globalHeaders = getHeaderDAO().readGlobalHeaders();
        assertEquals(1, globalHeaders.size());
        assertEquals("User-Agent", globalHeaders.get(0).getName());
        assertEquals("Mozilla/5.0 (Linux; Android) KeepItUp/-", globalHeaders.get(0).getValue());
        assertEquals(HeaderType.GENERIC, globalHeaders.get(0).getHeaderType());
        assertTrue(globalHeaders.get(0).isValueValid());
        activityScenario.close();
    }

    @Test
    public void testAddHeaderNotUseDefaultHeaderScreenRotation() {
        addDefaultHeader();
        resetGlobalHeaderHandler();
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("Download")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("https://www.test.com"));
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_headers_add)).perform(click());
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("AName"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("AValue"));
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_headers_ok)).perform(click());
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Headers: default")));
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withTextColor(R.color.textColor)));
        NetworkTask task = getNetworkTaskDAO().readAllNetworkTasks().get(0);
        assertTrue(getHeaderDAO().readHeadersForNetworkTask(task.getId()).isEmpty());
        assertEquals(1, getHeaderDAO().readGlobalHeaders().size());
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).perform(clickAfterWindowSettled());
        rotateScreen(activityScenario);
        onView(withId(R.id.imageview_dialog_headers_ok)).perform(click());
        rotateScreen(activityScenario);
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Headers: 1 defined")));
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withTextColor(R.color.textColor)));
        List<Header> headers = getHeaderDAO().readHeadersForNetworkTask(task.getId());
        assertEquals(1, headers.size());
        assertEquals("User-Agent", headers.get(0).getName());
        assertEquals("Mozilla/5.0 (Linux; Android) KeepItUp/-", headers.get(0).getValue());
        assertEquals(HeaderType.GENERIC, headers.get(0).getHeaderType());
        assertTrue(headers.get(0).isValueValid());
        List<Header> globalHeaders = getHeaderDAO().readGlobalHeaders();
        assertEquals(1, globalHeaders.size());
        assertEquals("User-Agent", globalHeaders.get(0).getName());
        assertEquals("Mozilla/5.0 (Linux; Android) KeepItUp/-", globalHeaders.get(0).getValue());
        assertEquals(HeaderType.GENERIC, globalHeaders.get(0).getHeaderType());
        assertTrue(globalHeaders.get(0).isValueValid());
        activityScenario.close();
    }

    @Test
    public void testExistingHeadersNotChanged() {
        addDefaultHeader();
        resetGlobalHeaderHandler();
        NetworkTask task = getNetworkTask1();
        task.setAccessType(AccessType.DOWNLOAD);
        task.setAddress("https://www.test.com");
        task = getNetworkTaskDAO().insertNetworkTask(task);
        AccessTypeData data = getAccessTypeDataWithNetworkTaskId(task.getId());
        data.setUseDefaultHeaders(true);
        getAccessTypeDataDAO().insertAccessTypeData(data);
        Header header1 = getHeaderDAO().insertHeader(getHeader(1, task.getId()));
        Header header2 = getHeaderDAO().insertHeader(getHeader(2, task.getId()));
        Header header3 = getHeaderDAO().insertHeader(getHeader(3, task.getId()));
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Headers: default")));
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withTextColor(R.color.textColor)));
        NetworkTask readTask = getNetworkTaskDAO().readAllNetworkTasks().get(0);
        assertTrue(task.isEqual(readTask));
        List<Header> headers = getHeaderDAO().readHeadersForNetworkTask(task.getId());
        assertEquals(3, headers.size());
        assertTrue(header1.isEqual(headers.get(0)));
        assertTrue(header2.isEqual(headers.get(1)));
        assertTrue(header3.isEqual(headers.get(2)));
        List<Header> globalHeaders = getHeaderDAO().readGlobalHeaders();
        assertEquals(1, globalHeaders.size());
        assertEquals("User-Agent", globalHeaders.get(0).getName());
        assertEquals("Mozilla/5.0 (Linux; Android) KeepItUp/-", globalHeaders.get(0).getValue());
        assertEquals(HeaderType.GENERIC, globalHeaders.get(0).getHeaderType());
        assertTrue(globalHeaders.get(0).isValueValid());
        activityScenario.close();
    }

    @Test
    public void testExistingHeadersAllDeleted() {
        addDefaultHeader();
        resetGlobalHeaderHandler();
        NetworkTask task = getNetworkTask1();
        task = getNetworkTaskDAO().insertNetworkTask(task);
        getHeaderDAO().insertHeader(getHeader(1, task.getId()));
        getHeaderDAO().insertHeader(getHeader(2, task.getId()));
        getHeaderDAO().insertHeader(getHeader(3, task.getId()));
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withText("Download")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("https://www.test.com"));
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).check(matches(withText("Click here (3 headers)")));
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).perform(clickAfterWindowSettled());
        onView(withRecyclerView(R.id.listview_dialog_headers_headers).atPosition(0)).perform(ViewActions.swipeRight());
        onView(withId(R.id.textview_dialog_confirm_message)).check(matches(withText("Really delete?")));
        onView(withId(R.id.imageview_dialog_confirm_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.imageview_list_item_header_delete), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 0))).perform(click());
        onView(withId(R.id.imageview_dialog_confirm_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.imageview_list_item_header_delete), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 0))).perform(click());
        onView(withId(R.id.imageview_dialog_confirm_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_headers_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Headers: 0 defined")));
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withTextColor(R.color.textColor)));
        NetworkTask readTask = getNetworkTaskDAO().readAllNetworkTasks().get(0);
        assertFalse(task.isEqual(readTask));
        assertFalse(task.isTechnicallyEqual(readTask));
        assertTrue(getHeaderDAO().readHeadersForNetworkTask(task.getId()).isEmpty());
        List<Header> globalHeaders = getHeaderDAO().readGlobalHeaders();
        assertEquals(1, globalHeaders.size());
        assertEquals("User-Agent", globalHeaders.get(0).getName());
        assertEquals("Mozilla/5.0 (Linux; Android) KeepItUp/-", globalHeaders.get(0).getValue());
        assertEquals(HeaderType.GENERIC, globalHeaders.get(0).getHeaderType());
        assertTrue(globalHeaders.get(0).isValueValid());
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        assertTrue(getHeaderDAO().readHeadersForNetworkTask(task.getId()).isEmpty());
        activityScenario.close();
    }

    @Test
    public void testExistingHeadersRestore() {
        addDefaultHeader();
        resetGlobalHeaderHandler();
        NetworkTask task = getNetworkTask1();
        task = getNetworkTaskDAO().insertNetworkTask(task);
        getHeaderDAO().insertHeader(getHeader(1, task.getId()));
        getHeaderDAO().insertHeader(getHeader(2, task.getId()));
        getHeaderDAO().insertHeader(getHeader(3, task.getId()));
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withText("Download")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("https://www.test.com"));
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).check(matches(withText("Click here (3 headers)")));
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_headers_restore)).perform(click());
        onView(withId(R.id.textview_dialog_confirm_message)).check(matches(withText("Restore headers?")));
        onView(withId(R.id.textview_dialog_confirm_description)).check(matches(withText("This overwrites the current headers with the default headers.")));
        onView(withId(R.id.imageview_dialog_confirm_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_headers_ok)).perform(click());
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).check(matches(withText("Click here (1 header)")));
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Headers: 1 defined")));
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withTextColor(R.color.textColor)));
        List<Header> headers = getHeaderDAO().readHeadersForNetworkTask(task.getId());
        assertEquals(1, headers.size());
        assertEquals("User-Agent", headers.get(0).getName());
        assertEquals("Mozilla/5.0 (Linux; Android) KeepItUp/-", headers.get(0).getValue());
        assertEquals(HeaderType.GENERIC, headers.get(0).getHeaderType());
        assertTrue(headers.get(0).isValueValid());
        List<Header> globalHeaders = getHeaderDAO().readGlobalHeaders();
        assertEquals(1, globalHeaders.size());
        assertEquals("User-Agent", globalHeaders.get(0).getName());
        assertEquals("Mozilla/5.0 (Linux; Android) KeepItUp/-", globalHeaders.get(0).getValue());
        assertEquals(HeaderType.GENERIC, globalHeaders.get(0).getHeaderType());
        assertTrue(globalHeaders.get(0).isValueValid());
        activityScenario.close();
    }

    @Test
    public void testAddEditDeleteHeader() {
        addDefaultHeader();
        resetGlobalHeaderHandler();
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("Download")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("https://www.test.com"));
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_headers_add)).perform(click());
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("BName"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("BValue"));
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_headers_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.cardview_list_item_header), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 0))).perform(click());
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("AName"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("AValue"));
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        onView(withRecyclerView(R.id.listview_dialog_headers_headers).atPosition(1)).perform(ViewActions.swipeRight());
        onView(withId(R.id.textview_dialog_confirm_message)).check(matches(withText("Really delete?")));
        onView(withId(R.id.imageview_dialog_confirm_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_headers_add)).perform(click());
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("CName"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("CValue"));
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_headers_ok)).perform(click());
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).check(matches(withText("Click here (2 headers)")));
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Headers: 2 defined")));
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withTextColor(R.color.textColor)));
        NetworkTask task = getNetworkTaskDAO().readAllNetworkTasks().get(0);
        List<Header> headers = getHeaderDAO().readHeadersForNetworkTask(task.getId());
        assertEquals(2, headers.size());
        assertEquals("AName", headers.get(0).getName());
        assertEquals("AValue", headers.get(0).getValue());
        assertEquals(HeaderType.GENERIC, headers.get(0).getHeaderType());
        assertTrue(headers.get(0).isValueValid());
        assertEquals("CName", headers.get(1).getName());
        assertEquals("CValue", headers.get(1).getValue());
        List<Header> globalHeaders = getHeaderDAO().readGlobalHeaders();
        assertEquals(HeaderType.GENERIC, headers.get(1).getHeaderType());
        assertTrue(headers.get(1).isValueValid());
        assertEquals(1, globalHeaders.size());
        assertEquals("User-Agent", globalHeaders.get(0).getName());
        assertEquals("Mozilla/5.0 (Linux; Android) KeepItUp/-", globalHeaders.get(0).getValue());
        assertEquals(HeaderType.GENERIC, globalHeaders.get(0).getHeaderType());
        assertTrue(globalHeaders.get(0).isValueValid());
        activityScenario.close();
    }

    @Test
    public void testAddEditDeleteHeaderScreenRotation() {
        addDefaultHeader();
        resetGlobalHeaderHandler();
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("Download")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("https://www.test.com"));
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_headers_add)).perform(click());
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("BName"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("BValue"));
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_headers_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.cardview_list_item_header), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 0))).perform(click());
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("AName"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("AValue"));
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        rotateScreen(activityScenario);
        onView(withRecyclerView(R.id.listview_dialog_headers_headers).atPosition(1)).perform(ViewActions.swipeRight());
        onView(withId(R.id.textview_dialog_confirm_message)).check(matches(withText("Really delete?")));
        onView(withId(R.id.imageview_dialog_confirm_ok)).perform(clickAfterWindowSettled());
        rotateScreen(activityScenario);
        onView(withId(R.id.imageview_dialog_headers_add)).perform(click());
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("CName"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("CValue"));
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_headers_ok)).perform(click());
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).check(matches(withText("Click here (2 headers)")));
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Headers: 2 defined")));
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withTextColor(R.color.textColor)));
        NetworkTask task = getNetworkTaskDAO().readAllNetworkTasks().get(0);
        List<Header> headers = getHeaderDAO().readHeadersForNetworkTask(task.getId());
        assertEquals(2, headers.size());
        assertEquals("AName", headers.get(0).getName());
        assertEquals("AValue", headers.get(0).getValue());
        assertEquals(HeaderType.GENERIC, headers.get(0).getHeaderType());
        assertTrue(headers.get(0).isValueValid());
        assertEquals("CName", headers.get(1).getName());
        assertEquals("CValue", headers.get(1).getValue());
        assertEquals(HeaderType.GENERIC, headers.get(1).getHeaderType());
        assertTrue(headers.get(1).isValueValid());
        List<Header> globalHeaders = getHeaderDAO().readGlobalHeaders();
        assertEquals(1, globalHeaders.size());
        assertEquals("User-Agent", globalHeaders.get(0).getName());
        assertEquals("Mozilla/5.0 (Linux; Android) KeepItUp/-", globalHeaders.get(0).getValue());
        assertEquals(HeaderType.GENERIC, globalHeaders.get(0).getHeaderType());
        assertTrue(globalHeaders.get(0).isValueValid());
        activityScenario.close();
    }

    @Test
    public void testAddEditDefaultHeader() {
        addDefaultHeader();
        resetGlobalHeaderHandler();
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("Download")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("https://www.test.com"));
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Headers: 1 defined")));
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withTextColor(R.color.textColor)));
        NetworkTask task = getNetworkTaskDAO().readAllNetworkTasks().get(0);
        List<Header> headers = getHeaderDAO().readHeadersForNetworkTask(task.getId());
        assertEquals(1, headers.size());
        assertEquals("User-Agent", headers.get(0).getName());
        assertEquals("Mozilla/5.0 (Linux; Android) KeepItUp/-", headers.get(0).getValue());
        assertEquals(HeaderType.GENERIC, headers.get(0).getHeaderType());
        assertTrue(headers.get(0).isValueValid());
        List<Header> globalHeaders = getHeaderDAO().readGlobalHeaders();
        assertEquals(1, globalHeaders.size());
        assertEquals("User-Agent", globalHeaders.get(0).getName());
        assertEquals("Mozilla/5.0 (Linux; Android) KeepItUp/-", globalHeaders.get(0).getValue());
        assertEquals(HeaderType.GENERIC, globalHeaders.get(0).getHeaderType());
        assertTrue(globalHeaders.get(0).isValueValid());
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.cardview_list_item_header), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 0))).perform(click());
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("AName"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("AValue"));
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_headers_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Headers: 1 defined")));
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withTextColor(R.color.textColor)));
        headers = getHeaderDAO().readHeadersForNetworkTask(task.getId());
        assertEquals(1, headers.size());
        assertEquals("AName", headers.get(0).getName());
        assertEquals("AValue", headers.get(0).getValue());
        assertEquals(HeaderType.GENERIC, headers.get(0).getHeaderType());
        assertTrue(headers.get(0).isValueValid());
        globalHeaders = getHeaderDAO().readGlobalHeaders();
        assertEquals(1, globalHeaders.size());
        assertEquals("User-Agent", globalHeaders.get(0).getName());
        assertEquals("Mozilla/5.0 (Linux; Android) KeepItUp/-", globalHeaders.get(0).getValue());
        assertEquals(HeaderType.GENERIC, globalHeaders.get(0).getHeaderType());
        assertTrue(globalHeaders.get(0).isValueValid());
        activityScenario.close();
    }

    @Test
    public void testAddEditDefaultHeaderScreenRotation() {
        addDefaultHeader();
        resetGlobalHeaderHandler();
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("Download")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("https://www.test.com"));
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Headers: 1 defined")));
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withTextColor(R.color.textColor)));
        NetworkTask task = getNetworkTaskDAO().readAllNetworkTasks().get(0);
        List<Header> headers = getHeaderDAO().readHeadersForNetworkTask(task.getId());
        assertEquals(1, headers.size());
        assertEquals("User-Agent", headers.get(0).getName());
        assertEquals("Mozilla/5.0 (Linux; Android) KeepItUp/-", headers.get(0).getValue());
        assertEquals(HeaderType.GENERIC, headers.get(0).getHeaderType());
        assertTrue(headers.get(0).isValueValid());
        List<Header> globalHeaders = getHeaderDAO().readGlobalHeaders();
        assertEquals(1, globalHeaders.size());
        assertEquals("User-Agent", globalHeaders.get(0).getName());
        assertEquals("Mozilla/5.0 (Linux; Android) KeepItUp/-", globalHeaders.get(0).getValue());
        assertEquals(HeaderType.GENERIC, globalHeaders.get(0).getHeaderType());
        assertTrue(globalHeaders.get(0).isValueValid());
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.cardview_list_item_header), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 0))).perform(click());
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("AName"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("AValue"));
        rotateScreen(activityScenario);
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_headers_ok)).perform(click());
        rotateScreen(activityScenario);
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Headers: 1 defined")));
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withTextColor(R.color.textColor)));
        headers = getHeaderDAO().readHeadersForNetworkTask(task.getId());
        assertEquals(1, headers.size());
        assertEquals("AName", headers.get(0).getName());
        assertEquals("AValue", headers.get(0).getValue());
        assertEquals(HeaderType.GENERIC, headers.get(0).getHeaderType());
        assertTrue(headers.get(0).isValueValid());
        globalHeaders = getHeaderDAO().readGlobalHeaders();
        assertEquals(1, globalHeaders.size());
        assertEquals("User-Agent", globalHeaders.get(0).getName());
        assertEquals("Mozilla/5.0 (Linux; Android) KeepItUp/-", globalHeaders.get(0).getValue());
        assertEquals(HeaderType.GENERIC, globalHeaders.get(0).getHeaderType());
        assertTrue(globalHeaders.get(0).isValueValid());
        activityScenario.close();
    }

    @Test
    public void testChangeDefaultHeaderToBasicAuth() {
        addDefaultHeader();
        resetGlobalHeaderHandler();
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        openActionBarOverflowOrOptionsMenu(TestRegistry.getContext());
        onView(withText("Defaults")).perform(click());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.cardview_activity_defaults_global_headers)).perform(scrollTo());
        onView(withId(R.id.cardview_activity_defaults_global_headers)).perform(click());
        onView(allOf(withId(R.id.cardview_list_item_header), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 0))).perform(click());
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_basic_auth_username)).perform(replaceText("abc"));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).perform(replaceText("123"));
        onView(withId(R.id.imageview_dialog_basic_auth_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_confirm_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_headers_ok)).perform(click());
        onView(isRoot()).perform(ViewActions.pressBack());
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("Download")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("https://www.test.com"));
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        NetworkTask task = getNetworkTaskDAO().readAllNetworkTasks().get(0);
        List<Header> headers = getHeaderDAO().readHeadersForNetworkTask(task.getId());
        assertEquals(1, headers.size());
        assertEquals("Authorization", headers.get(0).getName());
        assertEquals("abc:123", headers.get(0).getValue());
        assertEquals(HeaderType.BASICAUTH, headers.get(0).getHeaderType());
        assertTrue(headers.get(0).isValueValid());
        List<Header> globalHeaders = getHeaderDAO().readGlobalHeaders();
        assertEquals(1, globalHeaders.size());
        assertEquals("Authorization", globalHeaders.get(0).getName());
        assertEquals("abc:123", globalHeaders.get(0).getValue());
        assertEquals(HeaderType.BASICAUTH, globalHeaders.get(0).getHeaderType());
        assertTrue(globalHeaders.get(0).isValueValid());
        activityScenario.close();
    }

    @Test
    public void testMultipleHeadersChangedAndInsertedEncrypted() {
        addDefaultHeader();
        resetGlobalHeaderHandler();
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("Download")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("https://www.test.com"));
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.cardview_list_item_header), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 0))).perform(click());
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("Authorization"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("AValue"));
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_confirm_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_headers_add)).perform(click());
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("Name"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("Test"));
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_headers_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        NetworkTask task = getNetworkTaskDAO().readAllNetworkTasks().get(0);
        List<Header> headers = getHeaderDAO().readHeadersForNetworkTask(task.getId());
        assertEquals(2, headers.size());
        assertEquals("Authorization", headers.get(0).getName());
        assertEquals("AValue", headers.get(0).getValue());
        assertEquals(HeaderType.GENERICAUTH, headers.get(0).getHeaderType());
        assertTrue(headers.get(0).isValueValid());
        assertEquals("Name", headers.get(1).getName());
        assertEquals("Test", headers.get(1).getValue());
        assertEquals(HeaderType.GENERIC, headers.get(1).getHeaderType());
        assertTrue(headers.get(1).isValueValid());
        assertTrue(getAdapter(activityScenario).getItem(0).getHeaders().get(0).isEqual(headers.get(0)));
        assertTrue(getAdapter(activityScenario).getItem(0).getHeaders().get(1).isEqual(headers.get(1)));
        TestHeaderDAO testHeaderDAO = new TestHeaderDAO(TestRegistry.getContext());
        Map<String, String> encryptedValues1 = testHeaderDAO.readEncryptedValueAndValueIV(headers.get(0).getId());
        assertNotEquals("AValue", encryptedValues1.get("VALUE"));
        assertNotNull(encryptedValues1.get("VALUE"));
        assertNotNull(encryptedValues1.get("VALUEIV"));
        Map<String, String> encryptedValues2 = testHeaderDAO.readEncryptedValueAndValueIV(headers.get(1).getId());
        assertEquals("Test", encryptedValues2.get("VALUE"));
        assertNull(encryptedValues2.get("VALUEIV"));
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.imageview_list_item_header_delete), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 0))).perform(click());
        onView(withId(R.id.textview_dialog_confirm_message)).check(matches(withText("Really delete?")));
        onView(withId(R.id.imageview_dialog_confirm_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_headers_add)).perform(click());
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_basic_auth_username)).perform(replaceText("abc"));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).perform(replaceText("123"));
        onView(withId(R.id.imageview_dialog_basic_auth_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_headers_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        headers = getHeaderDAO().readHeadersForNetworkTask(task.getId());
        assertEquals(2, headers.size());
        assertEquals("Authorization", headers.get(0).getName());
        assertEquals("abc:123", headers.get(0).getValue());
        assertEquals(HeaderType.BASICAUTH, headers.get(0).getHeaderType());
        assertTrue(headers.get(0).isValueValid());
        assertEquals("Name", headers.get(1).getName());
        assertEquals("Test", headers.get(1).getValue());
        assertEquals(HeaderType.GENERIC, headers.get(1).getHeaderType());
        assertTrue(headers.get(1).isValueValid());
        assertTrue(getAdapter(activityScenario).getItem(0).getHeaders().get(0).isEqual(headers.get(0)));
        assertTrue(getAdapter(activityScenario).getItem(0).getHeaders().get(1).isEqual(headers.get(1)));
        encryptedValues1 = testHeaderDAO.readEncryptedValueAndValueIV(headers.get(0).getId());
        assertNotEquals("abc:123", encryptedValues1.get("VALUE"));
        assertNotNull(encryptedValues1.get("VALUE"));
        assertNotNull(encryptedValues1.get("VALUEIV"));
        encryptedValues2 = testHeaderDAO.readEncryptedValueAndValueIV(headers.get(1).getId());
        assertEquals("Test", encryptedValues2.get("VALUE"));
        assertNull(encryptedValues2.get("VALUEIV"));
        activityScenario.close();
    }

    @Test
    public void testHeaderRemovedAndAdded() {
        addDefaultHeader();
        resetGlobalHeaderHandler();
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("Download")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("https://www.test.com"));
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_headers_add)).perform(click());
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("ABC"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("Test"));
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_headers_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        NetworkTask task = getNetworkTaskDAO().readAllNetworkTasks().get(0);
        List<Header> headers = getHeaderDAO().readHeadersForNetworkTask(task.getId());
        assertEquals(2, headers.size());
        assertEquals("ABC", headers.get(0).getName());
        assertEquals("Test", headers.get(0).getValue());
        assertEquals(HeaderType.GENERIC, headers.get(0).getHeaderType());
        assertTrue(headers.get(0).isValueValid());
        assertEquals("User-Agent", headers.get(1).getName());
        assertEquals("Mozilla/5.0 (Linux; Android) KeepItUp/-", headers.get(1).getValue());
        assertEquals(HeaderType.GENERIC, headers.get(1).getHeaderType());
        assertTrue(headers.get(1).isValueValid());
        assertTrue(getAdapter(activityScenario).getItem(0).getHeaders().get(0).isEqual(headers.get(0)));
        assertTrue(getAdapter(activityScenario).getItem(0).getHeaders().get(1).isEqual(headers.get(1)));
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).perform(clickAfterWindowSettled());
        onView(withRecyclerView(R.id.listview_dialog_headers_headers).atPosition(0)).perform(ViewActions.swipeRight());
        onView(withId(R.id.textview_dialog_confirm_message)).check(matches(withText("Really delete?")));
        onView(withId(R.id.imageview_dialog_confirm_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_headers_add)).perform(click());
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("ABC"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("Test"));
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_headers_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        headers = getHeaderDAO().readHeadersForNetworkTask(task.getId());
        assertEquals(2, headers.size());
        assertEquals("ABC", headers.get(0).getName());
        assertEquals("Test", headers.get(0).getValue());
        assertEquals(HeaderType.GENERIC, headers.get(0).getHeaderType());
        assertTrue(headers.get(0).isValueValid());
        assertEquals("User-Agent", headers.get(1).getName());
        assertEquals("Mozilla/5.0 (Linux; Android) KeepItUp/-", headers.get(1).getValue());
        assertEquals(HeaderType.GENERIC, headers.get(1).getHeaderType());
        assertTrue(headers.get(1).isValueValid());
        assertTrue(getAdapter(activityScenario).getItem(0).getHeaders().get(0).isEqual(headers.get(0)));
        assertTrue(getAdapter(activityScenario).getItem(0).getHeaders().get(1).isEqual(headers.get(1)));
        activityScenario.close();
    }

    @Test
    public void testCopyEncryptedHeader() {
        addDefaultHeader();
        resetGlobalHeaderHandler();
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("Download")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("https://www.test.com"));
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.cardview_list_item_header), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 0))).perform(click());
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_basic_auth_username)).perform(replaceText("abc"));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).perform(replaceText("123"));
        onView(withId(R.id.imageview_dialog_basic_auth_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_confirm_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_headers_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.imageview_list_item_network_task_copy), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        NetworkTask task1 = getNetworkTaskDAO().readAllNetworkTasks().get(0);
        NetworkTask task2 = getNetworkTaskDAO().readAllNetworkTasks().get(1);
        List<Header> headers1 = getHeaderDAO().readHeadersForNetworkTask(task1.getId());
        List<Header> headers2 = getHeaderDAO().readHeadersForNetworkTask(task2.getId());
        assertEquals(1, headers1.size());
        assertEquals(1, headers2.size());
        Header header1 = headers1.get(0);
        Header header2 = headers2.get(0);
        assertEquals("Authorization", header1.getName());
        assertEquals("abc:123", header1.getValue());
        assertEquals(HeaderType.BASICAUTH, header1.getHeaderType());
        assertEquals(task1.getId(), header1.getNetworkTaskId());
        assertTrue(header1.isValueValid());
        assertEquals("Authorization", header2.getName());
        assertEquals("abc:123", header2.getValue());
        assertEquals(HeaderType.BASICAUTH, header2.getHeaderType());
        assertEquals(task2.getId(), header2.getNetworkTaskId());
        assertTrue(header2.isValueValid());
        TestHeaderDAO testHeaderDAO = new TestHeaderDAO(TestRegistry.getContext());
        Map<String, String> encryptedValues1 = testHeaderDAO.readEncryptedValueAndValueIV(header1.getId());
        assertNotNull(encryptedValues1.get("VALUE"));
        assertNotNull(encryptedValues1.get("VALUEIV"));
        Map<String, String> encryptedValues2 = testHeaderDAO.readEncryptedValueAndValueIV(header2.getId());
        assertNotNull(encryptedValues2.get("VALUE"));
        assertNotNull(encryptedValues2.get("VALUEIV"));
        assertNotEquals(encryptedValues1.get("VALUE"), encryptedValues2.get("VALUE"));
        activityScenario.close();
    }

    @Test
    public void testInvalidCommunityAndAuthorizationHeader() {
        addDefaultHeader();
        resetGlobalHeaderHandler();
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("Download")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("https://www.test.com"));
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_headers_add)).perform(click());
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("Authorization"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("authvalue"));
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_confirm_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_headers_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("SNMP")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_snmp_community)).perform(replaceText("testcommunity"));
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        corruptKey();
        activityScenario.onActivity(Activity::recreate);
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.textview_dialog_credential_info_title)).check(matches(withText("Re-enter credentials")));
        onView(withId(R.id.textview_dialog_credential_info_message)).check(matches(withText(startsWith("The following"))));
        onView(allOf(withText("Network task 2"), withGridLayoutPosition(1, 0))).check(matches(isDisplayed()));
        onView(allOf(withText("SNMP community"), withGridLayoutPosition(1, 1))).check(matches(isDisplayed()));
        onView(allOf(withText("Network task 1"), withGridLayoutPosition(2, 0))).check(matches(isDisplayed()));
        onView(allOf(withText("Authorization (header)"), withGridLayoutPosition(2, 1))).check(matches(isDisplayed()));
        onView(withId(R.id.imageview_dialog_credential_info_ok)).perform(click());
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Headers: 2 defined")));
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withTextColor(R.color.textErrorColor)));
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).check(matches(withText("Click here (2 headers)")));
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).check(matches(withTextColor(R.color.textErrorColor)));
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_header_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 0))).check(matches(withText("Authorization")));
        onView(allOf(withId(R.id.textview_list_item_header_value), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 0))).check(matches(withText("************")));
        onView(allOf(withId(R.id.textview_list_item_header_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 0))).check(matches(withTextColor(R.color.textErrorColor)));
        onView(allOf(withId(R.id.textview_list_item_header_value), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 0))).check(matches(withTextColor(R.color.textErrorColor)));
        onView(allOf(withId(R.id.cardview_list_item_header), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 0))).perform(click());
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("authvalue"));
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        onView(allOf(withId(R.id.textview_list_item_header_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 0))).check(matches(withText("Authorization")));
        onView(allOf(withId(R.id.textview_list_item_header_value), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 0))).check(matches(withText("************")));
        onView(allOf(withId(R.id.textview_list_item_header_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 0))).check(matches(withTextColor(R.color.textColor)));
        onView(allOf(withId(R.id.textview_list_item_header_value), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 0))).check(matches(withTextColor(R.color.textColor)));
        onView(withId(R.id.imageview_dialog_headers_ok)).perform(click());
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).check(matches(withText("Click here (2 headers)")));
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).check(matches(withTextColor(R.color.textColor)));
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Headers: 2 defined")));
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withTextColor(R.color.textColor)));
        onView(allOf(withId(R.id.textview_list_item_network_task_snmp_community), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Community: invalid")));
        onView(allOf(withId(R.id.textview_list_item_network_task_snmp_community), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withTextColor(R.color.textErrorColor)));
        onView(allOf(withId(R.id.textview_list_item_network_task_snmp_interfaces), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Interfaces: 0 configured, 0 monitored")));
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).perform(click());
        onView(withId(R.id.textview_dialog_network_task_edit_snmp_community_label)).check(matches(withTextColor(R.color.textErrorColor)));
        onView(withId(R.id.edittext_dialog_network_task_edit_snmp_community)).perform(clickAfterWindowSettled(), typeText("testcommunity"), closeSoftKeyboard());
        onView(withId(R.id.textview_dialog_network_task_edit_snmp_community_label)).check(matches(withTextColor(R.color.textErrorColor)));
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_snmp_community), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(not(isDisplayed())));
        onView(allOf(withId(R.id.textview_list_item_network_task_snmp_interfaces), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Interfaces: 0 configured, 0 monitored")));
        onView(isRoot()).perform(waitFor(500));
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).perform(click());
        onView(withId(R.id.textview_dialog_network_task_edit_snmp_community_label)).check(matches(withTextColor(R.color.textColor)));
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        NetworkTask task1 = getNetworkTaskDAO().readAllNetworkTasks().get(0);
        NetworkTask task2 = getNetworkTaskDAO().readAllNetworkTasks().get(1);
        List<Header> headers1 = getHeaderDAO().readHeadersForNetworkTask(task1.getId());
        assertEquals(2, headers1.size());
        Header header1 = headers1.get(0);
        Header header2 = headers1.get(1);
        assertEquals("Authorization", header1.getName());
        assertEquals("authvalue", header1.getValue());
        assertEquals(HeaderType.GENERICAUTH, header1.getHeaderType());
        assertTrue(header1.isValueValid());
        assertEquals("User-Agent", header2.getName());
        assertEquals("Mozilla/5.0 (Linux; Android) KeepItUp/-", header2.getValue());
        assertEquals(HeaderType.GENERIC, header2.getHeaderType());
        assertTrue(header2.isValueValid());
        AccessTypeData accessTypeData = getAccessTypeDataDAO().readAccessTypeDataForNetworkTask(task2.getId());
        assertEquals(SNMPVersion.V2C, accessTypeData.getSnmpVersion());
        assertEquals("testcommunity", accessTypeData.getSnmpCommunity());
        assertTrue(accessTypeData.isSnmpCommunityValid());
        activityScenario.close();
    }

    @Test
    public void testInvalidAuthorizationHeaderNotShownOnScreenRotation() {
        addDefaultHeader();
        resetGlobalHeaderHandler();
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("Download")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("https://www.test.com"));
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_headers_add)).perform(click());
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("Authorization"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("authvalue"));
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_confirm_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_headers_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        corruptKey();
        activityScenario.onActivity(Activity::recreate);
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.textview_dialog_credential_info_title)).check(matches(withText("Re-enter credentials")));
        onView(withId(R.id.textview_dialog_credential_info_message)).check(matches(withText(startsWith("The following"))));
        onView(allOf(withText("Network task 1"), withGridLayoutPosition(1, 0))).check(matches(isDisplayed()));
        onView(allOf(withText("Authorization (header)"), withGridLayoutPosition(1, 1))).check(matches(isDisplayed()));
        onView(withId(R.id.imageview_dialog_credential_info_ok)).perform(click());
        rotateScreen(activityScenario);
        assertEquals(0, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        rotateScreen(activityScenario);
        assertEquals(0, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        activityScenario.close();
    }

    @Test
    public void testMultipleInvalidHeaders() {
        addDefaultHeader();
        resetGlobalHeaderHandler();
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        openActionBarOverflowOrOptionsMenu(TestRegistry.getContext());
        onView(withText("Defaults")).perform(click());
        onView(withId(R.id.cardview_activity_defaults_global_headers)).perform(scrollTo());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.cardview_activity_defaults_global_headers)).perform(click());
        onView(allOf(withId(R.id.cardview_list_item_header), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 0))).perform(click());
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_basic_auth_username)).perform(replaceText("abc"));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).perform(replaceText("123"));
        onView(withId(R.id.imageview_dialog_basic_auth_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_confirm_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_headers_ok)).perform(click());
        onView(isRoot()).perform(ViewActions.pressBack());
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("Download")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("https://www.test.com"));
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_headers_add)).perform(click());
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("ABC"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("DEF"));
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_headers_ok)).perform(click());
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).check(matches(withText("Click here (2 headers)")));
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).check(matches(withTextColor(R.color.textColor)));
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Headers: 2 defined")));
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withTextColor(R.color.textColor)));
        corruptKey();
        resetGlobalHeaderHandler();
        activityScenario.onActivity(Activity::recreate);
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.textview_dialog_credential_info_title)).check(matches(withText("Re-enter credentials")));
        onView(withId(R.id.textview_dialog_credential_info_message)).check(matches(withText(startsWith("The following"))));
        onView(allOf(withText("Default"), withGridLayoutPosition(1, 0))).check(matches(isDisplayed()));
        onView(allOf(withText("Authorization (header)"), withGridLayoutPosition(1, 1))).check(matches(isDisplayed()));
        onView(allOf(withText("Network task 1"), withGridLayoutPosition(2, 0))).check(matches(isDisplayed()));
        onView(allOf(withText("Authorization (header)"), withGridLayoutPosition(2, 1))).check(matches(isDisplayed()));
        onView(withId(R.id.imageview_dialog_credential_info_ok)).perform(click());
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Headers: 2 defined")));
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withTextColor(R.color.textErrorColor)));
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).check(matches(withText("Click here (2 headers)")));
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).check(matches(withTextColor(R.color.textErrorColor)));
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_header_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 0))).check(matches(withText("ABC")));
        onView(allOf(withId(R.id.textview_list_item_header_value), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 0))).check(matches(withText("DEF")));
        onView(allOf(withId(R.id.textview_list_item_header_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 0))).check(matches(withTextColor(R.color.textColor)));
        onView(allOf(withId(R.id.textview_list_item_header_value), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 0))).check(matches(withTextColor(R.color.textColor)));
        onView(allOf(withId(R.id.textview_list_item_header_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 1))).check(matches(withText("Authorization")));
        onView(allOf(withId(R.id.textview_list_item_header_value), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 1))).check(matches(withText("************")));
        onView(allOf(withId(R.id.textview_list_item_header_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 1))).check(matches(withTextColor(R.color.textErrorColor)));
        onView(allOf(withId(R.id.textview_list_item_header_value), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 1))).check(matches(withTextColor(R.color.textErrorColor)));
        onView(allOf(withId(R.id.cardview_list_item_header), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 1))).perform(click());
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(performClickIgnoringVisibility());
        onView(withId(R.id.edittext_dialog_basic_auth_username)).perform(replaceText("abc"));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).perform(clickAfterWindowSettled(), typeText("123"));
        onView(withId(R.id.imageview_dialog_basic_auth_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        onView(allOf(withId(R.id.textview_list_item_header_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 0))).check(matches(withText("ABC")));
        onView(allOf(withId(R.id.textview_list_item_header_value), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 0))).check(matches(withText("DEF")));
        onView(allOf(withId(R.id.textview_list_item_header_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 0))).check(matches(withTextColor(R.color.textColor)));
        onView(allOf(withId(R.id.textview_list_item_header_value), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 0))).check(matches(withTextColor(R.color.textColor)));
        onView(allOf(withId(R.id.textview_list_item_header_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 1))).check(matches(withText("Authorization")));
        onView(allOf(withId(R.id.textview_list_item_header_value), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 1))).check(matches(withText("************")));
        onView(allOf(withId(R.id.textview_list_item_header_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 1))).check(matches(withTextColor(R.color.textColor)));
        onView(allOf(withId(R.id.textview_list_item_header_value), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 1))).check(matches(withTextColor(R.color.textColor)));
        onView(withId(R.id.imageview_dialog_headers_ok)).perform(click());
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).check(matches(withText("Click here (2 headers)")));
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).check(matches(withTextColor(R.color.textColor)));
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Headers: 2 defined")));
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withTextColor(R.color.textColor)));
        openActionBarOverflowOrOptionsMenu(TestRegistry.getContext());
        onView(withText("Defaults")).perform(click());
        onView(withId(R.id.cardview_activity_defaults_global_headers)).perform(scrollTo());
        onView(allOf(withText("Authorization: "), withFontSize(14), withGridLayoutRowColumnPosition(1, 0))).check(matches(isDisplayed()));
        onView(allOf(withText("************"), withFontSize(14), withGridLayoutRowColumnPosition(1, 1))).check(matches(isDisplayed()));
        onView(allOf(withText("Authorization: "), withFontSize(14), withGridLayoutRowColumnPosition(1, 0))).check(matches(withTextColor(R.color.textErrorColor)));
        onView(allOf(withText("************"), withFontSize(14), withGridLayoutRowColumnPosition(1, 1))).check(matches(withTextColor(R.color.textErrorColor)));
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.cardview_activity_defaults_global_headers)).perform(click());
        onView(allOf(withId(R.id.textview_list_item_header_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 0))).check(matches(withText("Authorization")));
        onView(allOf(withId(R.id.textview_list_item_header_value), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 0))).check(matches(withText("************")));
        onView(allOf(withId(R.id.textview_list_item_header_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 0))).check(matches(withTextColor(R.color.textErrorColor)));
        onView(allOf(withId(R.id.textview_list_item_header_value), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 0))).check(matches(withTextColor(R.color.textErrorColor)));
        onView(allOf(withId(R.id.cardview_list_item_header), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 0))).perform(click());
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(performClickIgnoringVisibility());
        onView(withId(R.id.edittext_dialog_basic_auth_username)).perform(replaceText("abc"));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).perform(clickAfterWindowSettled(), typeText("123"));
        onView(withId(R.id.imageview_dialog_basic_auth_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        onView(allOf(withId(R.id.textview_list_item_header_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 0))).check(matches(withText("Authorization")));
        onView(allOf(withId(R.id.textview_list_item_header_value), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 0))).check(matches(withText("************")));
        onView(allOf(withId(R.id.textview_list_item_header_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 0))).check(matches(withTextColor(R.color.textColor)));
        onView(allOf(withId(R.id.textview_list_item_header_value), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 0))).check(matches(withTextColor(R.color.textColor)));
        onView(withId(R.id.imageview_dialog_headers_ok)).perform(click());
        onView(withId(R.id.cardview_activity_defaults_global_headers)).perform(scrollTo());
        onView(allOf(withText("Authorization: "), withFontSize(14), withGridLayoutRowColumnPosition(1, 0))).check(matches(isDisplayed()));
        onView(allOf(withText("************"), withFontSize(14), withGridLayoutRowColumnPosition(1, 1))).check(matches(isDisplayed()));
        onView(allOf(withText("Authorization: "), withFontSize(14), withGridLayoutRowColumnPosition(1, 0))).check(matches(withTextColor(R.color.textColor)));
        onView(allOf(withText("************"), withFontSize(14), withGridLayoutRowColumnPosition(1, 1))).check(matches(withTextColor(R.color.textColor)));
        onView(isRoot()).perform(ViewActions.pressBack());
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Headers: 2 defined")));
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withTextColor(R.color.textColor)));
        NetworkTask task1 = getNetworkTaskDAO().readAllNetworkTasks().get(0);
        List<Header> headers1 = getHeaderDAO().readHeadersForNetworkTask(task1.getId());
        assertEquals(2, headers1.size());
        Header header1 = headers1.get(0);
        Header header2 = headers1.get(1);
        assertEquals("ABC", header1.getName());
        assertEquals("DEF", header1.getValue());
        assertEquals(HeaderType.GENERIC, header1.getHeaderType());
        assertTrue(header1.isValueValid());
        assertEquals("Authorization", header2.getName());
        assertEquals("abc:123", header2.getValue());
        assertEquals(HeaderType.BASICAUTH, header2.getHeaderType());
        assertTrue(header2.isValueValid());
        List<Header> globalHeaders = getHeaderDAO().readGlobalHeaders();
        assertEquals(1, globalHeaders.size());
        Header globalHeader = globalHeaders.get(0);
        assertEquals("Authorization", globalHeader.getName());
        assertEquals("abc:123", globalHeader.getValue());
        assertEquals(HeaderType.BASICAUTH, globalHeader.getHeaderType());
        assertTrue(globalHeader.isValueValid());
        activityScenario.close();
    }

    @Test
    public void testInvalidAuthorizationHeaderDeleted() {
        addDefaultHeader();
        resetGlobalHeaderHandler();
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("Download")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("https://www.test.com"));
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_headers_add)).perform(click());
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("Authorization"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("authvalue"));
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_confirm_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_headers_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        NetworkTask task1 = getNetworkTaskDAO().readAllNetworkTasks().get(0);
        List<Header> headers = getHeaderDAO().readHeadersForNetworkTask(task1.getId());
        assertEquals(2, headers.size());
        corruptKey();
        activityScenario.onActivity(Activity::recreate);
        onView(isRoot()).perform(waitFor(500));
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Headers: default")));
        headers = getHeaderDAO().readHeadersForNetworkTask(task1.getId());
        assertEquals(1, headers.size());
        assertEquals("User-Agent", headers.get(0).getName());
        assertEquals("Mozilla/5.0 (Linux; Android) KeepItUp/-", headers.get(0).getValue());
        assertEquals(HeaderType.GENERIC, headers.get(0).getHeaderType());
        assertTrue(headers.get(0).isValueValid());
        activityScenario.close();
    }

    @Test
    public void testInvalidAuthorizationHeaderDeletedNotDownload() {
        addDefaultHeader();
        resetGlobalHeaderHandler();
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("Download")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("https://www.test.com"));
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_headers_add)).perform(click());
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("Authorization"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("authvalue"));
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_confirm_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_headers_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withText("Connect")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("www.test.com"));
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        NetworkTask task1 = getNetworkTaskDAO().readAllNetworkTasks().get(0);
        List<Header> headers = getHeaderDAO().readHeadersForNetworkTask(task1.getId());
        assertEquals(2, headers.size());
        corruptKey();
        activityScenario.onActivity(Activity::recreate);
        onView(isRoot()).perform(waitFor(500));
        assertEquals(0, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        headers = getHeaderDAO().readHeadersForNetworkTask(task1.getId());
        assertEquals(1, headers.size());
        assertEquals("User-Agent", headers.get(0).getName());
        assertEquals("Mozilla/5.0 (Linux; Android) KeepItUp/-", headers.get(0).getValue());
        assertEquals(HeaderType.GENERIC, headers.get(0).getHeaderType());
        assertTrue(headers.get(0).isValueValid());
        activityScenario.close();
    }

    @Test
    public void testInvalidCommunityDeletedNotSNMP() {
        addDefaultHeader();
        resetGlobalHeaderHandler();
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("SNMP")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_snmp_community)).perform(replaceText("testcommunity"));
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withText("Connect")).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        corruptKey();
        activityScenario.onActivity(Activity::recreate);
        onView(isRoot()).perform(waitFor(500));
        assertEquals(0, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        NetworkTask task1 = getNetworkTaskDAO().readAllNetworkTasks().get(0);
        AccessTypeData data1 = getAccessTypeDataDAO().readAccessTypeDataForNetworkTask(task1.getId());
        assertFalse(data1.isSnmpCommunityValid());
        assertEquals(SNMPVersion.V2C, data1.getSnmpVersion());
        assertNull(data1.getSnmpCommunity());
        activityScenario.close();
    }

    @Test
    public void testInvalidCommunitySwitchToConnect() {
        addDefaultHeader();
        resetGlobalHeaderHandler();
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("SNMP")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_snmp_community)).perform(replaceText("testcommunity"));
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        corruptKey();
        activityScenario.onActivity(Activity::recreate);
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.textview_dialog_credential_info_title)).check(matches(withText("Re-enter credentials")));
        onView(withId(R.id.textview_dialog_credential_info_message)).check(matches(withText(startsWith("The following"))));
        onView(allOf(withText("Network task 1"), withGridLayoutPosition(1, 0))).check(matches(isDisplayed()));
        onView(allOf(withText("SNMP community"), withGridLayoutPosition(1, 1))).check(matches(isDisplayed()));
        onView(withId(R.id.imageview_dialog_credential_info_ok)).perform(click());
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.textview_dialog_network_task_edit_snmp_community_label)).check(matches(withTextColor(R.color.textErrorColor)));
        onView(withText("Connect")).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_snmp_community), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(not(isDisplayed())));
        onView(allOf(withId(R.id.textview_list_item_network_task_snmp_interfaces), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(not(isDisplayed())));
        onView(isRoot()).perform(waitFor(500));
        activityScenario.onActivity(Activity::recreate);
        assertEquals(0, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        NetworkTask task1 = getNetworkTaskDAO().readAllNetworkTasks().get(0);
        AccessTypeData accessTypeData = getAccessTypeDataDAO().readAccessTypeDataForNetworkTask(task1.getId());
        assertEquals(SNMPVersion.V2C, accessTypeData.getSnmpVersion());
        assertNull(accessTypeData.getSnmpCommunity());
        assertTrue(accessTypeData.isSnmpCommunityValid());
        activityScenario.close();
    }

    @Test
    public void testInvalidSNMPAuthentication() {
        addDefaultHeader();
        resetGlobalHeaderHandler();
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("SNMP")).perform(clickAfterWindowSettled());
        onView(withId(R.id.radiobutton_dialog_network_task_edit_snmp_version_v3)).perform(click());
        onView(withId(R.id.linearlayout_dialog_network_task_edit_snmp_auth)).perform(performClickIgnoringVisibility());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.edittext_dialog_snmp_auth_snmp_user_name)).perform(replaceText("testuser"));
        onView(withId(R.id.edittext_dialog_snmp_auth_snmp_auth_passphrase)).perform(replaceText("authpass"));
        onView(withId(R.id.spinner_dialog_snmp_auth_snmp_auth_algorithm)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("SHA-256"))).inRoot(isPlatformPopup()).perform(click());
        onView(withId(R.id.edittext_dialog_snmp_auth_snmp_priv_passphrase)).perform(replaceText("privpass"));
        onView(withId(R.id.imageview_dialog_snmp_auth_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        corruptKey();
        activityScenario.onActivity(Activity::recreate);
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.textview_dialog_credential_info_title)).check(matches(withText("Re-enter credentials")));
        onView(withId(R.id.textview_dialog_credential_info_message)).check(matches(withText(startsWith("The following"))));
        onView(allOf(withText("Network task 1"), withGridLayoutPosition(1, 0))).check(matches(isDisplayed()));
        onView(allOf(withText("SNMP authentication"), withGridLayoutPosition(1, 1))).check(matches(isDisplayed()));
        onView(withId(R.id.imageview_dialog_credential_info_ok)).perform(click());
        onView(allOf(withId(R.id.textview_list_item_network_task_snmp_community), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Authentication: invalid")));
        onView(allOf(withId(R.id.textview_list_item_network_task_snmp_community), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withTextColor(R.color.textErrorColor)));
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.textview_dialog_network_task_edit_snmp_auth_value)).check(matches(withTextColor(R.color.textErrorColor)));
        onView(withId(R.id.linearlayout_dialog_network_task_edit_snmp_auth)).perform(performClickIgnoringVisibility());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.edittext_dialog_snmp_auth_snmp_user_name)).check(matches(withText("testuser")));
        onView(withId(R.id.textview_dialog_snmp_auth_snmp_auth_passphrase_label)).check(matches(withTextColor(R.color.textErrorColor)));
        onView(withId(R.id.textview_dialog_snmp_auth_snmp_priv_passphrase_label)).check(matches(withTextColor(R.color.textErrorColor)));
        onView(withId(R.id.edittext_dialog_snmp_auth_snmp_auth_passphrase)).perform(replaceText("authpass"));
        onView(withId(R.id.edittext_dialog_snmp_auth_snmp_priv_passphrase)).perform(replaceText("privpass"));
        onView(withId(R.id.imageview_dialog_snmp_auth_ok)).perform(click());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.textview_dialog_network_task_edit_snmp_auth_value)).check(matches(withTextColor(R.color.textColor)));
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_snmp_community), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(not(isDisplayed())));
        NetworkTask task1 = getNetworkTaskDAO().readAllNetworkTasks().get(0);
        AccessTypeData accessTypeData = getAccessTypeDataDAO().readAccessTypeDataForNetworkTask(task1.getId());
        assertEquals(SNMPVersion.V3, accessTypeData.getSnmpVersion());
        assertEquals("testuser", accessTypeData.getSnmpUserName());
        assertEquals("authpass", accessTypeData.getSnmpAuthPassphrase());
        assertTrue(accessTypeData.isSnmpAuthPassphraseValid());
        assertEquals("privpass", accessTypeData.getSnmpPrivPassphrase());
        assertTrue(accessTypeData.isSnmpPrivPassphraseValid());
        activityScenario.close();
    }

    @Test
    public void testInvalidSNMPAuthenticationScreenRotation() {
        addDefaultHeader();
        resetGlobalHeaderHandler();
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("SNMP")).perform(clickAfterWindowSettled());
        onView(withId(R.id.radiobutton_dialog_network_task_edit_snmp_version_v3)).perform(click());
        onView(withId(R.id.linearlayout_dialog_network_task_edit_snmp_auth)).perform(performClickIgnoringVisibility());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.edittext_dialog_snmp_auth_snmp_user_name)).perform(replaceText("testuser"));
        onView(withId(R.id.edittext_dialog_snmp_auth_snmp_auth_passphrase)).perform(replaceText("authpass"));
        onView(withId(R.id.imageview_dialog_snmp_auth_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        corruptKey();
        activityScenario.onActivity(Activity::recreate);
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.textview_dialog_credential_info_title)).check(matches(withText("Re-enter credentials")));
        onView(withId(R.id.textview_dialog_credential_info_message)).check(matches(withText(startsWith("The following"))));
        onView(allOf(withText("Network task 1"), withGridLayoutPosition(1, 0))).check(matches(isDisplayed()));
        onView(allOf(withText("SNMP authentication"), withGridLayoutPosition(1, 1))).check(matches(isDisplayed()));
        onView(withId(R.id.imageview_dialog_credential_info_ok)).perform(click());
        rotateScreen(activityScenario);
        assertEquals(0, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        rotateScreen(activityScenario);
        assertEquals(0, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        activityScenario.close();
    }

    @Test
    public void testCommunityInvalidNotShownForV3() {
        NetworkTask task = getNetworkTask4();
        task = getNetworkTaskDAO().insertNetworkTask(task);
        AccessTypeData data = getAccessTypeDataWithNetworkTaskId(task.getId());
        data.setSnmpVersion(SNMPVersion.V3);
        data.setSnmpCommunityValid(false);
        getAccessTypeDataDAO().insertAccessTypeData(data);
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        onView(allOf(withId(R.id.textview_list_item_network_task_snmp_community), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(not(isDisplayed())));
        activityScenario.close();
    }

    @Test
    public void testAuthenticationInvalidNotShownForV2C() {
        NetworkTask task = getNetworkTask4();
        task = getNetworkTaskDAO().insertNetworkTask(task);
        AccessTypeData data = getAccessTypeDataWithNetworkTaskId(task.getId());
        data.setSnmpAuthPassphraseValid(false);
        data.setSnmpPrivPassphraseValid(false);
        getAccessTypeDataDAO().insertAccessTypeData(data);
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        onView(allOf(withId(R.id.textview_list_item_network_task_snmp_community), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(not(isDisplayed())));
        activityScenario.close();
    }

    @Test
    public void testAuthenticationInvalidNotShownWhenAuthAlgorithmNone() {
        NetworkTask task = getNetworkTask4();
        task = getNetworkTaskDAO().insertNetworkTask(task);
        AccessTypeData data = getAccessTypeDataWithNetworkTaskId(task.getId());
        data.setSnmpVersion(SNMPVersion.V3);
        data.setSnmpAuthAlgorithm(SNMPAuthAlgorithm.NONE);
        data.setSnmpAuthPassphraseValid(false);
        data.setSnmpPrivAlgorithm(SNMPPrivAlgorithm.NONE);
        data.setSnmpPrivPassphraseValid(false);
        getAccessTypeDataDAO().insertAccessTypeData(data);
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        onView(allOf(withId(R.id.textview_list_item_network_task_snmp_community), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(not(isDisplayed())));
        activityScenario.close();
    }

    @Test
    public void testAuthenticationInvalidNotShownWhenPrivAlgorithmNone() {
        NetworkTask task = getNetworkTask4();
        task = getNetworkTaskDAO().insertNetworkTask(task);
        AccessTypeData data = getAccessTypeDataWithNetworkTaskId(task.getId());
        data.setSnmpVersion(SNMPVersion.V3);
        data.setSnmpAuthAlgorithm(SNMPAuthAlgorithm.SHA256);
        data.setSnmpAuthPassphraseValid(true);
        data.setSnmpPrivAlgorithm(SNMPPrivAlgorithm.NONE);
        data.setSnmpPrivPassphraseValid(false);
        getAccessTypeDataDAO().insertAccessTypeData(data);
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        onView(allOf(withId(R.id.textview_list_item_network_task_snmp_community), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(not(isDisplayed())));
        activityScenario.close();
    }

    @Test
    public void testInvalidAuthorizationHeaderBasicAuthValidation() {
        addDefaultHeader();
        resetGlobalHeaderHandler();
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("Download")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("https://www.test.com"));
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_headers_add)).perform(click());
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_basic_auth_username)).perform(replaceText("abc"));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).perform(replaceText("123"));
        onView(withId(R.id.imageview_dialog_basic_auth_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_confirm_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_headers_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        corruptKey();
        activityScenario.onActivity(Activity::recreate);
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.textview_dialog_credential_info_title)).check(matches(withText("Re-enter credentials")));
        onView(withId(R.id.textview_dialog_credential_info_message)).check(matches(withText(startsWith("The following"))));
        onView(allOf(withText("Network task 1"), withGridLayoutPosition(1, 0))).check(matches(isDisplayed()));
        onView(allOf(withText("Authorization (header)"), withGridLayoutPosition(1, 1))).check(matches(isDisplayed()));
        onView(withId(R.id.imageview_dialog_credential_info_ok)).perform(click());
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Headers: 2 defined")));
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withTextColor(R.color.textErrorColor)));
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).check(matches(withText("Click here (2 headers)")));
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).check(matches(withTextColor(R.color.textErrorColor)));
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.cardview_list_item_header), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 0))).perform(click());
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        onView(allOf(withId(R.id.textview_list_item_header_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 0))).check(matches(withText("Authorization")));
        onView(allOf(withId(R.id.textview_list_item_header_value), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 0))).check(matches(withText("************")));
        onView(allOf(withId(R.id.textview_list_item_header_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 0))).check(matches(withTextColor(R.color.textColor)));
        onView(allOf(withId(R.id.textview_list_item_header_value), withChildDescendantAtPosition(withId(R.id.listview_dialog_headers_headers), 0))).check(matches(withTextColor(R.color.textColor)));
        onView(withId(R.id.imageview_dialog_headers_ok)).perform(click());
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).check(matches(withText("Click here (2 headers)")));
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).check(matches(withTextColor(R.color.textColor)));
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Headers: 2 defined")));
        onView(allOf(withId(R.id.textview_list_item_network_task_headers), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withTextColor(R.color.textColor)));
        activityScenario.close();
    }

    @Test
    public void testInvalidAuthorizationHeaderBasicAuthAndCommunityValidationExport() throws Exception {
        addDefaultHeader();
        resetGlobalHeaderHandler();
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("Download")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("https://www.test.com"));
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_headers_add)).perform(click());
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_basic_auth_username)).perform(replaceText("abc"));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).perform(replaceText("123"));
        onView(withId(R.id.imageview_dialog_basic_auth_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_confirm_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_headers_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("SNMP")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_snmp_community)).perform(replaceText("testcommunity"));
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        openActionBarOverflowOrOptionsMenu(TestRegistry.getContext());
        onView(withText("Defaults")).perform(click());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.cardview_activity_defaults_global_headers)).perform(scrollTo());
        onView(withId(R.id.cardview_activity_defaults_global_headers)).perform(click());
        onView(withId(R.id.imageview_dialog_headers_add)).perform(click());
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("Authorization"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("123"));
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_confirm_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_headers_ok)).perform(click());
        onView(isRoot()).perform(ViewActions.pressBack());
        corruptKey();
        resetGlobalHeaderHandler();
        activityScenario.onActivity(Activity::recreate);
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.imageview_dialog_credential_info_ok)).perform(click());
        openActionBarOverflowOrOptionsMenu(TestRegistry.getContext());
        onView(withText("System")).perform(click());
        onView(withId(R.id.cardview_activity_system_config_export)).perform(scrollTo());
        onView(withId(R.id.cardview_activity_system_config_export)).perform(click());
        onView(withId(R.id.textview_dialog_credential_info_title)).check(matches(withText("Invalid credentials")));
        onView(withId(R.id.textview_dialog_credential_info_message)).check(matches(withText(startsWith("The following credentials"))));
        onView(allOf(withText("Network task 2"), withGridLayoutPosition(1, 0))).check(matches(isDisplayed()));
        onView(allOf(withText("SNMP community"), withGridLayoutPosition(1, 1))).check(matches(isDisplayed()));
        onView(allOf(withText("Default"), withGridLayoutPosition(2, 0))).check(matches(isDisplayed()));
        onView(allOf(withText("Authorization (header)"), withGridLayoutPosition(2, 1))).check(matches(isDisplayed()));
        onView(allOf(withText("Network task 1"), withGridLayoutPosition(3, 0))).check(matches(isDisplayed()));
        onView(allOf(withText("Authorization (header)"), withGridLayoutPosition(3, 1))).check(matches(isDisplayed()));
        onView(withId(R.id.imageview_dialog_credential_info_ok)).perform(click());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.edittext_dialog_export_encrypt_password)).perform(clickAfterWindowSettled(), typeText("12345678"), closeSoftKeyboard());
        onView(withId(R.id.edittext_dialog_export_encrypt_password_confirm)).perform(clickAfterWindowSettled(), typeText("12345678"), closeSoftKeyboard());
        onView(withId(R.id.imageview_dialog_export_encrypt_ok)).perform(click());
        onView(withId(R.id.edittext_dialog_file_choose_folder)).check(matches(withText("config")));
        onView(withId(R.id.edittext_dialog_file_choose_file)).check(matches(withText("keepitup_config.json")));
        onView(withId(R.id.imageview_dialog_file_choose_ok)).perform(clickAfterWindowSettled());
        onView(isRoot()).perform(waitFor(500));
        waitUntilAllDialogsClosed(activityScenario);
        onView(isRoot()).perform(waitFor(500));
        File folder = getFileManager().getExternalDirectory("config", 0);
        onView(isRoot()).perform(waitFor(500));
        assertTrue(getFileManager().doesFileExist(folder, "keepitup_config.json"));
        getNetworkTaskDAO().deleteAllNetworkTasks();
        getLogDAO().deleteAllLogs();
        getAccessTypeDataDAO().deleteAllAccessTypeData();
        getIntervalDAO().deleteAllIntervals();
        getHeaderDAO().deleteAllHeaders();
        resetGlobalHeaderHandler();
        getPreferenceManager().removeAllPreferences();
        getNoBackupPreferenceManager().removeAllPreferences();
        FileInputStream inputStream = new FileInputStream(new File(folder, "keepitup_config.json"));
        String jsonData = StreamUtil.inputStreamToString(inputStream, StandardCharsets.UTF_8);
        inputStream.close();
        JSONEncryptSetup encryptSetup = new JSONEncryptSetup(TestRegistry.getContext());
        EncryptionSetupResult encryptResult = encryptSetup.decrypt("12345678", jsonData);
        JSONSystemSetup systemSetup = new JSONSystemSetup(TestRegistry.getContext());
        SystemSetupResult result = systemSetup.importData(encryptResult.data());
        assertTrue(result.success());
        List<NetworkTask> tasks = getNetworkTaskDAO().readAllNetworkTasks();
        NetworkTask task1 = tasks.get(0);
        assertEquals(2, getHeaderDAO().readAllHeaders().size());
        List<Header> globalHeaders = getHeaderDAO().readGlobalHeaders();
        List<Header> headers = getHeaderDAO().readHeadersForNetworkTask(task1.getId());
        assertEquals(1, globalHeaders.size());
        assertEquals(1, headers.size());
        assertEquals("User-Agent", globalHeaders.get(0).getName());
        assertEquals("User-Agent", headers.get(0).getName());
        NetworkTask task2 = tasks.get(1);
        AccessTypeData accessTypeData = getAccessTypeDataDAO().readAccessTypeDataForNetworkTask(task2.getId());
        assertNull(accessTypeData.getSnmpCommunity());
        activityScenario.close();
    }

    @Test
    public void testAuthorizationHeaderBasicAuthValidationExportNotEncrypted() throws Exception {
        addDefaultHeader();
        resetGlobalHeaderHandler();
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("Download")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("https://www.test.com"));
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_headers_add)).perform(click());
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_basic_auth_username)).perform(replaceText("abc"));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).perform(replaceText("123"));
        onView(withId(R.id.imageview_dialog_basic_auth_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_confirm_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_headers_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        openActionBarOverflowOrOptionsMenu(TestRegistry.getContext());
        onView(withText("Defaults")).perform(click());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.cardview_activity_defaults_global_headers)).perform(scrollTo());
        onView(withId(R.id.cardview_activity_defaults_global_headers)).perform(click());
        onView(withId(R.id.imageview_dialog_headers_add)).perform(click());
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("Authorization"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("123"));
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_confirm_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_headers_ok)).perform(click());
        onView(isRoot()).perform(ViewActions.pressBack());
        openActionBarOverflowOrOptionsMenu(TestRegistry.getContext());
        onView(withText("System")).perform(click());
        onView(withId(R.id.cardview_activity_system_config_export)).perform(scrollTo());
        onView(withId(R.id.cardview_activity_system_config_export)).perform(click());
        onView(withId(R.id.checkbox_dialog_export_encrypt_encrypt)).perform(click());
        onView(withId(R.id.textview_dialog_credential_info_title)).check(matches(withText("Credentials not exported")));
        onView(withId(R.id.textview_dialog_credential_info_message)).check(matches(withText(startsWith("The configuration"))));
        onView(allOf(withText("Default"), withGridLayoutPosition(1, 0))).check(matches(isDisplayed()));
        onView(allOf(withText("Authorization (header)"), withGridLayoutPosition(1, 1))).check(matches(isDisplayed()));
        onView(allOf(withText("Network task 1"), withGridLayoutPosition(2, 0))).check(matches(isDisplayed()));
        onView(allOf(withText("Authorization (header)"), withGridLayoutPosition(2, 1))).check(matches(isDisplayed()));
        onView(withId(R.id.imageview_dialog_credential_info_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_export_encrypt_ok)).perform(click());
        onView(withId(R.id.edittext_dialog_file_choose_folder)).check(matches(withText("config")));
        onView(withId(R.id.edittext_dialog_file_choose_file)).check(matches(withText("keepitup_config.json")));
        onView(withId(R.id.imageview_dialog_file_choose_ok)).perform(clickAfterWindowSettled());
        onView(isRoot()).perform(waitFor(500));
        waitUntilAllDialogsClosed(activityScenario);
        File folder = getFileManager().getExternalDirectory("config", 0);
        assertTrue(getFileManager().doesFileExist(folder, "keepitup_config.json"));
        getNetworkTaskDAO().deleteAllNetworkTasks();
        getLogDAO().deleteAllLogs();
        getAccessTypeDataDAO().deleteAllAccessTypeData();
        getIntervalDAO().deleteAllIntervals();
        getHeaderDAO().deleteAllHeaders();
        resetGlobalHeaderHandler();
        getPreferenceManager().removeAllPreferences();
        getNoBackupPreferenceManager().removeAllPreferences();
        FileInputStream inputStream = new FileInputStream(new File(folder, "keepitup_config.json"));
        String jsonData = StreamUtil.inputStreamToString(inputStream, StandardCharsets.UTF_8);
        inputStream.close();
        JSONSystemSetup systemSetup = new JSONSystemSetup(TestRegistry.getContext());
        SystemSetupResult result = systemSetup.importData(jsonData);
        assertTrue(result.success());
        List<NetworkTask> tasks = getNetworkTaskDAO().readAllNetworkTasks();
        NetworkTask task = tasks.get(0);
        assertEquals(2, getHeaderDAO().readAllHeaders().size());
        List<Header> globalHeaders = getHeaderDAO().readGlobalHeaders();
        List<Header> headers = getHeaderDAO().readHeadersForNetworkTask(task.getId());
        assertEquals(1, globalHeaders.size());
        assertEquals(1, headers.size());
        assertEquals("User-Agent", globalHeaders.get(0).getName());
        assertEquals("User-Agent", headers.get(0).getName());
        activityScenario.close();
    }

    @Test
    public void testCommunityValidationExportNotEncrypted() throws Exception {
        addDefaultHeader();
        resetGlobalHeaderHandler();
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("SNMP")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_snmp_community)).perform(replaceText("testcommunity"));
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        openActionBarOverflowOrOptionsMenu(TestRegistry.getContext());
        onView(withText("System")).perform(click());
        onView(withId(R.id.cardview_activity_system_config_export)).perform(scrollTo());
        onView(withId(R.id.cardview_activity_system_config_export)).perform(click());
        onView(withId(R.id.checkbox_dialog_export_encrypt_encrypt)).perform(click());
        onView(withId(R.id.textview_dialog_credential_info_title)).check(matches(withText("Credentials not exported")));
        onView(withId(R.id.textview_dialog_credential_info_message)).check(matches(withText(startsWith("The configuration"))));
        onView(allOf(withText("Network task 1"), withGridLayoutPosition(1, 0))).check(matches(isDisplayed()));
        onView(allOf(withText("SNMP community"), withGridLayoutPosition(1, 1))).check(matches(isDisplayed()));
        onView(withId(R.id.imageview_dialog_credential_info_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_export_encrypt_ok)).perform(click());
        onView(withId(R.id.edittext_dialog_file_choose_folder)).check(matches(withText("config")));
        onView(withId(R.id.edittext_dialog_file_choose_file)).check(matches(withText("keepitup_config.json")));
        onView(withId(R.id.imageview_dialog_file_choose_ok)).perform(clickAfterWindowSettled());
        onView(isRoot()).perform(waitFor(500));
        waitUntilAllDialogsClosed(activityScenario);
        File folder = getFileManager().getExternalDirectory("config", 0);
        assertTrue(getFileManager().doesFileExist(folder, "keepitup_config.json"));
        getNetworkTaskDAO().deleteAllNetworkTasks();
        getLogDAO().deleteAllLogs();
        getAccessTypeDataDAO().deleteAllAccessTypeData();
        getIntervalDAO().deleteAllIntervals();
        getHeaderDAO().deleteAllHeaders();
        resetGlobalHeaderHandler();
        getPreferenceManager().removeAllPreferences();
        getNoBackupPreferenceManager().removeAllPreferences();
        FileInputStream inputStream = new FileInputStream(new File(folder, "keepitup_config.json"));
        String jsonData = StreamUtil.inputStreamToString(inputStream, StandardCharsets.UTF_8);
        inputStream.close();
        JSONSystemSetup systemSetup = new JSONSystemSetup(TestRegistry.getContext());
        SystemSetupResult result = systemSetup.importData(jsonData);
        assertTrue(result.success());
        List<NetworkTask> tasks = getNetworkTaskDAO().readAllNetworkTasks();
        NetworkTask task = tasks.get(0);
        AccessTypeData data = getAccessTypeDataDAO().readAccessTypeDataForNetworkTask(task.getId());
        assertTrue(data.isSnmpCommunityValid());
        assertEquals(SNMPVersion.V2C, data.getSnmpVersion());
        assertNull(data.getSnmpCommunity());
        activityScenario.close();
    }

    @Test
    public void testAuthorizationHeaderBasicAuthValidationExportNotEncryptedNotDownload() throws Exception {
        addDefaultHeader();
        resetGlobalHeaderHandler();
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("Download")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("https://www.test.com"));
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_headers_add)).perform(click());
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_basic_auth_username)).perform(replaceText("abc"));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).perform(replaceText("123"));
        onView(withId(R.id.imageview_dialog_basic_auth_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_confirm_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_headers_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withText("Connect")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("www.test.com"));
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        openActionBarOverflowOrOptionsMenu(TestRegistry.getContext());
        onView(withText("System")).perform(click());
        onView(withId(R.id.cardview_activity_system_config_export)).perform(scrollTo());
        onView(withId(R.id.cardview_activity_system_config_export)).perform(click());
        onView(withId(R.id.checkbox_dialog_export_encrypt_encrypt)).perform(click());
        onView(withId(R.id.imageview_dialog_export_encrypt_ok)).perform(click());
        onView(withId(R.id.edittext_dialog_file_choose_folder)).check(matches(withText("config")));
        onView(withId(R.id.edittext_dialog_file_choose_file)).check(matches(withText("keepitup_config.json")));
        onView(withId(R.id.imageview_dialog_file_choose_ok)).perform(clickAfterWindowSettled());
        onView(isRoot()).perform(waitFor(500));
        waitUntilAllDialogsClosed(activityScenario);
        File folder = getFileManager().getExternalDirectory("config", 0);
        assertTrue(getFileManager().doesFileExist(folder, "keepitup_config.json"));
        getNetworkTaskDAO().deleteAllNetworkTasks();
        getLogDAO().deleteAllLogs();
        getAccessTypeDataDAO().deleteAllAccessTypeData();
        getIntervalDAO().deleteAllIntervals();
        getHeaderDAO().deleteAllHeaders();
        resetGlobalHeaderHandler();
        getPreferenceManager().removeAllPreferences();
        getNoBackupPreferenceManager().removeAllPreferences();
        FileInputStream inputStream = new FileInputStream(new File(folder, "keepitup_config.json"));
        String jsonData = StreamUtil.inputStreamToString(inputStream, StandardCharsets.UTF_8);
        inputStream.close();
        JSONSystemSetup systemSetup = new JSONSystemSetup(TestRegistry.getContext());
        SystemSetupResult result = systemSetup.importData(jsonData);
        assertTrue(result.success());
        List<NetworkTask> tasks = getNetworkTaskDAO().readAllNetworkTasks();
        NetworkTask task = tasks.get(0);
        assertEquals(2, getHeaderDAO().readAllHeaders().size());
        List<Header> headers = getHeaderDAO().readHeadersForNetworkTask(task.getId());
        assertEquals(1, headers.size());
        assertEquals("User-Agent", headers.get(0).getName());
        activityScenario.close();
    }

    @Test
    public void testCommunityValidationExportNotEncryptedNotSNMP() throws Exception {
        addDefaultHeader();
        resetGlobalHeaderHandler();
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("SNMP")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_snmp_community)).perform(replaceText("testcommunity"));
        onView(withText("Connect")).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        openActionBarOverflowOrOptionsMenu(TestRegistry.getContext());
        onView(withText("System")).perform(click());
        onView(withId(R.id.cardview_activity_system_config_export)).perform(scrollTo());
        onView(withId(R.id.cardview_activity_system_config_export)).perform(click());
        onView(withId(R.id.checkbox_dialog_export_encrypt_encrypt)).perform(click());
        onView(withId(R.id.imageview_dialog_export_encrypt_ok)).perform(click());
        onView(withId(R.id.edittext_dialog_file_choose_folder)).check(matches(withText("config")));
        onView(withId(R.id.edittext_dialog_file_choose_file)).check(matches(withText("keepitup_config.json")));
        onView(withId(R.id.imageview_dialog_file_choose_ok)).perform(clickAfterWindowSettled());
        onView(isRoot()).perform(waitFor(500));
        waitUntilAllDialogsClosed(activityScenario);
        File folder = getFileManager().getExternalDirectory("config", 0);
        assertTrue(getFileManager().doesFileExist(folder, "keepitup_config.json"));
        getNetworkTaskDAO().deleteAllNetworkTasks();
        getLogDAO().deleteAllLogs();
        getAccessTypeDataDAO().deleteAllAccessTypeData();
        getIntervalDAO().deleteAllIntervals();
        getHeaderDAO().deleteAllHeaders();
        resetGlobalHeaderHandler();
        getPreferenceManager().removeAllPreferences();
        getNoBackupPreferenceManager().removeAllPreferences();
        FileInputStream inputStream = new FileInputStream(new File(folder, "keepitup_config.json"));
        String jsonData = StreamUtil.inputStreamToString(inputStream, StandardCharsets.UTF_8);
        inputStream.close();
        JSONSystemSetup systemSetup = new JSONSystemSetup(TestRegistry.getContext());
        SystemSetupResult result = systemSetup.importData(jsonData);
        assertTrue(result.success());
        List<NetworkTask> tasks = getNetworkTaskDAO().readAllNetworkTasks();
        NetworkTask task = tasks.get(0);
        AccessTypeData data = getAccessTypeDataDAO().readAccessTypeDataForNetworkTask(task.getId());
        assertTrue(data.isSnmpCommunityValid());
        assertEquals(SNMPVersion.V2C, data.getSnmpVersion());
        assertNull(data.getSnmpCommunity());
        activityScenario.close();
    }

    @Test
    public void testSNMPAuthenticationValidationExportNotEncrypted() throws Exception {
        addDefaultHeader();
        resetGlobalHeaderHandler();
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("SNMP")).perform(clickAfterWindowSettled());
        onView(withId(R.id.radiobutton_dialog_network_task_edit_snmp_version_v3)).perform(click());
        onView(withId(R.id.linearlayout_dialog_network_task_edit_snmp_auth)).perform(performClickIgnoringVisibility());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.edittext_dialog_snmp_auth_snmp_user_name)).perform(replaceText("testuser"));
        onView(withId(R.id.edittext_dialog_snmp_auth_snmp_auth_passphrase)).perform(replaceText("authpass"));
        onView(withId(R.id.imageview_dialog_snmp_auth_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        openActionBarOverflowOrOptionsMenu(TestRegistry.getContext());
        onView(withText("System")).perform(click());
        onView(withId(R.id.cardview_activity_system_config_export)).perform(scrollTo());
        onView(withId(R.id.cardview_activity_system_config_export)).perform(click());
        onView(withId(R.id.checkbox_dialog_export_encrypt_encrypt)).perform(click());
        onView(withId(R.id.textview_dialog_credential_info_title)).check(matches(withText("Credentials not exported")));
        onView(withId(R.id.textview_dialog_credential_info_message)).check(matches(withText(startsWith("The configuration"))));
        onView(allOf(withText("Network task 1"), withGridLayoutPosition(1, 0))).check(matches(isDisplayed()));
        onView(allOf(withText("SNMP authentication"), withGridLayoutPosition(1, 1))).check(matches(isDisplayed()));
        onView(withId(R.id.imageview_dialog_credential_info_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_export_encrypt_ok)).perform(click());
        onView(withId(R.id.edittext_dialog_file_choose_folder)).check(matches(withText("config")));
        onView(withId(R.id.edittext_dialog_file_choose_file)).check(matches(withText("keepitup_config.json")));
        onView(withId(R.id.imageview_dialog_file_choose_ok)).perform(clickAfterWindowSettled());
        onView(isRoot()).perform(waitFor(500));
        waitUntilAllDialogsClosed(activityScenario);
        File folder = getFileManager().getExternalDirectory("config", 0);
        assertTrue(getFileManager().doesFileExist(folder, "keepitup_config.json"));
        getNetworkTaskDAO().deleteAllNetworkTasks();
        getLogDAO().deleteAllLogs();
        getAccessTypeDataDAO().deleteAllAccessTypeData();
        getIntervalDAO().deleteAllIntervals();
        getHeaderDAO().deleteAllHeaders();
        resetGlobalHeaderHandler();
        getPreferenceManager().removeAllPreferences();
        getNoBackupPreferenceManager().removeAllPreferences();
        FileInputStream inputStream = new FileInputStream(new File(folder, "keepitup_config.json"));
        String jsonData = StreamUtil.inputStreamToString(inputStream, StandardCharsets.UTF_8);
        inputStream.close();
        JSONSystemSetup systemSetup = new JSONSystemSetup(TestRegistry.getContext());
        SystemSetupResult result = systemSetup.importData(jsonData);
        assertTrue(result.success());
        List<NetworkTask> tasks = getNetworkTaskDAO().readAllNetworkTasks();
        NetworkTask task = tasks.get(0);
        AccessTypeData data = getAccessTypeDataDAO().readAccessTypeDataForNetworkTask(task.getId());
        assertTrue(data.isSnmpAuthPassphraseValid());
        assertEquals(SNMPVersion.V3, data.getSnmpVersion());
        assertNull(data.getSnmpAuthPassphrase());
        activityScenario.close();
    }

    @Test
    public void testSNMPAuthenticationValidationExportNotEncryptedNotV3() throws Exception {
        addDefaultHeader();
        resetGlobalHeaderHandler();
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("SNMP")).perform(clickAfterWindowSettled());
        onView(withId(R.id.radiobutton_dialog_network_task_edit_snmp_version_v3)).perform(click());
        onView(withId(R.id.linearlayout_dialog_network_task_edit_snmp_auth)).perform(performClickIgnoringVisibility());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.edittext_dialog_snmp_auth_snmp_user_name)).perform(replaceText("testuser"));
        onView(withId(R.id.edittext_dialog_snmp_auth_snmp_auth_passphrase)).perform(replaceText("authpass"));
        onView(withId(R.id.imageview_dialog_snmp_auth_ok)).perform(click());
        onView(withId(R.id.radiobutton_dialog_network_task_edit_snmp_version_v2c)).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        openActionBarOverflowOrOptionsMenu(TestRegistry.getContext());
        onView(withText("System")).perform(click());
        onView(withId(R.id.cardview_activity_system_config_export)).perform(scrollTo());
        onView(withId(R.id.cardview_activity_system_config_export)).perform(click());
        onView(withId(R.id.checkbox_dialog_export_encrypt_encrypt)).perform(click());
        onView(withId(R.id.textview_dialog_credential_info_title)).check(matches(withText("Credentials not exported")));
        onView(allOf(withText("Network task 1"), withGridLayoutPosition(1, 0))).check(matches(isDisplayed()));
        onView(allOf(withText("SNMP community"), withGridLayoutPosition(1, 1))).check(matches(isDisplayed()));
        onView(withText("SNMP authentication")).check(doesNotExist());
        onView(withId(R.id.imageview_dialog_credential_info_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_export_encrypt_ok)).perform(click());
        onView(withId(R.id.edittext_dialog_file_choose_folder)).check(matches(withText("config")));
        onView(withId(R.id.edittext_dialog_file_choose_file)).check(matches(withText("keepitup_config.json")));
        onView(withId(R.id.imageview_dialog_file_choose_ok)).perform(clickAfterWindowSettled());
        onView(isRoot()).perform(waitFor(500));
        waitUntilAllDialogsClosed(activityScenario);
        File folder = getFileManager().getExternalDirectory("config", 0);
        assertTrue(getFileManager().doesFileExist(folder, "keepitup_config.json"));
        getNetworkTaskDAO().deleteAllNetworkTasks();
        getLogDAO().deleteAllLogs();
        getAccessTypeDataDAO().deleteAllAccessTypeData();
        getIntervalDAO().deleteAllIntervals();
        getHeaderDAO().deleteAllHeaders();
        resetGlobalHeaderHandler();
        getPreferenceManager().removeAllPreferences();
        getNoBackupPreferenceManager().removeAllPreferences();
        FileInputStream inputStream = new FileInputStream(new File(folder, "keepitup_config.json"));
        String jsonData = StreamUtil.inputStreamToString(inputStream, StandardCharsets.UTF_8);
        inputStream.close();
        JSONSystemSetup systemSetup = new JSONSystemSetup(TestRegistry.getContext());
        SystemSetupResult result = systemSetup.importData(jsonData);
        assertTrue(result.success());
        List<NetworkTask> tasks = getNetworkTaskDAO().readAllNetworkTasks();
        NetworkTask task = tasks.get(0);
        AccessTypeData data = getAccessTypeDataDAO().readAccessTypeDataForNetworkTask(task.getId());
        assertEquals(SNMPVersion.V2C, data.getSnmpVersion());
        assertTrue(data.isSnmpAuthPassphraseValid());
        activityScenario.close();
    }

    @Test
    public void testSNMPAuthenticationValidationExportNotEncryptedAuthAlgorithmNone() throws Exception {
        addDefaultHeader();
        resetGlobalHeaderHandler();
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("SNMP")).perform(clickAfterWindowSettled());
        onView(withId(R.id.radiobutton_dialog_network_task_edit_snmp_version_v3)).perform(click());
        onView(withId(R.id.linearlayout_dialog_network_task_edit_snmp_auth)).perform(performClickIgnoringVisibility());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.edittext_dialog_snmp_auth_snmp_user_name)).perform(replaceText("testuser"));
        onView(withId(R.id.spinner_dialog_snmp_auth_snmp_auth_algorithm)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("None"))).inRoot(isPlatformPopup()).perform(click());
        onView(withId(R.id.imageview_dialog_snmp_auth_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        openActionBarOverflowOrOptionsMenu(TestRegistry.getContext());
        onView(withText("System")).perform(click());
        onView(withId(R.id.cardview_activity_system_config_export)).perform(scrollTo());
        onView(withId(R.id.cardview_activity_system_config_export)).perform(click());
        onView(withId(R.id.checkbox_dialog_export_encrypt_encrypt)).perform(click());
        onView(withText("Credentials not exported")).check(doesNotExist());
        onView(withId(R.id.imageview_dialog_export_encrypt_ok)).perform(click());
        onView(withId(R.id.edittext_dialog_file_choose_folder)).check(matches(withText("config")));
        onView(withId(R.id.edittext_dialog_file_choose_file)).check(matches(withText("keepitup_config.json")));
        onView(withId(R.id.imageview_dialog_file_choose_ok)).perform(clickAfterWindowSettled());
        onView(isRoot()).perform(waitFor(500));
        waitUntilAllDialogsClosed(activityScenario);
        File folder = getFileManager().getExternalDirectory("config", 0);
        assertTrue(getFileManager().doesFileExist(folder, "keepitup_config.json"));
        getNetworkTaskDAO().deleteAllNetworkTasks();
        getLogDAO().deleteAllLogs();
        getAccessTypeDataDAO().deleteAllAccessTypeData();
        getIntervalDAO().deleteAllIntervals();
        getHeaderDAO().deleteAllHeaders();
        resetGlobalHeaderHandler();
        getPreferenceManager().removeAllPreferences();
        getNoBackupPreferenceManager().removeAllPreferences();
        FileInputStream inputStream = new FileInputStream(new File(folder, "keepitup_config.json"));
        String jsonData = StreamUtil.inputStreamToString(inputStream, StandardCharsets.UTF_8);
        inputStream.close();
        JSONSystemSetup systemSetup = new JSONSystemSetup(TestRegistry.getContext());
        SystemSetupResult result = systemSetup.importData(jsonData);
        assertTrue(result.success());
        List<NetworkTask> tasks = getNetworkTaskDAO().readAllNetworkTasks();
        NetworkTask task = tasks.get(0);
        AccessTypeData data = getAccessTypeDataDAO().readAccessTypeDataForNetworkTask(task.getId());
        assertEquals(SNMPVersion.V3, data.getSnmpVersion());
        assertEquals(SNMPAuthAlgorithm.NONE, data.getSnmpAuthAlgorithm());
        assertEquals("testuser", data.getSnmpUserName());
        activityScenario.close();
    }

    @Test
    public void testAuthorizationHeaderBasicAuthValidationExportNotEncryptedDefaultHeaders() throws Exception {
        addDefaultHeader();
        resetGlobalHeaderHandler();
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("Download")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("https://www.test.com"));
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_headers_add)).perform(click());
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_basic_auth_username)).perform(replaceText("abc"));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).perform(replaceText("123"));
        onView(withId(R.id.imageview_dialog_basic_auth_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_confirm_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_headers_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        openActionBarOverflowOrOptionsMenu(TestRegistry.getContext());
        onView(withText("System")).perform(click());
        onView(withId(R.id.cardview_activity_system_config_export)).perform(scrollTo());
        onView(withId(R.id.cardview_activity_system_config_export)).perform(click());
        onView(withId(R.id.checkbox_dialog_export_encrypt_encrypt)).perform(click());
        onView(withId(R.id.imageview_dialog_export_encrypt_ok)).perform(click());
        onView(withId(R.id.edittext_dialog_file_choose_folder)).check(matches(withText("config")));
        onView(withId(R.id.edittext_dialog_file_choose_file)).check(matches(withText("keepitup_config.json")));
        onView(withId(R.id.imageview_dialog_file_choose_ok)).perform(clickAfterWindowSettled());
        onView(isRoot()).perform(waitFor(500));
        waitUntilAllDialogsClosed(activityScenario);
        File folder = getFileManager().getExternalDirectory("config", 0);
        assertTrue(getFileManager().doesFileExist(folder, "keepitup_config.json"));
        getNetworkTaskDAO().deleteAllNetworkTasks();
        getLogDAO().deleteAllLogs();
        getAccessTypeDataDAO().deleteAllAccessTypeData();
        getIntervalDAO().deleteAllIntervals();
        getHeaderDAO().deleteAllHeaders();
        resetGlobalHeaderHandler();
        getPreferenceManager().removeAllPreferences();
        getNoBackupPreferenceManager().removeAllPreferences();
        FileInputStream inputStream = new FileInputStream(new File(folder, "keepitup_config.json"));
        String jsonData = StreamUtil.inputStreamToString(inputStream, StandardCharsets.UTF_8);
        inputStream.close();
        JSONSystemSetup systemSetup = new JSONSystemSetup(TestRegistry.getContext());
        SystemSetupResult result = systemSetup.importData(jsonData);
        assertTrue(result.success());
        List<NetworkTask> tasks = getNetworkTaskDAO().readAllNetworkTasks();
        NetworkTask task = tasks.get(0);
        assertEquals(2, getHeaderDAO().readAllHeaders().size());
        List<Header> headers = getHeaderDAO().readHeadersForNetworkTask(task.getId());
        assertEquals(1, headers.size());
        assertEquals("User-Agent", headers.get(0).getName());
        activityScenario.close();
    }

    @Test
    public void testResolveRules() {
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("Download")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("https://www.test.com"));
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_resolve_rules), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Resolve rules: 0 defined")));
        onView(isRoot()).perform(waitFor(500));
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.textview_dialog_network_task_edit_resolve_rules_value)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_resolves_add)).perform(click());
        onView(withId(R.id.edittext_dialog_resolve_edit_match_host)).perform(replaceText("match.host.com"));
        onView(withId(R.id.edittext_dialog_resolve_edit_match_port)).perform(replaceText("9090"));
        onView(withId(R.id.edittext_dialog_resolve_edit_connect_to_host)).perform(replaceText("connect.host.com"));
        onView(withId(R.id.edittext_dialog_resolve_edit_connect_to_port)).perform(replaceText("443"));
        onView(withId(R.id.imageview_dialog_resolve_edit_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_resolves_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_resolve_rules), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Resolve rules: 1 defined")));
        onView(isRoot()).perform(waitFor(500));
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.textview_dialog_network_task_edit_resolve_rules_value)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_resolves_add)).perform(click());
        onView(withId(R.id.edittext_dialog_resolve_edit_match_host)).perform(replaceText("match2.host.com"));
        onView(withId(R.id.edittext_dialog_resolve_edit_match_port)).perform(replaceText("8080"));
        onView(withId(R.id.edittext_dialog_resolve_edit_connect_to_host)).perform(replaceText("connect2.host.com"));
        onView(withId(R.id.edittext_dialog_resolve_edit_connect_to_port)).perform(replaceText("8443"));
        onView(withId(R.id.imageview_dialog_resolve_edit_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_resolves_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_resolve_rules), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Resolve rules: 2 defined")));
        activityScenario.close();
    }

    @Test
    public void testExistingResolvesChangedAddEditDelete() {
        NetworkTask task = getNetworkTask1();
        task.setAccessType(AccessType.DOWNLOAD);
        task.setAddress("https://www.test.com");
        task = getNetworkTaskDAO().insertNetworkTask(task);
        AccessTypeData data = getAccessTypeDataWithNetworkTaskId(task.getId());
        getAccessTypeDataDAO().insertAccessTypeData(data);
        getResolveDAO().insertResolve(getResolve(task.getId(), 0, "match1.host.com", 9090, "connect1.host.com", 443));
        getResolveDAO().insertResolve(getResolve(task.getId(), 1, "match2.host.com", 7070, "connect2.host.com", 8443));
        getResolveDAO().insertResolve(getResolve(task.getId(), 2, "match3.host.com", 5050, "connect3.host.com", 6060));
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.textview_dialog_network_task_edit_resolve_rules_value)).check(matches(withText("Click here (3 rules)")));
        onView(withId(R.id.textview_dialog_network_task_edit_resolve_rules_value)).perform(clickAfterWindowSettled());
        onView(isRoot()).perform(waitFor(500));
        onView(allOf(withId(R.id.cardview_list_item_resolve), withChildDescendantAtPosition(withId(R.id.listview_dialog_resolves_resolves), 0))).perform(click());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.edittext_dialog_resolve_edit_match_host)).perform(replaceText("m1edited.host.com"));
        onView(withId(R.id.edittext_dialog_resolve_edit_match_port)).perform(replaceText("1111"));
        onView(withId(R.id.edittext_dialog_resolve_edit_connect_to_host)).perform(replaceText("c1edited.host.com"));
        onView(withId(R.id.edittext_dialog_resolve_edit_connect_to_port)).perform(replaceText("2222"));
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.imageview_dialog_resolve_edit_ok)).perform(click());
        onView(allOf(withId(R.id.imageview_list_item_resolve_delete), withChildDescendantAtPosition(withId(R.id.listview_dialog_resolves_resolves), 1))).perform(click());
        onView(withId(R.id.textview_dialog_confirm_message)).check(matches(withText("Really delete?")));
        onView(withId(R.id.imageview_dialog_confirm_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_resolves_add)).perform(click());
        onView(withId(R.id.edittext_dialog_resolve_edit_match_host)).perform(replaceText("match.new.com"));
        onView(withId(R.id.edittext_dialog_resolve_edit_match_port)).perform(replaceText("3333"));
        onView(withId(R.id.edittext_dialog_resolve_edit_connect_to_host)).perform(replaceText("connect.new.com"));
        onView(withId(R.id.edittext_dialog_resolve_edit_connect_to_port)).perform(replaceText("4444"));
        onView(withId(R.id.imageview_dialog_resolve_edit_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_resolves_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_resolve_rules), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Resolve rules: 3 defined")));
        onView(allOf(withId(R.id.textview_list_item_network_task_resolve_rules), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withTextColor(R.color.textColor)));
        List<Resolve> resolves = getResolveDAO().readAllResolvesForNetworkTask(task.getId());
        assertEquals(3, resolves.size());
        assertEquals(0, resolves.get(0).getIndex());
        assertEquals("m1edited.host.com", resolves.get(0).getSourceAddress());
        assertEquals(1111, resolves.get(0).getSourcePort());
        assertEquals("c1edited.host.com", resolves.get(0).getTargetAddress());
        assertEquals(2222, resolves.get(0).getTargetPort());
        assertEquals(1, resolves.get(1).getIndex());
        assertEquals("match3.host.com", resolves.get(1).getSourceAddress());
        assertEquals(5050, resolves.get(1).getSourcePort());
        assertEquals("connect3.host.com", resolves.get(1).getTargetAddress());
        assertEquals(6060, resolves.get(1).getTargetPort());
        assertEquals(2, resolves.get(2).getIndex());
        assertEquals("match.new.com", resolves.get(2).getSourceAddress());
        assertEquals(3333, resolves.get(2).getSourcePort());
        assertEquals("connect.new.com", resolves.get(2).getTargetAddress());
        assertEquals(4444, resolves.get(2).getTargetPort());
        activityScenario.close();
    }

    @Test
    public void testExistingResolvesNotChanged() {
        NetworkTask task = getNetworkTask1();
        task.setAccessType(AccessType.DOWNLOAD);
        task.setAddress("https://www.test.com");
        task = getNetworkTaskDAO().insertNetworkTask(task);
        AccessTypeData data = getAccessTypeDataWithNetworkTaskId(task.getId());
        getAccessTypeDataDAO().insertAccessTypeData(data);
        Resolve resolve1 = getResolveDAO().insertResolve(getResolve(task.getId(), 0, "match1.host.com", 9090, "connect1.host.com", 443));
        Resolve resolve2 = getResolveDAO().insertResolve(getResolve(task.getId(), 1, "match2.host.com", 7070, "connect2.host.com", 8443));
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.textview_dialog_network_task_edit_resolve_rules_value)).check(matches(withText("Click here (2 rules)")));
        onView(withId(R.id.edittext_dialog_network_task_edit_interval)).perform(replaceText("30"));
        onView(withId(R.id.textview_dialog_network_task_edit_resolve_rules_value)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_resolves_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_resolve_rules), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Resolve rules: 2 defined")));
        onView(allOf(withId(R.id.textview_list_item_network_task_resolve_rules), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withTextColor(R.color.textColor)));
        List<Resolve> resolves = getResolveDAO().readAllResolvesForNetworkTask(task.getId());
        assertEquals(2, resolves.size());
        assertTrue(resolve1.isEqual(resolves.get(0)));
        assertTrue(resolve2.isEqual(resolves.get(1)));
        activityScenario.close();
    }

    @Test
    public void testChangeDefaultResolve() {
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        openActionBarOverflowOrOptionsMenu(TestRegistry.getContext());
        onView(withText("Defaults")).perform(click());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.cardview_activity_defaults_resolve_rules)).perform(scrollTo());
        onView(withId(R.id.cardview_activity_defaults_resolve_rules)).perform(click());
        onView(withId(R.id.edittext_dialog_resolve_edit_match_host)).perform(replaceText("match.host"));
        onView(withId(R.id.edittext_dialog_resolve_edit_match_port)).perform(replaceText("12"));
        onView(withId(R.id.edittext_dialog_resolve_edit_connect_to_host)).perform(replaceText("resolve.host"));
        onView(withId(R.id.edittext_dialog_resolve_edit_connect_to_port)).perform(replaceText("25"));
        onView(withId(R.id.imageview_dialog_resolve_edit_ok)).perform(click());
        onView(isRoot()).perform(ViewActions.pressBack());
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("Download")).perform(clickAfterWindowSettled());
        onView(withId(R.id.textview_dialog_network_task_edit_resolve_rules_value)).check(matches(withText("Click here (0 rules)")));
        onView(withId(R.id.textview_dialog_network_task_edit_resolve_rules_value)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_resolves_add)).perform(click());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.edittext_dialog_resolve_edit_match_host)).check(matches(withText("match.host")));
        onView(withId(R.id.edittext_dialog_resolve_edit_match_port)).check(matches(withText("12")));
        onView(withId(R.id.edittext_dialog_resolve_edit_connect_to_host)).check(matches(withText("resolve.host")));
        onView(withId(R.id.edittext_dialog_resolve_edit_connect_to_port)).check(matches(withText("25")));
        onView(withId(R.id.imageview_dialog_resolve_edit_ok)).perform(click());
        onView(allOf(withId(R.id.textview_list_item_resolve_match), withChildDescendantAtPosition(withId(R.id.listview_dialog_resolves_resolves), 0))).check(matches(withText("Match: match.host:12")));
        onView(allOf(withId(R.id.textview_list_item_resolve_connect_to), withChildDescendantAtPosition(withId(R.id.listview_dialog_resolves_resolves), 0))).check(matches(withText("Connect-to: resolve.host:25")));
        onView(withId(R.id.imageview_dialog_resolves_ok)).perform(click());
        onView(withId(R.id.textview_dialog_network_task_edit_resolve_rules_value)).check(matches(withText("Click here (1 rule)")));
        onView(withId(R.id.imageview_dialog_network_task_edit_cancel)).perform(clickAfterWindowSettled());
        activityScenario.close();
    }

    @Test
    public void testCopyNetworkTaskHeadersAndResolves() {
        addDefaultHeader();
        resetGlobalHeaderHandler();
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("Download")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("https://www.test.com"));
        onView(withId(R.id.textview_dialog_network_task_edit_resolve_rules_value)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_resolves_add)).perform(click());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.edittext_dialog_resolve_edit_match_host)).perform(replaceText("match.host"));
        onView(withId(R.id.edittext_dialog_resolve_edit_match_port)).perform(replaceText("12"));
        onView(withId(R.id.edittext_dialog_resolve_edit_connect_to_host)).perform(replaceText("resolve.host"));
        onView(withId(R.id.edittext_dialog_resolve_edit_connect_to_port)).perform(replaceText("25"));
        onView(withId(R.id.imageview_dialog_resolve_edit_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_resolves_ok)).perform(click());
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_headers_add)).perform(click());
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_basic_auth_username)).perform(replaceText("abc"));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).perform(replaceText("123"));
        onView(withId(R.id.imageview_dialog_basic_auth_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_confirm_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_headers_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.imageview_list_item_network_task_copy), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.textview_dialog_network_task_edit_resolve_rules_value)).check(matches(withText("Click here (1 rule)")));
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).check(matches(withText("Click here (2 headers)")));
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).perform(click());
        onView(withId(R.id.textview_dialog_network_task_edit_resolve_rules_value)).check(matches(withText("Click here (1 rule)")));
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).check(matches(withText("Click here (2 headers)")));
        onView(withId(R.id.imageview_dialog_network_task_edit_cancel)).perform(clickAfterWindowSettled());
        NetworkTask task2 = getNetworkTaskDAO().readAllNetworkTasks().get(1);
        List<Resolve> resolves = getResolveDAO().readAllResolvesForNetworkTask(task2.getId());
        assertEquals(1, resolves.size());
        assertEquals(0, resolves.get(0).getIndex());
        assertEquals("match.host", resolves.get(0).getSourceAddress());
        assertEquals(12, resolves.get(0).getSourcePort());
        assertEquals("resolve.host", resolves.get(0).getTargetAddress());
        assertEquals(25, resolves.get(0).getTargetPort());
        List<Header> headers = getHeaderDAO().readHeadersForNetworkTask(task2.getId());
        assertEquals(2, headers.size());
        assertEquals("Authorization", headers.get(0).getName());
        assertEquals("abc:123", headers.get(0).getValue());
        assertEquals(HeaderType.BASICAUTH, headers.get(0).getHeaderType());
        assertTrue(headers.get(0).isValueValid());
        assertEquals("User-Agent", headers.get(1).getName());
        assertEquals("Mozilla/5.0 (Linux; Android) KeepItUp/-", headers.get(1).getValue());
        assertEquals(HeaderType.GENERIC, headers.get(1).getHeaderType());
        assertTrue(headers.get(1).isValueValid());
        activityScenario.close();
    }

    @Test
    public void testCopyNetworkTaskHeadersAndResolvesPreserveInitial() {
        addDefaultHeader();
        resetGlobalHeaderHandler();
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("Download")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("https://www.test.com"));
        onView(withId(R.id.textview_dialog_network_task_edit_resolve_rules_value)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_resolves_add)).perform(click());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.edittext_dialog_resolve_edit_match_host)).perform(replaceText("match.host"));
        onView(withId(R.id.edittext_dialog_resolve_edit_match_port)).perform(replaceText("12"));
        onView(withId(R.id.edittext_dialog_resolve_edit_connect_to_host)).perform(replaceText("resolve.host"));
        onView(withId(R.id.edittext_dialog_resolve_edit_connect_to_port)).perform(replaceText("25"));
        onView(withId(R.id.imageview_dialog_resolve_edit_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_resolves_ok)).perform(click());
        onView(withId(R.id.switch_dialog_network_task_edit_use_default_headers)).perform(clickAfterWindowSettled());
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_headers_add)).perform(click());
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_basic_auth_username)).perform(replaceText("abc"));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).perform(replaceText("123"));
        onView(withId(R.id.imageview_dialog_basic_auth_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_confirm_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_headers_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.imageview_list_item_network_task_copy), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.textview_dialog_network_task_edit_resolve_rules_value)).check(matches(withText("Click here (1 rule)")));
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).check(matches(withText("Click here (2 headers)")));
        onView(withId(R.id.textview_dialog_network_task_edit_resolve_rules_value)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_resolves_add)).perform(click());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.edittext_dialog_resolve_edit_match_host)).perform(replaceText("match2.host"));
        onView(withId(R.id.edittext_dialog_resolve_edit_match_port)).perform(replaceText("1234"));
        onView(withId(R.id.edittext_dialog_resolve_edit_connect_to_host)).perform(replaceText("resolve2.host"));
        onView(withId(R.id.edittext_dialog_resolve_edit_connect_to_port)).perform(replaceText("4321"));
        onView(withId(R.id.imageview_dialog_resolve_edit_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_resolves_ok)).perform(click());
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).perform(clickAfterWindowSettled());
        onView(withId(R.id.imageview_dialog_headers_add)).perform(click());
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("AName"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("AValue"));
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_headers_ok)).perform(click());
        onView(withId(R.id.textview_dialog_network_task_edit_resolve_rules_value)).check(matches(withText("Click here (2 rules)")));
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).check(matches(withText("Click here (3 headers)")));
        onView(withText("Connect")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("www.test.com"));
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).perform(click());
        onView(withText("Download")).perform(clickAfterWindowSettled());
        onView(withId(R.id.textview_dialog_network_task_edit_resolve_rules_value)).check(matches(withText("Click here (1 rule)")));
        onView(withId(R.id.textview_dialog_network_task_edit_headers_value)).check(matches(withText("Click here (2 headers)")));
        onView(withId(R.id.imageview_dialog_network_task_edit_cancel)).perform(clickAfterWindowSettled());
        NetworkTask task2 = getNetworkTaskDAO().readAllNetworkTasks().get(1);
        List<Resolve> resolves = getResolveDAO().readAllResolvesForNetworkTask(task2.getId());
        assertEquals(1, resolves.size());
        assertEquals(0, resolves.get(0).getIndex());
        assertEquals("match.host", resolves.get(0).getSourceAddress());
        assertEquals(12, resolves.get(0).getSourcePort());
        assertEquals("resolve.host", resolves.get(0).getTargetAddress());
        assertEquals(25, resolves.get(0).getTargetPort());
        List<Header> headers = getHeaderDAO().readHeadersForNetworkTask(task2.getId());
        assertEquals(2, headers.size());
        assertEquals("Authorization", headers.get(0).getName());
        assertEquals("abc:123", headers.get(0).getValue());
        assertEquals(HeaderType.BASICAUTH, headers.get(0).getHeaderType());
        assertTrue(headers.get(0).isValueValid());
        assertEquals("User-Agent", headers.get(1).getName());
        assertEquals("Mozilla/5.0 (Linux; Android) KeepItUp/-", headers.get(1).getValue());
        assertEquals(HeaderType.GENERIC, headers.get(1).getHeaderType());
        assertTrue(headers.get(1).isValueValid());
        activityScenario.close();
    }

    @Test
    public void testCopyNetworkTaskSNMPInterfaces() {
        NetworkTask task = getNetworkTask1();
        task = getNetworkTaskDAO().insertNetworkTask(task);
        AccessTypeData data = getAccessTypeDataWithNetworkTaskId(task.getId());
        getAccessTypeDataDAO().insertAccessTypeData(data);
        SNMPItem item1 = new SNMPItem();
        item1.setNetworkTaskId(task.getId());
        item1.setName("eth0");
        item1.setOid("1.3.6.1.2.1.2.2.1.2.1");
        item1.setSnmpItemType(SNMPItemType.INTERFACEDESCR);
        item1.setMonitored(false);
        getSnmpItemDAO().insertSNMPItem(item1);
        SNMPItem item2 = new SNMPItem();
        item2.setNetworkTaskId(task.getId());
        item2.setName("eth1");
        item2.setOid("1.3.6.1.2.1.2.2.1.2.2");
        item2.setSnmpItemType(SNMPItemType.INTERFACEDESCR);
        item2.setMonitored(false);
        getSnmpItemDAO().insertSNMPItem(item2);
        SNMPItem item3 = new SNMPItem();
        item3.setNetworkTaskId(task.getId());
        item3.setName("wlan0");
        item3.setOid("1.3.6.1.2.1.2.2.1.2.3");
        item3.setSnmpItemType(SNMPItemType.INTERFACEDESCR);
        item3.setMonitored(false);
        getSnmpItemDAO().insertSNMPItem(item3);
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.textview_list_item_network_task_snmp_interfaces), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(not(isDisplayed())));
        onView(allOf(withId(R.id.imageview_list_item_network_task_edit), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withText("SNMP")).perform(clickAfterWindowSettled());
        onView(withId(R.id.textview_dialog_network_task_edit_snmp_interfaces_value)).check(matches(withText("Click here (3 interfaces)")));
        onView(withId(R.id.linearlayout_dialog_network_task_edit_snmp_interfaces)).perform(forceClick());
        onView(withId(R.id.listview_dialog_snmp_interfaces_items)).check(matches(withListSize(3)));
        onView(isRoot()).perform(waitFor(500));
        onView(allOf(withId(R.id.checkbox_list_item_snmp_interface_monitored), withChildDescendantAtPosition(withId(R.id.listview_dialog_snmp_interfaces_items), 0))).perform(click());
        onView(withId(R.id.imageview_dialog_snmp_interfaces_ok)).perform(click());
        onView(withId(R.id.textview_dialog_network_task_edit_snmp_interfaces_value)).check(matches(withText("Click here (3 interfaces)")));
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("192.168.1.100"));
        onView(withId(R.id.edittext_dialog_network_task_edit_port)).perform(replaceText("161"));
        onView(withId(R.id.edittext_dialog_network_task_edit_snmp_community)).perform(clickAfterWindowSettled(), typeText("public"), closeSoftKeyboard());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_snmp_interfaces), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Interfaces: 3 configured, 1 monitored")));
        onView(isRoot()).perform(waitFor(500));
        onView(allOf(withId(R.id.imageview_list_item_network_task_copy), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).check(matches(withText("192.168.1.100")));
        onView(withId(R.id.textview_dialog_network_task_edit_snmp_interfaces_value)).check(matches(withText("Click here (3 interfaces)")));
        onView(withId(R.id.linearlayout_dialog_network_task_edit_snmp_interfaces)).perform(forceClick());
        onView(withId(R.id.listview_dialog_snmp_interfaces_items)).check(matches(withListSize(3)));
        onView(isRoot()).perform(waitFor(500));
        onView(allOf(withId(R.id.checkbox_list_item_snmp_interface_monitored), withChildDescendantAtPosition(withId(R.id.listview_dialog_snmp_interfaces_items), 1))).perform(click());
        onView(withId(R.id.imageview_dialog_snmp_interfaces_ok)).perform(click());
        onView(withId(R.id.textview_dialog_network_task_edit_snmp_interfaces_value)).check(matches(withText("Click here (3 interfaces)")));
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(allOf(withId(R.id.textview_list_item_network_task_snmp_interfaces), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).check(matches(withText("Interfaces: 3 configured, 1 monitored")));
        onView(allOf(withId(R.id.textview_list_item_network_task_snmp_interfaces), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 1))).check(matches(withText("Interfaces: 3 configured, 2 monitored")));
        AccessTypeData dbData1 = getAccessTypeDataDAO().readAccessTypeDataForNetworkTask(task.getId());
        assertEquals("public", dbData1.getSnmpCommunity());
        List<SNMPItem> dbItems1 = getSnmpItemDAO().readAllSNMPItemsForNetworkTask(task.getId());
        assertEquals(3, dbItems1.size());
        assertEquals("eth0", dbItems1.get(0).getName());
        assertTrue(dbItems1.get(0).isMonitored());
        assertEquals("eth1", dbItems1.get(1).getName());
        assertFalse(dbItems1.get(1).isMonitored());
        assertEquals("wlan0", dbItems1.get(2).getName());
        assertFalse(dbItems1.get(2).isMonitored());
        List<NetworkTask> allTasks = getNetworkTaskDAO().readAllNetworkTasks();
        assertEquals(2, allTasks.size());
        NetworkTask copyTask = allTasks.get(1);
        AccessTypeData dbData2 = getAccessTypeDataDAO().readAccessTypeDataForNetworkTask(copyTask.getId());
        assertEquals("public", dbData2.getSnmpCommunity());
        List<SNMPItem> dbItems2 = getSnmpItemDAO().readAllSNMPItemsForNetworkTask(copyTask.getId());
        assertEquals(3, dbItems2.size());
        assertEquals("eth0", dbItems2.get(0).getName());
        assertTrue(dbItems2.get(0).isMonitored());
        assertEquals("eth1", dbItems2.get(1).getName());
        assertTrue(dbItems2.get(1).isMonitored());
        assertEquals("wlan0", dbItems2.get(2).getName());
        assertFalse(dbItems2.get(2).isMonitored());
        activityScenario.close();
    }

    @Test
    public void testCopyNetworkTaskSNMPV3() {
        ActivityScenario<?> activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
        injectPermissionManager(activityScenario);
        onView(allOf(withId(R.id.imageview_activity_main_network_task_add), isDisplayed())).perform(click());
        onView(withText("SNMP")).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).perform(replaceText("192.168.1.1"));
        onView(withId(R.id.radiobutton_dialog_network_task_edit_snmp_version_v3)).perform(click());
        onView(withId(R.id.radiobutton_dialog_network_task_edit_snmp_transport_tcp)).perform(clickAfterWindowSettled());
        onView(withId(R.id.linearlayout_dialog_network_task_edit_snmp_auth)).perform(performClickIgnoringVisibility());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.edittext_dialog_snmp_auth_snmp_user_name)).perform(replaceText("testuser"));
        onView(withId(R.id.edittext_dialog_snmp_auth_snmp_auth_passphrase)).perform(replaceText("authpass"));
        onView(withId(R.id.spinner_dialog_snmp_auth_snmp_auth_algorithm)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("SHA-256"))).inRoot(isPlatformPopup()).perform(click());
        onView(withId(R.id.edittext_dialog_snmp_auth_snmp_priv_passphrase)).perform(replaceText("privpass"));
        onView(withId(R.id.spinner_dialog_snmp_auth_snmp_priv_algorithm)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("AES-256"))).inRoot(isPlatformPopup()).perform(click());
        onView(withId(R.id.imageview_dialog_snmp_auth_ok)).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        onView(isRoot()).perform(waitFor(500));
        onView(allOf(withId(R.id.imageview_list_item_network_task_copy), withChildDescendantAtPosition(withId(R.id.listview_activity_main_network_tasks), 0))).perform(click());
        onView(withId(R.id.edittext_dialog_network_task_edit_address)).check(matches(withText("192.168.1.1")));
        onView(withId(R.id.radiobutton_dialog_network_task_edit_snmp_version_v3)).check(matches(isChecked()));
        onView(withId(R.id.radiobutton_dialog_network_task_edit_snmp_transport_tcp)).check(matches(isChecked()));
        onView(withId(R.id.linearlayout_dialog_network_task_edit_snmp_auth)).perform(performClickIgnoringVisibility());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.edittext_dialog_snmp_auth_snmp_user_name)).check(matches(withText("testuser")));
        onView(withId(R.id.edittext_dialog_snmp_auth_snmp_auth_passphrase)).check(matches(withText(StringUtil.getSecretPlaceholder())));
        onView(withId(R.id.spinner_dialog_snmp_auth_snmp_auth_algorithm)).check(matches(withSpinnerText("SHA-256")));
        onView(withId(R.id.edittext_dialog_snmp_auth_snmp_priv_passphrase)).check(matches(withText(StringUtil.getSecretPlaceholder())));
        onView(withId(R.id.spinner_dialog_snmp_auth_snmp_priv_algorithm)).check(matches(withSpinnerText("AES-256")));
        onView(withId(R.id.imageview_dialog_snmp_auth_cancel)).perform(click());
        onView(withId(R.id.imageview_dialog_network_task_edit_ok)).perform(clickAfterWindowSettled());
        List<NetworkTask> tasks = getNetworkTaskDAO().readAllNetworkTasks();
        assertEquals(2, tasks.size());
        NetworkTask task1 = tasks.get(0);
        NetworkTask task2 = tasks.get(1);
        assertEquals(task1.getAddress(), task2.getAddress());
        assertEquals(task1.getPort(), task2.getPort());
        AccessTypeData data1 = getAccessTypeDataDAO().readAccessTypeDataForNetworkTask(task1.getId());
        AccessTypeData data2 = getAccessTypeDataDAO().readAccessTypeDataForNetworkTask(task2.getId());
        assertEquals(SNMPVersion.V3, data1.getSnmpVersion());
        assertEquals(SNMPVersion.V3, data2.getSnmpVersion());
        assertEquals(SNMPTransport.TCP, data1.getSnmpTransport());
        assertEquals(SNMPTransport.TCP, data2.getSnmpTransport());
        assertEquals("testuser", data1.getSnmpUserName());
        assertEquals("testuser", data2.getSnmpUserName());
        assertEquals(SNMPAuthAlgorithm.SHA256, data1.getSnmpAuthAlgorithm());
        assertEquals(SNMPAuthAlgorithm.SHA256, data2.getSnmpAuthAlgorithm());
        assertEquals("authpass", data1.getSnmpAuthPassphrase());
        assertEquals("authpass", data2.getSnmpAuthPassphrase());
        assertTrue(data1.isSnmpAuthPassphraseValid());
        assertTrue(data2.isSnmpAuthPassphraseValid());
        assertEquals(SNMPPrivAlgorithm.AES256, data1.getSnmpPrivAlgorithm());
        assertEquals(SNMPPrivAlgorithm.AES256, data2.getSnmpPrivAlgorithm());
        assertEquals("privpass", data1.getSnmpPrivPassphrase());
        assertEquals("privpass", data2.getSnmpPrivPassphrase());
        assertTrue(data1.isSnmpPrivPassphraseValid());
        assertTrue(data2.isSnmpPrivPassphraseValid());
        activityScenario.close();
    }

    private void startAlarmService(NetworkTask task) {
        if (AlarmService.isRunning()) {
            return;
        }
        Intent startIntent = new Intent(TestRegistry.getContext(), AlarmService.class);
        startIntent.putExtra(TestRegistry.getContext().getResources().getString(R.string.task_alarm_duration_key), 300);
        startIntent.putExtra(AlarmService.getNetworkTaskBundleKey(), task.toBundle());
        startIntent.setPackage(TestRegistry.getContext().getPackageName());
        TestRegistry.getContext().startService(startIntent);
        TestUtil.waitUntil(AlarmService::isRunning, 50);
    }

    private void setTaskExecuted(ActivityScenario<?> activityScenario, int position, Calendar calendar, boolean success, String message) {
        NetworkTask task = getAdapter(activityScenario).getItem(position).getNetworkTask();
        LogEntry logEntry = new LogEntry();
        logEntry.setNetworkTaskId(task.getId());
        logEntry.setSuccess(success);
        logEntry.setTimestamp(calendar.getTime().getTime());
        logEntry.setMessage(message);
        AccessTypeData data = getAdapter(activityScenario).getItem(position).getAccessTypeData();
        List<Resolve> resolves = getAdapter(activityScenario).getItem(position).getResolves();
        List<Header> headers = getAdapter(activityScenario).getItem(position).getHeaders();
        List<SNMPItem> snmpItems = getAdapter(activityScenario).getItem(position).getSnmpItems();
        getAdapter(activityScenario).replaceItem(new NetworkTaskUIWrapper(task, data, resolves, headers, snmpItems, logEntry));
        getActivity(activityScenario).runOnUiThread(() -> getNetworkTaskMainActivity(activityScenario).getAdapter().notifyDataSetChanged());
        InstrumentationRegistry.getInstrumentation().waitForIdleSync();
    }

    private void setTaskFailureCount(ActivityScenario<?> activityScenario, int position, int count) {
        NetworkTaskUIWrapper wrapper = getAdapter(activityScenario).getItem(position);
        NetworkTask task = wrapper.getNetworkTask();
        AccessTypeData data = wrapper.getAccessTypeData();
        List<Resolve> resolves = wrapper.getResolves();
        List<Header> headers = wrapper.getHeaders();
        List<SNMPItem> snmpItems = wrapper.getSnmpItems();
        LogEntry logEntry = wrapper.getLogEntry();
        task.setFailureCount(count);
        getAdapter(activityScenario).replaceItem(new NetworkTaskUIWrapper(task, data, resolves, headers, snmpItems, logEntry));
        getActivity(activityScenario).runOnUiThread(() -> getNetworkTaskMainActivity(activityScenario).getAdapter().notifyDataSetChanged());
        InstrumentationRegistry.getInstrumentation().waitForIdleSync();
    }

    private void setTaskInstances(ActivityScenario<?> activityScenario, int position, int instances) {
        NetworkTaskUIWrapper wrapper = getAdapter(activityScenario).getItem(position);
        NetworkTask task = wrapper.getNetworkTask();
        AccessTypeData data = wrapper.getAccessTypeData();
        List<Resolve> resolves = wrapper.getResolves();
        List<Header> headers = wrapper.getHeaders();
        List<SNMPItem> snmpItems = wrapper.getSnmpItems();
        LogEntry logEntry = wrapper.getLogEntry();
        task.setInstances(instances);
        getAdapter(activityScenario).replaceItem(new NetworkTaskUIWrapper(task, data, resolves, headers, snmpItems, logEntry));
        getActivity(activityScenario).runOnUiThread(() -> getNetworkTaskMainActivity(activityScenario).getAdapter().notifyDataSetChanged());
        InstrumentationRegistry.getInstrumentation().waitForIdleSync();
    }


    private void corruptKey() {
        String main_key_prefs_file = TestRegistry.getContext().getResources().getString(R.string.main_key_prefs_file);
        String mainKeyPrefsKey = TestRegistry.getContext().getResources().getString(R.string.main_key_prefs_key);
        SharedPreferences.Editor mainKeyPreferences = TestRegistry.getContext().getSharedPreferences(main_key_prefs_file, Context.MODE_PRIVATE).edit();
        mainKeyPreferences.putString(mainKeyPrefsKey, StringUtil.byteArrayToBase64(new byte[32]));
        mainKeyPreferences.commit();
    }

    private NetworkTask getNetworkTask1() {
        NetworkTask networkTask = new NetworkTask();
        networkTask.setId(-1);
        networkTask.setIndex(0);
        networkTask.setSchedulerId(-1);
        networkTask.setName("Network task");
        networkTask.setInstances(0);
        networkTask.setAddress("127.0.0.1");
        networkTask.setPort(80);
        networkTask.setAccessType(AccessType.CONNECT);
        networkTask.setInterval(15);
        networkTask.setOnlyWifi(false);
        networkTask.setNotification(true);
        networkTask.setRunning(false);
        networkTask.setLastScheduled(1);
        networkTask.setLastSysUpTime(0);
        networkTask.setFailureCount(1);
        networkTask.setHighPrio(true);
        return networkTask;
    }

    private NetworkTask getNetworkTask2() {
        NetworkTask networkTask = new NetworkTask();
        networkTask.setId(-1);
        networkTask.setIndex(1);
        networkTask.setSchedulerId(-1);
        networkTask.setName("Network task");
        networkTask.setInstances(0);
        networkTask.setAddress("localhost");
        networkTask.setPort(22);
        networkTask.setAccessType(AccessType.PING);
        networkTask.setInterval(40);
        networkTask.setOnlyWifi(true);
        networkTask.setNotification(false);
        networkTask.setRunning(false);
        networkTask.setLastScheduled(1);
        networkTask.setLastSysUpTime(0);
        networkTask.setFailureCount(1);
        networkTask.setHighPrio(false);
        return networkTask;
    }

    private NetworkTask getNetworkTask3() {
        NetworkTask networkTask = new NetworkTask();
        networkTask.setId(-1);
        networkTask.setIndex(2);
        networkTask.setSchedulerId(-1);
        networkTask.setName("");
        networkTask.setInstances(0);
        networkTask.setAddress("https://localhost");
        networkTask.setPort(22);
        networkTask.setAccessType(AccessType.DOWNLOAD);
        networkTask.setInterval(40);
        networkTask.setOnlyWifi(true);
        networkTask.setNotification(false);
        networkTask.setRunning(false);
        networkTask.setLastScheduled(1);
        networkTask.setLastSysUpTime(0);
        networkTask.setFailureCount(1);
        networkTask.setHighPrio(false);
        return networkTask;
    }

    private NetworkTask getNetworkTask4() {
        NetworkTask networkTask = new NetworkTask();
        networkTask.setId(-1);
        networkTask.setIndex(3);
        networkTask.setSchedulerId(-1);
        networkTask.setName("Network task");
        networkTask.setInstances(0);
        networkTask.setAddress("192.168.1.1");
        networkTask.setPort(161);
        networkTask.setAccessType(AccessType.SNMP);
        networkTask.setInterval(15);
        networkTask.setOnlyWifi(false);
        networkTask.setNotification(false);
        networkTask.setRunning(false);
        networkTask.setLastScheduled(1);
        networkTask.setLastSysUpTime(0);
        networkTask.setFailureCount(0);
        networkTask.setHighPrio(false);
        return networkTask;
    }

    private AccessTypeData getAccessTypeDataWithNetworkTaskId(long networkTaskId) {
        AccessTypeData data = new AccessTypeData();
        data.setId(0);
        data.setNetworkTaskId(networkTaskId);
        data.setPingCount(10);
        data.setPingPackageSize(1234);
        data.setConnectCount(3);
        data.setStopOnSuccess(true);
        data.setIgnoreSSLError(true);
        data.setAllowLegacyTLS(true);
        data.setUseDefaultHeaders(true);
        data.setSnmpVersion(SNMPVersion.V2C);
        data.setSnmpCommunity("community");
        data.setSnmpCommunityValid(true);
        data.setSnmpTransport(SNMPTransport.TCP);
        data.setSnmpAuthAlgorithm(SNMPAuthAlgorithm.SHA256);
        data.setSnmpUserName("user");
        data.setSnmpAuthPassphrase("authpass");
        data.setSnmpAuthPassphraseValid(true);
        data.setSnmpPrivAlgorithm(SNMPPrivAlgorithm.AES256);
        data.setSnmpPrivPassphrase("privpass");
        data.setSnmpPrivPassphraseValid(true);
        data.setFailureOnCertificateExpiry(true);
        data.setFailureOnCertificateExpiryDays(14);
        return data;
    }

    private LogEntry getLogEntryWithNetworkTaskId(long networkTaskId) {
        LogEntry logEntry = new LogEntry();
        logEntry.setId(0);
        logEntry.setNetworkTaskId(networkTaskId);
        logEntry.setSuccess(true);
        logEntry.setTimestamp(new GregorianCalendar(1980, Calendar.MARCH, 17).getTime().getTime());
        logEntry.setMessage("TestMessage");
        return logEntry;
    }

    private Header getHeader(int number, long networkTaskId) {
        Header header = new Header();
        header.setNetworkTaskId(networkTaskId);
        header.setHeaderType(HeaderType.GENERIC);
        header.setName("Name" + number);
        header.setValue("Value" + number);
        header.setValueValid(true);
        return header;
    }

    private String getExpectedSAFNoticeMessage(String message) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return message + "\n\nIf the internal storage is not shown in the file picker, select 'Show internal storage' from the picker's menu.";
        }
        return message;
    }

    @SuppressWarnings("TextBlockMigration")
    private String getExpectedSAFNoticeMessageDisabled() {
        return "If you installed Keep it up from F-Droid: the next version will be signed with a new key. F-Droid will not be able to update the app. You will have to uninstall it and install the new version, which deletes all tasks and settings.\n\n" +
                "To keep your configuration:\n" +
                "1. Open System and enable 'Allow arbitrary file location'. Otherwise the export is stored in the app's own folder, which is deleted on uninstall.\n" +
                "2. Tap 'Export configuration' and choose a location outside the app, e.g. the Download folder. Select 'Encrypt file (recommended)' to include passwords and other credentials.\n" +
                "3. After reinstalling, use 'Import configuration' in System.\n\n" +
                "Installations from GitHub are not affected.";
    }

    @SuppressWarnings("TextBlockMigration")
    private String getExpectedSAFNoticeMessageEnabled() {
        return "If you installed Keep it up from F-Droid: the next version will be signed with a new key. F-Droid will not be able to update the app. You will have to uninstall it and install the new version, which deletes all tasks and settings.\n\n" +
                "To keep your configuration:\n" +
                "1. Open System, tap 'Export configuration' and choose a location outside the app, e.g. the Download folder. Select 'Encrypt file (recommended)' to include passwords and other credentials.\n" +
                "2. After reinstalling, use 'Import configuration' in System.\n\n" +
                "Installations from GitHub are not affected.";
    }

    private NetworkTaskAdapter getAdapter(ActivityScenario<?> activityScenario) {
        return (NetworkTaskAdapter) getNetworkTaskMainActivity(activityScenario).getAdapter();
    }

    private NetworkTaskMainActivity getNetworkTaskMainActivity(ActivityScenario<?> activityScenario) {
        return (NetworkTaskMainActivity) super.getActivity(activityScenario);
    }

    private void injectPermissionManager(ActivityScenario<?> activityScenario) {
        ((NetworkTaskMainActivity) getActivity(activityScenario)).injectPermissionManager(permissionManager);
    }

    private void rebindNetworkTasks(ActivityScenario<?> activityScenario) {
        activityScenario.onActivity(activity -> ((NetworkTaskMainActivity) activity).getAdapter().notifyDataSetChanged());
    }

    private void resetGlobalHeaderHandler() {
        HeaderSyncHandler handler = new HeaderSyncHandler(TestRegistry.getContext());
        handler.reset();
    }

    private void addDefaultHeader() {
        DBSetup dbSetup = new DBSetup(TestRegistry.getContext());
        dbSetup.initializeHeaderTable();
    }

    private Resolve getResolve(long networkTaskId, int index, String sourceAddress, int sourcePort, String targetAddress, int targetPort) {
        Resolve resolve = new Resolve(networkTaskId);
        resolve.setIndex(index);
        resolve.setSourceAddress(sourceAddress);
        resolve.setSourcePort(sourcePort);
        resolve.setTargetAddress(targetAddress);
        resolve.setTargetPort(targetPort);
        return resolve;
    }
}

