package com.example.attendance.service;

public enum CheckOutResult {
    SUCCESS,    //正常に退勤
    NOT_WORKING,    //出勤していない
    ALREADY_CHECKED_OUT, //すでに退勤済み
    ON_BREAK,    //休憩中
    OUTING    //外出中
}
