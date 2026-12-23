package com.ping.auth.model.entity;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EntityContractTest {

    @Test
    void entitiesDefineGetterAndSetterContractsOnly() {
        assertThat(SysUser.class.isInterface()).isTrue();
        assertProperty(SysUser.class, "id", Long.class);
        assertProperty(SysUser.class, "username", String.class);
        assertProperty(SysUser.class, "passwordHash", String.class);
        assertProperty(SysUser.class, "enabled", Integer.class);
        assertProperty(SysUser.class, "tokenVersion", Long.class);

        assertThat(SysRole.class.isInterface()).isTrue();
        assertProperty(SysRole.class, "id", Long.class);
        assertProperty(SysRole.class, "code", String.class);
        assertProperty(SysRole.class, "enabled", Integer.class);

        assertThat(SysPermission.class.isInterface()).isTrue();
        assertProperty(SysPermission.class, "id", Long.class);
        assertProperty(SysPermission.class, "code", String.class);
        assertProperty(SysPermission.class, "enabled", Integer.class);

        assertThat(SysUserRole.class.isInterface()).isTrue();
        assertProperty(SysUserRole.class, "userId", Long.class);
        assertProperty(SysUserRole.class, "roleId", Long.class);

        assertThat(SysRolePermission.class.isInterface()).isTrue();
        assertProperty(SysRolePermission.class, "roleId", Long.class);
        assertProperty(SysRolePermission.class, "permissionId", Long.class);
    }

    private static void assertProperty(Class<?> type, String name, Class<?> valueType) {
        String suffix = Character.toUpperCase(name.charAt(0)) + name.substring(1);
        assertThat(type.getMethods())
                .anySatisfy(method -> {
                    assertThat(method.getName()).isEqualTo("get" + suffix);
                    assertThat(method.getReturnType()).isEqualTo(valueType);
                    assertThat(method.getParameterCount()).isZero();
                });
        assertThat(type.getMethods())
                .anySatisfy(method -> {
                    assertThat(method.getName()).isEqualTo("set" + suffix);
                    assertThat(method.getReturnType()).isEqualTo(void.class);
                    assertThat(method.getParameterTypes()).containsExactly(valueType);
                });
    }
}
