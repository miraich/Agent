package com.andrey.agent.config;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableRabbit
public class RabbitConfig {

    public static final String TASK_EXCHANGE = "tasks-exchange";
    public static final String RESULT_EXCHANGE = "results-exchange";
    public static final String RESULT_ROUTING_KEY = "results-task-";

    @Bean
    public TopicExchange taskExchange() {
        return new TopicExchange(TASK_EXCHANGE);
    }

    @Bean
    public Queue httpTaskQueue() {
        return new Queue("http-tasks-agent-" + AgentConfig.AGENT_ID, true, false, false);
    }

    @Bean
    public Queue pingTaskQueue() {
        return new Queue("ping-tasks-agent-" + AgentConfig.AGENT_ID, true, false, false);
    }

    @Bean
    public Queue tcpTaskQueue() {
        return new Queue("tcp-tasks-agent-" + AgentConfig.AGENT_ID, true, false, false);
    }

    @Bean
    public Queue dnsTaskQueue() {
        return new Queue("dns-tasks-agent-" + AgentConfig.AGENT_ID, true, false, false);
    }

    @Bean
    public Queue tracerouteTaskQueue() {
        return new Queue("traceroute-tasks-agent-" + AgentConfig.AGENT_ID, true, false, false);
    }


    @Bean
    public Binding httpBinding(Queue httpTaskQueue, TopicExchange taskExchange) {
        return BindingBuilder.bind(httpTaskQueue)
                .to(taskExchange)
                .with("task-HTTP");
    }

    @Bean
    public Binding pingBinding(Queue pingTaskQueue, TopicExchange taskExchange) {
        return BindingBuilder.bind(pingTaskQueue)
                .to(taskExchange)
                .with("task-PING");
    }

    @Bean
    public Binding tcpBinding(Queue tcpTaskQueue, TopicExchange taskExchange) {
        return BindingBuilder.bind(tcpTaskQueue)
                .to(taskExchange)
                .with("task-TCP");
    }

    @Bean
    public Binding dnsBinding(Queue dnsTaskQueue, TopicExchange taskExchange) {
        return BindingBuilder.bind(dnsTaskQueue)
                .to(taskExchange)
                .with("task-DNS");
    }

    @Bean
    public Binding tracerouteBinding(Queue tracerouteTaskQueue, TopicExchange taskExchange) {
        return BindingBuilder.bind(tracerouteTaskQueue)
                .to(taskExchange)
                .with("task-TRACEROUTE");
    }

    @Bean
    public MessageConverter jsonMessageConverter(ObjectMapper objectMapper) {
        objectMapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        return new Jackson2JsonMessageConverter(objectMapper);
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter converter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(converter);
        return template;
    }
}
