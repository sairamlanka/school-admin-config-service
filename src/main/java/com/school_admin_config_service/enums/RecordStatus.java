package com.school_admin_config_service.enums;


public enum RecordStatus {

    ACTIVE,     // Usable for all operations
    INACTIVE,   // Soft-deleted / blocked
    ARCHIVED    // Historical, read-only
}
