package com.school_admin_config_service.dto;

import java.time.LocalDate;

import lombok.Data;

@Data
public class SchoolResponse {

    private String schoolId;
    private String principalName;
    private String schoolName;
    private String username;
    private LocalDate dob;
    private String phone;
    private String email;
    private String status;
}
