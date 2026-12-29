package org.burgas.notesflow.service;

import lombok.RequiredArgsConstructor;
import org.burgas.notesflow.dao.identity.IdentityDetails;
import org.burgas.notesflow.repository.IdentityRepository;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class IdentityDetailsService implements UserDetailsService {

    private final IdentityRepository identityRepository;

    @Override
    @Transactional(readOnly = true)
    public @NonNull UserDetails loadUserByUsername(@NonNull String username) throws UsernameNotFoundException {
        return identityRepository.findByEmail(username)
                .map(IdentityDetails::new)
                .orElseThrow(() -> new UsernameNotFoundException("Identity not found with email: " + username));
    }
}
