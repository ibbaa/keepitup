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

package net.ibbaa.keepitup.ui.sync;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.MediumTest;
import androidx.test.platform.app.InstrumentationRegistry;

import net.ibbaa.keepitup.model.AccessType;
import net.ibbaa.keepitup.model.AccessTypeData;
import net.ibbaa.keepitup.model.LogEntry;
import net.ibbaa.keepitup.model.NetworkTask;
import net.ibbaa.keepitup.model.SNMPAuthAlgorithm;
import net.ibbaa.keepitup.model.SNMPItem;
import net.ibbaa.keepitup.model.SNMPItemType;
import net.ibbaa.keepitup.model.SNMPPrivAlgorithm;
import net.ibbaa.keepitup.model.SNMPTransport;
import net.ibbaa.keepitup.model.SNMPVersion;
import net.ibbaa.keepitup.test.mock.TestRegistry;
import net.ibbaa.keepitup.ui.BaseUITest;
import net.ibbaa.keepitup.ui.NetworkTaskMainActivity;
import net.ibbaa.keepitup.ui.adapter.NetworkTaskAdapter;
import net.ibbaa.keepitup.ui.adapter.NetworkTaskUIWrapper;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;

@MediumTest
@SuppressWarnings({"SequencedCollectionMethodCanBeUsed"})
@RunWith(AndroidJUnit4.class)
public class NetworkTaskMainUISyncTaskTest extends BaseUITest {

    private ActivityScenario<?> activityScenario;

    @Before
    public void beforeEachTestMethod() {
        super.beforeEachTestMethod();
        activityScenario = launchRecyclerViewBaseActivity(NetworkTaskMainActivity.class, getBypassSystemSAFBundle());
    }

    @After
    public void afterEachTestMethod() {
        super.afterEachTestMethod();
        activityScenario.close();
    }

    @Test
    public void testMostRecentLogEntryReturned() {
        NetworkTask task = getNetworkTaskDAO().insertNetworkTask(getNetworkTask1());
        AccessTypeData data = getAccessTypeDataDAO().insertAccessTypeData(getAccessTypeData1(task.getId()));
        getLogDAO().insertAndDeleteLog(getLogEntryWithNetworkTaskId(task.getId(), new GregorianCalendar(1980, Calendar.MARCH, 17).getTime().getTime()));
        LogEntry logEntry2 = getLogDAO().insertAndDeleteLog(getLogEntryWithNetworkTaskId(task.getId(), new GregorianCalendar(1980, Calendar.MARCH, 18).getTime().getTime()));
        NetworkTaskMainUISyncTask syncTask = new NetworkTaskMainUISyncTask(getActivity(activityScenario), task, getAdapter(activityScenario));
        NetworkTaskUIWrapper wrapper = syncTask.runInBackground();
        assertTrue(task.isEqual(wrapper.getNetworkTask()));
        assertTrue(data.isEqual(wrapper.getAccessTypeData()));
        assertTrue(logEntry2.isEqual(wrapper.getLogEntry()));
        assertTrue(wrapper.getSnmpItems().isEmpty());
    }

    @Test
    public void testNullLogEntry() {
        NetworkTask task = getNetworkTaskDAO().insertNetworkTask(getNetworkTask1());
        AccessTypeData data = getAccessTypeDataDAO().insertAccessTypeData(getAccessTypeData1(task.getId()));
        NetworkTaskMainUISyncTask syncTask = new NetworkTaskMainUISyncTask(getActivity(activityScenario), task, getAdapter(activityScenario));
        NetworkTaskUIWrapper wrapper = syncTask.runInBackground();
        assertTrue(task.isEqual(wrapper.getNetworkTask()));
        assertTrue(data.isEqual(wrapper.getAccessTypeData()));
        assertNull(wrapper.getLogEntry());
        assertTrue(wrapper.getSnmpItems().isEmpty());
    }

