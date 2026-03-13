package com.example.attendance.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List; 
import java.util.Collection;
import com.example.attendance.entity.LeaveStatus;
import com.example.attendance.entity.PaidLeaveRequest;

public interface PaidLeaveRequestRepository 
        extends JpaRepository<PaidLeaveRequest, Long> {

    long countByUserIdAndStatus(
        String userId,
        LeaveStatus status
    );

    List<PaidLeaveRequest>
    findByUserIdAndStatus(String userId, LeaveStatus status);

    List<PaidLeaveRequest> findByUserIdOrderByStartDateDesc(String userId);

    List<PaidLeaveRequest>
    findByStatus(LeaveStatus status);

    @Query("""
        SELECT COALESCE(SUM(p.days),0)
        FROM PaidLeaveRequest p
        WHERE p.userId = :userId
        AND p.fiscalYear = :fiscalYear
        AND p.status = com.example.attendance.entity.LeaveStatus.APPROVED
    """)
    double sumApprovedDays(
        @Param("userId")String userId,
        @Param("fiscalYear")Integer fiscalYear);

    @Query("""
        SELECT p FROM PaidLeaveRequest p
        WHERE p.userId = :userId
        AND p.status = :status
        AND p.startDate <= :end
        AND p.endDate >= :start
    """)
    List<PaidLeaveRequest> findApprovedLeavesInRange(
        @Param("userId") String userId,
        @Param("status") LeaveStatus status,
        @Param("start") LocalDate start,
        @Param("end") LocalDate end
    );

    @Query("""
        SELECT COALESCE(SUM(p.days), 0)
        FROM PaidLeaveRequest p
        WHERE p.userId = :userId
        AND p.fiscalYear = :fiscalYear
        AND p.status IN :statuses
    """)
    double sumDaysByStatuses(
        @Param("userId") String userId,
        @Param("fiscalYear") Integer fiscalYear,
        @Param("statuses") List<LeaveStatus> statuses
    );

    @Query("""
        SELECT COUNT(p) > 0
        FROM PaidLeaveRequest p
        WHERE p.userId = :userId
        AND p.status IN :statuses
        AND p.startDate <= :endDate
        AND p.endDate >= :startDate
    """)
    boolean existsOverlappingLeave(
        @Param("userId") String userId,
        @Param("statuses") List<LeaveStatus> statuses,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );

    Page<PaidLeaveRequest> findByUserIdOrderByStartDateDesc(String userId, Pageable pageable);

    Page<PaidLeaveRequest> findByUserIdAndStatusNotInOrderByStartDateDesc(
        String userId,
        Collection<LeaveStatus> statuses,
        Pageable pageable
    );
}
