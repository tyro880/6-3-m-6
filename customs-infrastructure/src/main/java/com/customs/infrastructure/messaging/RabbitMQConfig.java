package com.customs.infrastructure.messaging;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String DECLARATION_EXCHANGE = "customs.declaration";
    public static final String WAREHOUSE_EXCHANGE = "customs.warehouse";

    public static final String DECLARATION_SUBMIT_QUEUE = "customs.declaration.submit";
    public static final String DECLARATION_STATUS_QUEUE = "customs.declaration.status";
    public static final String WAREHOUSE_OUTBOUND_QUEUE = "customs.warehouse.outbound";
    public static final String ES_INDEX_QUEUE = "customs.search.index";
    public static final String AUDIT_QUEUE = "customs.audit.log";
    public static final String BLOCKCHAIN_EVIDENCE_QUEUE = "customs.blockchain.evidence";

    @Bean
    public TopicExchange declarationExchange() {
        return new TopicExchange(DECLARATION_EXCHANGE);
    }

    @Bean
    public TopicExchange warehouseExchange() {
        return new TopicExchange(WAREHOUSE_EXCHANGE);
    }

    @Bean
    public Queue declarationSubmitQueue() {
        return QueueBuilder.durable(DECLARATION_SUBMIT_QUEUE)
                .withArgument("x-dead-letter-exchange", DECLARATION_EXCHANGE + ".dlx")
                .build();
    }

    @Bean
    public Queue declarationStatusQueue() {
        return QueueBuilder.durable(DECLARATION_STATUS_QUEUE).build();
    }

    @Bean
    public Queue warehouseOutboundQueue() {
        return QueueBuilder.durable(WAREHOUSE_OUTBOUND_QUEUE).build();
    }

    @Bean
    public Queue esIndexQueue() {
        return QueueBuilder.durable(ES_INDEX_QUEUE).build();
    }

    @Bean
    public Queue auditQueue() {
        return QueueBuilder.durable(AUDIT_QUEUE).build();
    }

    @Bean
    public Queue blockchainEvidenceQueue() {
        return QueueBuilder.durable(BLOCKCHAIN_EVIDENCE_QUEUE).build();
    }

    @Bean
    public Binding declarationSubmitBinding() {
        return BindingBuilder.bind(declarationSubmitQueue())
                .to(declarationExchange())
                .with("declaration.submit.#");
    }

    @Bean
    public Binding declarationStatusBinding() {
        return BindingBuilder.bind(declarationStatusQueue())
                .to(declarationExchange())
                .with("declaration.status.#");
    }

    @Bean
    public Binding warehouseOutboundBinding() {
        return BindingBuilder.bind(warehouseOutboundQueue())
                .to(warehouseExchange())
                .with("warehouse.outbound.#");
    }

    @Bean
    public Binding esIndexBinding() {
        return BindingBuilder.bind(esIndexQueue())
                .to(declarationExchange())
                .with("declaration.index.#");
    }

    @Bean
    public Binding blockchainEvidenceBinding() {
        return BindingBuilder.bind(blockchainEvidenceQueue())
                .to(declarationExchange())
                .with("declaration.blockchain.#");
    }

    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        return template;
    }
}
