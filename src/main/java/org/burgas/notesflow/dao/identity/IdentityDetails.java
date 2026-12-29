package org.burgas.notesflow.dao.identity;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public record IdentityDetails(Identity identity) implements UserDetails {

    public UUID getId() {
        return identity.getId();
    }

    @Override
    public @NonNull Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(identity.getAuthority().name()));
    }

    @Override
    public @Nullable String getPassword() {
        return identity.getPassword();
    }

    @Override
    public @NonNull String getUsername() {
        return identity.getEmail();
    }

    @Override
    public boolean isEnabled() {
        return Boolean.TRUE.equals(identity.getStatus());
    }
}
