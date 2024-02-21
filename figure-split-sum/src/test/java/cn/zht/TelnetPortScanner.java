package cn.zht;

import java.io.IOException;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

/**
 * 普通方法telnet指定ip端口
 */
public class TelnetPortScanner {

    public static void main(String[] args) {
        String ipAddress = "127.0.0.1"; // 要测试的 IP 地址
        List<Integer> openPorts = scanPorts(ipAddress);

        System.out.println("Telnet 成功的端口:");
        for (int port : openPorts) {
            System.out.println("端口 " + port + " 可以 telnet");
        }
    }

    public static List<Integer> scanPorts(String ipAddress) {
        List<Integer> openPorts = new ArrayList<>();

        // 指定要扫描的端口范围
        int minPort = 1;
        int maxPort = 65535;

        for (int port = minPort; port <= maxPort; port++) {
            try {
                // 尝试创建 Socket 连接到指定的 IP 地址和端口
                Socket socket = new Socket(ipAddress, port);

                // 如果连接成功，则将端口添加到开放端口列表中
                openPorts.add(port);

                // 关闭 Socket 连接
                socket.close();
            } catch (IOException e) {
                // 如果连接失败，则跳过该端口
                continue;
            }
        }

        return openPorts;
    }
}
