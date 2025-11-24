package cn.zht;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class ProxyCheckerPro {

    private static final int THREADS = 30; // 线程数，自由调整
    private static final int TIMEOUT = 3000; // 超时毫秒

    public static void main(String[] args) throws Exception {

        List<String> proxyList = loadFromFile("F:\\http.txt");
        System.out.println("读取代理数量: " + proxyList.size());

        ExecutorService executor = Executors.newFixedThreadPool(THREADS);

        BufferedWriter usableWriter = new BufferedWriter(new FileWriter("usable.txt"));
        BufferedWriter unusableWriter = new BufferedWriter(new FileWriter("unusable.txt"));

        List<Future<?>> futures = new ArrayList<>();

        for (String proxy : proxyList) {
            futures.add(executor.submit(() -> {
                checkProxy(proxy, usableWriter, unusableWriter);
            }));
        }

        // 等待全部子任务结束
        for (Future<?> f : futures) {
            f.get();
        }

        usableWriter.close();
        unusableWriter.close();
        executor.shutdown();

        System.out.println("检测完成！结果已写入 usable.txt 和 unusable.txt");
    }

    // 从文件读取代理
    private static List<String> loadFromFile(String fileName) {
        List<String> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) list.add(line);
            }
        } catch (IOException e) {
            System.out.println("读取文件失败: " + e.getMessage());
        }
        return list;
    }

    // 代理检测逻辑
    private static void checkProxy(String proxyStr, BufferedWriter usableWriter, BufferedWriter unusableWriter) {
        String[] arr = proxyStr.split(":");
        String host = arr[0];
        int port = Integer.parseInt(arr[1]);

        Proxy.Type type = (port == 1080 || port == 4153) ? Proxy.Type.SOCKS : Proxy.Type.HTTP;
        Proxy proxy = new Proxy(type, new InetSocketAddress(host, port));

        String testUrl = "http://httpbin.org/ip";

        long start = System.currentTimeMillis();
        try {
            URL url = new URL(testUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection(proxy);
            conn.setConnectTimeout(TIMEOUT);
            conn.setReadTimeout(TIMEOUT);
            conn.setRequestMethod("GET");

            int code = conn.getResponseCode();
            long cost = System.currentTimeMillis() - start;

            synchronized (usableWriter) {
                if (code == 200) {
                    usableWriter.write(proxyStr + " [" + type + "] 延迟: " + cost + "ms\n");
                    usableWriter.flush();
                } else {
                    unusableWriter.write(proxyStr + " 返回码:" + code + "\n");
                    unusableWriter.flush();
                }
            }

        } catch (Exception e) {
            synchronized (unusableWriter) {
                try {
                    unusableWriter.write(proxyStr + " 错误:" + e.getMessage() + "\n");
                    unusableWriter.flush();
                } catch (IOException ignored) {
                }
            }
        }
    }
}
