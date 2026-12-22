package com.ping.auth.mybatis;

import java.util.Optional;

import com.ping.auth.core.UserLookupService;
import com.ping.auth.model.AuthPrincipal;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;

/**
 * MyBatis-backed lookup of the current user account state.
 */
public class DatabaseUserLookupService implements UserLookupService {

    private final SqlSessionFactory sqlSessionFactory;

    public DatabaseUserLookupService(SqlSessionFactory sqlSessionFactory) {
        this.sqlSessionFactory = sqlSessionFactory;
    }

    @Override
    public Optional<AuthPrincipal> findUserById(long userId) {
        try (SqlSession session = sqlSessionFactory.openSession()) {
            String row = session.getMapper(RbacMapper.class).findActiveUserTokenVersion(userId);
            if (row == null) {
                return Optional.empty();
            }
            return Optional.of(new AuthPrincipal(String.valueOf(userId), Long.valueOf(row)));
        }
    }
}
