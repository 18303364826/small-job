package cn.zht;

import java.util.HashMap;
import java.util.Map;

public class UIDesignParser {

    public static void main(String[] args) {
        // 示例数据
        Map<String, String> map = new HashMap<>();
        map.put("uidesign", "UI人员1: T3:20250206105800|UI人员2: T5:20250206105801");

        // 调用解析方法
        String result = parseUIDesign(map);
        System.out.println(result);
    }

    public static String parseUIDesign(Map<String, String> map) {
        StringBuilder htmlTd = new StringBuilder();

        if (map.get("uidesign") != null) {
            String uidesign = map.get("uidesign");

            // 状态映射
            Map<String, String> statusMapping = new HashMap<>();
            statusMapping.put("T1", "录入中");
            statusMapping.put("T2", "新任务");
            statusMapping.put("T3", "处理中");
            statusMapping.put("T4", "已提交");
            statusMapping.put("T5", "已合并");
            statusMapping.put("T6", "已发测试");
            statusMapping.put("T7", "测试中");
            statusMapping.put("T8", "测试不通过");
            statusMapping.put("T9", "测试通过");
            statusMapping.put("T0", "终止");

            // 按 | 分割多个 uidesign
            String[] uidesignList = uidesign.split("\\|");

            for (String uiObj : uidesignList) {
                // 按 : 分割每个 uidesign
                String[] parts = uiObj.split(":");
                if (parts.length == 3) {
                    String designer = parts[0].trim();
                    String statusKey = parts[1].trim();
                    String detailno = parts[2].trim();

                    // 获取映射后的状态
                    String mappedStatus = statusMapping.getOrDefault(statusKey, statusKey);

                    // 显示文本（如果状态过长则截断）
                    String displayText = designer + ": " + (mappedStatus.length() > 20 ? mappedStatus.substring(0, 20) + "..." : mappedStatus);
                    String allUidesign = designer + ": " + mappedStatus;

                    // 构建 HTML
                    htmlTd.append("<div class=\"clearfix\">");
                    htmlTd.append("<span class=\"uidesign-click span\" all-uidesign=\"").append(allUidesign).append("\" detailno=\"").append(detailno).append("\">").append(displayText).append("</span>");
                    htmlTd.append("<input type=\"hidden\" value=\"").append(detailno).append("\"/>");
                    htmlTd.append("</div>");
                }
            }
        }

        return htmlTd.toString();
    }
}