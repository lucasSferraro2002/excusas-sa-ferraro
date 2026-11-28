package com.excusas.api.repository;

import com.excusas.api.entity.ProntuarioEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface ProntuarioRepository extends JpaRepository<ProntuarioEntity, Long> {

    @Modifying
    @Query("delete from ProntuarioEntity p where p.excusa.id in (select e.id from ExcusaEntity e where e.fecha < :limite)")
    int eliminarDeExcusasAnterioresA(@Param("limite") LocalDateTime limite);
}
