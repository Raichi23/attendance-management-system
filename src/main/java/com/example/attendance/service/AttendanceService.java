package com.example.attendance.service;

import com.example.attendance.DTO.AttendanceAdjustForm;
import com.example.attendance.DTO.AttendanceRow;
import com.example.attendance.DTO.AttendanceView;
import com.example.attendance.DTO.MonthlySummary;
import com.example.attendance.DTO.ClosingPeriod;
import com.example.attendance.entity.AttendanceEditHistory;
import com.example.attendance.entity.User;
import com.example.attendance.entity.Attendance;
import com.example.attendance.entity.AttendanceStatus;
import com.example.attendance.entity.LeaveStatus;
import com.example.attendance.entity.PaidLeaveRequest;
import com.example.attendance.entity.WorkCalendar;
import com.example.attendance.entity.WorkSchedule;
import com.example.attendance.repository.AttendanceEditHistoryRepository;
import com.example.attendance.repository.UserRepository;
import com.example.attendance.repository.AttendanceRepository;
import com.example.attendance.repository.PaidLeaveRequestRepository;
import com.example.attendance.repository.WorkCalendarRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.time.ZoneId;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 勤怠業務ロジック
 */
@Service
public class AttendanceService {

    // @Autowired
    private final AttendanceRepository repository;
    private final PaidLeaveRequestRepository paidLeaveRequestRepository ;
    private final UserRepository userRepository;
    private final WorkCalendarRepository workCalendarRepository;
    private final AttendanceEditHistoryRepository attendanceEditHistoryRepository;
    private static final ZoneId ZONE = ZoneId.of("Asia/Tokyo");

    
    public AttendanceService(
            AttendanceRepository repository,
            PaidLeaveRequestRepository paidrepository,
            UserRepository userRepository,
            WorkCalendarRepository workCalendarRepository,
            AttendanceEditHistoryRepository attendanceEditHistoryRepository) {
        this.repository = repository;
        this.paidLeaveRequestRepository = paidrepository;
        this.userRepository = userRepository;
        this.workCalendarRepository = workCalendarRepository;
        this.attendanceEditHistoryRepository = attendanceEditHistoryRepository;
    }   

    /**
     * 出勤処理
     * ・同日に既にデータがあれば登録しない
     */
    @Transactional
    public CheckInResult checkIn(String userId) {

        LocalDate today = getToday();

        // 今日の勤怠データを取得
        Optional<Attendance> existingAttendance = repository.findByUserIdAndWorkDate(userId, today);

        if (existingAttendance.isPresent()) {
            // 同日データが既にある
            return CheckInResult.ALREADY_WORKING;
        }

        // 新規勤怠作成
        Attendance attendance = new Attendance();
        attendance.setUserId(userId);
        attendance.setStartTime(LocalDateTime.now(ZONE));
        attendance.setWorkDate(today);
        attendance.setStatus(AttendanceStatus.WORKING);

        repository.save(attendance);

        return CheckInResult.SUCCESS;
    }

    @Transactional
    public void startBreak(String userId) {
        Attendance a = getTodayAttendanceOrThrow(userId);

        if (a.getStartTime() == null) {
            throw new IllegalStateException("出勤していません");
        }
        if (a.getEndTime() != null) {
            throw new IllegalStateException("すでに退勤済みです");
        }
        if (a.getStatus() == AttendanceStatus.ON_BREAK) {
            throw new IllegalStateException("すでに休憩中です");
        }
        if (a.getStatus() == AttendanceStatus.OUTING) {
            throw new IllegalStateException("外出中は休憩開始できません");
        }
        if (a.getStatus() == AttendanceStatus.FINISHED) {
            throw new IllegalStateException("すでに退勤済みです");
        }

        a.setBreakStart(LocalDateTime.now(ZONE));
        a.setBreakEnd(null);
        a.setStatus(AttendanceStatus.ON_BREAK);
        repository.save(a);
    }

