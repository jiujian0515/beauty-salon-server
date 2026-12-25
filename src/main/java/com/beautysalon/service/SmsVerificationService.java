package com.beautysalon.service;

/** 短信验证码服务 */
public interface SmsVerificationService {

    void sendRegisterCode(String phone);

    void verifyRegisterCode(String phone, String code);

    void sendPasswordResetCode(String phone);

    void verifyPasswordResetCode(String phone, String code);
}
