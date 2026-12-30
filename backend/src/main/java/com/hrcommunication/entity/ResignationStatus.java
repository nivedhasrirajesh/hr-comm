package com.hrcommunication.entity;

public enum ResignationStatus {
    PENDING_MANAGER, PENDING_HR, APPROVED, REJECTED;

    public boolean isOpen() {
        return this == PENDING_MANAGER || this == PENDING_HR;
    }
}
