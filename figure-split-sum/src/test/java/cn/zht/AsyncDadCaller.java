package cn.zht;

import java.util.concurrent.CompletableFuture;

public class AsyncDadCaller {
    public static void main(String[] args) {
        System.out.println("开始召唤爹……");

        CompletableFuture<String> dadResponse = asyncSummonDad("代码写不动了");

        dadResponse.thenAccept(response -> System.out.println("爹的回复：" + response));

        System.out.println("召唤已发出，等待爹的降临……");

        try {
            Thread.sleep(3000); // 模拟其他任务，避免主线程过快结束
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public static CompletableFuture<String> asyncSummonDad(String reason) {
        return CompletableFuture.supplyAsync(() -> {
            System.out.println("爹收到召唤：" + reason);

            try {
                Thread.sleep(2000); // 模拟爹思考的时间
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            switch (reason) {
                case "代码写不动了":
                    return "爹：用ChatGPT问问，别老想着找我。";
                case "工资花光了":
                    return "爹：下个月自己想办法！";
                case "人生迷茫了":
                    return "爹：别迷茫了，买房了吗？";
                default:
                    return "爹：这问题我也不会，问问你妈吧。";
            }
        });
    }
}
