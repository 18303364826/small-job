package cn.split.service;

import java.util.Map;

/**
 * 邮件发送接口
 *
 * @author zhanghengtong
 */
public interface EmailSendService {

    /**
     * 定时任务发送邮件
     */
    void sendEmail();

    /**
     * 获取邮件内容
     *
     * @return 邮件内容
     */
    Map<String, Object> getEmailContent() throws Exception;
}
