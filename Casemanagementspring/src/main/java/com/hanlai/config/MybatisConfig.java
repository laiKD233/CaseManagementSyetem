package com.hanlai.config;

import org.apache.ibatis.executor.statement.StatementHandler;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.plugin.*;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.reflection.SystemMetaObject;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.sql.Connection;
import java.util.Properties;

/**
 * 防止全表更新和删除
 */
@Configuration
public class MybatisConfig {

    @Bean
    public Interceptor sqlInterceptor() {
        return new BlockAttackInterceptor();
    }

    @Intercepts({
            @Signature(type = StatementHandler.class, method = "prepare", args = {Connection.class, Integer.class})
    })
    public static class BlockAttackInterceptor implements Interceptor {
        @Override
        public Object intercept(Invocation invocation) throws Throwable {
            StatementHandler statementHandler = (StatementHandler) invocation.getTarget();
            MetaObject metaObject = SystemMetaObject.forObject(statementHandler);
            MappedStatement mappedStatement = (MappedStatement) metaObject.getValue("delegate.mappedStatement");

            BoundSql boundSql = statementHandler.getBoundSql();
            String sql = boundSql.getSql().toLowerCase();

            // 检查是否是更新或删除语句，且没有where条件
            if ((sql.contains("delete") || sql.contains("update"))
                    && !sql.contains("where")) {
                throw new RuntimeException("禁止执行全表更新或删除操作");
            }

            return invocation.proceed();
        }

        @Override
        public Object plugin(Object target) {
            return Plugin.wrap(target, this);
        }

        @Override
        public void setProperties(Properties properties) {
            // 可以添加配置属性
        }
    }
}