    @Test
    public void testSNMPItemsReturned() {
        NetworkTask task = getNetworkTaskDAO().insertNetworkTask(getNetworkTask1());
        getAccessTypeDataDAO().insertAccessTypeData(getAccessTypeData1(task.getId()));
        SNMPItem snmpItem1 = getSnmpItemDAO().insertSNMPItem(getSNMPItemWithNetworkTaskId(task.getId(), "eth0", "1.3.6.1.2.1.2.2.1.2.1"));
        SNMPItem snmpItem2 = getSnmpItemDAO().insertSNMPItem(getSNMPItemWithNetworkTaskId(task.getId(), "wlan0", "1.3.6.1.2.1.2.2.1.2.2"));
        NetworkTaskMainUISyncTask syncTask = new NetworkTaskMainUISyncTask(getActivity(activityScenario), task, getAdapter(activityScenario));
        NetworkTaskUIWrapper wrapper = syncTask.runInBackground();
        assertTrue(task.isEqual(wrapper.getNetworkTask()));
        assertEquals(2, wrapper.getSnmpItems().size());
        assertTrue(snmpItem1.isEqual(wrapper.getSnmpItems().get(0)));
        assertTrue(snmpItem2.isEqual(wrapper.getSnmpItems().get(1)));
    }

    @Test
    public void testAdapterLogUpdate() {
        NetworkTask task1 = getNetworkTaskDAO().insertNetworkTask(getNetworkTask1());
        NetworkTask task2 = getNetworkTaskDAO().insertNetworkTask(getNetworkTask2());
        NetworkTask task3 = getNetworkTaskDAO().insertNetworkTask(getNetworkTask3());
        AccessTypeData data1 = getAccessTypeDataDAO().insertAccessTypeData(getAccessTypeData1(task1.getId()));
        AccessTypeData data2 = getAccessTypeDataDAO().insertAccessTypeData(getAccessTypeData2(task2.getId()));
        AccessTypeData data3 = getAccessTypeDataDAO().insertAccessTypeData(getAccessTypeData3(task3.getId()));
        LogEntry logEntry = getLogDAO().insertAndDeleteLog(getLogEntryWithNetworkTaskId(task2.getId(), new GregorianCalendar(1980, Calendar.MARCH, 17).getTime().getTime()));
        NetworkTaskUIWrapper wrapper1 = new NetworkTaskUIWrapper(task1, data1, null, null, null, null);
        NetworkTaskUIWrapper wrapper2 = new NetworkTaskUIWrapper(task2, data2, null, null, null, null);
        NetworkTaskUIWrapper wrapper3 = new NetworkTaskUIWrapper(task3, data3, null, null, null, null);
        NetworkTaskAdapter adapter = getAdapter(activityScenario);
        adapter.addItem(wrapper1);
        adapter.addItem(wrapper2);
        adapter.addItem(wrapper3);
        NetworkTaskMainUISyncTask syncTask = new NetworkTaskMainUISyncTask(getActivity(activityScenario), null, getAdapter(activityScenario));
        syncTask.runOnUIThread(new NetworkTaskUIWrapper(task2, data2, null, null, null, logEntry));
        InstrumentationRegistry.getInstrumentation().waitForIdleSync();
        wrapper2 = adapter.getItem(1);
        assertTrue(task2.isEqual(wrapper2.getNetworkTask()));
        assertTrue(data2.isEqual(wrapper2.getAccessTypeData()));
        assertTrue(logEntry.isEqual(wrapper2.getLogEntry()));
        assertNull(wrapper2.getSnmpItems());
    }

