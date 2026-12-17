package com.ssg.fanoperations;

import org.junit.Test;
import java.util.Collections;
import static org.junit.Assert.*;

public class NavigationPolicyTest {
    private static final String MODULE = "https://script.google.com/macros/s/example_123/exec";
    private final NavigationPolicy p = new NavigationPolicy(Collections.singleton(MODULE));

    @Test public void registeredModuleAndHomeAllowed() {
        assertTrue(p.allowedTop(NavigationPolicy.HOME, false));
        assertTrue(p.allowedTop(MODULE, false));
        assertTrue(p.allowedTop(MODULE + "?mode=test", true));
        assertFalse(p.allowedTop("https://script.google.com/macros/s/other/exec", true));
    }
    @Test public void insecureAndSpoofedUrlsBlocked() {
        for (String s : new String[] {
            MODULE.replace("https:", "http:"), MODULE.replace("google.com", "google.com.evil.test"),
            MODULE.replace("script.google.com", "script.google.com@evil.test"),
            MODULE.replace("script.google.com", "evil.test@script.google.com"),
            MODULE.replace("script.google.com", "script.google.com:444"),
            "file:///data/private", "content://other/private", "javascript:alert(1)",
            "intent://script.google.com", "https://qmcompressor.github.io/SSG-Fan-Operations/",
            "https://appassets.androidplatform.net/assets/../private",
            "https://script.google.com/macros/s/example_123%2fexec"
        }) assertFalse(s, p.allowedTop(s, true));
    }
    @Test public void redirectOnlyDuringModuleAndExactHost() {
        String redirect = "https://script.googleusercontent.com/macros/echo?user_content_key=example";
        assertFalse(p.allowedTop(redirect, false));
        assertTrue(p.allowedTop(redirect, true));
        assertTrue(p.allowedFrame("https://n-example-script.googleusercontent.com/userCodeAppPanel", true));
        assertFalse(p.allowedFrame("https://n-example-script.googleusercontent.com.evil.test/userCodeAppPanel", true));
        assertFalse(p.allowedFrame("https://evil.test/userCodeAppPanel", true));
        assertFalse(p.allowedTop("https://accounts.google.com/", true));
        assertTrue(NavigationPolicy.isGoogleAccount("https://accounts.google.com/"));
    }
    @Test(expected=IllegalArgumentException.class)
    public void registryRejectsUntrustedEntry() {
        new NavigationPolicy(Collections.singleton("https://example.com"));
    }
}
