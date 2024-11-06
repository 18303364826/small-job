package cn.split.controller;

import cn.split.service.EmailSendService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 邮件自动发送controller
 *
 * @author zhanghengtong
 */
@RestController
@RequestMapping("/email")
public class EmailSendController {

    @Resource
    private EmailSendService emailSendService;

    /**
     * 定时任务发送邮件
     * 每隔一秒执行一次
     */
//    @Scheduled(cron = "*/5 * * * * *")
//    @Scheduled(cron = "0 6 22 * * ?")
    @GetMapping("/send")
    public void sendEmail() {
        emailSendService.sendEmail();
    }

    @GetMapping("/getEmailContent")
    public Object sendEmail2() throws Exception {
        Map<String, Object> emailContent = emailSendService.getEmailContent();
        return emailContent;
    }

}
