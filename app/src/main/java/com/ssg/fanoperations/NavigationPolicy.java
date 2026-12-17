package com.ssg.fanoperations;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/** URL validation independent of Android, covered by local unit tests. */
final class NavigationPolicy {
    static final String HOME = "https://appassets.androidplatform.net/assets/om-next.html";
    static final String REGISTRY = "https://appassets.androidplatform.net/assets/modules.json";
    private final Set<String> modulePaths;

    NavigationPolicy(Set<String> urls) {
        Set<String> paths = new HashSet<>();
        for (String url : urls) {
            URI u = https(url);
            if (u == null || !"script.google.com".equalsIgnoreCase(u.getHost())
                    || !u.getRawPath().matches("/macros/s/[A-Za-z0-9_-]+/exec")
                    || u.getRawQuery() != null || u.getRawFragment() != null
                    || !paths.add(u.getRawPath())) {
                throw new IllegalArgumentException("Invalid or duplicate module URL");
            }
        }
        if (paths.isEmpty()) throw new IllegalArgumentException("Empty module registry");
        modulePaths = Collections.unmodifiableSet(paths);
    }

    static URI https(String value) {
        if (value == null) return null;
        try {
            URI u = new URI(value);
            if (!"https".equalsIgnoreCase(u.getScheme()) || u.getHost() == null
                    || u.getRawUserInfo() != null || (u.getPort() != -1 && u.getPort() != 443)
                    || u.getRawAuthority().indexOf('@') >= 0) return null;
            return u;
        } catch (URISyntaxException e) {
            return null;
        }
    }

    boolean isModule(String value) {
        URI u = https(value);
        return u != null && "script.google.com".equalsIgnoreCase(u.getHost())
                && modulePaths.contains(u.getRawPath());
    }

    static boolean isGoogleAccount(String value) {
        URI u = https(value);
        return u != null && "accounts.google.com".equalsIgnoreCase(u.getHost());
    }

    static boolean isScriptContent(String value) {
        URI u = https(value);
        if (u == null) return false;
        String host = u.getHost().toLowerCase(java.util.Locale.ROOT);
        String path = u.getRawPath();
        return ("script.googleusercontent.com".equals(host) && "/macros/echo".equals(path))
                || (host.matches("[a-z0-9-]+-script\\.googleusercontent\\.com")
                    && "/userCodeAppPanel".equals(path));
    }

    boolean allowedTop(String value, boolean moduleActive) {
        return HOME.equals(value) || isModule(value) || (moduleActive && isScriptContent(value));
    }

    boolean allowedFrame(String value, boolean moduleActive) {
        return moduleActive && (isModule(value) || isScriptContent(value));
    }
}
