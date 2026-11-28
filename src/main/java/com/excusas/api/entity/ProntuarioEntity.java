package com.excusas.api.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "prontuarios")
public class ProntuarioEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "excusa_id", nullable = false, unique = true)
    private ExcusaEntity excusa;

    protected ProntuarioEntity() { }

    public ProntuarioEntity(ExcusaEntity excusa) {
        this.excusa = excusa;
    }

    public Long getId() { return id; }
    public ExcusaEntity getExcusa() { return excusa; }
}
