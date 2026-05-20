package com.testing.security;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public class RoleClaimAuthoritiesConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

    @Override
    public Collection<GrantedAuthority> convert(Jwt jwt) {
        List<GrantedAuthority> auths = new ArrayList<>();
        String role = jwt.getClaimAsString("role");
        if (role != null && !role.isBlank()) {
            auths.add(new SimpleGrantedAuthority("ROLE_" + role));
        }
        Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
        if (realmAccess != null && realmAccess.get("roles") instanceof Collection<?> roles) {
            for (Object r : roles) {
                String s = String.valueOf(r).toUpperCase();
                if (s.equals("TEACHER") || s.equals("STUDENT")) {
                    auths.add(new SimpleGrantedAuthority("ROLE_" + s));
                }
            }
        }
        return auths;
    }
}
