package cn.split.enums;

import lombok.Getter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 邮件文本类型枚举类
 *
 * @author zhanghengtong
 */
@Getter
public enum EmailTypeEnum {
    //彩虹屁
    CHP("https://api.shadiao.pro/chp", "彩虹屁"),
    //朋友圈
    PYQ("https://api.shadiao.pro/pyq", "朋友圈"),
    //毒鸡汤
    DJT("https://api.shadiao.pro/du", "毒鸡汤"),
    ;

    private final String url;
    private final String content;

    /**
     * 枚举类构造方法，用于初始化type和content
     *
     * @param url     类型
     * @param content 内容
     */
    EmailTypeEnum(String url, String content) {
        this.url = url;
        this.content = content;
    }

    public String getUrl() {
        return url;
    }

    public String getContent() {
        return content;
    }

    /**
     * 静态映射，用于根据type获取相应的content
     */
    private static final Map<String, String> nameToUrlMap = new HashMap<>();

    static {
        for (EmailTypeEnum value : EmailTypeEnum.values()) {
            nameToUrlMap.put(value.name(), value.getUrl());
        }
    }

    /**
     * 枚举类构造方法，用于初始化type和content
     *
     * @param url 类型
     */
    public static String getUrlByType(String url) {
        return nameToUrlMap.get(url);
    }

    /**
     * 获取枚举类type列表
     *
     * @return 枚举类type列表
     */
    public static List<String> getTypeList() {
        List<String> typeList = new ArrayList<>();
        for (EmailTypeEnum value : EmailTypeEnum.values()) {
            typeList.add(value.name());
        }
        return typeList;
    }
}
