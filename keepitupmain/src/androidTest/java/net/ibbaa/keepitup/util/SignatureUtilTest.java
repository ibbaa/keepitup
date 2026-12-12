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

package net.ibbaa.keepitup.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.SmallTest;

import net.ibbaa.keepitup.test.mock.TestRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

@SmallTest
@RunWith(AndroidJUnit4.class)
@SuppressWarnings({"SequencedCollectionMethodCanBeUsed"})
public class SignatureUtilTest {

    @Test
    public void testGetSigningCertificatesSHA256() {
        List<String> certificates = SignatureUtil.getSigningCertificatesSHA256(TestRegistry.getContext());
        assertEquals(1, certificates.size());
        assertTrue(certificates.get(0).matches("[0-9a-f]{64}"));
    }

    @Test
    public void testIsSignedWith() {
        String certificate = SignatureUtil.getSigningCertificatesSHA256(TestRegistry.getContext()).get(0);
        assertTrue(SignatureUtil.isSignedWith(TestRegistry.getContext(), certificate));
        assertTrue(SignatureUtil.isSignedWith(TestRegistry.getContext(), certificate.toUpperCase()));
        assertFalse(SignatureUtil.isSignedWith(TestRegistry.getContext(), "0000000000000000000000000000000000000000000000000000000000000000"));
        assertFalse(SignatureUtil.isSignedWith(TestRegistry.getContext(), ""));
    }

    @Test
    public void testIsSignedWithGitHubKey() {
        assertFalse(SignatureUtil.isSignedWithGitHubKey(TestRegistry.getContext()));
    }
}
