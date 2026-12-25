package com.beautysalon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.beautysalon.common.BusinessException;
import com.beautysalon.common.ErrorCode;
import com.beautysalon.config.AliyunSmsProperties;
import com.beautysalon.integration.sms.AliyunSmsClient;
import com.beautysalon.mapper.CustomerMapper;
import com.beautysalon.model.entity.Customer;
import com.beautysalon.service.SmsVerificationService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

/** 注册短信验证码的发送、限流与一次性校验 */
@Service
public class SmsVerificationServiceImpl implements SmsVerificationService {

    private static final String REGISTER_PURPOSE = "REGISTER";
    private static final String PASSWORD_RESET_PURPOSE = "PASSWORD_RESET";
    private static final ZoneId BUSINESS_ZONE = ZoneId.of("Asia/Shanghai");
    private static final int CODE_TTL_MINUTES = 5;
    private static final int SEND_COOLDOWN_SECONDS = 60;
    private static final int DAILY_SEND_LIMIT = 10;
    private static final int MAX_VERIFY_ATTEMPTS = 5;

    private final JdbcTemplate jdbcTemplate;
    private final CustomerMapper customerMapper;
    private final PasswordEncoder passwordEncoder;
    private final AliyunSmsClient aliyunSmsClient;
    private final AliyunSmsProperties aliyunSmsProperties;
    private final SecureRandom secureRandom = new SecureRandom();

    public SmsVerificationServiceImpl(JdbcTemplate jdbcTemplate,
                                      CustomerMapper customerMapper,
                                      PasswordEncoder passwordEncoder,
                                      AliyunSmsClient aliyunSmsClient,
                                      AliyunSmsProperties aliyunSmsProperties) {
        this.jdbcTemplate = jdbcTemplate;
        this.customerMapper = customerMapper;
        this.passwordEncoder = passwordEncoder;
        this.aliyunSmsClient = aliyunSmsClient;
        this.aliyunSmsProperties = aliyunSmsProperties;
    }

    @Override
    @Transactional
    public void sendRegisterCode(String phone) {
        sendCode(phone, REGISTER_PURPOSE, true);
    }

    @Override
    @Transactional
    public void sendPasswordResetCode(String phone) {
        sendCode(phone, PASSWORD_RESET_PURPOSE, false);
    }

    private void sendCode(String phone, String purpose, boolean forNewAccount) {
        if (aliyunSmsProperties.isLocalMode()) {
            return;
        }

        Long exists = customerMapper.selectCount(new LambdaQueryWrapper<Customer>()
                .eq(Customer::getPhone, phone));
        if (forNewAccount && exists != null && exists > 0) {
            throw new BusinessException(ErrorCode.DUPLICATE_DATA, "该手机号已被注册");
        }
        if (!forNewAccount && (exists == null || exists == 0)) {
            return;
        }

        LocalDate today = LocalDate.now(BUSINESS_ZONE);
        jdbcTemplate.update("""
                INSERT IGNORE INTO sms_verification_code
                    (phone, purpose, daily_date, daily_count, failed_attempts, used)
                VALUES (?, ?, ?, 0, 0, 1)
                """, phone, purpose, today);

        CodeState state = lockCodeState(phone, purpose);
        LocalDateTime now = LocalDateTime.now(BUSINESS_ZONE);

        if (state.lastSentAt() != null
                && Duration.between(state.lastSentAt(), now).getSeconds() < SEND_COOLDOWN_SECONDS) {
            throw new BusinessException(ErrorCode.RATE_LIMITED, "请稍后再获取验证码");
        }

        int dailyCount = today.equals(state.dailyDate()) ? state.dailyCount() : 0;
        if (dailyCount >= DAILY_SEND_LIMIT) {
            throw new BusinessException(ErrorCode.RATE_LIMITED, "该手机号今日验证码发送次数已达上限");
        }

        String code = String.format("%06d", secureRandom.nextInt(1_000_000));
        jdbcTemplate.update("""
                UPDATE sms_verification_code
                   SET code_hash = ?, expires_at = ?, last_sent_at = ?, daily_date = ?,
                       daily_count = ?, failed_attempts = 0, used = 0
                 WHERE phone = ? AND purpose = ?
                """,
                passwordEncoder.encode(code),
                Timestamp.valueOf(now.plusMinutes(CODE_TTL_MINUTES)),
                Timestamp.valueOf(now),
                today,
                dailyCount + 1,
                phone,
                purpose);

        aliyunSmsClient.sendVerificationCode(phone, code);
    }

    @Override
    @Transactional(noRollbackFor = BusinessException.class)
    public void verifyRegisterCode(String phone, String code) {
        verifyCode(phone, code, REGISTER_PURPOSE);
    }

    @Override
    @Transactional(noRollbackFor = BusinessException.class)
    public void verifyPasswordResetCode(String phone, String code) {
        verifyCode(phone, code, PASSWORD_RESET_PURPOSE);
    }

    private void verifyCode(String phone, String code, String purpose) {
        if (aliyunSmsProperties.isLocalMode()) {
            return;
        }

        CodeState state = lockCodeState(phone, purpose);
        LocalDateTime now = LocalDateTime.now(BUSINESS_ZONE);
        if (state == null || state.codeHash() == null || state.used()
                || state.expiresAt() == null || !state.expiresAt().isAfter(now)
                || state.failedAttempts() >= MAX_VERIFY_ATTEMPTS) {
            throw invalidCode();
        }

        if (!passwordEncoder.matches(code, state.codeHash())) {
            jdbcTemplate.update("""
                    UPDATE sms_verification_code
                       SET failed_attempts = failed_attempts + 1
                     WHERE phone = ? AND purpose = ?
                    """, phone, purpose);
            jdbcTemplate.update("""
                    UPDATE sms_verification_code
                       SET used = 1
                     WHERE phone = ? AND purpose = ? AND failed_attempts >= ?
                    """, phone, purpose, MAX_VERIFY_ATTEMPTS);
            throw invalidCode();
        }

        jdbcTemplate.update("""
                UPDATE sms_verification_code
                   SET used = 1, code_hash = NULL
                 WHERE phone = ? AND purpose = ?
                """, phone, purpose);
    }

    private CodeState lockCodeState(String phone, String purpose) {
        return jdbcTemplate.query("""
                        SELECT code_hash, expires_at, last_sent_at, daily_date,
                               daily_count, failed_attempts, used
                          FROM sms_verification_code
                         WHERE phone = ? AND purpose = ?
                         FOR UPDATE
                        """,
                resultSet -> resultSet.next()
                        ? new CodeState(
                                resultSet.getString("code_hash"),
                                toLocalDateTime(resultSet.getTimestamp("expires_at")),
                                toLocalDateTime(resultSet.getTimestamp("last_sent_at")),
                                resultSet.getDate("daily_date") == null
                                        ? null : resultSet.getDate("daily_date").toLocalDate(),
                                resultSet.getInt("daily_count"),
                                resultSet.getInt("failed_attempts"),
                                resultSet.getBoolean("used"))
                        : null,
                phone, purpose);
    }

    private LocalDateTime toLocalDateTime(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }

    private BusinessException invalidCode() {
        return new BusinessException(ErrorCode.PARAM_ERROR, "验证码错误或已失效");
    }

    private record CodeState(String codeHash,
                             LocalDateTime expiresAt,
                             LocalDateTime lastSentAt,
                             LocalDate dailyDate,
                             int dailyCount,
                             int failedAttempts,
                             boolean used) {
    }
}
