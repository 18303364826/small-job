package cn.split.pojo;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * 邮件发送vo
 *
 * @author zhanghengtong
 */
@Setter
@Getter
public class EmailVo {
    /**
     * 收件人，支持多个收件人
     */
    private List<String> tos;

    /**
     * 主题
     */
    private String subject;

    /**
     * 内容
     */
    private String content;

    public EmailVo() {
    }

    public List<String> getTos() {
        return tos != null ? tos : getDefaultTos();
    }

    private List<String> getDefaultTos() {
        // 设置默认值，这里可以根据需求设置你想要的默认值
        List<String> defaultTos = new ArrayList<>();
        defaultTos.add("15100363460@163.com");
        defaultTos.add("1793325053@qq.com");
//        defaultTos.add("2954694183@qq.com");
//        defaultTos.add("18303364826@163.com");
        return defaultTos;
    }
}
