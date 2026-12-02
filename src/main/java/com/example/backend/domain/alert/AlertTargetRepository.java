package com.example.backend.domain.alert;

import com.example.backend.domain.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AlertTargetRepository extends JpaRepository<User, Long> {

    @Query("""
            SELECT u.hp
            FROM User u, Facility f
            JOIN f.zone z
            WHERE f.id = :facilityId
              AND u.siteId = z.site.id
              AND upper(u.role) = 'SITE_MANAGER'
              AND u.hp IS NOT NULL
            """)
    List<Long> findSiteManagerPhones(@Param("facilityId") Long facilityId);

    @Query("""
            SELECT trim(concat(coalesce(z.name, ''), ' ', coalesce(f.name, '')))
            FROM Facility f
            LEFT JOIN f.zone z
            WHERE f.id = :facilityId
            """)
    Optional<String> findPlaceName(@Param("facilityId") Long facilityId);
}
