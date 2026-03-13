package com.example.attendance.service;

import com.example.attendance.entity.LeaveStatus;
import com.example.attendance.entity.LeaveType;
import com.example.attendance.entity.PaidLeaveGrant;
import com.example.attendance.entity.PaidLeaveRequest;
import com.example.attendance.repository.PaidLeaveGrantRepository;
import com.example.attendance.repository.PaidLeaveRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.Year;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class PaidLeaveService {

    private final PaidLeaveRequestRepository repository;
    private final PaidLeaveGrantRepository grantRepository;

    public PaidLeaveService(
        PaidLeaveRequestRepository repository,
        PaidLeaveGrantRepository grantRepository
    ) {
        this.repository = repository;
        this.grantRepository = grantRepository;
    }

    public void apply(String userId, PaidLeaveRequest request) {
        if (request.getStartDate() == null || request.getEndDate() == null) {
            throw new IllegalStateException("開始日と終了日は必須です");
        }
        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new IllegalStateException("終了日は開始日以降にしてください");
        }
        if (request.getLeaveType() == null) {
            throw new IllegalStateException("休暇種別を選択してください");
        }

        // ★追加：半休は1日固定
        if (request.getLeaveType() != LeaveType.FULL
                && !request.getStartDate().equals(request.getEndDate())) {
            throw new IllegalStateException("半休は開始日と終了日を同じ日にしてください");
        }

        boolean existsOverlap = repository.existsOverlappingLeave(
            userId,
            List.of(LeaveStatus.PENDING, LeaveStatus.APPROVED),
            request.getStartDate(),
            request.getEndDate()
        );

        if (existsOverlap) {
            throw new IllegalStateException("すでに同じ期間の休暇申請があります");
        }

        request.setUserId(userId);
        request.setStatus(LeaveStatus.PENDING);
        request.setFiscalYear(Year.now().getValue());
        request.setRequestDate(LocalDate.now());

        double days = calculateDays(request);
        request.setDays(days);

        double remaining = calculateRemainingDays(userId);
        if (days <= 0) throw new IllegalStateException("休暇日数が不正です");
        if (remaining < days) throw new IllegalStateException("有給残日数が不足しています");

        repository.save(request);
    }

    public List<PaidLeaveRequest> findByStatus(LeaveStatus status) {
        return repository.findByStatus(status);
    }

  @Transactional
    public void approve(Long id, String approver) {

        PaidLeaveRequest request =
            repository.findById(id).orElseThrow();

        int fiscalYear = Year.now().getValue();

        if (request.getStatus() != LeaveStatus.PENDING) {
            throw new IllegalStateException("承認待ちではありません");
        }

        PaidLeaveGrant grant =
            grantRepository.findByUserIdAndFiscalYear(request.getUserId(), fiscalYear)
                .orElseThrow(() -> new IllegalStateException("付与データなし"));

        double totalAvailable = grant.getGrantedDays() + grant.getCarryOverDays();

        // 承認前に最新状態でチェック（対象申請以外のPENDING/APPROVED合計）
        double usedOrReservedExceptThis =
            repository.sumDaysByStatuses(
                request.getUserId(),
                fiscalYear,
                List.of(LeaveStatus.APPROVED, LeaveStatus.PENDING)
            ) - request.getDays();

        if (usedOrReservedExceptThis + request.getDays() > totalAvailable) {
            throw new IllegalStateException("残日数不足");
        }

        request.setStatus(LeaveStatus.APPROVED);
        request.setApprovedBy(approver);

        // 明示saveしてもOK（トランザクション内ならなくても反映されることが多いが、分かりやすく）
        repository.save(request);
    }

    @Transactional
    public void reject(Long id, String approver) {
        PaidLeaveRequest request = repository.findById(id).orElseThrow();

        if (request.getStatus() != LeaveStatus.PENDING) {
            throw new IllegalStateException("承認待ちではありません");
        }

        request.setStatus(LeaveStatus.REJECTED);
        request.setApprovedBy(approver);
        repository.save(request);
    }

    private double calculateDays(PaidLeaveRequest request) {

        if (request.getLeaveType() == null) {
            return 0;
        }

        if (request.getLeaveType() == LeaveType.FULL) {
            long diff = ChronoUnit.DAYS.between(
                request.getStartDate(),
                request.getEndDate()
            ) + 1;
            return diff;
        } else {
            return 0.5;
        }
    }

    public List<PaidLeaveRequest> findByUserId(String userId) {
        return repository.findByUserIdOrderByStartDateDesc(userId);
    }

    public double calculateRemainingDays(String userId) {
        PaidLeaveGrant grant = ensureGrantExists(userId); // ★ここが肝

        int fiscalYear = Year.now().getValue();

        double usedOrReserved =
            repository.sumDaysByStatuses(
                userId,
                fiscalYear,
                List.of(LeaveStatus.APPROVED, LeaveStatus.PENDING)
            );

        double totalAvailable = grant.getGrantedDays() + grant.getCarryOverDays();
        return Math.max(0, totalAvailable - usedOrReserved);
    }

    @Transactional
    public PaidLeaveGrant ensureGrantExists(String userId) {
        int fiscalYear = Year.now().getValue();

        return grantRepository.findByUserIdAndFiscalYear(userId, fiscalYear)
            .orElseGet(() -> {
                PaidLeaveGrant g = new PaidLeaveGrant();
                g.setUserId(userId);
                g.setFiscalYear(fiscalYear);

                // 暫定：10日付与・繰越0
                g.setGrantedDays(10.0);
                g.setCarryOverDays(0.0);

                return grantRepository.save(g);
            });
    }

    public Page<PaidLeaveRequest> findLeaveHistoryPage(String userId, Pageable pageable) {
        return repository.findByUserIdAndStatusNotInOrderByStartDateDesc(
            userId,
            List.of(LeaveStatus.CANCELLED),
            pageable
        );
    }

}