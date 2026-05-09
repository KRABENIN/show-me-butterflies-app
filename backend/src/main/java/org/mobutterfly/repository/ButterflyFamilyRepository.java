package org.mobutterfly.repository;

import org.mobutterfly.model.ButterflyFamily;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ButterflyFamilyRepository extends JpaRepository<ButterflyFamily, Long> {
    Optional<ButterflyFamily> findByFamilyNameIgnoreCase(String familyName);
}