CREATE TABLE sms_verification_code (
  phone VARCHAR(20) NOT NULL PRIMARY KEY COMMENT '接收验证码的手机号',
  code_hash VARCHAR(100) NULL COMMENT '验证码 BCrypt 哈希',
  expires_at DATETIME NULL COMMENT '验证码过期时间',
  last_sent_at DATETIME NULL COMMENT '最近一次发送时间',
  daily_date DATE NOT NULL COMMENT '发送次数统计日期',
  daily_count INT NOT NULL DEFAULT 0 COMMENT '当天发送次数',
  failed_attempts INT NOT NULL DEFAULT 0 COMMENT '当前验证码校验失败次数',
  used TINYINT NOT NULL DEFAULT 1 COMMENT '是否已使用或失效',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_sms_code_expires_at (expires_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='短信注册验证码';
