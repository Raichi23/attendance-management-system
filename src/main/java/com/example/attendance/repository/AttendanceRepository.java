package com.example.attendance.repository;

import com.example.attendance.entity.Attendance;
import java.util.Optional;
import java.time.LocalDate;
import java.util.List; 
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.attendance.entity.User;


/**
 * 勤怠情報のDB操作
 */
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    
    // Optional<Attendance>findTopByUserIdAndWorkDateAndEndTimeIsNullOrderByStartTimeDesc(String userId ,LocalDate workDate);
    
    /**
     * 指定ユーザーの「指定日」の勤怠データを取得する
     * → 二重打刻防止用
     */
    Optional<Attendance> findByUserIdAndWorkDate(
        String userId,
        LocalDate workDate
    );

    /**
     * 指定ユーザーの「指定期間」の勤怠一覧を取得
     */
    List<Attendance> findByUserIdAndWorkDateBetween(
            String userId,
            LocalDate start,
            LocalDate end
    );
    
    List<Attendance> findByUserIdOrderByStartTimeDesc(
        String userId
    );
    
    /**
     * 同日データが存在するか確認
    */
    // Optional<Attendance> findByUserIdAndDate(String userId, LocalDate date);

}
