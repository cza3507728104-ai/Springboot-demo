package com.example.orderdemo.mq;

import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "demo.rocketmq.enabled", havingValue = "true")
@RocketMQMessageListener(topic = "${demo.rocketmq.topic:order-topic}", consumerGroup = "order-demo-consumer")
public class OrderConsumer implements RocketMQListener<String> {
    @Override
    public void onMessage(String message) {
        // 消费订单消息，这里用打印日志模拟后续通知或异步处理。
        System.out.println("收到订单消息：" + message);
    }
}
