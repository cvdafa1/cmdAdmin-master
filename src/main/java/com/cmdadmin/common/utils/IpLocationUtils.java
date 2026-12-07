package com.cmdadmin.common.utils;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * IP地址归属地解析工具类
 * 支持在线 API 解析和本地简单判断
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Slf4j
@Component
public class IpLocationUtils {

    /**
     * 初始化
     */
    @PostConstruct
    public void init() {
        log.info("IP地址解析工具初始化完成");
    }

    /**
     * 根据 IP 地址获取地理位置
     *
     * @param ip IP地址
     * @return 地理位置信息
     */
    public static String getLocation(String ip) {
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            return "未知";
        }

        // 处理本地地址
        if ("127.0.0.1".equals(ip) || "0:0:0:0:0:0:0:1".equals(ip)) {
            return "本地";
        }

        // 处理内网地址
        if (isPrivateIp(ip)) {
            return "内网IP";
        }

        // 尝试在线解析（异步方式，避免阻塞）
        // 这里返回简化的地址信息，实际项目中可以接入第三方 IP 库
        return parseSimpleLocation(ip);
    }

    /**
     * 判断是否为内网 IP
     */
    private static boolean isPrivateIp(String ip) {
        // 10.0.0.0/8
        if (ip.startsWith("10.")) {
            return true;
        }
        // 172.16.0.0/12
        if (ip.startsWith("172.")) {
            String[] parts = ip.split("\\.");
            if (parts.length > 1) {
                int second = Integer.parseInt(parts[1]);
                if (second >= 16 && second <= 31) {
                    return true;
                }
            }
        }
        // 192.168.0.0/16
        if (ip.startsWith("192.168.")) {
            return true;
        }
        // 169.254.0.0/16 (链路本地地址)
        if (ip.startsWith("169.254.")) {
            return true;
        }
        return false;
    }

    /**
     * 简单解析 IP 地址归属地
     * 基于 IP 段进行简单判断（仅作示例，实际项目中建议使用专业 IP 库）
     */
    private static String parseSimpleLocation(String ip) {
        // 这里可以接入第三方 IP 地址库 API
        // 如：淘宝 IP 库、IP138、百度地图 IP 定位等
        // 示例：返回 IP 段信息
        String[] parts = ip.split("\\.");
        if (parts.length == 4) {
            int first = Integer.parseInt(parts[0]);
            int second = Integer.parseInt(parts[1]);

            // 基于 A 类地址段简单判断
            return switch (first) {
                case 1 -> "中国 电信";
                case 14 -> "中国 电信";
                case 36 -> "中国 电信";
                case 39 -> "中国 电信";
                case 42 -> "中国 教育网";
                case 43 -> "中国 教育网";
                case 49 -> "中国 教育网";
                case 58 -> "中国 联通";
                case 59 -> "中国 联通";
                case 60 -> "中国 电信";
                case 61 -> "中国 电信";
                case 101 -> "中国 电信";
                case 103 -> "中国 电信";
                case 106 -> "中国 联通";
                case 110 -> "中国 联通";
                case 111 -> "中国 联通";
                case 112 -> "中国 移动";
                case 113 -> "中国 电信";
                case 114 -> "中国 电信";
                case 115 -> "中国 电信";
                case 116 -> "中国 联通";
                case 117 -> "中国 电信";
                case 118 -> "中国 电信";
                case 119 -> "中国 电信";
                case 120 -> "中国 电信";
                case 121 -> "中国 电信";
                case 122 -> "中国 电信";
                case 123 -> "中国 电信";
                case 124 -> "中国 电信";
                case 125 -> "中国 联通";
                case 126 -> "中国 教育网";
                case 163 -> "中国 电信";
                case 171 -> "中国 联通";
                case 180 -> "中国 电信";
                case 182 -> "中国 电信";
                case 183 -> "中国 电信";
                case 202 -> "中国 电信";
                case 203 -> "中国 电信";
                case 210 -> "中国 电信";
                case 211 -> "中国 教育网";
                case 218 -> "中国 电信";
                case 219 -> "中国 电信";
                case 220 -> "中国 电信";
                case 221 -> "中国 联通";
                case 222 -> "中国 电信";
                case 223 -> "中国 电信";
                default -> "未知";
            };
        }
        return "未知";
    }
}
