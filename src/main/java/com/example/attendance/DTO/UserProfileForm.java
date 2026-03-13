package com.example.attendance.DTO;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * プロフィール更新用DTO
 */
@Getter
@Setter
public class UserProfileForm {

    @NotNull(message = "勤務形態を選択してください")
    private Long workScheduleId;

    @NotNull(message = "締日を選択してください")
    private Integer closingDay;
}