package com.ping.auth.model.entity;

public interface SysUser {

    Long getId();

    void setId(Long id);

    String getUsername();

    void setUsername(String username);

    String getPasswordHash();

    void setPasswordHash(String passwordHash);

    Integer getEnabled();

    void setEnabled(Integer enabled);

    Long getTokenVersion();

    void setTokenVersion(Long tokenVersion);
}