    @Test
    public void testAdapterTaskAccessTypeDataAndLogUpdate() {
        NetworkTask task1 = getNetworkTaskDAO().insertNetworkTask(getNetworkTask1());
        NetworkTask task2 = getNetworkTaskDAO().insertNetworkTask(getNetworkTask2());
        NetworkTask task3 = getNetworkTaskDAO().insertNetworkTask(getNetworkTask3());
        AccessTypeData data1 = getAccessTypeDataDAO().insertAccessTypeData(getAccessTypeData1(task1.getId()));
        AccessTypeData data2 = getAccessTypeDataDAO().insertAccessTypeData(getAccessTypeData2(task2.getId()));
        AccessTypeData data3 = getAccessTypeDataDAO().insertAccessTypeData(getAccessTypeData3(task3.getId()));
        LogEntry logEntry = getLogDAO().insertAndDeleteLog(getLogEntryWithNetworkTaskId(task2.getId(), new GregorianCalendar(1980, Calendar.MARCH, 17).getTime().getTime()));
        NetworkTaskUIWrapper wrapper1 = new NetworkTaskUIWrapper(task1, data1, null, null, null, null);
        NetworkTaskUIWrapper wrapper2 = new NetworkTaskUIWrapper(task2, data2, null, null, null, logEntry);
        NetworkTaskUIWrapper wrapper3 = new NetworkTaskUIWrapper(task3, data3, null, null, null, null);
        NetworkTaskAdapter adapter = getAdapter(activityScenario);
        adapter.addItem(wrapper1);
        adapter.addItem(wrapper2);
        adapter.addItem(wrapper3);
        getNetworkTaskDAO().increaseNetworkTaskInstances(task2.getId());
        NetworkTask updatedTask2 = getNetworkTaskDAO().readNetworkTask(task2.getId());
        data2.setPingCount(7);
        AccessTypeData updatedData2 = getAccessTypeDataDAO().updateAccessTypeData(data2);
        LogEntry otherLogEntry = getLogDAO().insertAndDeleteLog(getLogEntryWithNetworkTaskId(task2.getId(), new GregorianCalendar(1980, Calendar.MARCH, 18).getTime().getTime()));
        NetworkTaskMainUISyncTask syncTask = new NetworkTaskMainUISyncTask(getActivity(activityScenario), null, getAdapter(activityScenario));
        syncTask.runOnUIThread(new NetworkTaskUIWrapper(updatedTask2, updatedData2, null, null, null, otherLogEntry));
        InstrumentationRegistry.getInstrumentation().waitForIdleSync();
        wrapper2 = adapter.getItem(1);
        assertTrue(updatedTask2.isEqual(wrapper2.getNetworkTask()));
        assertTrue(updatedData2.isEqual(wrapper2.getAccessTypeData()));
        assertTrue(otherLogEntry.isEqual(wrapper2.getLogEntry()));
        assertNull(wrapper2.getSnmpItems());
    }

    @Test
    public void testAdapterTaskAccessTypeDataUpdate() {
        NetworkTask task = getNetworkTaskDAO().insertNetworkTask(getNetworkTask1());
        AccessTypeData data = getAccessTypeDataDAO().insertAccessTypeData(getAccessTypeData1(task.getId()));
        NetworkTaskAdapter adapter = getAdapter(activityScenario);
        NetworkTaskUIWrapper wrapper = new NetworkTaskUIWrapper(task, data, null, null, null, null);
        adapter.addItem(wrapper);
        getNetworkTaskDAO().increaseNetworkTaskInstances(task.getId());
        NetworkTask updatedTask = getNetworkTaskDAO().readNetworkTask(task.getId());
        data.setPingCount(2);
        AccessTypeData updatedData = getAccessTypeDataDAO().updateAccessTypeData(data);
        NetworkTaskMainUISyncTask syncTask = new NetworkTaskMainUISyncTask(getActivity(activityScenario), updatedTask, getAdapter(activityScenario));
        NetworkTaskUIWrapper newWrapper = syncTask.runInBackground();
        assertNotNull(newWrapper);
        syncTask.runOnUIThread(newWrapper);
        InstrumentationRegistry.getInstrumentation().waitForIdleSync();
        adapter = getAdapter(activityScenario);
        assertEquals(1, adapter.getItemCount());
        wrapper = adapter.getItem(0);
        assertTrue(updatedTask.isEqual(wrapper.getNetworkTask()));
        assertTrue(updatedData.isEqual(wrapper.getAccessTypeData()));
        assertNull(wrapper.getLogEntry());
        assertTrue(wrapper.getSnmpItems().isEmpty());
    }

