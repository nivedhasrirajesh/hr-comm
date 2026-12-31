package com.hrcommunication.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/** An open request for a new password. HR sees it on the Employees page until it is solved. */
@Getter
@Setter
@Entity
@Table(name = "password_reset_requests")
public class PasswordResetRequest extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;
}
