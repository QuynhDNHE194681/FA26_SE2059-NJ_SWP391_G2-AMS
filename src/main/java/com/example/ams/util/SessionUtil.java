/**
 * Quan ly token phien dang nhap luu tren may chu
 * <p>
 * Tong quan: create tao phien; find kiem tra hieu luc; revoke va revokeAll
 * thu hoi phien; refresh gia han phien dang hoat dong
 */
package com.example.ams.util;

import com.example.ams.dto.SessionDTO;
import java.time.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class SessionUtil {

    private final Map<String, SessionDTO> sessions = new ConcurrentHashMap<>();

    /**
     * Tao va luu phien dang nhap ACTIVE
     *
     * Cac phan xu ly trong ham
     * - Sinh UUID lam token va lay thoi gian hien tai
     * - Dat han tu cau hinh, tao SessionDTO va luu vao bo nho
     */
    public SessionDTO create(Integer userId) {
        String token = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now();
        SessionDTO session = new SessionDTO(
            token,
            userId,
            now,
            now.plusMinutes(AppConfig.getInt("app.session.timeout.minutes", 30)),
            "ACTIVE"
        );
        sessions.put(token, session);
        return session;
    }

    /**
     * Tra cuu phien theo token
     *
     * Cac phan xu ly trong ham
     * - Thieu token hoac khong co phien thi tra null
     * - Phien het hieu luc thi xoa va tra null; con hop le tra phien
     */
    public SessionDTO find(String token) {
        // author: HuyLQ
        //* HUYLQ THEM *//
        // Khach chua dang nhap co the di qua bo loc ma khong co token
        if (token == null) {
            return null;
        }
        //* KET THUC HUYLQ *//
        SessionDTO session = sessions.get(token);
        if (session == null) {
            return null;
        }
        if (!session.isValid()) {
            sessions.remove(token);
            return null;
        }
        return session;
    }

    /**
     * Thu hoi mot phien theo token
     *
     * Cac phan xu ly trong ham
     * - Tim phien neu token ton tai
     * - Luu lai phien voi trang thai REVOKED
     */
    public void revoke(String token) {
        if (token != null) {
            SessionDTO session = sessions.get(token);
            if (session != null) {
                sessions.put(
                    token,
                    new SessionDTO(
                        session.token(),
                        session.userId(),
                        session.createdAt(),
                        session.expiresAt(),
                        "REVOKED"
                    )
                );
            }
        }
    }

    /**
     * Xoa toan bo phien cua mot tai khoan
     *
     * Cac phan xu ly trong ham
     * - Duyet danh sach phien trong bo nho
     * - Phien trung userId thi xoa co kiem tra gia tri hien tai
     */
    public void revokeAll(Integer userId) {
        for (Map.Entry<String, SessionDTO> entry : sessions.entrySet()) {
            SessionDTO session = entry.getValue();
            if (Objects.equals(session.userId(), userId)) {
                sessions.remove(entry.getKey(), session);
            }
        }
    }

    /**
     * Gia han phien con hop le
     *
     * Cac phan xu ly trong ham
     * - Goi find() de kiem tra; khong hop le tra null
     * - Tao SessionDTO voi han moi, giu token/thoi diem tao va luu lai
     */
    public SessionDTO refresh(String token) {
        SessionDTO session = find(token);
        if (session == null) {
            return null;
        }
        SessionDTO refreshedSession = new SessionDTO(
            session.token(),
            session.userId(),
            session.createdAt(),
            LocalDateTime.now().plusMinutes(AppConfig.getInt("app.session.timeout.minutes", 30)),
            "ACTIVE"
        );
        sessions.put(token, refreshedSession);
        return refreshedSession;
    }
}
