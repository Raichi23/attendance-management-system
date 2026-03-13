package com.example.attendance.entity;


import jakarta.persistence.*;
import java.time.LocalDate;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class PaidLeaveRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String userId;
    // private LocalDate leaveDate;

    private LocalDate startDate;

    private LocalDate endDate;

    //申請日
    private LocalDate requestDate;

    // FULL / HALF_AM / HALF_PM
    @Enumerated(EnumType.STRING)
    private LeaveType leaveType;
    
    // 申請日数（計算して保存）
    private double days;

    @NotBlank(message = "理由は必須です")
    private String reason;
    
    // PENDING / APPROVED / REJECTED
    @Enumerated(EnumType.STRING)
    private LeaveStatus status; 


    private String approvedBy;


    private Integer fiscalYear;
}
