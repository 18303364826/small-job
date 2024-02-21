package cn.zht;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

/**
 * 使用线程池telnet指定ip端口
 */
public class ConcurrentTelnetPortScanner {
    private static final Logger logger = LoggerFactory.getLogger(ConcurrentTelnetPortScanner.class);


    public static void main(String[] args) {
//        String ipAddress = "121.41.113.237"; // 要测试的 IP 地址
//        String ipAddress = "39.103.205.247"; // 要测试的 IP 地址
        String ipAddress = "47.94.136.94"; // 要测试的 IP 地址
        long start = System.currentTimeMillis();

        List<Integer> openPorts = scanPorts(ipAddress);
        long end = System.currentTimeMillis();
        System.out.println("测试耗时： " + (start - end));
        System.out.println("Telnet 成功的端口:");
        for (int port : openPorts) {
            System.out.println("端口 " + port + " 可以 telnet");
        }
    }

    public static List<Integer> scanPorts(String ipAddress) {
        List<Integer> openPorts = new ArrayList<>();
        ExecutorService executor = Executors.newFixedThreadPool(50); // 使用固定大小的线程池

        List<Future<Integer>> futures = new ArrayList<>();

        for (int port = 1; port <= 65535; port++) {
            int finalPort = port;
            Callable<Integer> callable = () -> {
                try {
                    Socket socket = new Socket();
                    socket.connect(new InetSocketAddress(ipAddress, finalPort), 100);
                    socket.close();
                    return finalPort;
                } catch (IOException e) {
                    return null;
                }
            };
            futures.add(executor.submit(callable));
        }

        for (Future<Integer> future : futures) {
            try {
                Integer port = future.get();
                if (port != null) {
                    openPorts.add(port);
                }
            } catch (InterruptedException | ExecutionException e) {
                // 处理异常
            }
        }

        executor.shutdown();
        return openPorts;
    }
}
