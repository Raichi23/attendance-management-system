package com.example.attendance.service;

import com.example.attendance.entity.User;
import com.example.attendance.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * DB(usersテーブル)からログインユーザーを取得するためのUserDetailsService。
 *
 * Spring Security はログイン時にこのサービスを使って
 * ユーザー情報と権限を読み込む。
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * userId をもとに users テーブルからユーザーを取得し、
     * Spring Security が扱える UserDetails に変換する。
     */
    @Override
    public UserDetails loadUserByUsername(String userId) throws UsernameNotFoundException {

        System.out.println("login attempt userId = " + userId);

        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new UsernameNotFoundException("ユーザーが存在しません: " + userId));

        System.out.println("DB userId = " + user.getUserId());
        System.out.println("DB password = " + user.getPassword());
        System.out.println("DB role = " + user.getRole());

        return new org.springframework.security.core.userdetails.User(
                user.getUserId(),
                user.getPassword(),
                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
        );
    }
    
}