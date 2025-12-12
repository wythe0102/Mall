package com.wythe.mall.utils;

import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

/**
 * 秒杀配置类
 * 配置Redis、Redisson、RabbitMQ和Seata等组件
 */
public class SeckillConfig {

    // Redis配置
    private static final String REDIS_HOST = "localhost";
    private static final int REDIS_PORT = 6379;
    private static final int REDIS_MAX_TOTAL = 100;
    private static final int REDIS_MAX_IDLE = 20;
    private static final long REDIS_MAX_WAIT_MILLIS = 10000;

    // Redisson配置
    private static final String REDISSON_ADDRESS = "redis://localhost:6379";

    // RabbitMQ配置
    private static final String RABBITMQ_HOST = "localhost";
    private static final int RABBITMQ_PORT = 5672;
    private static final String RABBITMQ_USERNAME = "guest";
    private static final String RABBITMQ_PASSWORD = "guest";
    private static final String RABBITMQ_VIRTUAL_HOST = "/";

    // Seata配置
    private static final String SEATA_TX_GROUP = "my_test_tx_group";
    private static final String SEATA_NACOS_SERVER_ADDR = "localhost:8848";

    /**
     * 获取Redis连接池
     * @return Redis连接池
     */
    public static JedisPool getJedisPool() {
        JedisPoolConfig poolConfig = new JedisPoolConfig();
        poolConfig.setMaxTotal(REDIS_MAX_TOTAL);
        poolConfig.setMaxIdle(REDIS_MAX_IDLE);
        poolConfig.setMaxWaitMillis(REDIS_MAX_WAIT_MILLIS);
        return new JedisPool(poolConfig, REDIS_HOST, REDIS_PORT);
    }

    /**
     * 获取Redisson客户端
     * @return Redisson客户端
     */
    public static RedissonClient getRedissonClient() {
        Config config = new Config();
        config.useSingleServer().setAddress(REDISSON_ADDRESS);
        return Redisson.create(config);
    }

    /**
     * 获取RabbitMQ主机地址
     * @return RabbitMQ主机地址
     */
    public static String getRabbitmqHost() {
        return RABBITMQ_HOST;
    }

    /**
     * 获取RabbitMQ端口
     * @return RabbitMQ端口
     */
    public static int getRabbitmqPort() {
        return RABBITMQ_PORT;
    }

    /**
     * 获取RabbitMQ用户名
     * @return RabbitMQ用户名
     */
    public static String getRabbitmqUsername() {
        return RABBITMQ_USERNAME;
    }

    /**
     * 获取RabbitMQ密码
     * @return RabbitMQ密码
     */
    public static String getRabbitmqPassword() {
        return RABBITMQ_PASSWORD;
    }

    /**
     * 获取RabbitMQ虚拟主机
     * @return RabbitMQ虚拟主机
     */
    public static String getRabbitmqVirtualHost() {
        return RABBITMQ_VIRTUAL_HOST;
    }

    /**
     * 获取Seata事务组
     * @return Seata事务组
     */
    public static String getSeataTxGroup() {
        return SEATA_TX_GROUP;
    }

    /**
     * 获取Seata Nacos服务器地址
     * @return Seata Nacos服务器地址
     */
    public static String getSeataNacosServerAddr() {
        return SEATA_NACOS_SERVER_ADDR;
    }
}