    @Test
    public void testAdapterSNMPItemsUpdate() {
        NetworkTask task = getNetworkTaskDAO().insertNetworkTask(getNetworkTask1());
        AccessTypeData data = getAccessTypeDataDAO().insertAccessTypeData(getAccessTypeData1(task.getId()));
        SNMPItem oldSnmpItem = getSnmpItemDAO().insertSNMPItem(getSNMPItemWithNetworkTaskId(task.getId(), "eth0", "1.3.6.1.2.1.2.2.1.2.1"));
        NetworkTaskAdapter adapter = getAdapter(activityScenario);
        adapter.addItem(new NetworkTaskUIWrapper(task, data, null, null, List.of(oldSnmpItem), null));
        getSnmpItemDAO().deleteAllSNMPItemsForNetworkTask(task.getId());
        SNMPItem newSnmpItem = getSnmpItemDAO().insertSNMPItem(getSNMPItemWithNetworkTaskId(task.getId(), "wlan0", "1.3.6.1.2.1.2.2.1.2.2"));
        NetworkTaskMainUISyncTask syncTask = new NetworkTaskMainUISyncTask(getActivity(activityScenario), task, getAdapter(activityScenario));
        final NetworkTaskUIWrapper newWrapper = syncTask.runInBackground();
        assertNotNull(newWrapper);
        syncTask.runOnUIThread(newWrapper);
        InstrumentationRegistry.getInstrumentation().waitForIdleSync();
        adapter = getAdapter(activityScenario);
        assertEquals(1, adapter.getItemCount());
        NetworkTaskUIWrapper wrapper = adapter.getItem(0);
        assertEquals(1, wrapper.getSnmpItems().size());
        assertTrue(newSnmpItem.isEqual(wrapper.getSnmpItems().get(0)));
    }

    @Test
    public void testNullAdapterUpdate() {
        NetworkTask task1 = getNetworkTaskDAO().insertNetworkTask(getNetworkTask1());
        NetworkTask task2 = getNetworkTaskDAO().insertNetworkTask(getNetworkTask2());
        NetworkTask task3 = getNetworkTaskDAO().insertNetworkTask(getNetworkTask3());
        AccessTypeData data1 = getAccessTypeDataDAO().insertAccessTypeData(getAccessTypeData1(task1.getId()));
        AccessTypeData data2 = getAccessTypeDataDAO().insertAccessTypeData(getAccessTypeData2(task2.getId()));
        AccessTypeData data3 = getAccessTypeDataDAO().insertAccessTypeData(getAccessTypeData3(task3.getId()));
        LogEntry logEntry = getLogDAO().insertAndDeleteLog(getLogEntryWithNetworkTaskId(task2.getId(), new GregorianCalendar(1980, Calendar.MARCH, 17).getTime().getTime()));
        NetworkTaskUIWrapper wrapper1 = new NetworkTaskUIWrapper(task1, data1, null, null, null, null);
        NetworkTaskUIWrapper wrapper2 = new NetworkTaskUIWrapper(task2, data2, null, null, null, null);
        NetworkTaskUIWrapper wrapper3 = new NetworkTaskUIWrapper(task3, data3, null, null, null, null);
        NetworkTaskAdapter adapter = getAdapter(activityScenario);
        adapter.addItem(wrapper1);
        adapter.addItem(wrapper2);
        adapter.addItem(wrapper3);
        NetworkTaskMainUISyncTask nullSyncTask = new NetworkTaskMainUISyncTask(getActivity(activityScenario), null, null);
        nullSyncTask.runOnUIThread(new NetworkTaskUIWrapper(task2, data2, null, null, null, logEntry));
        InstrumentationRegistry.getInstrumentation().waitForIdleSync();
        wrapper2 = adapter.getItem(1);
        assertTrue(task2.isEqual(wrapper2.getNetworkTask()));
        assertTrue(data2.isEqual(wrapper2.getAccessTypeData()));
        assertNull(wrapper2.getLogEntry());
    }

