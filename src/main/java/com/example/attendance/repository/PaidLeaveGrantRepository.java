package com.example.attendance.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.attendance.entity.PaidLeaveGrant;

public interface PaidLeaveGrantRepository
        extends JpaRepository<PaidLeaveGrant, Long> {

    Optional<PaidLeaveGrant> 
    findByUserIdAndFiscalYear(String userId, Integer fiscalYear);
}
