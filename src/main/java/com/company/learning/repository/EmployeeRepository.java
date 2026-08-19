package com.company.learning.repository;

import com.company.learning.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Optional<Employee> findByUserUsername(String username);
    Optional<Employee> findByUser_Id(Long userId);
    boolean existsByEmail(String email);
}