    @Test
    public void testAdapterAccessTypeCreated() {
        NetworkTask task = getNetworkTaskDAO().insertNetworkTask(getNetworkTask1());
        NetworkTaskMainUISyncTask syncTask = new NetworkTaskMainUISyncTask(getActivity(activityScenario), task, getAdapter(activityScenario));
        NetworkTaskUIWrapper wrapper = syncTask.runInBackground();
        assertTrue(task.isEqual(wrapper.getNetworkTask()));
        AccessTypeData data = wrapper.getAccessTypeData();
        assertNotNull(data);
        AccessTypeData newData = new AccessTypeData(TestRegistry.getContext());
        newData.setNetworkTaskId(task.getId());
        assertTrue(data.isTechnicallyEqual(newData));
        assertTrue(wrapper.getSnmpItems().isEmpty());
    }

    private NetworkTask getNetworkTask1() {
        NetworkTask task = new NetworkTask();
        task.setId(0);
        task.setIndex(1);
        task.setSchedulerId(0);
        task.setName("name");
        task.setInstances(0);
        task.setAddress("127.0.0.1");
        task.setPort(80);
        task.setAccessType(AccessType.PING);
        task.setInterval(15);
        task.setOnlyWifi(false);
        task.setNotification(true);
        task.setRunning(true);
        task.setLastScheduled(1);
        task.setLastSysUpTime(0);
        task.setFailureCount(1);
        task.setHighPrio(true);
        return task;
    }

    private NetworkTask getNetworkTask2() {
        NetworkTask task = new NetworkTask();
        task.setId(1);
        task.setIndex(2);
        task.setSchedulerId(5);
        task.setName("name");
        task.setInstances(0);
        task.setAddress("192.168.178.1");
        task.setPort(25);
        task.setAccessType(AccessType.DOWNLOAD);
        task.setInterval(10);
        task.setOnlyWifi(false);
        task.setNotification(true);
        task.setRunning(false);
        task.setLastScheduled(1);
        task.setLastSysUpTime(0);
        task.setFailureCount(2);
        task.setHighPrio(true);
        return task;
    }

    private NetworkTask getNetworkTask3() {
        NetworkTask task = new NetworkTask();
        task.setId(2);
        task.setIndex(3);
        task.setSchedulerId(789);
        task.setName("name");
        task.setInstances(0);
        task.setAddress("www.host.com");
        task.setPort(456);
        task.setAccessType(AccessType.CONNECT);
        task.setInterval(20);
        task.setOnlyWifi(true);
        task.setNotification(true);
        task.setRunning(true);
        task.setLastScheduled(1);
        task.setLastSysUpTime(0);
        task.setFailureCount(3);
        task.setHighPrio(true);
        return task;
    }

    private AccessTypeData getAccessTypeData1(long networkTaskId) {
        AccessTypeData data = new AccessTypeData();
        data.setId(0);
        data.setNetworkTaskId(networkTaskId);
        data.setPingCount(10);
        data.setPingPackageSize(1234);
        data.setConnectCount(5);
        data.setStopOnSuccess(true);
        data.setIgnoreSSLError(true);
        data.setAllowLegacyTLS(true);
        data.setFailureOnCertificateExpiry(true);
        data.setFailureOnCertificateExpiryDays(14);
        data.setUseDefaultHeaders(false);
        data.setSnmpVersion(SNMPVersion.V1);
        data.setSnmpCommunity("public");
        data.setSnmpCommunityValid(true);
        data.setSnmpTransport(SNMPTransport.TCP);
        data.setSnmpAuthAlgorithm(SNMPAuthAlgorithm.SHA256);
        data.setSnmpUserName("user1");
        data.setSnmpAuthPassphrase("authpass1");
        data.setSnmpAuthPassphraseValid(true);
        data.setSnmpPrivAlgorithm(SNMPPrivAlgorithm.AES256);
        data.setSnmpPrivPassphrase("privpass1");
        data.setSnmpPrivPassphraseValid(true);
        return data;
    }

