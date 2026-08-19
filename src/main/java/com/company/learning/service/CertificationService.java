package com.company.learning.service;

import com.company.learning.dto.response.CertificationResponse;

import java.util.List;

public interface CertificationService {
    List<CertificationResponse> getCertificationsForEmployee(Long employeeId);
}
