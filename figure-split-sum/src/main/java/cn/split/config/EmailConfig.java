package cn.split.config;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class EmailConfig {

    /**
     * 发送方 邮件服务器 SMTP 地址
     */
    @Value("${email.host}")
    private String host;

    /**
     * 发送方 邮件服务器 SMTP 端口
     */
    @Value("${email.port}")
    private String port;

    /**
     * 发送方 昵称
     */
    @Value("${email.from}")
    private String from;

    /**
     * 发送方 密码
     */
    @Value("${email.pass}")
    private String pass;

    /**
     * 发送方 邮箱地址
     */
    @Value("${email.user}")
    private String user;
}