    @Transactional
    public void endBreak(String userId) {
        Attendance a = getTodayAttendanceOrThrow(userId);

        if (a.getEndTime() != null) {
            throw new IllegalStateException("すでに退勤済みです");
        }
        if (a.getStatus() != AttendanceStatus.ON_BREAK) {
            throw new IllegalStateException("休憩中ではありません");
        }
        if (a.getBreakStart() == null) {
            throw new IllegalStateException("休憩開始が記録されていません");
        }

        a.setBreakEnd(LocalDateTime.now(ZONE));
        a.setStatus(AttendanceStatus.WORKING);
        repository.save(a);
    }

    @Transactional
    public void startOuting(String userId) {
        Attendance a = getTodayAttendanceOrThrow(userId);

        if (a.getStartTime() == null) {
            throw new IllegalStateException("出勤していません");
        }
        if (a.getEndTime() != null) {
            throw new IllegalStateException("すでに退勤済みです");
        }
        if (a.getStatus() == AttendanceStatus.OUTING) {
            throw new IllegalStateException("すでに外出中です");
        }
        if (a.getStatus() == AttendanceStatus.ON_BREAK) {
            throw new IllegalStateException("休憩中は外出できません");
        }
        if (a.getStatus() != AttendanceStatus.WORKING) {
            throw new IllegalStateException("勤務中のみ外出できます");
        }

        a.setOutingStart(LocalDateTime.now(ZONE));
        a.setOutingEnd(null);
        a.setStatus(AttendanceStatus.OUTING);
        repository.save(a);
    }

    @Transactional
    public void endOuting(String userId) {
        Attendance a = getTodayAttendanceOrThrow(userId);

        if (a.getEndTime() != null) {
            throw new IllegalStateException("すでに退勤済みです");
        }
        if (a.getStatus() != AttendanceStatus.OUTING) {
            throw new IllegalStateException("外出中ではありません");
        }
        if (a.getOutingStart() == null) {
            throw new IllegalStateException("外出開始が記録されていません");
        }

        a.setOutingEnd(LocalDateTime.now(ZONE));
        a.setStatus(AttendanceStatus.WORKING);
        repository.save(a);
    }

    /**
     * 退勤処理
     * ・出勤中データがある場合のみ退勤時間を記録
     */
    @Transactional
    public CheckOutResult checkOut(String userId) {

        Optional<Attendance> attendanceOpt =
            repository.findByUserIdAndWorkDate(userId, getToday());

        if (attendanceOpt.isEmpty()) {
            return CheckOutResult.NOT_WORKING;
        }

        Attendance attendance = attendanceOpt.get();

        if (attendance.getEndTime() != null) {
            return CheckOutResult.ALREADY_CHECKED_OUT;
        }

        if (attendance.getStatus() == AttendanceStatus.ON_BREAK) {
            return CheckOutResult.ON_BREAK;
        }

        if (attendance.getStatus() == AttendanceStatus.OUTING) {
            return CheckOutResult.OUTING;
        }

        attendance.setEndTime(LocalDateTime.now(ZONE));
        attendance.setStatus(AttendanceStatus.FINISHED);
        repository.save(attendance);

        return CheckOutResult.SUCCESS;
    }
    // 最新の勤怠を取得（表示用）
    public Optional<Attendance> getLatestAttendance(String userId) {
        return repository.findByUserIdAndWorkDate(userId, getToday());
    }
    
    public List<AttendanceView> getAttendanceList(String userId) {
        List<Attendance> list = repository.findByUserIdOrderByStartTimeDesc(userId);

        return list.stream()
                .map(this::toView)
                .toList();
    }

    public ClosingPeriod getClosingPeriodForUser(String userId, YearMonth ym) {
        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalStateException("ユーザーが存在しません"));

