package com.example.attendance.DTO;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 管理者によるユーザー追加画面の入力用DTO
 */
@Getter
@Setter
public class UserCreateForm {

    @NotBlank(message = "ユーザーIDは必須です")
    private String userId;

    @NotBlank(message = "パスワードは必須です")
    private String password;

    @NotNull(message = "権限を選択してください")
    private String role;

    @NotNull(message = "勤務形態を選択してください")
    private Long workScheduleId;

    @NotNull(message = "締日を入力してください")
    @Min(value = 1, message = "締日は1以上で入力してください")
    private Integer closingDay;
}