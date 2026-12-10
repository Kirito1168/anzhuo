package com.example.violationquery.model;

import java.io.Serializable;

/** 账号实体：对应 users 表，密码以「盐 + MD5」形式存储 */
public class User implements Serializable {

    private int id;
    private String username;
    private String nickname;
    private String phone;
    private String createdAt;

    public User() {
    }

    public User(int id, String username, String nickname, String phone, String createdAt) {
        this.id = id;
        this.username = username;
        this.nickname = nickname;
        this.phone = phone;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    /** 昵称优先，其次账号，用于界面展示 */
    public String getDisplayName() {
        return nickname == null || nickname.trim().isEmpty() ? username : nickname;
    }
}
