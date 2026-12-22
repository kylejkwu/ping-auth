package com.ping.auth.mybatis;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.ping.auth.core.PermissionResolver;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;

/**
 * MyBatis-backed lookup of currently effective permission codes.
 */
public class DatabasePermissionResolver implements PermissionResolver {

    private final SqlSessionFactory sqlSessionFactory;

    public DatabasePermissionResolver(SqlSessionFactory sqlSessionFactory) {
        this.sqlSessionFactory = sqlSessionFactory;
    }

    @Override
    public Set<String> resolvePermissions(long userId) {
        try (SqlSession session = sqlSessionFactory.openSession()) {
            List<String> codes = session.getMapper(RbacMapper.class).findUserPermissionCodes(userId);
            return new LinkedHashSet<>(codes);
        }
    }
}
