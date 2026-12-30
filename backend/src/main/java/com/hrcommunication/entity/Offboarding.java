package com.hrcommunication.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/** Remembers that the access of a person who left was ended. */
@Getter
@Setter
@Entity
@Table(name = "offboardings")
public class Offboarding extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "resignation_id")
    private Resignation resignation;
}
