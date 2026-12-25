package com.beautysalon.integration.sms;

import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.IAcsClient;
import com.aliyuncs.dysmsapi.model.v20170525.SendSmsRequest;
import com.aliyuncs.dysmsapi.model.v20170525.SendSmsResponse;
import com.aliyuncs.profile.DefaultProfile;
import com.beautysalon.common.BusinessException;
import com.beautysalon.common.ErrorCode;
import com.beautysalon.config.AliyunSmsProperties;
import com.aliyuncs.exceptions.ClientException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/** 阿里云短信 API 适配器 */
@Slf4j
@Component
public class AliyunSmsClient {

    private final AliyunSmsProperties properties;
    private volatile IAcsClient client;

    public AliyunSmsClient(AliyunSmsProperties properties) {
        this.properties = properties;
    }

    public void sendVerificationCode(String phone, String code) {
        if (!properties.isConfigured()) {
            log.error("阿里云短信未配置，无法发送注册验证码");
            throw new BusinessException(ErrorCode.SMS_SEND_FAILED);
        }

        SendSmsRequest request = new SendSmsRequest();
        request.setPhoneNumbers(phone);
        request.setSignName(properties.getSignName());
        request.setTemplateCode(properties.getTemplateCode());
        request.setTemplateParam("{\"code\":\"" + code + "\"}");

        try {
            SendSmsResponse response = client().getAcsResponse(request);
            if (!"OK".equals(response.getCode())) {
                log.warn("阿里云短信发送失败：code={}, requestId={}",
                        response.getCode(), response.getRequestId());
                throw new BusinessException(ErrorCode.SMS_SEND_FAILED);
            }
        } catch (ClientException e) {
            log.warn("阿里云短信调用异常：code={}, requestId={}", e.getErrCode(), e.getRequestId());
            throw new BusinessException(ErrorCode.SMS_SEND_FAILED);
        }
    }

    private IAcsClient client() {
        IAcsClient current = client;
        if (current == null) {
            synchronized (this) {
                current = client;
                if (current == null) {
                    DefaultProfile profile = DefaultProfile.getProfile(
                            properties.getRegionId(),
                            properties.getAccessKeyId(),
                            properties.getAccessKeySecret()
                    );
                    current = new DefaultAcsClient(profile);
                    client = current;
                }
            }
        }
        return current;
    }
}
