package com.wythe.mall.utils;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.DeliverCallback;

import java.io.IOException;
import java.util.concurrent.TimeoutException;

/**
 * RabbitMQ工具类
 * 实现消息发送和接收功能
 */
public class RabbitMQUtils {

    // 秒杀订单队列
    public static final String SECKILL_ORDER_QUEUE = "seckill_order_queue";
    // 死信队列
    public static final String DEAD_LETTER_QUEUE = "dead_letter_queue";
    // 死信交换机
    public static final String DEAD_LETTER_EXCHANGE = "dead_letter_exchange";
    // 死信路由键
    public static final String DEAD_LETTER_ROUTING_KEY = "dead_letter_routing_key";

    // RabbitMQ连接工厂
    private static ConnectionFactory connectionFactory;

    static {
        connectionFactory = new ConnectionFactory();
        connectionFactory.setHost(SeckillConfig.getRabbitmqHost());
        connectionFactory.setPort(SeckillConfig.getRabbitmqPort());
        connectionFactory.setUsername(SeckillConfig.getRabbitmqUsername());
        connectionFactory.setPassword(SeckillConfig.getRabbitmqPassword());
        connectionFactory.setVirtualHost(SeckillConfig.getRabbitmqVirtualHost());
    }

    /**
     * 获取RabbitMQ连接
     * @return RabbitMQ连接
     * @throws IOException
     * @throws TimeoutException
     */
    public static Connection getConnection() throws IOException, TimeoutException {
        return connectionFactory.newConnection();
    }

    /**
     * 获取RabbitMQ通道
     * @return RabbitMQ通道
     * @throws IOException
     * @throws TimeoutException
     */
    public static Channel getChannel() throws IOException, TimeoutException {
        Connection connection = getConnection();
        return connection.createChannel();
    }

    /**
     * 发送消息到队列
     * @param queueName 队列名称
     * @param message 消息内容
     * @throws IOException
     * @throws TimeoutException
     */
    public static void sendMessage(String queueName, String message) throws IOException, TimeoutException {
        try (Channel channel = getChannel()) {
            // 声明队列
            channel.queueDeclare(queueName, true, false, false, null);
            // 发送消息
            channel.basicPublish("", queueName, null, message.getBytes());
        }
    }

    /**
     * 发送消息到死信队列
     * @param message 消息内容
     * @throws IOException
     * @throws TimeoutException
     */
    public static void sendToDeadLetterQueue(String message) throws IOException, TimeoutException {
        try (Channel channel = getChannel()) {
            // 声明死信交换机
            channel.exchangeDeclare(DEAD_LETTER_EXCHANGE, "direct", true);
            // 声明死信队列
            channel.queueDeclare(DEAD_LETTER_QUEUE, true, false, false, null);
            // 绑定死信队列到死信交换机
            channel.queueBind(DEAD_LETTER_QUEUE, DEAD_LETTER_EXCHANGE, DEAD_LETTER_ROUTING_KEY);
            // 发送消息到死信交换机
            channel.basicPublish(DEAD_LETTER_EXCHANGE, DEAD_LETTER_ROUTING_KEY, null, message.getBytes());
        }
    }

    /**
     * 接收消息
     * @param queueName 队列名称
     * @param deliverCallback 消息处理回调
     * @throws IOException
     * @throws TimeoutException
     */
    public static void receiveMessage(String queueName, DeliverCallback deliverCallback) throws IOException, TimeoutException {
        Channel channel = getChannel();
        // 声明队列
        channel.queueDeclare(queueName, true, false, false, null);
        // 接收消息
        channel.basicConsume(queueName, true, deliverCallback, consumerTag -> {});
    }

    /**
     * 声明带有死信队列的队列
     * @param queueName 队列名称
     * @throws IOException
     * @throws TimeoutException
     */
    public static void declareQueueWithDeadLetter(String queueName) throws IOException, TimeoutException {
        try (Channel channel = getChannel()) {
            // 声明死信交换机
            channel.exchangeDeclare(DEAD_LETTER_EXCHANGE, "direct", true);
            // 声明死信队列
            channel.queueDeclare(DEAD_LETTER_QUEUE, true, false, false, null);
            // 绑定死信队列到死信交换机
            channel.queueBind(DEAD_LETTER_QUEUE, DEAD_LETTER_EXCHANGE, DEAD_LETTER_ROUTING_KEY);
            // 声明普通队列并设置死信交换机
            channel.queueDeclare(queueName, true, false, false, null, 
                    java.util.Collections.singletonMap("x-dead-letter-exchange", DEAD_LETTER_EXCHANGE));
        }
    }
}
