package cn.split;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 启动程序
 *
 * @author zht
 */
@SpringBootApplication
@EnableScheduling
public class SplitSumApplication {
    public static void main(String[] args) {
        SpringApplication.run(SplitSumApplication.class, args);
        System.err.println("服务启动成功");
    }
}
