package com.excusas.api.repository;

import com.excusas.api.entity.ExcusaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface ExcusaRepository extends JpaRepository<ExcusaEntity, Long>, JpaSpecificationExecutor<ExcusaEntity> {

    @Modifying
    @Query("delete from ExcusaEntity e where e.fecha < :limite")
    int eliminarAnterioresA(@Param("limite") LocalDateTime limite);
}
