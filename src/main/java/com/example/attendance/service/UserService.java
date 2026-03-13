package com.example.attendance.service;

import com.example.attendance.DTO.UserCreateForm;
import com.example.attendance.entity.Role;
import com.example.attendance.entity.User;
import com.example.attendance.entity.WorkSchedule;
import com.example.attendance.repository.UserRepository;
import com.example.attendance.repository.WorkScheduleRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * ユーザー管理関連のサービス
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final WorkScheduleRepository workScheduleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            WorkScheduleRepository workScheduleRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.workScheduleRepository = workScheduleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * 管理者によるユーザー新規作成
     */
    @Transactional
    public void createUser(UserCreateForm form) {

        if (userRepository.findByUserId(form.getUserId()).isPresent()) {
            throw new IllegalStateException("そのユーザーIDはすでに使用されています");
        }

        if (form.getClosingDay() == null || (form.getClosingDay() != 15 && form.getClosingDay() != 31)) {
            throw new IllegalStateException("締日は 15日締め か 末締め のみ選択できます");
        }

        WorkSchedule workSchedule = workScheduleRepository.findById(form.getWorkScheduleId())
                .orElseThrow(() -> new IllegalStateException("勤務形態が存在しません"));

        User user = new User();
        user.setUserId(form.getUserId());
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.setRole(Role.valueOf(form.getRole()));
        user.setWorkSchedule(workSchedule);
        user.setClosingDay(form.getClosingDay());

        userRepository.save(user);
    }

    /**
     * 全ユーザー一覧取得（管理者用）
     */
    public List<User> findAllUsers() {
        return userRepository.findAll();
    }

    /**
     * userId でユーザー取得
     */
    public User findByUserId(String userId) {
        return userRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalStateException("ユーザーが存在しません"));
    }

    /**
     * 自分のプロフィール更新
     */
    @Transactional
    public void updateProfile(String loginUserId, Long workScheduleId, Integer closingDay) {

        User user = findByUserId(loginUserId);

        if (closingDay == null || (closingDay != 15 && closingDay != 31)) {
            throw new IllegalStateException("締日は 15日締め か 末締め のみ選択できます");
        }

        WorkSchedule workSchedule = workScheduleRepository.findById(workScheduleId)
                .orElseThrow(() -> new IllegalStateException("勤務形態が存在しません"));

        user.setWorkSchedule(workSchedule);
        user.setClosingDay(closingDay);

        userRepository.save(user);
    }

    /**
     * 自分のパスワード変更
     */
    @Transactional
    public void changePassword(String loginUserId, String currentPassword, String newPassword, String confirmPassword) {

        User user = findByUserId(loginUserId);

        if (currentPassword == null || currentPassword.isBlank()) {
            throw new IllegalStateException("現在のパスワードを入力してください");
        }

        if (newPassword == null || newPassword.isBlank()) {
            throw new IllegalStateException("新しいパスワードを入力してください");
        }

        if (confirmPassword == null || confirmPassword.isBlank()) {
            throw new IllegalStateException("確認用パスワードを入力してください");
        }

        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new IllegalStateException("現在のパスワードが正しくありません");
        }

        if (!newPassword.equals(confirmPassword)) {
            throw new IllegalStateException("新しいパスワードと確認用パスワードが一致しません");
        }

        if (newPassword.length() < 4) {
            throw new IllegalStateException("新しいパスワードは4文字以上で入力してください");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    /**
     * 勤務形態一覧取得
     */
    public List<WorkSchedule> findAllWorkSchedules() {
        return workScheduleRepository.findAll();
    }
}