    private AccessTypeData getAccessTypeData2(long networkTaskId) {
        AccessTypeData data = new AccessTypeData();
        data.setId(0);
        data.setNetworkTaskId(networkTaskId);
        data.setPingCount(4);
        data.setPingPackageSize(12);
        data.setConnectCount(6);
        data.setStopOnSuccess(true);
        data.setIgnoreSSLError(true);
        data.setAllowLegacyTLS(true);
        data.setFailureOnCertificateExpiry(false);
        data.setFailureOnCertificateExpiryDays(30);
        data.setUseDefaultHeaders(true);
        data.setSnmpVersion(SNMPVersion.V2C);
        data.setSnmpCommunity("community");
        data.setSnmpCommunityValid(true);
        data.setSnmpTransport(SNMPTransport.UDP);
        data.setSnmpAuthAlgorithm(SNMPAuthAlgorithm.MD5);
        data.setSnmpAuthPassphraseValid(true);
        data.setSnmpPrivAlgorithm(SNMPPrivAlgorithm.DES);
        data.setSnmpPrivPassphraseValid(true);
        return data;
    }

    private AccessTypeData getAccessTypeData3(long networkTaskId) {
        AccessTypeData data = new AccessTypeData();
        data.setId(0);
        data.setNetworkTaskId(networkTaskId);
        data.setPingCount(1);
        data.setPingPackageSize(678);
        data.setConnectCount(1);
        data.setStopOnSuccess(false);
        data.setIgnoreSSLError(false);
        data.setAllowLegacyTLS(false);
        data.setFailureOnCertificateExpiry(true);
        data.setFailureOnCertificateExpiryDays(7);
        data.setSnmpVersion(SNMPVersion.V1);
        data.setSnmpCommunity(null);
        data.setSnmpCommunityValid(true);
        data.setSnmpTransport(SNMPTransport.TCP);
        data.setSnmpAuthAlgorithm(SNMPAuthAlgorithm.SHA512);
        data.setSnmpUserName("admin");
        data.setSnmpAuthPassphrase("authpass3");
        data.setSnmpAuthPassphraseValid(true);
        data.setSnmpPrivAlgorithm(SNMPPrivAlgorithm.AES128);
        data.setSnmpPrivPassphrase("privpass3");
        data.setSnmpPrivPassphraseValid(true);
        return data;
    }

    private LogEntry getLogEntryWithNetworkTaskId(long networkTaskId, long timestamp) {
        LogEntry logEntry = new LogEntry();
        logEntry.setId(0);
        logEntry.setNetworkTaskId(networkTaskId);
        logEntry.setSuccess(true);
        logEntry.setTimestamp(timestamp);
        logEntry.setMessage("TestMessage");
        return logEntry;
    }

    private SNMPItem getSNMPItemWithNetworkTaskId(long networkTaskId, String name, String oid) {
        SNMPItem item = new SNMPItem();
        item.setId(0);
        item.setNetworkTaskId(networkTaskId);
        item.setSnmpItemType(SNMPItemType.INTERFACEDESCR);
        item.setName(name);
        item.setOid(oid);
        item.setMonitored(false);
        return item;
    }

    private NetworkTaskAdapter getAdapter(ActivityScenario<?> activityScenario) {
        return (NetworkTaskAdapter) getNetworkTaskMainActivity(activityScenario).getAdapter();
    }

    private NetworkTaskMainActivity getNetworkTaskMainActivity(ActivityScenario<?> activityScenario) {
        return (NetworkTaskMainActivity) super.getActivity(activityScenario);
    }
}
