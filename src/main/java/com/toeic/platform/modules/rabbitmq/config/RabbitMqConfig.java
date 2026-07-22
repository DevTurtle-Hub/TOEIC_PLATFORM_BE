package com.toeic.platform.modules.rabbitmq.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.toeic.platform.modules.rabbitmq.properties.CourseEventQueueProperties;
import com.toeic.platform.modules.rabbitmq.properties.EmailQueueProperties;
import com.toeic.platform.modules.rabbitmq.properties.ExamEventQueueProperties;
import com.toeic.platform.modules.rabbitmq.properties.InvoiceQueueProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
@EnableRabbit
@EnableConfigurationProperties({
        EmailQueueProperties.class,
        InvoiceQueueProperties.class,
        CourseEventQueueProperties.class,
        ExamEventQueueProperties.class
})
public class RabbitMqConfig {

    private final EmailQueueProperties emailProperties;
    private final InvoiceQueueProperties invoiceProperties;
    private final CourseEventQueueProperties courseEventProperties;
    private final ExamEventQueueProperties examEventProperties;

    @Bean
    public Queue emailQueue() {
        return QueueBuilder.durable(emailProperties.getQueueName())
                .deadLetterExchange(emailProperties.getDeadLetterExchangeName())
                .deadLetterRoutingKey(emailProperties.getDeadLetterRoutingKey())
                .build();
    }

    @Bean
    public DirectExchange emailExchange() {
        return new DirectExchange(emailProperties.getExchangeName(), true, false);
    }

    @Bean
    public Binding emailBinding(
            @Qualifier("emailQueue") Queue emailQueue,
            @Qualifier("emailExchange") DirectExchange emailExchange
    ) {
        return BindingBuilder.bind(emailQueue)
                .to(emailExchange)
                .with(emailProperties.getRoutingKey());
    }

    @Bean
    public Queue emailDeadLetterQueue() {
        return QueueBuilder.durable(emailProperties.getDeadLetterQueueName()).build();
    }

    @Bean
    public DirectExchange emailDeadLetterExchange() {
        return new DirectExchange(emailProperties.getDeadLetterExchangeName(), true, false);
    }

    @Bean
    public Binding emailDeadLetterBinding(
            @Qualifier("emailDeadLetterQueue") Queue emailDeadLetterQueue,
            @Qualifier("emailDeadLetterExchange") DirectExchange emailDeadLetterExchange
    ) {
        return BindingBuilder.bind(emailDeadLetterQueue)
                .to(emailDeadLetterExchange)
                .with(emailProperties.getDeadLetterRoutingKey());
    }

    @Bean
    public Queue invoiceEmailQueue() {
        return QueueBuilder.durable(invoiceProperties.getQueueName())
                .deadLetterExchange(invoiceProperties.getDeadLetterExchangeName())
                .deadLetterRoutingKey(invoiceProperties.getDeadLetterRoutingKey())
                .build();
    }

    @Bean
    public DirectExchange invoiceEmailExchange() {
        return new DirectExchange(invoiceProperties.getExchangeName(), true, false);
    }

    @Bean
    public Binding invoiceEmailBinding(
            @Qualifier("invoiceEmailQueue") Queue invoiceEmailQueue,
            @Qualifier("invoiceEmailExchange") DirectExchange invoiceEmailExchange
    ) {
        return BindingBuilder.bind(invoiceEmailQueue)
                .to(invoiceEmailExchange)
                .with(invoiceProperties.getRoutingKey());
    }

    @Bean
    public Queue invoiceEmailDeadLetterQueue() {
        return QueueBuilder.durable(invoiceProperties.getDeadLetterQueueName()).build();
    }

    @Bean
    public DirectExchange invoiceEmailDeadLetterExchange() {
        return new DirectExchange(invoiceProperties.getDeadLetterExchangeName(), true, false);
    }

