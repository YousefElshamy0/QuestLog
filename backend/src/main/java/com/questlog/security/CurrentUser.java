package com.questlog.security;

import com.questlog.model.Role;
import com.questlog.model.User;
import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * The logged-in user as stored in the HTTP session.
 * Services receive this object to apply role and ownership rules.
 */
public class CurrentUser implements UserDetails, CredentialsContainer {

    private final Long id;
    private final String name;
    private final String email;
    private final Role role;
    private String passwordHash;

    public CurrentUser(Long id, String name, String email, Role role, String passwordHash) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.passwordHash = passwordHash;
    }

    public static CurrentUser from(User user) {
        return new CurrentUser(user.getId(), user.getName(), user.getEmail(), user.getRole(), user.getPasswordHash());
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public Role getRole() {
        return role;
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return email;
    }

    /** Called by Spring Security after login so the hash is not kept in the session. */
    @Override
    public void eraseCredentials() {
        passwordHash = null;
    }
}
