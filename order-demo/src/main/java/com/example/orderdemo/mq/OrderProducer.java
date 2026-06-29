package com.example.orderdemo.mq;

import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class OrderProducer {
    private final ObjectProvider<RocketMQTemplate> rocketMQTemplate;
    private final boolean enabled;
    private final String topic;

    public OrderProducer(ObjectProvider<RocketMQTemplate> rocketMQTemplate,
                         @Value("${demo.rocketmq.enabled:false}") boolean enabled,
                         @Value("${demo.rocketmq.topic:order-topic}") String topic) {
        this.rocketMQTemplate = rocketMQTemplate;
        this.enabled = enabled;
        this.topic = topic;
    }

    public void sendOrderCreated(Long orderId) {
        if (!enabled) {
            // 默认关闭真实 RocketMQ，方便没有 MQ 环境时也能学习业务流程。
            System.out.println("RocketMQ 未启用，模拟发送订单消息：" + orderId);
            return;
        }
        // 启用 RocketMQ 后，订单创建成功会发送到 order-topic。
        rocketMQTemplate.getObject().convertAndSend(topic, "orderId=" + orderId);
    }
}
