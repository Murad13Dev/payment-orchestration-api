package com.payment.orchestration.auth.security;

import com.payment.orchestration.admin.entity.AdminUser;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

@Getter
@RequiredArgsConstructor
public class AdminUserDetails implements UserDetails {

    private final AdminUser adminUser;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        Set<GrantedAuthority> authorities = new HashSet<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_" + adminUser.getRole().name()));
        adminUser.getRole().getPermissions().forEach(p ->
                authorities.add(new SimpleGrantedAuthority(p.name())));
        return authorities;
    }

    @Override public String getPassword()              { return adminUser.getPasswordHash(); }
    @Override public String getUsername()              { return adminUser.getEmail(); }
    @Override public boolean isAccountNonExpired()     { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isAccountNonLocked()      { return adminUser.isActive(); }
    @Override public boolean isEnabled()               { return adminUser.isActive(); }
}
