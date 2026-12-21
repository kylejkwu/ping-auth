package com.ping.auth.model;

public record AuthRequest(String principal, char[] credentials) {
}
