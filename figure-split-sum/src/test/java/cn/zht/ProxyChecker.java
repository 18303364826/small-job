package cn.zht;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.net.*;
import java.util.ArrayList;
import java.util.List;

public class ProxyChecker {

    public static void main(String[] args) {
        List<String> proxyList = new ArrayList<>();

        String fileName = "F:\\http.txt"; // 你的代理文件名

        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    proxyList.add(line);
                }
            }
        } catch (IOException e) {
            System.out.println("读取文件失败: " + e.getMessage());
            return;
        }

        System.out.println("共读取代理数量: " + proxyList.size());
        for (String proxy : proxyList) {
            checkProxy(proxy);
        }
    }


    private static void checkProxy(String proxyStr) {
        String[] arr = proxyStr.split(":");
        String host = arr[0];
        int port = Integer.parseInt(arr[1]);

        // 判断类型：1080/4153 通常是 SOCKS
        Proxy.Type type = (port == 1080 || port == 4153) ? Proxy.Type.SOCKS : Proxy.Type.HTTP;

        Proxy proxy = new Proxy(type, new InetSocketAddress(host, port));
        String testUrl = "http://httpbin.org/ip";
        int timeout = 3000;

        long start = System.currentTimeMillis();
        try {
            URL url = new URL(testUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection(proxy);

            conn.setConnectTimeout(timeout);
            conn.setReadTimeout(timeout);
            conn.setRequestMethod("GET");

            int code = conn.getResponseCode();
            long cost = System.currentTimeMillis() - start;

            if (code == 200) {
                System.out.println("可用代理: " + proxyStr + " [" + type + "]  响应时间: " + cost + " ms");
            } else {
                System.out.println("不可用代理: " + proxyStr + " 返回码: " + code);
            }

        } catch (IOException e) {
            System.out.println("不可用代理: " + proxyStr + " [" + type + "] 原因: " + e.getMessage());
        }
    }
}