        return calculateClosingPeriod(ym, user.getClosingDay());
    }

    public List<AttendanceRow> getMonthlyRows(String userId, YearMonth ym) {

        List<AttendanceRow> rows = new ArrayList<>();

        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalStateException("ユーザーが存在しません"));

        WorkSchedule schedule = user.getWorkSchedule();

        ClosingPeriod period = calculateClosingPeriod(ym, user.getClosingDay());
        LocalDate start = period.getStartDate();
        LocalDate end = period.getEndDate();

        List<Attendance> attendances =
                repository.findByUserIdAndWorkDateBetween(userId, start, end);

        Map<LocalDate, Attendance> map =
            attendances.stream()
                .collect(Collectors.toMap(
                    Attendance::getWorkDate,
                    Function.identity()
                ));

        LocalDate current = start;

        while (!current.isAfter(end)) {

            AttendanceRow row = new AttendanceRow();

            // その日が休日かどうか、休日名をセット
            boolean holiday = isHoliday(current);
            row.setHoliday(holiday);
            row.setHolidayName(getHolidayName(current));

            // 勤務形態があれば所定情報をセット
            if (schedule != null) {
                row.setWorkScheduleName(schedule.getName());
                row.setScheduledStart(schedule.getStartTime());
                row.setScheduledEnd(schedule.getEndTime());
            } else {
                row.setWorkScheduleName("-");
            }

            // 日付・曜日をセット
            row.setDate(current);
            row.setWeekday(
                current.getDayOfWeek().getDisplayName(
                    TextStyle.SHORT,
                    Locale.JAPAN
                )
            );

            Attendance attendance = map.get(current);

            if (attendance != null) {

                // 表示・計算に使う有効時刻（修正後優先）
                LocalDateTime effectiveStart = getEffectiveStartTime(attendance);
                LocalDateTime effectiveEnd = getEffectiveEndTime(attendance);

                // ID
                row.setAttendanceId(attendance.getId());

                // 勤怠状態
                row.setStatus(
                    attendance.getStatus() != null
                        ? convertStatus(attendance.getStatus().name())
                        : "-"
                );

                // 一覧表示用の出勤/退勤は修正後優先
                row.setCheckIn(
                    effectiveStart != null
                        ? effectiveStart.toLocalTime()
                        : null
                );

                row.setCheckOut(
                    effectiveEnd != null
                        ? effectiveEnd.toLocalTime()
                        : null
                );

                // 実際の休憩/外出時刻
                row.setBreakStart(
                    attendance.getBreakStart() != null
                        ? attendance.getBreakStart().toLocalTime()
                        : null
                );

                row.setBreakEnd(
                    attendance.getBreakEnd() != null
                        ? attendance.getBreakEnd().toLocalTime()
                        : null
                );

                row.setOutingStart(
                    attendance.getOutingStart() != null
                        ? attendance.getOutingStart().toLocalTime()
                        : null
                );

                row.setOutingEnd(
                    attendance.getOutingEnd() != null
                        ? attendance.getOutingEnd().toLocalTime()
                        : null
                );

                // 修正後時刻は別列にも出す
                row.setAdjustedCheckIn(
                    attendance.getAdjustedStartTime() != null
                        ? attendance.getAdjustedStartTime().toLocalTime()
                        : null
                );

                row.setAdjustedCheckOut(
                    attendance.getAdjustedEndTime() != null
                        ? attendance.getAdjustedEndTime().toLocalTime()
                        : null
                );

                row.setAdjustReason(
                    attendance.getAdjustReason() != null
                        ? attendance.getAdjustReason()
                        : "-"
                );

                // 出勤・退勤の両方がある場合のみ勤務系を計算
                if (effectiveStart != null && effectiveEnd != null) {

                    // 実勤務時間（修正後時刻優先 + 休憩/外出控除）
                    long actualMinutes = calculateActualWorkMinutes(attendance, schedule);
                    row.setWorkTime(format(actualMinutes));

                    // 深夜時間（修正後時刻優先）
                    long nightMinutes = calculateActualNightMinutes(
                        effectiveStart,
                        effectiveEnd,
                        attendance
                    );

                    if (nightMinutes > 0) {
                        row.setNightWorkTime(format(nightMinutes));
                    } else {
                        row.setNightWorkTime("-");
                    }

                    // 休日勤務・休日深夜
                    if (holiday) {
                        row.setHolidayWorkTime(format(actualMinutes));

                        if (nightMinutes > 0) {
                            row.setHolidayNightWorkTime(format(nightMinutes));
                        } else {
                            row.setHolidayNightWorkTime("-");
                        }
                    } else {
                        row.setHolidayWorkTime("-");
                        row.setHolidayNightWorkTime("-");
                    }

                    // 勤務形態がある場合だけ遅刻・早退・残業を計算
                    if (schedule != null) {

                        // 遅刻 = 実出勤 > 所定出勤
                        LocalTime actualIn = effectiveStart.toLocalTime();
                        if (actualIn.isAfter(schedule.getStartTime())) {
                            long lateMinutes = Duration.between(
                                schedule.getStartTime(),
                                actualIn
                            ).toMinutes();
                            row.setLateTime(format(lateMinutes));
                        } else {
                            row.setLateTime("-");
                        }

                        // 早退 = 実退勤 < 所定退勤
                        LocalTime actualOut = effectiveEnd.toLocalTime();
                        if (actualOut.isBefore(schedule.getEndTime())) {
                            long earlyMinutes = Duration.between(
                                actualOut,
                                schedule.getEndTime()
                            ).toMinutes();
                            row.setEarlyLeaveTime(format(earlyMinutes));
                        } else {
                            row.setEarlyLeaveTime("-");
                        }

                        // 所定勤務時間 = 所定退勤 - 所定出勤 - 所定休憩
                        long scheduledMinutes = Duration.between(
                            schedule.getStartTime(),
                            schedule.getEndTime()
                        ).toMinutes() - schedule.getBreakMinutes();

                        // 残業 = 実勤務時間 - 所定勤務時間
                        long overtimeMinutes = actualMinutes - scheduledMinutes;
                        if (overtimeMinutes > 0) {
                            row.setOvertimeTime(format(overtimeMinutes));
                        } else {
                            row.setOvertimeTime("-");
                        }

                    } else {
                        row.setLateTime("-");
                        row.setEarlyLeaveTime("-");
                        row.setOvertimeTime("-");
                    }

                } else {
                    // 出退勤が揃っていない日は計算不能
                    row.setWorkTime("-");
                    row.setLateTime("-");
                    row.setEarlyLeaveTime("-");
                    row.setOvertimeTime("-");
                    row.setNightWorkTime("-");
                    row.setHolidayWorkTime("-");
                    row.setHolidayNightWorkTime("-");
                }

            } else {
                // その日に勤怠データがない場合
                row.setStatus("-");
                row.setWorkTime("-");
                row.setNightWorkTime("-");
                row.setHolidayWorkTime("-");
                row.setHolidayNightWorkTime("-");
                row.setLateTime("-");
                row.setEarlyLeaveTime("-");
                row.setOvertimeTime("-");
                row.setAdjustReason("-");
            }

            rows.add(row);
            current = current.plusDays(1);
        }

        return rows;
    }

    public MonthlySummary getMonthlySummary(String userId, YearMonth yearMonth) {

        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalStateException("ユーザーが存在しません"));

        WorkSchedule schedule = user.getWorkSchedule();

        ClosingPeriod period = calculateClosingPeriod(yearMonth, user.getClosingDay());
        LocalDate start = period.getStartDate();
        LocalDate end = period.getEndDate();

        List<Attendance> attendances =
                repository.findByUserIdAndWorkDateBetween(
                        userId,
                        start,
                        end
                );

        int workDays = 0;
        long totalMinutes = 0;
        long overtimeMinutes = 0;
        long nightWorkMinutes = 0;
        long holidayWorkMinutes = 0;
        long holidayNightWorkMinutes = 0;

        for (Attendance attendance : attendances) {

            // 修正後時刻優先
            LocalDateTime effectiveStart = getEffectiveStartTime(attendance);
            LocalDateTime effectiveEnd = getEffectiveEndTime(attendance);

            // 出勤・退勤が揃っている日だけ集計
            if (effectiveStart != null && effectiveEnd != null) {

                workDays++;

                // 実勤務時間（修正後時刻優先 + 休憩/外出控除）
                long minutes = calculateActualWorkMinutes(attendance, schedule);
                totalMinutes += minutes;

                // 深夜時間
                long nightMinutes = calculateActualNightMinutes(
                    effectiveStart,
                    effectiveEnd,
                    attendance
                );
                nightWorkMinutes += nightMinutes;

                // 残業（勤務形態がある場合のみ）
                if (schedule != null) {
                    long scheduledMinutes = Duration.between(
                        schedule.getStartTime(),
                        schedule.getEndTime()
                    ).toMinutes() - schedule.getBreakMinutes();

                    long overtime = minutes - scheduledMinutes;
                    if (overtime > 0) {
                        overtimeMinutes += overtime;
                    }
                }

                // 休日勤務
                if (isHoliday(attendance.getWorkDate())) {
                    holidayWorkMinutes += minutes;
                    holidayNightWorkMinutes += nightMinutes;
                }
            }
        }

        // 承認済み有給
        List<PaidLeaveRequest> approvedLeaves =
            paidLeaveRequestRepository.findApprovedLeavesInRange(
                userId,
                LeaveStatus.APPROVED,
                start,
                end
            );

        int paidLeaveDays = approvedLeaves.size();

        return new MonthlySummary(
                workDays,
                totalMinutes,
                overtimeMinutes,
                paidLeaveDays,
                nightWorkMinutes,
                holidayWorkMinutes,
                holidayNightWorkMinutes,
                start,
                end,
                user.getClosingDay()
        );
    }

    private Attendance getTodayAttendanceOrThrow(String userId) {
        return repository.findByUserIdAndWorkDate(userId, getToday())
            .orElseThrow(() -> new IllegalStateException("本日の勤怠がありません"));
    }

    /**
     * 休日名を取得する
     *
     * 例:
     * - 土曜日
     * - 日曜日
     * - 祝日（将来手動登録）
     * - 会社休日（将来手動登録）
     */
    private String getHolidayName(LocalDate date) {

        Optional<WorkCalendar> calendarOpt =
            workCalendarRepository.findByTargetDate(date);

        if (calendarOpt.isPresent()) {
            WorkCalendar calendar = calendarOpt.get();

            if (calendar.isWorkingDay()) {
                return "-";
            }

            return calendar.getHolidayName() != null
                ? calendar.getHolidayName()
                : "休日";
        }

        // 未登録時は土日だけ簡易名を返す
        int day = date.getDayOfWeek().getValue();
        if (day == 6) {
            return "土曜日";
        }
        if (day == 7) {
            return "日曜日";
        }

        return "-";
    }

    public List<AttendanceEditHistory> getEditHistories(String userId) {
        return attendanceEditHistoryRepository.findByTargetUserIdOrderByEditedAtDesc(userId);
    }   

    /**
     * 勤怠修正
     * - 対象日をもとに勤怠を取得
     * - 修正出勤/修正退勤は「時刻のみ」受け取り、対象日と結合して保存
     * - 修正前後を履歴テーブルに保存
     */
    @Transactional
    public void updateAttendanceRecord(String userId, String editedBy, AttendanceAdjustForm form) {

        if (form.getWorkDate() == null || form.getWorkDate().isBlank()) {
            throw new IllegalArgumentException("修正対象日を入力してください");
        }

        LocalDate workDate = LocalDate.parse(form.getWorkDate());

        Attendance attendance = repository.findByUserIdAndWorkDate(userId, workDate)
            .orElseThrow(() -> new IllegalArgumentException("指定日の勤怠データが存在しません"));

        // 修正前の「実際に表示・集計で使う時刻」を保持
        LocalDateTime beforeStart = getEffectiveStartTime(attendance);
        LocalDateTime beforeEnd = getEffectiveEndTime(attendance);
        Integer beforeAdjustMinutes = attendance.getAdjustMinutes();

        // 修正後候補を一旦ローカル変数で作る
        LocalDateTime newAdjustedStart = attendance.getAdjustedStartTime();
        LocalDateTime newAdjustedEnd = attendance.getAdjustedEndTime();

        if (form.getAdjustedStartTime() != null && !form.getAdjustedStartTime().isBlank()) {
            LocalTime adjustedStart = LocalTime.parse(form.getAdjustedStartTime());
            newAdjustedStart = LocalDateTime.of(workDate, adjustedStart);
        }

        if (form.getAdjustedEndTime() != null && !form.getAdjustedEndTime().isBlank()) {
            LocalTime adjustedEnd = LocalTime.parse(form.getAdjustedEndTime());
            newAdjustedEnd = LocalDateTime.of(workDate, adjustedEnd);
        }

        // 比較対象は「新しい修正値」優先、無ければ元の時刻
        LocalDateTime effectiveStart = newAdjustedStart != null ? newAdjustedStart : attendance.getStartTime();
        LocalDateTime effectiveEnd = newAdjustedEnd != null ? newAdjustedEnd : attendance.getEndTime();

        // 出勤・退勤が両方そろっているなら整合性チェック
        if (effectiveStart != null && effectiveEnd != null && !effectiveStart.isBefore(effectiveEnd)) {
            throw new IllegalArgumentException("退勤時刻は出勤時刻より後にしてください");
        }

        // 実データに反映
        attendance.setAdjustedStartTime(newAdjustedStart);
        attendance.setAdjustedEndTime(newAdjustedEnd);

        if (form.getAdjustMinutes() != null) {
            attendance.setAdjustMinutes(form.getAdjustMinutes());
        }

        attendance.setAdjustReason(form.getAdjustReason());
        repository.save(attendance);

        // 履歴保存
        AttendanceEditHistory history = new AttendanceEditHistory();
        history.setAttendanceId(attendance.getId());
        history.setTargetUserId(attendance.getUserId());
        history.setWorkDate(attendance.getWorkDate());
        history.setEditedBy(editedBy);
        history.setEditedAt(LocalDateTime.now());

        history.setBeforeAdjustedStartTime(beforeStart);
        history.setBeforeAdjustedEndTime(beforeEnd);
        history.setAfterAdjustedStartTime(getEffectiveStartTime(attendance));
        history.setAfterAdjustedEndTime(getEffectiveEndTime(attendance));

        history.setBeforeAdjustMinutes(beforeAdjustMinutes);
        history.setAfterAdjustMinutes(attendance.getAdjustMinutes());

        history.setAdjustReason(form.getAdjustReason());

        attendanceEditHistoryRepository.save(history);
    }

    /**
     * 現在出勤中かどうかを判定するためのメソッド
     * ・未退勤の最新勤怠データを取得する
     */
    public Optional<Attendance> findWorkingAttendance(String userId) {
        return repository.findByUserIdAndWorkDate(userId, getToday());
    }

    /**
     * 勤務時間を計算する
     */
    public Duration calcRawDuration(Attendance attendance) {
        if (attendance.getStartTime() == null || attendance.getEndTime() == null) {
            return Duration.ZERO;
        }
        return Duration.between(
            attendance.getStartTime(),
            attendance.getEndTime()
        );
    }

    public ClosingPeriod calculateClosingPeriod(YearMonth yearMonth, Integer closingDay) {

        if (closingDay == null || closingDay >= 31) {
            return new ClosingPeriod(
                yearMonth.atDay(1),
                yearMonth.atEndOfMonth()
            );
        }

        LocalDate endDate = yearMonth.atDay(closingDay);
        LocalDate startDate = yearMonth.minusMonths(1).atDay(closingDay + 1);

        return new ClosingPeriod(startDate, endDate);
    }

    private long calculateNightMinutes(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null || !start.isBefore(end)) {
            return 0;
        }

        long total = 0;
        LocalDateTime current = start;

        while (current.isBefore(end)) {
            LocalDateTime next = current.plusMinutes(1);

            int hour = current.getHour();
            if (hour >= 22 || hour < 5) {
                total++;
            }

            current = next;
        }

        return total;
    }


    /**
     * 深夜勤務時間を計算する
     * 22:00〜翌5:00 の範囲を1分単位で集計し、
     * そこから休憩・外出の深夜該当分を差し引く
     */
    // private long calculateActualNightMinutes(Attendance attendance) {

    //     if (attendance.getStartTime() == null || attendance.getEndTime() == null) {
    //         return 0;
    //     }

    //     // 出勤〜退勤までの深夜時間
    //     long nightMinutes = calculateNightMinutes(
    //         attendance.getStartTime(),
    //         attendance.getEndTime()
    //     );

    //     // 休憩の深夜時間を控除
    //     long breakNightMinutes = 0;
    //     if (attendance.getBreakStart() != null && attendance.getBreakEnd() != null) {
    //         breakNightMinutes = calculateNightMinutes(
    //             attendance.getBreakStart(),
    //             attendance.getBreakEnd()
    //         );
    //     }

    //     // 外出の深夜時間を控除
    //     long outingNightMinutes = 0;
    //     if (attendance.getOutingStart() != null && attendance.getOutingEnd() != null) {
    //         outingNightMinutes = calculateNightMinutes(
    //             attendance.getOutingStart(),
    //             attendance.getOutingEnd()
    //         );
    //     }

    //     long actualNightMinutes = nightMinutes - breakNightMinutes - outingNightMinutes;

    //     if (actualNightMinutes < 0) {
    //         actualNightMinutes = 0;
    //     }

    //     return actualNightMinutes;
    // }

    /**
     * 深夜勤務時間を計算する
     * 修正後時刻が反映された開始・終了時刻を受け取る
     * そこから休憩・外出の深夜該当分を差し引く
     */
    private long calculateActualNightMinutes(
            LocalDateTime effectiveStart,
            LocalDateTime effectiveEnd,
            Attendance attendance) {

        if (effectiveStart == null || effectiveEnd == null) {
            return 0;
        }

        // 出勤〜退勤までの深夜時間
        long nightMinutes = calculateNightMinutes(effectiveStart, effectiveEnd);

        // 休憩の深夜時間を控除
        long breakNightMinutes = 0;
        if (attendance.getBreakStart() != null && attendance.getBreakEnd() != null) {
            breakNightMinutes = calculateNightMinutes(
                attendance.getBreakStart(),
                attendance.getBreakEnd()
            );
        }

        // 外出の深夜時間を控除
        long outingNightMinutes = 0;
        if (attendance.getOutingStart() != null && attendance.getOutingEnd() != null) {
            outingNightMinutes = calculateNightMinutes(
                attendance.getOutingStart(),
                attendance.getOutingEnd()
            );
        }

        long actualNightMinutes = nightMinutes - breakNightMinutes - outingNightMinutes;

        if (actualNightMinutes < 0) {
            actualNightMinutes = 0;
        }

        return actualNightMinutes;
    }

    private String convertStatus(String status) {
        return switch (status) {
            case "WORKING" -> "勤務中";
            case "ON_BREAK" -> "休憩中";
            case "OUTING" -> "外出中";
            case "FINISHED" -> "退勤済";
            case "PAID_LEAVE" -> "有給";
            case "ABSENT" -> "欠勤";
            default -> "-";
        };
    }
    
    /**
     * Attendance(Entity) → AttendanceView(View用DTO) 変換
     * ・退勤していない場合は「-」表示
     * ・調整時間が null の場合は 0 として扱う
     */
    private AttendanceView toView(Attendance a) {

        
        // まだ退勤していない（出勤中）
        if (a.getEndTime() == null) {
            // 調整時間は null 安全に
            Integer adjust =
                a.getAdjustMinutes() != null ? a.getAdjustMinutes() : 0;

            return new AttendanceView(
                a.getId(),                             // ★id
                a.getStartTime().toLocalDate(),
                "-",
                adjust,
                "-"
            );
        }

        // 退勤済みの場合
        long systemMinutes = Duration.between(
                a.getStartTime(),
                a.getEndTime()
        ).toMinutes();
        int adjust =
            a.getAdjustMinutes() != null ? a.getAdjustMinutes() : 0;
            
        long totalMinutes = systemMinutes + adjust;

        return new AttendanceView(
                a.getId(),
                a.getStartTime().toLocalDate(),
                format(systemMinutes),
                adjust,
                format(totalMinutes)
        );
    }

    /**
     * 勤務カレンダーを見て休日判定する
     *
     * 優先順位:
     * 1. work_calendar に登録があればその値を使う
     * 2. 未登録なら土日判定にフォールバックする
     */
    private boolean isHoliday(LocalDate date) {

        Optional<WorkCalendar> calendarOpt =
            workCalendarRepository.findByTargetDate(date);

        if (calendarOpt.isPresent()) {
            WorkCalendar calendar = calendarOpt.get();
            return !calendar.isWorkingDay();
        }

        // 未登録時の保険として土日判定
        int day = date.getDayOfWeek().getValue();
        return day == 6 || day == 7;
    }

    /**
     * 表示・計算に使う出勤時刻を取得する
     *
     * 優先順位:
     * 1. 修正後出勤時刻
     * 2. 元の出勤打刻
     */
    private LocalDateTime getEffectiveStartTime(Attendance attendance) {
        return attendance.getAdjustedStartTime() != null
                ? attendance.getAdjustedStartTime()
                : attendance.getStartTime();
    }

    /**
     * 表示・計算に使う退勤時刻を取得する
     *
     * 優先順位:
     * 1. 修正後退勤時刻
     * 2. 元の退勤打刻
     */
    private LocalDateTime getEffectiveEndTime(Attendance attendance) {
        return attendance.getAdjustedEndTime() != null
                ? attendance.getAdjustedEndTime()
                : attendance.getEndTime();
    }

    /**
     * 控除する休憩時間（分）を計算する
     *
     * ルール:
     * 1. 実際の休憩打刻があれば、その時間を優先して使う
     * 2. 実休憩が無ければ、勤務形態マスタの所定休憩を使う
     */
    private long calculateDeductBreakMinutes(Attendance attendance, WorkSchedule schedule) {

        // 実際の休憩打刻がある場合
        if (attendance.getBreakStart() != null && attendance.getBreakEnd() != null) {
            long actualBreakMinutes = Duration.between(
                    attendance.getBreakStart(),
                    attendance.getBreakEnd()
            ).toMinutes();

            return Math.max(actualBreakMinutes, 0);
        }

        // 休憩打刻が無い場合は所定休憩を控除
        if (schedule != null && schedule.getBreakMinutes() != null) {
            return schedule.getBreakMinutes();
        }

        return 0;
    }

    /**
     * 実勤務時間（分）を計算する
     *
     * 計算式:
     * 出勤〜退勤
     * - 控除休憩（実績優先、無ければ所定休憩）
     * - 外出時間
     */
    private long calculateActualWorkMinutes(Attendance attendance, WorkSchedule schedule) {

        LocalDateTime effectiveStart = getEffectiveStartTime(attendance);
        LocalDateTime effectiveEnd = getEffectiveEndTime(attendance);

        if (effectiveStart == null || effectiveEnd == null) {
            return 0;
        }

        long totalMinutes = Duration.between(effectiveStart, effectiveEnd).toMinutes();

        // 休憩控除
        long breakMinutes = calculateDeductBreakMinutes(attendance, schedule);

        // 外出控除
        long outingMinutes = 0;
        if (attendance.getOutingStart() != null && attendance.getOutingEnd() != null) {
            outingMinutes = Duration.between(
                    attendance.getOutingStart(),
                    attendance.getOutingEnd()
            ).toMinutes();
        }

        long actualMinutes = totalMinutes - breakMinutes - outingMinutes;

        if (actualMinutes < 0) {
            actualMinutes = 0;
        }

        return actualMinutes;
    }

    private String format(long minutes) {
        return (minutes / 60) + "時間" + (minutes % 60) + "分";
    }

    /**
     * 当日日付を取得する
     * フィールドに持つと日付跨ぎで不整合になるため、毎回取得する
     */
    private LocalDate getToday() {
        return LocalDate.now(ZONE);
    }

}
