package com.wythe.mall.utils;

import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;

/**
 * 限流工具类
 * 实现前端防刷、网关拦截和应用层差异化限流等功能
 */
public class RateLimitUtils {

    // Redis连接池
    private static JedisPool jedisPool = SeckillConfig.getJedisPool();

    /**
     * 前端防刷：用户级限流
     * @param userId 用户ID
     * @param limit 限制次数
     * @param seconds 时间窗口（秒）
     * @return 是否允许请求
     */
    public static boolean userRateLimit(String userId, int limit, int seconds) {
        try (Jedis jedis = jedisPool.getResource()) {
            String key = "rate:limit:user:" + userId;
            String count = jedis.get(key);
            if (count != null && Integer.parseInt(count) >= limit) {
                return false;
            }
            jedis.incr(key);
            jedis.expire(key, seconds);
            return true;
        }
    }

    /**
     * 前端防刷：IP级限流
     * @param ip IP地址
     * @param limit 限制次数
     * @param seconds 时间窗口（秒）
     * @return 是否允许请求
     */
    public static boolean ipRateLimit(String ip, int limit, int seconds) {
        try (Jedis jedis = jedisPool.getResource()) {
            String key = "rate:limit:ip:" + ip;
            String count = jedis.get(key);
            if (count != null && Integer.parseInt(count) >= limit) {
                return false;
            }
            jedis.incr(key);
            jedis.expire(key, seconds);
            return true;
        }
    }

    /**
     * 网关拦截：检查请求签名
     * @param request 请求参数
     * @param signature 签名
     * @return 是否允许请求
     */
    public static boolean checkSignature(String request, String signature) {
        // TODO: 实现签名验证逻辑
        return true;
    }

    /**
     * 网关拦截：检查参数合法性
     * @param request 请求参数
     * @return 是否允许请求
     */
    public static boolean checkParams(String request) {
        // TODO: 实现参数校验逻辑
        return true;
    }

    /**
     * 应用层差异化限流：根据用户风险等级限流
     * @param userId 用户ID
     * @return 是否允许请求
     */
    public static boolean applicationRateLimit(String userId) {
        // TODO: 实现应用层差异化限流逻辑
        // 示例：根据用户风险等级调整限流策略
        int riskLevel = getUserRiskLevel(userId);
        switch (riskLevel) {
            case 1: // 低风险
                return userRateLimit(userId, 20, 60);
            case 2: // 中风险
                return userRateLimit(userId, 10, 60);
            case 3: // 高风险
                return userRateLimit(userId, 5, 60);
            default:
                return userRateLimit(userId, 15, 60);
        }
    }

    /**
     * 获取用户风险等级
     * @param userId 用户ID
     * @return 风险等级（1-低，2-中，3-高）
     */
    private static int getUserRiskLevel(String userId) {
        // TODO: 实现获取用户风险等级的逻辑
        return 1;
    }

    /**
     * 异常区域识别：检查IP是否来自异常区域
     * @param ip IP地址
     * @return 是否来自异常区域
     */
    public static boolean checkAbnormalArea(String ip) {
        // TODO: 实现异常区域识别逻辑
        return false;
    }
}
