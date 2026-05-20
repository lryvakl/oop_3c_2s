package com.testing.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

public final class CurrentUser {
    private CurrentUser() {}

    public static Jwt jwt() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        if (a == null || !(a.getPrincipal() instanceof Jwt j)) {
            throw new IllegalStateException("no authenticated jwt");
        }
        return j;
    }

    public static Long id() {
        String sub = jwt().getSubject();
        try { return Long.parseLong(sub); }
        catch (NumberFormatException e) {
            throw new IllegalStateException("jwt sub is not a numeric user id");
        }
    }

    public static String username() {
        String u = jwt().getClaimAsString("username");
        return u != null ? u : jwt().getClaimAsString("preferred_username");
    }
}
