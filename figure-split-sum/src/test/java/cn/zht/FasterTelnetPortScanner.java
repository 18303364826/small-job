package cn.zht;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class FasterTelnetPortScanner {

    public static void main(String[] args) {
        String ipAddress = "127.0.0.1"; // 要测试的 IP 地址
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

        // 创建一个端口范围的并行流
        List<Integer> portRange = IntStream.rangeClosed(1, 65535).boxed().collect(Collectors.toList());
        portRange.parallelStream().forEach(port -> {
            try {
                // 尝试连接到指定的 IP 地址和端口
                Socket socket = new Socket();
                socket.connect(new InetSocketAddress(ipAddress, port), 100);

                // 如果连接成功，则将端口添加到开放端口列表中
                openPorts.add(port);

                // 关闭 Socket 连接
                socket.close();
            } catch (IOException e) {
                // 连接失败，继续下一个端口的尝试
            }
        });

        return openPorts;
    }
}
