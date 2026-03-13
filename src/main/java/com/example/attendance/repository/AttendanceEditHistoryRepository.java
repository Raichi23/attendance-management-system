package com.example.attendance.repository;

import com.example.attendance.entity.AttendanceEditHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AttendanceEditHistoryRepository extends JpaRepository<AttendanceEditHistory, Long> {

    List<AttendanceEditHistory> findByTargetUserIdOrderByEditedAtDesc(String targetUserId);
}