# 勤怠管理システム

Spring Bootで開発した勤怠管理Webアプリケーションです。
出勤・退勤・休憩・外出の打刻管理、月次勤怠集計、有給申請・承認などの機能を実装しています。

---

# デモ
URL
https://attendance-app-jp-gpfbhxdffcbjhacf.eastasia-01.azurewebsites.net/login

ユーザー/パスワード
admin/test123
user1/test1234
---

# 使用技術

## Backend

* Java
* Spring Boot
* Spring Security
* Thymeleaf

## Database

* MySQL

## Build Tool

* Gradle

## Infrastructure

* Azure App Service
* Azure Database for MySQL

## 開発環境

* VSCode
* GitHub

---

# 主な機能

## 勤怠管理

* 出勤
* 退勤
* 休憩開始 / 終了
* 外出 / 戻り

## 勤怠管理機能

* 月次勤怠一覧
* 残業時間計算
* 深夜勤務計算
* 休日勤務計算

## 有給管理

* 有給申請
* 有給承認（管理者）
* 有給履歴

## 管理者機能

* ユーザー追加
* ユーザー管理

---

# データベース構成

主なテーブル

* users
* attendance
* paid_leave_request
* attendance_edit_history
* work_schedule
* work_calendar

---

# 設計の工夫

* 勤怠データは **user_id + work_date** をユニーク制約にし、1日1レコードに制限
* 深夜勤務（22:00〜5:00）を1分単位で計算
* 休憩・外出時間を勤務時間から控除
* 勤怠修正は履歴テーブルに保存

---

# 起動方法

1. DB作成

2. application.properties を設定

例

spring.datasource.url=jdbc:mysql://localhost:3306/attendance
spring.datasource.username=xxx
spring.datasource.password=xxx

3. アプリ起動

./gradlew bootRun

---

# 今後の改善

* Docker対応
* API化
* テストコード追加
* ユーザー論理削除機能

---
