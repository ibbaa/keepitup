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

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Build;

import net.ibbaa.keepitup.logging.Log;

import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;

public class SignatureUtil {

    // SHA-256 digest of the certificate used to sign the GitHub releases
    private final static String GITHUB_CERTIFICATE_SHA256 = "8d006bf85e3d2d823939a107378358944178ed39e5ab534dbfa028f7cce1e3af";

    public static boolean isSignedWithGitHubKey(Context context) {
        Log.d(SignatureUtil.class.getName(), "isSignedWithGitHubKey");
        return isSignedWith(context, GITHUB_CERTIFICATE_SHA256);
    }

    public static boolean isSignedWith(Context context, String certificateSHA256) {
        Log.d(SignatureUtil.class.getName(), "isSignedWith, certificateSHA256 is " + certificateSHA256);
        List<String> signingCertificates = getSigningCertificatesSHA256(context);
        for (String signingCertificate : signingCertificates) {
            if (signingCertificate.equalsIgnoreCase(certificateSHA256)) {
                Log.d(SignatureUtil.class.getName(), "Signing certificate matches.");
                return true;
            }
        }
        Log.d(SignatureUtil.class.getName(), "No signing certificate matches.");
        return false;
    }

    public static List<String> getSigningCertificatesSHA256(Context context) {
        Log.d(SignatureUtil.class.getName(), "getSigningCertificatesSHA256");
        List<String> certificates = new ArrayList<>();
        try {
            Signature[] signatures = getSignatures(context);
            if (signatures == null) {
                Log.e(SignatureUtil.class.getName(), "No signatures found.");
                return certificates;
            }
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            for (Signature signature : signatures) {
                String certificate = toHex(digest.digest(signature.toByteArray()));
                Log.d(SignatureUtil.class.getName(), "Signing certificate SHA-256 is " + certificate);
                certificates.add(certificate);
            }
        } catch (Exception exc) {
            Log.e(SignatureUtil.class.getName(), "Error reading signing certificates.", exc);
        }
        return certificates;
    }

    // The signature is only used to decide whether a notice is shown, not for any security decision
    @SuppressLint("PackageManagerGetSignatures")
    @SuppressWarnings("deprecation")
    private static Signature[] getSignatures(Context context) throws PackageManager.NameNotFoundException {
        PackageManager packageManager = context.getPackageManager();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            PackageInfo packageInfo = packageManager.getPackageInfo(context.getPackageName(), PackageManager.GET_SIGNING_CERTIFICATES);
            if (packageInfo.signingInfo == null) {
                return null;
            }
            return packageInfo.signingInfo.getApkContentsSigners();
        }
        PackageInfo packageInfo = packageManager.getPackageInfo(context.getPackageName(), PackageManager.GET_SIGNATURES);
        return packageInfo.signatures;
    }

    private static String toHex(byte[] bytes) {
        StringBuilder builder = new StringBuilder();
        for (byte value : bytes) {
            builder.append(String.format("%02x", value));
        }
        return builder.toString();
    }
}
