package com.wythe.mall.utils;

import org.redisson.Redisson;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

import java.util.concurrent.TimeUnit;

/**
 * 秒杀服务类
 * 实现分层限流、分布式锁、Redis与数据库双重校验、分布式事务等功能
 */
public class SeckillService {

    // Redis连接池
    private static JedisPool jedisPool;
    // Redisson客户端
    private static RedissonClient redissonClient;

    static {
        // 初始化Redis连接池
        JedisPoolConfig poolConfig = new JedisPoolConfig();
        poolConfig.setMaxTotal(100);
        poolConfig.setMaxIdle(20);
        poolConfig.setMaxWaitMillis(10000);
        jedisPool = new JedisPool(poolConfig, "localhost", 6379);

        // 初始化Redisson客户端
        Config config = new Config();
        config.useSingleServer().setAddress("redis://localhost:6379");
        redissonClient = Redisson.create(config);
    }

    /**
     * 前端防刷：检查用户请求频率
     * @param userId 用户ID
     * @param ip IP地址
     * @return 是否允许请求
     */
    public static boolean checkFrontendRateLimit(String userId, String ip) {
        try (Jedis jedis = jedisPool.getResource()) {
            // 用户级限流：每分钟最多10次请求
            String userKey = "seckill:rate:user:" + userId;
            String userCount = jedis.get(userKey);
            if (userCount != null && Integer.parseInt(userCount) >= 10) {
                return false;
            }
            jedis.incr(userKey);
            jedis.expire(userKey, 60);

            // IP级限流：每分钟最多20次请求
            String ipKey = "seckill:rate:ip:" + ip;
            String ipCount = jedis.get(ipKey);
            if (ipCount != null && Integer.parseInt(ipCount) >= 20) {
                return false;
            }
            jedis.incr(ipKey);
            jedis.expire(ipKey, 60);

            return true;
        }
    }

    /**
     * 网关拦截：检查请求合法性
     * @param request 请求参数
     * @return 是否允许请求
     */
    public static boolean checkGatewayInterceptor(String request) {
        // TODO: 实现网关拦截逻辑，如签名验证、参数校验等
        return true;
    }

    /**
     * 应用层差异化限流：根据用户风险等级自适应限流
     * @param userId 用户ID
     * @return 是否允许请求
     */
    public static boolean checkApplicationRateLimit(String userId) {
        // TODO: 实现应用层差异化限流逻辑，如根据用户风险等级调整限流策略
        return true;
    }

    /**
     * 秒杀核心逻辑
     * @param seckillId 秒杀活动ID
     * @param userId 用户ID
     * @param ip IP地址
     * @return 是否秒杀成功
     */
    public boolean seckill(String seckillId, String userId, String ip) {
        // 1. 分层限流检查
        if (!checkFrontendRateLimit(userId, ip)) {
            return false;
        }

        if (!checkGatewayInterceptor("")) {
            return false;
        }

        if (!checkApplicationRateLimit(userId)) {
            return false;
        }

        // 2. Redis预减库存
        try (Jedis jedis = jedisPool.getResource()) {
            String stockKey = "seckill:stock:" + seckillId;
            Long stock = jedis.decr(stockKey);
            if (stock < 0) {
                // 库存不足
                jedis.incr(stockKey); // 恢复库存
                return false;
            }

            // 3. 分布式锁：Redisson公平锁 + 自动续期
            RLock lock = redissonClient.getFairLock("seckill:lock:" + seckillId);
            try {
                // 尝试获取锁，最多等待5秒，锁自动续期
                if (lock.tryLock(5, TimeUnit.SECONDS)) {
                    // 4. 数据库双重校验库存
                    int dbStock = getStockFromDatabase(seckillId);
                    if (dbStock <= 0) {
                        // 库存不足
                        jedis.incr(stockKey); // 恢复Redis库存
                        return false;
                    }

                    // 5. 扣减数据库库存
                    boolean success = decreaseStockFromDatabase(seckillId);
                    if (!success) {
                        jedis.incr(stockKey); // 恢复Redis库存
                        return false;
                    }

                    // 6. 生成订单
                    String orderId = generateOrder(seckillId, userId);
                    if (orderId == null) {
                        jedis.incr(stockKey); // 恢复Redis库存
                        return false;
                    }

                    // 7. 发送优惠券
                    sendCoupon(userId);

                    // 8. 发送消息到RabbitMQ死信队列，确保最终一致性
                    sendMessageToRabbitMQ(seckillId, userId, orderId);

                    return true;
                }
            } catch (InterruptedException e) {
                e.printStackTrace();
            } finally {
                if (lock.isHeldByCurrentThread()) {
                    lock.unlock();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    /**
     * 从数据库获取库存
     * @param seckillId 秒杀活动ID
     * @return 库存数量
     */
    private int getStockFromDatabase(String seckillId) {
        // TODO: 实现从数据库获取库存的逻辑
        return 100;
    }

    /**
     * 从数据库扣减库存
     * @param seckillId 秒杀活动ID
     * @return 是否扣减成功
     */
    private boolean decreaseStockFromDatabase(String seckillId) {
        // TODO: 实现从数据库扣减库存的逻辑
        return true;
    }

    /**
     * 生成订单
     * @param seckillId 秒杀活动ID
     * @param userId 用户ID
     * @return 订单ID
     */
    private String generateOrder(String seckillId, String userId) {
        // TODO: 实现生成订单的逻辑
        return "order_" + System.currentTimeMillis();
    }

    /**
     * 发送优惠券
     * @param userId 用户ID
     */
    private void sendCoupon(String userId) {
        // TODO: 实现发送优惠券的逻辑
    }

    /**
     * 发送消息到RabbitMQ死信队列
     * @param seckillId 秒杀活动ID
     * @param userId 用户ID
     * @param orderId 订单ID
     */
    private void sendMessageToRabbitMQ(String seckillId, String userId, String orderId) {
        // TODO: 实现发送消息到RabbitMQ死信队列的逻辑
    }

    /**
     * 处理RabbitMQ消息，确保最终一致性
     * @param message 消息内容
     */
    public void handleRabbitMQMessage(String message) {
        // TODO: 实现处理RabbitMQ消息的逻辑，确保最终一致性
    }

    /**
     * 幂等性检查：防止重复消费
     * @param messageId 消息ID
     * @return 是否已消费
     */
    public boolean checkIdempotency(String messageId) {
        try (Jedis jedis = jedisPool.getResource()) {
            String key = "seckill:idempotent:" + messageId;
            Long result = jedis.setnx(key, "1");
            if (result == 1) {
                jedis.expire(key, 3600); // 1小时后过期
                return false; // 未消费
            }
            return true; // 已消费
        }
    }
}
