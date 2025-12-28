package com.labmanagement.infrastructure.persistence;

import com.labmanagement.domain.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    List<User> findByLabId(UUID labId);

    @Query("SELECT u FROM User u WHERE u.lab.id = :labId AND u.status = 'ACTIVE'")
    List<User> findActiveUsersByLabId(@Param("labId") UUID labId);

    @Query("SELECT u FROM User u WHERE u.lab.id = :labId AND LOWER(u.fullName) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<User> findByLabIdAndNameContaining(@Param("labId") UUID labId, @Param("name") String name);

    @Query("SELECT COUNT(u) FROM User u WHERE u.lab.id = :labId")
    long countByLabId(@Param("labId") UUID labId);
}