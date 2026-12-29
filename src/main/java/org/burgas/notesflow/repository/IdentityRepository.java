package org.burgas.notesflow.repository;

import org.burgas.notesflow.dao.identity.Identity;
import org.jspecify.annotations.NonNull;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IdentityRepository extends JpaRepository<Identity, UUID> {

    @Override
    @EntityGraph(value = "identity-entity-graph")
    @NonNull Optional<Identity> findById(@NonNull UUID uuid);

    @Override
    @EntityGraph(value = "identity-entity-graph")
    @NonNull List<Identity> findAll();

    @EntityGraph(value = "identity-entity-graph")
    Optional<Identity> findByEmail(String email);
}
