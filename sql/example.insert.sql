INSERT INTO sys_user (id, username, password_hash, enabled, token_version) VALUES
    (1, 'alice', '$2a$10$example-password-hash-replace-me', 1, 1),
    (2, 'bob', '$2a$10$example-password-hash-replace-me', 1, 1);

INSERT INTO sys_role (id, code, enabled) VALUES
    (1, 'READER', 1),
    (2, 'ADMIN', 1);

INSERT INTO sys_permission (id, code, enabled) VALUES
    (1, 'USER_READ', 1),
    (2, 'USER_WRITE', 1),
    (3, 'ADMIN_ACCESS', 1);

INSERT INTO sys_user_role (user_id, role_id) VALUES
    (1, 1),
    (2, 2);

INSERT INTO sys_role_permission (role_id, permission_id) VALUES
    (1, 1),
    (2, 1),
    (2, 2),
    (2, 3);
