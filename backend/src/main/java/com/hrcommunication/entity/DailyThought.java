package com.hrcommunication.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "daily_thoughts")
public class DailyThought extends BaseEntity {

    private String content;
    private String author;
    private LocalDate thoughtDate;
}
