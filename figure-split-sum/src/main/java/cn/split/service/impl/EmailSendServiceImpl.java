package cn.split.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.mail.Mail;
import cn.hutool.extra.mail.MailAccount;
import cn.hutool.http.HttpUtil;
import cn.split.config.EmailConfig;
import cn.split.enums.EmailTypeEnum;
import cn.split.pojo.EmailVo;
import cn.split.service.EmailSendService;
import com.alibaba.fastjson.JSON;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * 邮件发送服务
 *
 * @author zhanghengtong
 */
@Service
public class EmailSendServiceImpl implements EmailSendService {

    private static final Random RANDOM = new Random();
    private static final Logger logger = LoggerFactory.getLogger(EmailSendServiceImpl.class);

    @Resource
    private EmailConfig emailConfig;

    /**
     * 调用文件
     */
    public static Map<String, Object> getResultMap(String url) throws RuntimeException {
        try {
            String result = HttpUtil.get(url);
            Map<?, ?> map = JSON.parseObject(result, Map.class);
//            logger.info("接口请求结果:{}", map);
            Map<String, Object> resultMap = (Map<String, Object>) map.get("data");
            logger.info("resultMap:{}", resultMap);
            return resultMap;
        } catch (Exception e) {
            throw new RuntimeException("网站获取句子失败");
        }
    }

    /**
     * 定时任务发送邮件
     */
    @Override
    public void sendEmail() {
        // 这里可以选择使用外部传入的配置，如果外部传入为null，那么便使用默认配置。
        if (StrUtil.isBlank(emailConfig.getHost()) || StrUtil.isBlank(emailConfig.getPort())
                || StrUtil.isBlank(emailConfig.getFrom()) || StrUtil.isBlank(emailConfig.getPass())
                || StrUtil.isBlank(emailConfig.getUser())) {
            throw new RuntimeException("请先配置邮箱数据，再操作!");
        }

        MailAccount account = new MailAccount();
        // 发件人昵称
        account.setFrom(emailConfig.getFrom());
        // 发件人邮箱地址
        account.setUser(emailConfig.getUser());
        account.setHost(emailConfig.getHost());
        account.setPort(Integer.parseInt(emailConfig.getPort()));

        account.setAuth(true);
        account.setPass(emailConfig.getPass());

        // ssl 方式发送
        account.setSslEnable(false);
        // 使用STARTTLS 安全连接
        account.setStarttlsEnable(true);
        // 发送
        try {
            Map<String, Object> emailContent = this.getEmailContent();
            String type = String.valueOf(emailContent.get("type"));
            String text = String.valueOf(emailContent.get("text"));
            EmailVo emailVo = new EmailVo();
            int size = emailVo.getTos().size();
            Mail.create(account)
                    .setTos(emailVo.getTos().toArray(new String[size]))
                    .setTitle(type)
                    .setContent(text)
                    //关闭session
                    .setUseGlobalSession(false)
                    .send();
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    /**
     * 获取邮件内容
     *
     * @return 邮件内容
     */
    @Override
    public Map<String, Object> getEmailContent() throws RuntimeException {
        List<String> typeList = EmailTypeEnum.getTypeList();
        String type = typeList.get(RANDOM.nextInt(typeList.size()));
        String url = EmailTypeEnum.getUrlByType(type);
        return getResultMap(url);
    }

    public static void main(String[] args) throws Exception {

        String receipttime = "2023-07-01 12:00:00";
        String handletime = "2023-07-06 23:33:00";

        // 定义时间格式
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        // 解析时间字符串为Date对象
        Date startDate = format.parse(receipttime);
        Date endDate = format.parse(handletime);

        // 将Date对象转换为LocalDateTime对象
        LocalDateTime startDateTime = startDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        LocalDateTime endDateTime = endDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();

        // 计算时间差
        Duration duration = Duration.between(startDateTime, endDateTime);

        // 计算天数、小时和分钟
        long days = duration.toDays();
        long hours = duration.toHours() % 24;
        long minutes = duration.toMinutes() % 60;

        // 构建用时字符串
        StringBuilder result = new StringBuilder();
        if (days > 0) {
            result.append(days).append("天");
        }
        if (hours > 0) {
            result.append(hours).append("小时");
        }
        if (minutes > 0) {
            result.append(minutes).append("分");
        }
        System.out.println("result.toString() = " + result.toString());

    }

}
