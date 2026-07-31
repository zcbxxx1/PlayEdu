/*
 * Copyright (C) 2023 杭州白书科技有限公司
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package xyz.playedu.system.checks;

import java.sql.SQLException;
import java.sql.SQLTransientConnectionException;
import java.util.concurrent.ThreadLocalRandom;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.jdbc.CannotGetJdbcConnectionException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/** Waits for the database before startup checks run migrations or seed system data. */
@Component
@Order(0)
@Slf4j
public class DatabaseReadinessCheck implements CommandLineRunner {

    private static final int MAX_ATTEMPTS = 12;
    private static final long INITIAL_DELAY_MILLIS = 1_000L;
    private static final long MAX_DELAY_MILLIS = 30_000L;
    private static final long MAX_JITTER_MILLIS = 250L;

    private final JdbcTemplate jdbcTemplate;

    public DatabaseReadinessCheck(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) {
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                jdbcTemplate.queryForObject("SELECT 1", Integer.class);
                log.info("数据库已就绪，继续执行启动检查");
                return;
            } catch (RuntimeException e) {
                if (!isTransientConnectionFailure(e)) {
                    throw new IllegalStateException("数据库连接失败，错误不可重试", e);
                }
                if (attempt == MAX_ATTEMPTS) {
                    throw new IllegalStateException("数据库在重试后仍未就绪", e);
                }

                long delayMillis = retryDelayMillis(attempt);
                log.warn(
                        "数据库尚未就绪，第 {}/{} 次连接失败，将在 {} ms 后重试",
                        attempt,
                        MAX_ATTEMPTS,
                        delayMillis,
                        e);
                sleep(delayMillis);
            }
        }
    }

    static boolean isTransientConnectionFailure(Throwable failure) {
        Throwable current = failure;
        while (current != null) {
            if (current instanceof CannotGetJdbcConnectionException
                    || current instanceof DataAccessResourceFailureException
                    || current instanceof SQLTransientConnectionException) {
                return true;
            }
            if (current instanceof SQLException sqlException) {
                String sqlState = sqlException.getSQLState();
                if (sqlState != null && sqlState.startsWith("08")) {
                    return true;
                }
            }
            current = current.getCause();
        }
        return false;
    }

    static long retryDelayMillis(int failedAttempt) {
        long exponentialDelay =
                Math.min(MAX_DELAY_MILLIS, INITIAL_DELAY_MILLIS << Math.min(failedAttempt - 1, 5));
        return exponentialDelay + ThreadLocalRandom.current().nextLong(MAX_JITTER_MILLIS + 1);
    }

    private static void sleep(long delayMillis) {
        try {
            Thread.sleep(delayMillis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("等待数据库就绪时被中断", e);
        }
    }
}
