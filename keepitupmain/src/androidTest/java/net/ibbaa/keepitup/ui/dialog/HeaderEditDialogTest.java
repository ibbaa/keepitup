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

package net.ibbaa.keepitup.ui.dialog;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.longClick;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isChecked;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isEnabled;
import static androidx.test.espresso.matcher.ViewMatchers.isFocusable;
import static androidx.test.espresso.matcher.ViewMatchers.isNotChecked;
import static androidx.test.espresso.matcher.ViewMatchers.isRoot;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.not;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.os.Bundle;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.MediumTest;

import net.ibbaa.keepitup.R;
import net.ibbaa.keepitup.model.Header;
import net.ibbaa.keepitup.model.HeaderType;
import net.ibbaa.keepitup.test.mock.MockClipboardManager;
import net.ibbaa.keepitup.ui.BaseUITest;
import net.ibbaa.keepitup.ui.GlobalSettingsActivity;
import net.ibbaa.keepitup.util.BundleUtil;
import net.ibbaa.keepitup.util.StringUtil;

import org.junit.Test;
import org.junit.runner.RunWith;

@MediumTest
@RunWith(AndroidJUnit4.class)
public class HeaderEditDialogTest extends BaseUITest {

    private ActivityScenario<?> activityScenario;

    @Test
    public void testEmptyNameAndValue() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        HeaderEditDialog dialog = openHeaderEditDialog(new Header());
        onView(withId(R.id.textview_dialog_header_edit_title)).check(matches(withText("HTTP Header")));
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("")));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText("")));
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).check(matches(isNotChecked()));
        Header header = dialog.getHeader();
        assertEquals(-1, header.getId());
        assertEquals(-1, header.getNetworkTaskId());
        assertEquals(HeaderType.GENERIC, header.getHeaderType());
        assertTrue(header.isValueValid());
        assertEquals("", header.getName());
        assertEquals("", header.getValue());
        onView(withId(R.id.imageview_dialog_header_edit_cancel)).perform(click());
        activityScenario.close();
    }

    @Test
    public void testEmptyNameAndValueScreenRotation() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        HeaderEditDialog dialog = openHeaderEditDialog(new Header());
        onView(withId(R.id.textview_dialog_header_edit_title)).check(matches(withText("HTTP Header")));
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("")));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText("")));
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).check(matches(isNotChecked()));
        Header header = dialog.getHeader();
        assertEquals(-1, header.getId());
        assertEquals(-1, header.getNetworkTaskId());
        assertEquals(HeaderType.GENERIC, header.getHeaderType());
        assertTrue(header.isValueValid());
        assertEquals("", header.getName());
        assertEquals("", header.getValue());
        rotateScreen(activityScenario);
        dialog = getDialog();
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("")));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText("")));
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).check(matches(isNotChecked()));
        header = dialog.getHeader();
        assertEquals(-1, header.getId());
        assertEquals(-1, header.getNetworkTaskId());
        assertEquals(HeaderType.GENERIC, header.getHeaderType());
        assertTrue(header.isValueValid());
        assertEquals("", header.getName());
        assertEquals("", header.getValue());
        rotateScreen(activityScenario);
        dialog = getDialog();
        onView(withId(R.id.textview_dialog_header_edit_title)).check(matches(withText("HTTP Header")));
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("")));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText("")));
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).check(matches(isNotChecked()));
        header = dialog.getHeader();
        assertEquals(-1, header.getId());
        assertEquals(-1, header.getNetworkTaskId());
        assertEquals(HeaderType.GENERIC, header.getHeaderType());
        assertTrue(header.isValueValid());
        assertEquals("", header.getName());
        assertEquals("", header.getValue());
        onView(withId(R.id.imageview_dialog_header_edit_cancel)).perform(click());
        activityScenario.close();
    }

    @Test
    public void testEditNameAndValue() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        HeaderEditDialog dialog = openHeaderEditDialog(new Header());
        onView(withId(R.id.textview_dialog_header_edit_title)).check(matches(withText("HTTP Header")));
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("")));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText("")));
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("name"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("value"));
        Header header = dialog.getHeader();
        assertEquals(-1, header.getId());
        assertEquals(-1, header.getNetworkTaskId());
        assertEquals(HeaderType.GENERIC, header.getHeaderType());
        assertTrue(header.isValueValid());
        assertEquals("name", header.getName());
        assertEquals("value", header.getValue());
        onView(withId(R.id.imageview_dialog_header_edit_cancel)).perform(click());
        activityScenario.close();
    }

    @Test
    public void testEditNameAndValueScreenRotation() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        HeaderEditDialog dialog = openHeaderEditDialog(new Header(5));
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("")));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText("")));
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("name"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("value"));
        Header header = dialog.getHeader();
        assertEquals(-1, header.getId());
        assertEquals(5, header.getNetworkTaskId());
        assertEquals(HeaderType.GENERIC, header.getHeaderType());
        assertTrue(header.isValueValid());
        assertEquals("name", header.getName());
        assertEquals("value", header.getValue());
        rotateScreen(activityScenario);
        dialog = getDialog();
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("name")));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText("value")));
        header = dialog.getHeader();
        assertEquals(-1, header.getId());
        assertEquals(5, header.getNetworkTaskId());
        assertEquals(HeaderType.GENERIC, header.getHeaderType());
        assertTrue(header.isValueValid());
        assertEquals("name", header.getName());
        assertEquals("value", header.getValue());
        rotateScreen(activityScenario);
        dialog = getDialog();
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("name")));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText("value")));
        header = dialog.getHeader();
        assertEquals(-1, header.getId());
        assertEquals(5, header.getNetworkTaskId());
        assertEquals(HeaderType.GENERIC, header.getHeaderType());
        assertTrue(header.isValueValid());
        assertEquals("name", header.getName());
        assertEquals("value", header.getValue());
        onView(withId(R.id.imageview_dialog_header_edit_cancel)).perform(click());
        activityScenario.close();
    }

    @Test
    public void testNetworkTaskIdSet() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        HeaderEditDialog dialog = openHeaderEditDialog(new Header(5));
        onView(withId(R.id.textview_dialog_header_edit_title)).check(matches(withText("HTTP Header")));
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("")));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText("")));
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("name"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("value"));
        Header header = dialog.getHeader();
        assertEquals(-1, header.getId());
        assertEquals(5, header.getNetworkTaskId());
        assertEquals(HeaderType.GENERIC, header.getHeaderType());
        assertTrue(header.isValueValid());
        assertEquals("name", header.getName());
        assertEquals("value", header.getValue());
        onView(withId(R.id.imageview_dialog_header_edit_cancel)).perform(click());
        activityScenario.close();
    }

    @Test
    public void testNetworkTaskIdSetScreenRotation() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        openHeaderEditDialog(new Header(5));
        rotateScreen(activityScenario);
        onView(withId(R.id.textview_dialog_header_edit_title)).check(matches(withText("HTTP Header")));
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("")));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText("")));
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("name"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("value"));
        rotateScreen(activityScenario);
        HeaderEditDialog dialog = getDialog();
        Header header = dialog.getHeader();
        assertEquals(-1, header.getId());
        assertEquals(5, header.getNetworkTaskId());
        assertEquals(HeaderType.GENERIC, header.getHeaderType());
        assertTrue(header.isValueValid());
        assertEquals("name", header.getName());
        assertEquals("value", header.getValue());
        onView(withId(R.id.imageview_dialog_header_edit_cancel)).perform(click());
        activityScenario.close();
    }

    @Test
    public void testNameAndValueSet() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        HeaderEditDialog dialog = openHeaderEditDialog(getHeader(1));
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("Name1")));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText("Value1")));
        Header header = dialog.getHeader();
        assertEquals(-1, header.getId());
        assertEquals(-1, header.getNetworkTaskId());
        assertEquals(HeaderType.GENERIC, header.getHeaderType());
        assertTrue(header.isValueValid());
        assertEquals("Name1", header.getName());
        assertEquals("Value1", header.getValue());
        onView(withId(R.id.imageview_dialog_header_edit_cancel)).perform(click());
        activityScenario.close();
    }

    @Test
    public void testNameAndValueSetScreenRotation() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        HeaderEditDialog dialog = openHeaderEditDialog(getHeader(1));
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("Name1")));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText("Value1")));
        Header header = dialog.getHeader();
        assertEquals(-1, header.getId());
        assertEquals(-1, header.getNetworkTaskId());
        assertEquals(HeaderType.GENERIC, header.getHeaderType());
        assertTrue(header.isValueValid());
        assertEquals("Name1", header.getName());
        assertEquals("Value1", header.getValue());
        rotateScreen(activityScenario);
        dialog = getDialog();
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("Name1")));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText("Value1")));
        header = dialog.getHeader();
        assertEquals(-1, header.getId());
        assertEquals(-1, header.getNetworkTaskId());
        assertEquals(HeaderType.GENERIC, header.getHeaderType());
        assertTrue(header.isValueValid());
        assertEquals("Name1", header.getName());
        assertEquals("Value1", header.getValue());
        rotateScreen(activityScenario);
        dialog = getDialog();
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("Name1")));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText("Value1")));
        header = dialog.getHeader();
        assertEquals(-1, header.getId());
        assertEquals(-1, header.getNetworkTaskId());
        assertEquals(HeaderType.GENERIC, header.getHeaderType());
        assertTrue(header.isValueValid());
        assertEquals("Name1", header.getName());
        assertEquals("Value1", header.getValue());
        onView(withId(R.id.imageview_dialog_header_edit_cancel)).perform(click());
        activityScenario.close();
    }

    @Test
    public void testEditNameAndValueSet() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        HeaderEditDialog dialog = openHeaderEditDialog(getHeader(1));
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("Name1")));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText("Value1")));
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("Name2"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("Name2"));
        Header header = dialog.getHeader();
        assertEquals(-1, header.getId());
        assertEquals(-1, header.getNetworkTaskId());
        assertEquals(HeaderType.GENERIC, header.getHeaderType());
        assertTrue(header.isValueValid());
        assertEquals("Name2", header.getName());
        assertEquals("Name2", header.getValue());
        onView(withId(R.id.imageview_dialog_header_edit_cancel)).perform(click());
        activityScenario.close();
    }

    @Test
    public void testEditNameAndValueSetScreenRotation() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        HeaderEditDialog dialog = openHeaderEditDialog(getHeader(1));
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("Name1")));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText("Value1")));
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("Name2"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("Value2"));
        Header header = dialog.getHeader();
        assertEquals(-1, header.getId());
        assertEquals(-1, header.getNetworkTaskId());
        assertEquals(HeaderType.GENERIC, header.getHeaderType());
        assertTrue(header.isValueValid());
        assertEquals("Name2", header.getName());
        assertEquals("Value2", header.getValue());
        rotateScreen(activityScenario);
        dialog = getDialog();
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("Name2")));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText("Value2")));
        header = dialog.getHeader();
        assertEquals(-1, header.getId());
        assertEquals(-1, header.getNetworkTaskId());
        assertEquals(HeaderType.GENERIC, header.getHeaderType());
        assertTrue(header.isValueValid());
        assertEquals("Name2", header.getName());
        assertEquals("Value2", header.getValue());
        dialog = getDialog();
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("Name2")));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText("Value2")));
        header = dialog.getHeader();
        assertEquals(-1, header.getId());
        assertEquals(-1, header.getNetworkTaskId());
        assertEquals(HeaderType.GENERIC, header.getHeaderType());
        assertTrue(header.isValueValid());
        assertEquals("Name2", header.getName());
        assertEquals("Value2", header.getValue());
        onView(withId(R.id.imageview_dialog_header_edit_cancel)).perform(click());
        activityScenario.close();
    }

    @Test
    public void testBasicAuthHeaderCancel() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        HeaderEditDialog dialog = openHeaderEditDialog(new Header());
        onView(withId(R.id.textview_dialog_header_edit_title)).check(matches(withText("HTTP Header")));
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("")));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText("")));
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).check(matches(isNotChecked()));
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_basic_auth_username)).perform(replaceText("abc"));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).perform(replaceText("123"));
        onView(withId(R.id.imageview_dialog_basic_auth_cancel)).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(isEnabled()));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(isEnabled()));
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("")));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText("")));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withPasswordVisibility(false)));
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).check(matches(isNotChecked()));
        Header header = dialog.getHeader();
        assertEquals(-1, header.getId());
        assertEquals(-1, header.getNetworkTaskId());
        assertEquals(HeaderType.GENERIC, header.getHeaderType());
        assertTrue(header.isValueValid());
        assertEquals("", header.getName());
        assertEquals("", header.getValue());
        onView(withId(R.id.imageview_dialog_header_edit_cancel)).perform(click());
        activityScenario.close();
    }

    @Test
    public void testBasicAuthHeaderCancelScreenRotation() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        openHeaderEditDialog(new Header());
        onView(withId(R.id.textview_dialog_header_edit_title)).check(matches(withText("HTTP Header")));
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("")));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText("")));
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).check(matches(isNotChecked()));
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).perform(clickAfterWindowSettled());
        rotateScreen(activityScenario);
        onView(withId(R.id.edittext_dialog_basic_auth_username)).perform(replaceText("abc"));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).perform(replaceText("123"));
        onView(withId(R.id.imageview_dialog_basic_auth_cancel)).perform(clickAfterWindowSettled());
        rotateScreen(activityScenario);
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(isEnabled()));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(isEnabled()));
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("")));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText("")));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withPasswordVisibility(false)));
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).check(matches(isNotChecked()));
        HeaderEditDialog dialog = getDialog();
        Header header = dialog.getHeader();
        assertEquals(-1, header.getId());
        assertEquals(-1, header.getNetworkTaskId());
        assertEquals(HeaderType.GENERIC, header.getHeaderType());
        assertTrue(header.isValueValid());
        assertEquals("", header.getName());
        assertEquals("", header.getValue());
        onView(withId(R.id.imageview_dialog_header_edit_cancel)).perform(click());
        activityScenario.close();
    }

    @Test
    public void testBasicAuthHeaderOk() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        HeaderEditDialog dialog = openHeaderEditDialog(new Header());
        onView(withId(R.id.textview_dialog_header_edit_title)).check(matches(withText("HTTP Header")));
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("")));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText("")));
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).check(matches(isNotChecked()));
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_basic_auth_username)).perform(replaceText("abc"));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).perform(replaceText("123"));
        onView(withId(R.id.imageview_dialog_basic_auth_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(not(isFocusable())));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(not(isFocusable())));
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("Authorization")));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText(StringUtil.getSecretPlaceholder())));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withPasswordVisibility(true)));
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).check(matches(isChecked()));
        Header header = dialog.getHeader();
        assertEquals(-1, header.getId());
        assertEquals(-1, header.getNetworkTaskId());
        assertEquals(HeaderType.BASICAUTH, header.getHeaderType());
        assertTrue(header.isValueValid());
        assertEquals("Authorization", header.getName());
        assertEquals("abc:123", header.getValue());
        onView(withId(R.id.imageview_dialog_header_edit_cancel)).perform(click());
        activityScenario.close();
    }

    @Test
    public void testBasicAuthHeaderOkScreenRotation() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        openHeaderEditDialog(new Header());
        onView(withId(R.id.textview_dialog_header_edit_title)).check(matches(withText("HTTP Header")));
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("")));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText("")));
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).check(matches(isNotChecked()));
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).perform(clickAfterWindowSettled());
        rotateScreen(activityScenario);
        onView(withId(R.id.edittext_dialog_basic_auth_username)).perform(replaceText("abc"));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).perform(replaceText("123"));
        rotateScreen(activityScenario);
        onView(withId(R.id.imageview_dialog_basic_auth_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(not(isFocusable())));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(not(isFocusable())));
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("Authorization")));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText(StringUtil.getSecretPlaceholder())));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withPasswordVisibility(true)));
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).check(matches(isChecked()));
        HeaderEditDialog dialog = getDialog();
        Header header = dialog.getHeader();
        assertEquals(-1, header.getId());
        assertEquals(-1, header.getNetworkTaskId());
        assertEquals(HeaderType.BASICAUTH, header.getHeaderType());
        assertTrue(header.isValueValid());
        assertEquals("Authorization", header.getName());
        assertEquals("abc:123", header.getValue());
        onView(withId(R.id.imageview_dialog_header_edit_cancel)).perform(click());
        activityScenario.close();
    }

    @Test
    public void testBasicAuthHeaderSwitchBack() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        HeaderEditDialog dialog = openHeaderEditDialog(new Header());
        onView(withId(R.id.textview_dialog_header_edit_title)).check(matches(withText("HTTP Header")));
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("")));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText("")));
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).check(matches(isNotChecked()));
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_basic_auth_username)).perform(replaceText("abc"));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).perform(replaceText("123"));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).perform(togglePassword());
        onView(withId(R.id.edittext_dialog_basic_auth_password)).check(matches(withPasswordVisibility(false)));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).check(matches(withText("123")));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).perform(togglePassword());
        onView(withId(R.id.edittext_dialog_basic_auth_password)).check(matches(withPasswordVisibility(true)));
        onView(withId(R.id.imageview_dialog_basic_auth_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(not(isFocusable())));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(not(isFocusable())));
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("Authorization")));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText(StringUtil.getSecretPlaceholder())));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withPasswordVisibility(true)));
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).check(matches(isChecked()));
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(isFocusable()));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(isFocusable()));
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("")));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText("")));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withPasswordVisibility(false)));
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).check(matches(isNotChecked()));
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("xyz"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("abc"));
        Header header = dialog.getHeader();
        assertEquals(-1, header.getId());
        assertEquals(-1, header.getNetworkTaskId());
        assertEquals(HeaderType.GENERIC, header.getHeaderType());
        assertTrue(header.isValueValid());
        assertEquals("xyz", header.getName());
        assertEquals("abc", header.getValue());
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_basic_auth_username)).check(matches(withText("abc")));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).check(matches(withText(StringUtil.getSecretPlaceholder())));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).check(matches(withPasswordVisibility(true)));
        onView(withId(R.id.imageview_dialog_basic_auth_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(not(isFocusable())));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(not(isFocusable())));
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("Authorization")));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText(StringUtil.getSecretPlaceholder())));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withPasswordVisibility(true)));
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).check(matches(isChecked()));
        header = dialog.getHeader();
        assertEquals(-1, header.getId());
        assertEquals(-1, header.getNetworkTaskId());
        assertEquals(HeaderType.BASICAUTH, header.getHeaderType());
        assertTrue(header.isValueValid());
        assertEquals("Authorization", header.getName());
        assertEquals("abc:123", header.getValue());
        onView(withId(R.id.imageview_dialog_header_edit_cancel)).perform(click());
        activityScenario.close();
    }

    @Test
    public void testBasicAuthHeaderOpenOnNameValueClick() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        HeaderEditDialog dialog = openHeaderEditDialog(new Header());
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_basic_auth_username)).perform(replaceText("abc"));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).perform(replaceText("123"));
        onView(withId(R.id.imageview_dialog_basic_auth_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).check(matches(isChecked()));
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(not(isFocusable())));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(not(isFocusable())));
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(performClickIgnoringVisibility());
        onView(withId(R.id.edittext_dialog_basic_auth_username)).check(matches(withText("abc")));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).check(matches(withText(StringUtil.getSecretPlaceholder())));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).check(matches(withPasswordVisibility(true)));
        onView(withId(R.id.imageview_dialog_basic_auth_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).check(matches(isChecked()));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(performClickIgnoringVisibility());
        onView(withId(R.id.edittext_dialog_basic_auth_username)).check(matches(withText("abc")));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).check(matches(withText(StringUtil.getSecretPlaceholder())));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).check(matches(withPasswordVisibility(true)));
        onView(withId(R.id.edittext_dialog_basic_auth_username)).perform(replaceText("123"));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).perform(click());
        onView(withId(R.id.edittext_dialog_basic_auth_password)).perform(replaceText("abc"));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).perform(togglePassword());
        onView(withId(R.id.edittext_dialog_basic_auth_password)).check(matches(withPasswordVisibility(false)));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).check(matches(withText("abc")));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).perform(togglePassword());
        onView(withId(R.id.edittext_dialog_basic_auth_password)).check(matches(withPasswordVisibility(true)));
        onView(withId(R.id.imageview_dialog_basic_auth_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).check(matches(isChecked()));
        Header header = dialog.getHeader();
        assertEquals(-1, header.getId());
        assertEquals(-1, header.getNetworkTaskId());
        assertEquals(HeaderType.BASICAUTH, header.getHeaderType());
        assertTrue(header.isValueValid());
        assertEquals("Authorization", header.getName());
        assertEquals("123:abc", header.getValue());
        onView(withId(R.id.imageview_dialog_header_edit_cancel)).perform(click());
        activityScenario.close();
    }

    @Test
    public void testBasicAuthHeaderOpenOnNameValueClickScreenRotation() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        openHeaderEditDialog(new Header());
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_basic_auth_username)).perform(replaceText("abc"));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).perform(replaceText("123"));
        onView(withId(R.id.imageview_dialog_basic_auth_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).check(matches(isChecked()));
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(not(isFocusable())));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(not(isFocusable())));
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(performClickIgnoringVisibility());
        rotateScreen(activityScenario);
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.edittext_dialog_basic_auth_username)).check(matches(withText("abc")));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).check(matches(withText(StringUtil.getSecretPlaceholder())));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).check(matches(withPasswordVisibility(true)));
        rotateScreen(activityScenario);
        onView(withId(R.id.imageview_dialog_basic_auth_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).check(matches(isChecked()));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(performClickIgnoringVisibility());
        onView(withId(R.id.edittext_dialog_basic_auth_username)).check(matches(withText("abc")));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).check(matches(withText(StringUtil.getSecretPlaceholder())));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).check(matches(withPasswordVisibility(true)));
        onView(withId(R.id.edittext_dialog_basic_auth_username)).perform(replaceText("123"));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).perform(click());
        onView(withId(R.id.edittext_dialog_basic_auth_password)).perform(replaceText("abc"));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).perform(togglePassword());
        onView(withId(R.id.edittext_dialog_basic_auth_password)).check(matches(withPasswordVisibility(false)));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).check(matches(withText("abc")));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).perform(togglePassword());
        onView(withId(R.id.edittext_dialog_basic_auth_password)).check(matches(withPasswordVisibility(true)));
        onView(withId(R.id.imageview_dialog_basic_auth_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).check(matches(isChecked()));
        HeaderEditDialog dialog = getDialog();
        Header header = dialog.getHeader();
        assertEquals(-1, header.getId());
        assertEquals(-1, header.getNetworkTaskId());
        assertEquals(HeaderType.BASICAUTH, header.getHeaderType());
        assertTrue(header.isValueValid());
        assertEquals("Authorization", header.getName());
        assertEquals("123:abc", header.getValue());
        onView(withId(R.id.imageview_dialog_header_edit_cancel)).perform(click());
        activityScenario.close();
    }

    @Test
    public void testAuthorizationHeaderOk() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        HeaderEditDialog dialog = openHeaderEditDialog(new Header());
        onView(withId(R.id.textview_dialog_header_edit_title)).check(matches(withText("HTTP Header")));
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("")));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText("")));
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("Authorization"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("abc"));
        Header header = dialog.getHeader();
        assertEquals(-1, header.getId());
        assertEquals(-1, header.getNetworkTaskId());
        assertEquals(HeaderType.GENERICAUTH, header.getHeaderType());
        assertTrue(header.isValueValid());
        assertEquals("Authorization", header.getName());
        assertEquals("abc", header.getValue());
        onView(withId(R.id.imageview_dialog_header_edit_cancel)).perform(click());
        activityScenario.close();
    }

    @Test
    public void testAuthorizationHeaderOkScreenRotation() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        openHeaderEditDialog(new Header());
        onView(withId(R.id.textview_dialog_header_edit_title)).check(matches(withText("HTTP Header")));
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("")));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText("")));
        rotateScreen(activityScenario);
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("Authorization"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("abc"));
        rotateScreen(activityScenario);
        HeaderEditDialog dialog = getDialog();
        Header header = dialog.getHeader();
        assertEquals(-1, header.getId());
        assertEquals(-1, header.getNetworkTaskId());
        assertEquals(HeaderType.GENERICAUTH, header.getHeaderType());
        assertTrue(header.isValueValid());
        assertEquals("Authorization", header.getName());
        assertEquals("abc", header.getValue());
        onView(withId(R.id.imageview_dialog_header_edit_cancel)).perform(click());
        activityScenario.close();
    }

    @Test
    public void testEditNameAndValueErrorColor() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        HeaderEditDialog dialog = openHeaderEditDialog(getHeader(1));
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("Name1")));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText("Value1")));
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withTextColor(R.color.textColor)));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withTextColor(R.color.textColor)));
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("1234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789123456789012345678901234567890"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("Name2"));
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withTextColor(R.color.textErrorColor)));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withTextColor(R.color.textColor)));
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("Name\tTest"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("Test\u007FMore"));
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withTextColor(R.color.textErrorColor)));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withTextColor(R.color.textErrorColor)));
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("NameTest"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("TestMore"));
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withTextColor(R.color.textColor)));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withTextColor(R.color.textColor)));
        Header header = dialog.getHeader();
        assertEquals(-1, header.getId());
        assertEquals(-1, header.getNetworkTaskId());
        assertEquals(HeaderType.GENERIC, header.getHeaderType());
        assertTrue(header.isValueValid());
        assertEquals("NameTest", header.getName());
        assertEquals("TestMore", header.getValue());
        onView(withId(R.id.imageview_dialog_header_edit_cancel)).perform(click());
        activityScenario.close();
    }

    @Test
    public void testEditNameAndValueErrorColorScreenRotation() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        openHeaderEditDialog(getHeader(1));
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("Name1")));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText("Value1")));
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withTextColor(R.color.textColor)));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withTextColor(R.color.textColor)));
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("1234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789123456789012345678901234567890"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("Name2"));
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withTextColor(R.color.textErrorColor)));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withTextColor(R.color.textColor)));
        rotateScreen(activityScenario);
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withTextColor(R.color.textErrorColor)));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withTextColor(R.color.textColor)));
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("Name\tTest"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("Test\u007FMore"));
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withTextColor(R.color.textErrorColor)));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withTextColor(R.color.textErrorColor)));
        rotateScreen(activityScenario);
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withTextColor(R.color.textErrorColor)));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withTextColor(R.color.textErrorColor)));
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("NameTest"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("TestMore"));
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withTextColor(R.color.textColor)));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withTextColor(R.color.textColor)));
        HeaderEditDialog dialog = getDialog();
        Header header = dialog.getHeader();
        assertEquals(-1, header.getId());
        assertEquals(-1, header.getNetworkTaskId());
        assertEquals(HeaderType.GENERIC, header.getHeaderType());
        assertTrue(header.isValueValid());
        assertEquals("NameTest", header.getName());
        assertEquals("TestMore", header.getValue());
        onView(withId(R.id.imageview_dialog_header_edit_cancel)).perform(click());
        activityScenario.close();
    }

    @Test
    public void testNameValidationFailed() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        openHeaderEditDialog(getHeader(1));
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("1234567890123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789123456789012345678901234567890"));
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        assertEquals(2, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(allOf(withText("Header name"), withGridLayoutPosition(1, 0))).check(matches(isDisplayed()));
        onView(allOf(withText("Maximum length: 128"), withGridLayoutPosition(1, 1))).check(matches(isDisplayed()));
        onView(withId(R.id.imageview_dialog_validator_error_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText(""));
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        assertEquals(2, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(allOf(withText("Header name"), withGridLayoutPosition(1, 0))).check(matches(isDisplayed()));
        onView(allOf(withText("No value specified"), withGridLayoutPosition(1, 1))).check(matches(isDisplayed()));
        onView(withId(R.id.imageview_dialog_validator_error_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("Äpfel"));
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        assertEquals(2, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(allOf(withText("Header name"), withGridLayoutPosition(1, 0))).check(matches(isDisplayed()));
        onView(allOf(withText("Value contains invalid characters"), withGridLayoutPosition(1, 1))).check(matches(isDisplayed()));
        onView(withId(R.id.imageview_dialog_validator_error_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("success"));
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        assertEquals(0, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        activityScenario.close();
    }

    @Test
    public void testValueValidationFailed() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        openHeaderEditDialog(getHeader(1));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("Test\nMore"));
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        assertEquals(2, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(allOf(withText("Header value"), withGridLayoutPosition(1, 0))).check(matches(isDisplayed()));
        onView(allOf(withText("Value contains invalid characters"), withGridLayoutPosition(1, 1))).check(matches(isDisplayed()));
        onView(withId(R.id.imageview_dialog_validator_error_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText(""));
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        assertEquals(0, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        activityScenario.close();
    }

    @Test
    public void testValueValidationFailedNonAscii() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        openHeaderEditDialog(getHeader(1));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("Äpfel"));
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        assertEquals(2, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(allOf(withText("Header value"), withGridLayoutPosition(1, 0))).check(matches(isDisplayed()));
        onView(allOf(withText("Value contains invalid characters"), withGridLayoutPosition(1, 1))).check(matches(isDisplayed()));
        onView(withId(R.id.imageview_dialog_validator_error_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("Apfel"));
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        assertEquals(0, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        activityScenario.close();
    }

    @Test
    public void testBasicAuthHeaderNonAsciiOk() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        HeaderEditDialog dialog = openHeaderEditDialog(getHeader(1), false);
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_basic_auth_username)).perform(replaceText("üser"));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).perform(replaceText("pässwörd€"));
        onView(withId(R.id.imageview_dialog_basic_auth_ok)).perform(clickAfterWindowSettled());
        onView(isRoot()).perform(waitFor(500));
        Header header = dialog.getHeader();
        assertEquals(HeaderType.BASICAUTH, header.getHeaderType());
        assertEquals("üser:pässwörd€", header.getValue());
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        assertEquals(0, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        activityScenario.close();
    }

    @Test
    public void testBasicAuthHeaderControlCharactersValidationFailed() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        Header basicAuthHeader = getHeader(1);
        basicAuthHeader.setHeaderType(HeaderType.BASICAUTH);
        basicAuthHeader.setName("Authorization");
        basicAuthHeader.setValue("abc\tdef:123\t456");
        openHeaderEditDialog(basicAuthHeader, false);
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText(StringUtil.getSecretPlaceholder())));
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withTextColor(R.color.textColor)));
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        assertEquals(2, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(allOf(withText("Basic auth username"), withGridLayoutPosition(1, 0))).check(matches(isDisplayed()));
        onView(allOf(withText("Value contains invalid characters"), withGridLayoutPosition(1, 1))).check(matches(isDisplayed()));
        onView(allOf(withText("Basic auth password"), withGridLayoutPosition(2, 0))).check(matches(isDisplayed()));
        onView(allOf(withText("Value contains invalid characters"), withGridLayoutPosition(2, 1))).check(matches(isDisplayed()));
        onView(withId(R.id.imageview_dialog_validator_error_ok)).perform(clickAfterWindowSettled());
        activityScenario.close();
    }

    @Test
    public void testNameAndValueValidationFailed() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        openHeaderEditDialog(getHeader(1));
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("Test\nMore"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("Test\nMore"));
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        assertEquals(2, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(allOf(withText("Header name"), withGridLayoutPosition(1, 0))).check(matches(isDisplayed()));
        onView(allOf(withText("Value contains invalid characters"), withGridLayoutPosition(1, 1))).check(matches(isDisplayed()));
        onView(allOf(withText("Header value"), withGridLayoutPosition(2, 0))).check(matches(isDisplayed()));
        onView(allOf(withText("Value contains invalid characters"), withGridLayoutPosition(2, 1))).check(matches(isDisplayed()));
        onView(withId(R.id.imageview_dialog_validator_error_ok)).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("success"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("success"));
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        assertEquals(0, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        activityScenario.close();
    }

    @Test
    public void testBasicAuthHeaderSecurityConfirmOk() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        openHeaderEditDialog(getHeader(1));
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_basic_auth_username)).perform(replaceText("abc"));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).perform(replaceText("123"));
        onView(withId(R.id.imageview_dialog_basic_auth_ok)).perform(clickAfterWindowSettled());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        assertEquals(2, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.textview_dialog_confirm_message)).check(matches(withText("Confirm security notice")));
        onView(withId(R.id.textview_dialog_confirm_description)).check(matches(withText(containsString("Authorization headers often include credentials"))));
        onView(withId(R.id.imageview_dialog_confirm_ok)).perform(clickAfterWindowSettled());
        onView(isRoot()).perform(waitFor(500));
        assertEquals(0, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        activityScenario.close();
    }

    @Test
    public void testBasicAuthHeaderSecurityConfirmOkScreenRotation() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        openHeaderEditDialog(getHeader(1));
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_basic_auth_username)).perform(replaceText("abc"));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).perform(replaceText("123"));
        onView(withId(R.id.imageview_dialog_basic_auth_ok)).perform(clickAfterWindowSettled());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        rotateScreen(activityScenario);
        assertEquals(2, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.textview_dialog_confirm_message)).check(matches(withText("Confirm security notice")));
        onView(withId(R.id.textview_dialog_confirm_description)).check(matches(withText(containsString("Authorization headers often include credentials"))));
        rotateScreen(activityScenario);
        onView(withId(R.id.imageview_dialog_confirm_ok)).perform(clickAfterWindowSettled());
        onView(isRoot()).perform(waitFor(500));
        assertEquals(0, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        activityScenario.close();
    }

    @Test
    public void testBasicAuthHeaderSecurityConfirmNotShown() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        openHeaderEditDialog(getHeader(1), false);
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_basic_auth_username)).perform(replaceText("abc"));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).perform(replaceText("123"));
        onView(withId(R.id.imageview_dialog_basic_auth_ok)).perform(clickAfterWindowSettled());
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        assertEquals(0, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        activityScenario.close();
    }

    @Test
    public void testBasicAuthHeaderSecurityConfirmNotShownScreenRotation() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        openHeaderEditDialog(getHeader(1), false);
        onView(withId(R.id.checkbox_dialog_header_edit_basic_auth)).perform(clickAfterWindowSettled());
        onView(withId(R.id.edittext_dialog_basic_auth_username)).perform(replaceText("abc"));
        onView(withId(R.id.edittext_dialog_basic_auth_password)).perform(replaceText("123"));
        onView(withId(R.id.imageview_dialog_basic_auth_ok)).perform(clickAfterWindowSettled());
        rotateScreen(activityScenario);
        rotateScreen(activityScenario);
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        assertEquals(0, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        activityScenario.close();
    }

    @Test
    public void testAuthorizationHeaderSecurityConfirmOk() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        openHeaderEditDialog(getHeader(1));
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("Authorization"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("xyz"));
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        assertEquals(2, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.textview_dialog_confirm_message)).check(matches(withText("Confirm security notice")));
        onView(withId(R.id.textview_dialog_confirm_description)).check(matches(withText(containsString("Authorization headers often include credentials"))));
        onView(withId(R.id.imageview_dialog_confirm_ok)).perform(clickAfterWindowSettled());
        onView(isRoot()).perform(waitFor(500));
        assertEquals(0, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        activityScenario.close();
    }

    @Test
    public void testAuthorizationHeaderSecurityConfirmOkScreenRotation() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        openHeaderEditDialog(getHeader(1));
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("Authorization"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("xyz"));
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        rotateScreen(activityScenario);
        assertEquals(2, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.textview_dialog_confirm_message)).check(matches(withText("Confirm security notice")));
        onView(withId(R.id.textview_dialog_confirm_description)).check(matches(withText(containsString("Authorization headers often include credentials"))));
        onView(withId(R.id.imageview_dialog_confirm_ok)).perform(clickAfterWindowSettled());
        rotateScreen(activityScenario);
        onView(isRoot()).perform(waitFor(500));
        assertEquals(0, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        activityScenario.close();
    }

    @Test
    public void testAuthorizationHeaderSecurityConfirmNotShown() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        openHeaderEditDialog(getHeader(1), false);
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("Authorization"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("xyz"));
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        assertEquals(0, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        activityScenario.close();
    }

    @Test
    public void testAuthorizationHeaderSecurityConfirmNotShownScreenRotation() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        openHeaderEditDialog(getHeader(1), false);
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("Authorization"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("xyz"));
        rotateScreen(activityScenario);
        rotateScreen(activityScenario);
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        assertEquals(0, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        activityScenario.close();
    }

    @Test
    public void testAuthorizationHeaderSecurityConfirmCancel() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        openHeaderEditDialog(getHeader(1));
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("Authorization"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("xyz"));
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        assertEquals(2, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.textview_dialog_confirm_message)).check(matches(withText("Confirm security notice")));
        onView(withId(R.id.textview_dialog_confirm_description)).check(matches(withText(containsString("Authorization headers often include credentials"))));
        onView(withId(R.id.imageview_dialog_confirm_cancel)).perform(clickAfterWindowSettled());
        onView(isRoot()).perform(waitFor(500));
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        activityScenario.close();
    }

    @Test
    public void testAuthorizationHeaderSecurityConfirmCancelScreenRotation() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        openHeaderEditDialog(getHeader(1));
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("Authorization"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("xyz"));
        onView(isRoot()).perform(waitFor(500));
        onView(withId(R.id.imageview_dialog_header_edit_ok)).perform(click());
        rotateScreen(activityScenario);
        assertEquals(2, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.textview_dialog_confirm_message)).check(matches(withText("Confirm security notice")));
        onView(withId(R.id.textview_dialog_confirm_description)).check(matches(withText(containsString("Authorization headers often include credentials"))));
        onView(withId(R.id.imageview_dialog_confirm_cancel)).perform(clickAfterWindowSettled());
        rotateScreen(activityScenario);
        onView(isRoot()).perform(waitFor(500));
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        activityScenario.close();
    }

    @Test
    public void testCopyPasteNoOption() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        HeaderEditDialog dialog = openHeaderEditDialog(new Header());
        onView(isRoot()).perform(waitFor(500));
        prepareMockClipboardManager(dialog);
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(longClick());
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(longClick());
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.imageview_dialog_header_edit_cancel)).perform(click());
        activityScenario.close();
    }

    @Test
    public void testCopyPasteNameCancel() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        HeaderEditDialog dialog = openHeaderEditDialog(new Header());
        onView(isRoot()).perform(waitFor(500));
        MockClipboardManager clipboardManager = prepareMockClipboardManager(dialog);
        clipboardManager.putData("abc");
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("test"));
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(longClick());
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.listview_dialog_context_options)).check(matches(withListSize(2)));
        onView(withId(R.id.textview_dialog_context_options_title)).check(matches(withText("Text options")));
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 0))).check(matches(withText("Copy")));
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 1))).check(matches(withText("Paste")));
        onView(withId(R.id.imageview_dialog_context_options_cancel)).perform(clickAfterWindowSettled());
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("test")));
        assertTrue(clipboardManager.hasData());
        assertEquals("abc", clipboardManager.getData());
        onView(withId(R.id.imageview_dialog_header_edit_cancel)).perform(click());
        activityScenario.close();
    }

    @Test
    public void testCopyPasteNameCancelScreenRotation() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        openHeaderEditDialog(new Header());
        onView(isRoot()).perform(waitFor(500));
        rotateScreen(activityScenario);
        MockClipboardManager clipboardManager = prepareMockClipboardManager(getDialog());
        clipboardManager.putData("abc");
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("test"));
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(longClick());
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.listview_dialog_context_options)).check(matches(withListSize(2)));
        onView(withId(R.id.textview_dialog_context_options_title)).check(matches(withText("Text options")));
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 0))).check(matches(withText("Copy")));
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 1))).check(matches(withText("Paste")));
        onView(withId(R.id.imageview_dialog_context_options_cancel)).perform(clickAfterWindowSettled());
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        rotateScreen(activityScenario);
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("test")));
        assertTrue(clipboardManager.hasData());
        assertEquals("abc", clipboardManager.getData());
        onView(withId(R.id.imageview_dialog_header_edit_cancel)).perform(click());
        activityScenario.close();
    }

    @Test
    public void testCopyPasteValueCancel() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        HeaderEditDialog dialog = openHeaderEditDialog(new Header());
        onView(isRoot()).perform(waitFor(500));
        MockClipboardManager clipboardManager = prepareMockClipboardManager(dialog);
        clipboardManager.putData("abc");
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("test"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(longClick());
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.listview_dialog_context_options)).check(matches(withListSize(2)));
        onView(withId(R.id.textview_dialog_context_options_title)).check(matches(withText("Text options")));
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 0))).check(matches(withText("Copy")));
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 1))).check(matches(withText("Paste")));
        onView(withId(R.id.imageview_dialog_context_options_cancel)).perform(clickAfterWindowSettled());
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText("test")));
        assertTrue(clipboardManager.hasData());
        assertEquals("abc", clipboardManager.getData());
        onView(withId(R.id.imageview_dialog_header_edit_cancel)).perform(click());
        activityScenario.close();
    }

    @Test
    public void testCopyPasteValueCancelScreenRotation() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        openHeaderEditDialog(new Header());
        onView(isRoot()).perform(waitFor(500));
        rotateScreen(activityScenario);
        MockClipboardManager clipboardManager = prepareMockClipboardManager(getDialog());
        clipboardManager.putData("abc");
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("test"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(longClick());
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.listview_dialog_context_options)).check(matches(withListSize(2)));
        onView(withId(R.id.textview_dialog_context_options_title)).check(matches(withText("Text options")));
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 0))).check(matches(withText("Copy")));
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 1))).check(matches(withText("Paste")));
        onView(withId(R.id.imageview_dialog_context_options_cancel)).perform(clickAfterWindowSettled());
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        rotateScreen(activityScenario);
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText("test")));
        assertTrue(clipboardManager.hasData());
        assertEquals("abc", clipboardManager.getData());
        onView(withId(R.id.imageview_dialog_header_edit_cancel)).perform(click());
        activityScenario.close();
    }

    @Test
    public void testCopyOptionName() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        HeaderEditDialog dialog = openHeaderEditDialog(new Header());
        onView(isRoot()).perform(waitFor(500));
        MockClipboardManager clipboardManager = prepareMockClipboardManager(dialog);
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("test"));
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(longClick());
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.listview_dialog_context_options)).check(matches(withListSize(1)));
        onView(withId(R.id.textview_dialog_context_options_title)).check(matches(withText("Text options")));
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 0))).check(matches(withText("Copy")));
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 0))).perform(clickAfterWindowSettled());
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("test")));
        assertTrue(clipboardManager.hasData());
        assertEquals("test", clipboardManager.getData());
        onView(withId(R.id.imageview_dialog_header_edit_cancel)).perform(click());
        activityScenario.close();
    }

    @Test
    public void testCopyOptionNameScreenRotation() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        HeaderEditDialog dialog = openHeaderEditDialog(new Header());
        onView(isRoot()).perform(waitFor(500));
        prepareMockClipboardManager(dialog);
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("test"));
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(longClick());
        rotateScreen(activityScenario);
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.listview_dialog_context_options)).check(matches(withListSize(1)));
        onView(withId(R.id.textview_dialog_context_options_title)).check(matches(withText("Text options")));
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 0))).check(matches(withText("Copy")));
        rotateScreen(activityScenario);
        MockClipboardManager clipboardManager = prepareMockClipboardManager(getDialog());
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 0))).perform(clickAfterWindowSettled());
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("test")));
        assertTrue(clipboardManager.hasData());
        assertEquals("test", clipboardManager.getData());
        onView(withId(R.id.imageview_dialog_header_edit_cancel)).perform(click());
        activityScenario.close();
    }

    @Test
    public void testCopyOptionValue() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        HeaderEditDialog dialog = openHeaderEditDialog(new Header());
        onView(isRoot()).perform(waitFor(500));
        MockClipboardManager clipboardManager = prepareMockClipboardManager(dialog);
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("test"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(longClick());
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.listview_dialog_context_options)).check(matches(withListSize(1)));
        onView(withId(R.id.textview_dialog_context_options_title)).check(matches(withText("Text options")));
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 0))).check(matches(withText("Copy")));
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 0))).perform(clickAfterWindowSettled());
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText("test")));
        assertTrue(clipboardManager.hasData());
        assertEquals("test", clipboardManager.getData());
        onView(withId(R.id.imageview_dialog_header_edit_cancel)).perform(click());
        activityScenario.close();
    }

    @Test
    public void testCopyOptionValueScreenRotation() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        HeaderEditDialog dialog = openHeaderEditDialog(new Header());
        onView(isRoot()).perform(waitFor(500));
        prepareMockClipboardManager(dialog);
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("test"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(longClick());
        rotateScreen(activityScenario);
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.listview_dialog_context_options)).check(matches(withListSize(1)));
        onView(withId(R.id.textview_dialog_context_options_title)).check(matches(withText("Text options")));
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 0))).check(matches(withText("Copy")));
        rotateScreen(activityScenario);
        MockClipboardManager clipboardManager = prepareMockClipboardManager(getDialog());
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 0))).perform(clickAfterWindowSettled());
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText("test")));
        assertTrue(clipboardManager.hasData());
        assertEquals("test", clipboardManager.getData());
        onView(withId(R.id.imageview_dialog_header_edit_cancel)).perform(click());
        activityScenario.close();
    }

    @Test
    public void testPasteOptionName() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        HeaderEditDialog dialog = openHeaderEditDialog(new Header());
        onView(isRoot()).perform(waitFor(500));
        MockClipboardManager clipboardManager = prepareMockClipboardManager(dialog);
        clipboardManager.putData("abc");
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText(""));
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(longClick());
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.listview_dialog_context_options)).check(matches(withListSize(1)));
        onView(withId(R.id.textview_dialog_context_options_title)).check(matches(withText("Text options")));
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 0))).check(matches(withText("Paste")));
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 0))).perform(clickAfterWindowSettled());
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("abc")));
        assertTrue(clipboardManager.hasData());
        assertEquals("abc", clipboardManager.getData());
        onView(withId(R.id.imageview_dialog_header_edit_cancel)).perform(click());
        activityScenario.close();
    }

    @Test
    public void testPasteOptionNameScreenRotation() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        HeaderEditDialog dialog = openHeaderEditDialog(new Header());
        onView(isRoot()).perform(waitFor(500));
        MockClipboardManager clipboardManager = prepareMockClipboardManager(dialog);
        clipboardManager.putData("abc");
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText(""));
        rotateScreen(activityScenario);
        clipboardManager = prepareMockClipboardManager(getDialog());
        clipboardManager.putData("abc");
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(longClick());
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.listview_dialog_context_options)).check(matches(withListSize(1)));
        onView(withId(R.id.textview_dialog_context_options_title)).check(matches(withText("Text options")));
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 0))).check(matches(withText("Paste")));
        rotateScreen(activityScenario);
        clipboardManager = prepareMockClipboardManager(getDialog());
        clipboardManager.putData("abc");
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 0))).perform(clickAfterWindowSettled());
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("abc")));
        assertTrue(clipboardManager.hasData());
        assertEquals("abc", clipboardManager.getData());
        onView(withId(R.id.imageview_dialog_header_edit_cancel)).perform(click());
        activityScenario.close();
    }

    @Test
    public void testPasteOptionValue() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        HeaderEditDialog dialog = openHeaderEditDialog(new Header());
        onView(isRoot()).perform(waitFor(500));
        MockClipboardManager clipboardManager = prepareMockClipboardManager(dialog);
        clipboardManager.putData("abc");
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText(""));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(longClick());
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.listview_dialog_context_options)).check(matches(withListSize(1)));
        onView(withId(R.id.textview_dialog_context_options_title)).check(matches(withText("Text options")));
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 0))).check(matches(withText("Paste")));
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 0))).perform(clickAfterWindowSettled());
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText("abc")));
        assertTrue(clipboardManager.hasData());
        assertEquals("abc", clipboardManager.getData());
        onView(withId(R.id.imageview_dialog_header_edit_cancel)).perform(click());
        activityScenario.close();
    }

    @Test
    public void testPasteOptionValueScreenRotation() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        HeaderEditDialog dialog = openHeaderEditDialog(new Header());
        onView(isRoot()).perform(waitFor(500));
        MockClipboardManager clipboardManager = prepareMockClipboardManager(dialog);
        clipboardManager.putData("abc");
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText(""));
        rotateScreen(activityScenario);
        clipboardManager = prepareMockClipboardManager(getDialog());
        clipboardManager.putData("abc");
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(longClick());
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.listview_dialog_context_options)).check(matches(withListSize(1)));
        onView(withId(R.id.textview_dialog_context_options_title)).check(matches(withText("Text options")));
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 0))).check(matches(withText("Paste")));
        rotateScreen(activityScenario);
        clipboardManager = prepareMockClipboardManager(getDialog());
        clipboardManager.putData("abc");
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 0))).perform(clickAfterWindowSettled());
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText("abc")));
        assertTrue(clipboardManager.hasData());
        assertEquals("abc", clipboardManager.getData());
        onView(withId(R.id.imageview_dialog_header_edit_cancel)).perform(click());
        activityScenario.close();
    }

    @Test
    public void testCopyPasteOption() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        HeaderEditDialog dialog = openHeaderEditDialog(new Header());
        onView(isRoot()).perform(waitFor(500));
        MockClipboardManager clipboardManager = prepareMockClipboardManager(dialog);
        clipboardManager.putData("abc");
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("test"));
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(longClick());
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.listview_dialog_context_options)).check(matches(withListSize(2)));
        onView(withId(R.id.textview_dialog_context_options_title)).check(matches(withText("Text options")));
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 0))).check(matches(withText("Copy")));
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 1))).check(matches(withText("Paste")));
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 0))).perform(clickAfterWindowSettled());
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("test")));
        assertTrue(clipboardManager.hasData());
        assertEquals("test", clipboardManager.getData());
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(longClick());
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.listview_dialog_context_options)).check(matches(withListSize(1)));
        onView(withId(R.id.textview_dialog_context_options_title)).check(matches(withText("Text options")));
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 0))).check(matches(withText("Paste")));
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 0))).perform(clickAfterWindowSettled());
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText("test")));
        assertTrue(clipboardManager.hasData());
        assertEquals("test", clipboardManager.getData());
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("abc"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(longClick());
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.listview_dialog_context_options)).check(matches(withListSize(2)));
        onView(withId(R.id.textview_dialog_context_options_title)).check(matches(withText("Text options")));
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 0))).check(matches(withText("Copy")));
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 1))).check(matches(withText("Paste")));
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 0))).perform(clickAfterWindowSettled());
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText("abc")));
        assertTrue(clipboardManager.hasData());
        assertEquals("abc", clipboardManager.getData());
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(longClick());
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.listview_dialog_context_options)).check(matches(withListSize(2)));
        onView(withId(R.id.textview_dialog_context_options_title)).check(matches(withText("Text options")));
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 0))).check(matches(withText("Copy")));
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 1))).check(matches(withText("Paste")));
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 1))).perform(clickAfterWindowSettled());
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("abc")));
        onView(withId(R.id.imageview_dialog_header_edit_cancel)).perform(click());
        activityScenario.close();
    }

    @Test
    public void testCopyPasteOptionScreenRotation() {
        activityScenario = launchSettingsInputActivity(GlobalSettingsActivity.class, getBypassSystemSAFBundle());
        HeaderEditDialog dialog = openHeaderEditDialog(new Header());
        onView(isRoot()).perform(waitFor(500));
        MockClipboardManager clipboardManager = prepareMockClipboardManager(dialog);
        clipboardManager.putData("abc");
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(replaceText("test"));
        rotateScreen(activityScenario);
        clipboardManager = prepareMockClipboardManager(getDialog());
        clipboardManager.putData("abc");
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(longClick());
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.listview_dialog_context_options)).check(matches(withListSize(2)));
        onView(withId(R.id.textview_dialog_context_options_title)).check(matches(withText("Text options")));
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 0))).check(matches(withText("Copy")));
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 1))).check(matches(withText("Paste")));
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 0))).perform(clickAfterWindowSettled());
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("test")));
        assertTrue(clipboardManager.hasData());
        assertEquals("test", clipboardManager.getData());
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(longClick());
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.listview_dialog_context_options)).check(matches(withListSize(1)));
        onView(withId(R.id.textview_dialog_context_options_title)).check(matches(withText("Text options")));
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 0))).check(matches(withText("Paste")));
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 0))).perform(clickAfterWindowSettled());
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText("test")));
        assertTrue(clipboardManager.hasData());
        assertEquals("test", clipboardManager.getData());
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(replaceText("abc"));
        onView(withId(R.id.edittext_dialog_header_edit_value)).perform(longClick());
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.listview_dialog_context_options)).check(matches(withListSize(2)));
        onView(withId(R.id.textview_dialog_context_options_title)).check(matches(withText("Text options")));
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 0))).check(matches(withText("Copy")));
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 1))).check(matches(withText("Paste")));
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 0))).perform(clickAfterWindowSettled());
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.edittext_dialog_header_edit_value)).check(matches(withText("abc")));
        assertTrue(clipboardManager.hasData());
        assertEquals("abc", clipboardManager.getData());
        rotateScreen(activityScenario);
        clipboardManager = prepareMockClipboardManager(getDialog());
        clipboardManager.putData("abc");
        onView(withId(R.id.edittext_dialog_header_edit_name)).perform(longClick());
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.listview_dialog_context_options)).check(matches(withListSize(2)));
        onView(withId(R.id.textview_dialog_context_options_title)).check(matches(withText("Text options")));
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 0))).check(matches(withText("Copy")));
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 1))).check(matches(withText("Paste")));
        onView(allOf(withId(R.id.textview_list_item_context_option_name), withChildDescendantAtPosition(withId(R.id.listview_dialog_context_options), 1))).perform(clickAfterWindowSettled());
        assertEquals(1, getActivity(activityScenario).getSupportFragmentManager().getFragments().size());
        onView(withId(R.id.edittext_dialog_header_edit_name)).check(matches(withText("abc")));
        onView(withId(R.id.imageview_dialog_header_edit_cancel)).perform(click());
        activityScenario.close();
    }

    private MockClipboardManager prepareMockClipboardManager(HeaderEditDialog dialog) {
        MockClipboardManager clipboardManager = new MockClipboardManager();
        clipboardManager.clearData();
        dialog.injectClipboardManager(clipboardManager);
        return clipboardManager;
    }

    private HeaderEditDialog openHeaderEditDialog(Header header) {
        return openHeaderEditDialog(header, true);
    }

    private HeaderEditDialog openHeaderEditDialog(Header header, boolean showConfirmAuthorizationHeaderNotice) {
        HeaderEditDialog headerEditDialog = new HeaderEditDialog();
        Bundle bundle = BundleUtil.bundleToBundle(headerEditDialog.getHeaderKey(), header.toBundle());
        bundle = BundleUtil.integerToBundle(headerEditDialog.getPositionKey(), -1, bundle);
        bundle = BundleUtil.booleanToBundle(headerEditDialog.getShowConfirmAuthorizationHeaderNoticeKey(), showConfirmAuthorizationHeaderNotice, bundle);
        headerEditDialog.setArguments(bundle);
        headerEditDialog.show(getActivity(activityScenario).getSupportFragmentManager(), HeaderEditDialog.class.getName());
        waitUntilTopWindowFocused(500);
        return headerEditDialog;
    }

    private HeaderEditDialog getDialog() {
        return (HeaderEditDialog) getDialog(activityScenario, HeaderEditDialog.class);
    }

    @SuppressWarnings("SameParameterValue")
    private Header getHeader(int number) {
        Header header = new Header();
        header.setNetworkTaskId(-1);
        header.setHeaderType(HeaderType.GENERIC);
        header.setName("Name" + number);
        header.setValue("Value" + number);
        header.setValueValid(true);
        return header;
    }
}
