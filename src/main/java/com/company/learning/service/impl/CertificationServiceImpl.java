package com.company.learning.service.impl;

import com.company.learning.dto.response.CertificationResponse;
import com.company.learning.exception.ResourceNotFoundException;
import com.company.learning.repository.CertificationRepository;
import com.company.learning.repository.EmployeeRepository;
import com.company.learning.service.CertificationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CertificationServiceImpl implements CertificationService {

    private final CertificationRepository certificationRepository;
    private final EmployeeRepository employeeRepository;

    public CertificationServiceImpl(CertificationRepository certificationRepository, EmployeeRepository employeeRepository) {
        this.certificationRepository = certificationRepository;
        this.employeeRepository = employeeRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CertificationResponse> getCertificationsForEmployee(Long employeeId) {
        if (!employeeRepository.existsById(employeeId)) {
            throw new ResourceNotFoundException("Employee not found with id: " + employeeId);
        }
        return certificationRepository.findByEmployeeId(employeeId).stream()
                .map(c -> new CertificationResponse(
                        c.getId(),
                        c.getEmployee().getId(),
                        c.getEmployee().getFullName(),
                        c.getCourse().getId(),
                        c.getCourse().getTitle(),
                        c.getCertificateCode(),
                        c.getIssuedAt()
                ))
                .collect(Collectors.toList());
    }
}
