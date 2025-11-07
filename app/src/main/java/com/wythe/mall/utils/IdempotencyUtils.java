package com.wythe.mall.utils;

import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;

/**
 * 幂等性工具类
 * 实现防重复消费功能
 */
public class IdempotencyUtils {

    // Redis连接池
    private static JedisPool jedisPool = SeckillConfig.getJedisPool();

    // 幂等性键的过期时间（秒）
    private static final int EXPIRE_TIME = 3600;

    /**
     * 检查是否已经处理过该请求
     * @param key 幂等性键
     * @return 是否已经处理过
     */
    public static boolean isProcessed(String key) {
        try (Jedis jedis = jedisPool.getResource()) {
            String value = jedis.get(key);
            return value != null && "processed".equals(value);
        }
    }

    /**
     * 标记请求为已处理
     * @param key 幂等性键
     */
    public static void markAsProcessed(String key) {
        try (Jedis jedis = jedisPool.getResource()) {
            jedis.set(key, "processed");
            jedis.expire(key, EXPIRE_TIME);
        }
    }

    /**
     * 生成幂等性键
     * @param userId 用户ID
     * @param seckillId 秒杀活动ID
     * @return 幂等性键
     */
    public static String generateIdempotencyKey(String userId, String seckillId) {
        return "idempotency:" + userId + ":" + seckillId;
    }

    /**
     * 生成幂等性键（带时间戳）
     * @param userId 用户ID
     * @param seckillId 秒杀活动ID
     * @param timestamp 时间戳
     * @return 幂等性键
     */
    public static String generateIdempotencyKey(String userId, String seckillId, long timestamp) {
        return "idempotency:" + userId + ":" + seckillId + ":" + timestamp;
    }

    /**
     * 生成幂等性键（带业务类型）
     * @param userId 用户ID
     * @param seckillId 秒杀活动ID
     * @param businessType 业务类型
     * @return 幂等性键
     */
    public static String generateIdempotencyKey(String userId, String seckillId, String businessType) {
        return "idempotency:" + userId + ":" + seckillId + ":" + businessType;
    }
}
