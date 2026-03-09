package com.example.instagramclone.domain.member.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "refresh_tokens")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long memberId; // 1명의 유저는 1개의 RefreshToken만 가지도록 설계 (다중 기기 로그인은 심화)

    @Column(nullable = false, length = 512)
    private String token;

    @Builder
    public RefreshToken(Long memberId, String token) {
        this.memberId = memberId;
        this.token = token;
    }

    // 기존 토큰을 새로운 토큰으로 교체 (더티 체킹 활용)
    public void updateToken(String newToken) {
        this.token = newToken;
    }
}