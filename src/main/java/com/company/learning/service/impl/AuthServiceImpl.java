package com.company.learning.service.impl;

import com.company.learning.dto.request.LoginRequest;
import com.company.learning.dto.request.RegisterRequest;
import com.company.learning.dto.response.AuthResponse;
import com.company.learning.entity.Employee;
import com.company.learning.entity.Role;
import com.company.learning.entity.User;
import com.company.learning.exception.BadRequestException;
import com.company.learning.exception.ConflictException;
import com.company.learning.repository.EmployeeRepository;
import com.company.learning.repository.UserRepository;
import com.company.learning.security.JwtUtil;
import com.company.learning.service.AuthService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final org.springframework.security.core.userdetails.UserDetailsService userDetailsService;

    public AuthServiceImpl(UserRepository userRepository,
                            EmployeeRepository employeeRepository,
                            PasswordEncoder passwordEncoder,
                            AuthenticationManager authenticationManager,
                            JwtUtil jwtUtil,
                            org.springframework.security.core.userdetails.UserDetailsService userDetailsService) {
        this.userRepository = userRepository;
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new ConflictException("Username '" + request.getUsername() + "' is already taken");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("An account with email '" + request.getEmail() + "' already exists");
        }

        Role role = Role.EMPLOYEE;
        if (request.getRole() != null && !request.getRole().isBlank()) {
            try {
                role = Role.valueOf(request.getRole().trim().toUpperCase());
            } catch (IllegalArgumentException ex) {
                throw new BadRequestException("Invalid role '" + request.getRole() + "'. Accepted values: ADMIN, EMPLOYEE");
            }
        }

        User user = new User(request.getUsername(), request.getEmail(),
                passwordEncoder.encode(request.getPassword()), role);
        user = userRepository.save(user);

        Employee employee = new Employee(request.getFullName(), request.getEmail(), request.getDepartment(), user);
        employee = employeeRepository.save(employee);

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUsername());
        String token = jwtUtil.generateToken(userDetails, role.name());

        return new AuthResponse(token, employee.getId(), user.getUsername(), role.name());
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        } catch (BadCredentialsException ex) {
            throw new BadCredentialsException("Invalid username or password");
        }

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BadCredentialsException("Invalid username or password"));

        Employee employee = employeeRepository.findByUser_Id(user.getId()).orElse(null);

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUsername());
        String token = jwtUtil.generateToken(userDetails, user.getRole().name());

        return new AuthResponse(token, employee != null ? employee.getId() : null, user.getUsername(), user.getRole().name());
    }
}
