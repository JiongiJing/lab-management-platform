package com.labmanagement.infrastructure.persistence;

import com.labmanagement.domain.model.Material;
import com.labmanagement.domain.enums.MaterialType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MaterialRepository extends JpaRepository<Material, UUID> {

    Optional<Material> findByIdAndDeletedAtIsNull(UUID id);

    List<Material> findByLabIdAndDeletedAtIsNull(UUID labId);

    Page<Material> findByLabIdAndDeletedAtIsNull(UUID labId, Pageable pageable);

    List<Material> findByOwnerIdAndDeletedAtIsNull(UUID ownerId);

    @Query("SELECT m FROM Material m WHERE m.lab.id = :labId AND m.materialType = :type AND m.deletedAt IS NULL")
    List<Material> findByLabIdAndType(@Param("labId") UUID labId, @Param("type") MaterialType type);

    @Query("SELECT m FROM Material m WHERE m.lab.id = :labId AND m.status = :status AND m.deletedAt IS NULL")
    List<Material> findByLabIdAndStatus(@Param("labId") UUID labId, @Param("status") String status);

    @Query("SELECT m FROM Material m WHERE m.lab.id = :labId AND :tag MEMBER OF m.tags AND m.deletedAt IS NULL")
    List<Material> findByLabIdAndTag(@Param("labId") UUID labId, @Param("tag") String tag);

    @Query("SELECT m FROM Material m WHERE m.lab.id = :labId AND LOWER(m.title) LIKE LOWER(CONCAT('%', :keyword, '%')) AND m.deletedAt IS NULL")
    List<Material> searchByTitle(@Param("labId") UUID labId, @Param("keyword") String keyword);

    @Query("SELECT m FROM Material m WHERE m.lab.id = :labId AND " +
           "(LOWER(m.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(m.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           ":keyword MEMBER OF m.tags) AND m.deletedAt IS NULL")
    List<Material> searchByKeyword(@Param("labId") UUID labId, @Param("keyword") String keyword);

    @Query("SELECT COUNT(m) FROM Material m WHERE m.lab.id = :labId AND m.deletedAt IS NULL")
    long countByLabId(@Param("labId") UUID labId);

    @Query("SELECT COUNT(m) FROM Material m WHERE m.lab.id = :labId AND m.materialType = :type AND m.deletedAt IS NULL")
    long countByLabIdAndType(@Param("labId") UUID labId, @Param("type") MaterialType type);

    @Query("SELECT m FROM Material m WHERE m.lab.id = :labId AND m.createdAt >= :startDate AND m.createdAt <= :endDate AND m.deletedAt IS NULL")
    List<Material> findByLabIdAndCreatedAtBetween(
            @Param("labId") UUID labId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    @Query("SELECT m FROM Material m WHERE m.lab.id = :labId AND m.owner.id = :ownerId AND m.deletedAt IS NULL")
    List<Material> findByLabIdAndOwnerId(
            @Param("labId") UUID labId,
            @Param("ownerId") UUID ownerId);

    // 查找需要归档的材料（超过保留期限）
    @Query("SELECT m FROM Material m WHERE m.lab.id = :labId AND " +
           "((m.materialType = 'PAPER' AND m.createdAt < :paperRetentionDate) OR " +
           "(m.materialType = 'PROJECT' AND m.createdAt < :projectRetentionDate)) AND " +
           "m.status != 'ARCHIVED' AND m.deletedAt IS NULL")
    List<Material> findMaterialsNeedingArchival(
            @Param("labId") UUID labId,
            @Param("paperRetentionDate") LocalDateTime paperRetentionDate,
            @Param("projectRetentionDate") LocalDateTime projectRetentionDate);
}