package cn.zht;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONObject;

public class BatchRegisterWithHutool {

    // 注册接口地址，根据实际情况修改
    private static final String REGISTER_URL = "https://yapi.shineway-soft.com/api/user/reg";

    // 批量注册数量
    private static final int BATCH_SIZE = 5;

    public static void main(String[] args) {
        // 循环创建多个用户
        for (int i = 1; i <= BATCH_SIZE; i++) {
            // 生成用户信息（可根据实际需求修改生成规则）
            String username = "user" + System.currentTimeMillis() + i;
            String password = "Pwd" + i + "Abc123!";
            String email = "user" + i + "_" + System.currentTimeMillis() + "@example.com";

            // 执行注册
            registerUser(username, password, email);

            // 可选：添加间隔时间，避免请求过于频繁
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    /**
     * 注册用户
     *
     * @param username 用户名
     * @param password 密码
     * @param email    邮箱
     */
    private static void registerUser(String username, String password, String email) {
        try {
            // 构建请求参数
            JSONObject json = new JSONObject();
            json.set("username", username);
            json.set("password", password);
            json.set("email", email);
            // 可以根据实际接口需求添加更多参数
            // json.set("otherParam", "value");

            // 发送POST请求
            HttpResponse response = HttpRequest.post(REGISTER_URL).header("Content-Type", "application/json").body(json.toString()).execute();

            // 处理响应
            if (response.isOk()) {
                System.out.println("用户 [" + username + "] 注册成功，响应: " + response.body());
            } else {
                System.err.println("用户 [" + username + "] 注册失败，状态码: " + response.getStatus() + "，响应: " + response.body());
            }
        } catch (Exception e) {
            System.err.println("用户 [" + username + "] 注册发生异常: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
