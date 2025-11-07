package com.wythe.mall.utils;

import java.util.UUID;

/**
 * 全链路追踪工具类
 * 实现请求的全链路追踪功能
 */
public class TraceUtils {

    // 线程本地存储，用于存储traceId
    private static ThreadLocal<String> traceIdThreadLocal = new ThreadLocal<>();

    /**
     * 生成traceId
     * @return traceId
     */
    public static String generateTraceId() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 获取当前traceId
     * @return 当前traceId
     */
    public static String getTraceId() {
        String traceId = traceIdThreadLocal.get();
        if (traceId == null) {
            traceId = generateTraceId();
            traceIdThreadLocal.set(traceId);
        }
        return traceId;
    }

    /**
     * 设置traceId
     * @param traceId traceId
     */
    public static void setTraceId(String traceId) {
        traceIdThreadLocal.set(traceId);
    }

    /**
     * 清除traceId
     */
    public static void clearTraceId() {
        traceIdThreadLocal.remove();
    }

    /**
     * 记录请求开始
     * @param url 请求URL
     * @param params 请求参数
     * @return traceId
     */
    public static String startTrace(String url, String params) {
        String traceId = getTraceId();
        // TODO: 实现请求开始的日志记录
        System.out.println("Trace start - traceId: " + traceId + ", url: " + url + ", params: " + params);
        return traceId;
    }

    /**
     * 记录请求结束
     * @param traceId traceId
     * @param result 响应结果
     * @param costTime 耗时（毫秒）
     */
    public static void endTrace(String traceId, String result, long costTime) {
        // TODO: 实现请求结束的日志记录
        System.out.println("Trace end - traceId: " + traceId + ", result: " + result + ", costTime: " + costTime + "ms");
    }

    /**
     * 记录请求异常
     * @param traceId traceId
     * @param exception 异常信息
     * @param costTime 耗时（毫秒）
     */
    public static void traceException(String traceId, Exception exception, long costTime) {
        // TODO: 实现请求异常的日志记录
        System.err.println("Trace exception - traceId: " + traceId + ", exception: " + exception.getMessage() + ", costTime: " + costTime + "ms");
        exception.printStackTrace();
    }
}