    @Bean
    public Binding invoiceEmailDeadLetterBinding(
            @Qualifier("invoiceEmailDeadLetterQueue") Queue invoiceEmailDeadLetterQueue,
            @Qualifier("invoiceEmailDeadLetterExchange") DirectExchange invoiceEmailDeadLetterExchange
    ) {
        return BindingBuilder.bind(invoiceEmailDeadLetterQueue)
                .to(invoiceEmailDeadLetterExchange)
                .with(invoiceProperties.getDeadLetterRoutingKey());
    }

    @Bean
    public Queue courseEventQueue() {
        return QueueBuilder.durable(courseEventProperties.getQueueName())
                .deadLetterExchange(courseEventProperties.getDeadLetterExchangeName())
                .deadLetterRoutingKey(courseEventProperties.getDeadLetterRoutingKey())
                .build();
    }

    @Bean
    public DirectExchange courseEventExchange() {
        return new DirectExchange(courseEventProperties.getExchangeName(), true, false);
    }

    @Bean
    public Binding courseEventBinding(
            @Qualifier("courseEventQueue") Queue courseEventQueue,
            @Qualifier("courseEventExchange") DirectExchange courseEventExchange
    ) {
        return BindingBuilder.bind(courseEventQueue)
                .to(courseEventExchange)
                .with(courseEventProperties.getRoutingKey());
    }

    @Bean
    public Queue courseEventDeadLetterQueue() {
        return QueueBuilder.durable(courseEventProperties.getDeadLetterQueueName()).build();
    }

    @Bean
    public DirectExchange courseEventDeadLetterExchange() {
        return new DirectExchange(courseEventProperties.getDeadLetterExchangeName(), true, false);
    }

    @Bean
    public Binding courseEventDeadLetterBinding(
            @Qualifier("courseEventDeadLetterQueue") Queue courseEventDeadLetterQueue,
            @Qualifier("courseEventDeadLetterExchange") DirectExchange courseEventDeadLetterExchange
    ) {
        return BindingBuilder.bind(courseEventDeadLetterQueue)
                .to(courseEventDeadLetterExchange)
                .with(courseEventProperties.getDeadLetterRoutingKey());
    }

    @Bean
    public Queue examEventQueue() {
        return QueueBuilder.durable(examEventProperties.getQueueName())
                .deadLetterExchange(examEventProperties.getDeadLetterExchangeName())
                .deadLetterRoutingKey(examEventProperties.getDeadLetterRoutingKey())
                .build();
    }

    @Bean
    public DirectExchange examEventExchange() {
        return new DirectExchange(examEventProperties.getExchangeName(), true, false);
    }

    @Bean
    public Binding examEventBinding(
            @Qualifier("examEventQueue") Queue examEventQueue,
            @Qualifier("examEventExchange") DirectExchange examEventExchange
    ) {
        return BindingBuilder.bind(examEventQueue)
                .to(examEventExchange)
                .with(examEventProperties.getRoutingKey());
    }

    @Bean
    public Queue examEventDeadLetterQueue() {
        return QueueBuilder.durable(examEventProperties.getDeadLetterQueueName()).build();
    }

    @Bean
    public DirectExchange examEventDeadLetterExchange() {
        return new DirectExchange(examEventProperties.getDeadLetterExchangeName(), true, false);
    }

    @Bean
    public Binding examEventDeadLetterBinding(
            @Qualifier("examEventDeadLetterQueue") Queue examEventDeadLetterQueue,
            @Qualifier("examEventDeadLetterExchange") DirectExchange examEventDeadLetterExchange
    ) {
        return BindingBuilder.bind(examEventDeadLetterQueue)
                .to(examEventDeadLetterExchange)
                .with(examEventProperties.getDeadLetterRoutingKey());
    }

    @Bean
    public MessageConverter rabbitMessageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter rabbitMessageConverter) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(rabbitMessageConverter);
        return rabbitTemplate;
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            MessageConverter rabbitMessageConverter
    ) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(rabbitMessageConverter);
        factory.setDefaultRequeueRejected(false);
        return factory;
    }
}
