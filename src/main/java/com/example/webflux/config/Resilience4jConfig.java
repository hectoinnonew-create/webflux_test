package com.example.webflux.config;

import io.github.resilience4j.bulkhead.BulkheadRegistry;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.RetryRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;

@Slf4j
@Configuration
public class Resilience4jConfig {

    private final CircuitBreakerRegistry circuitBreakerRegistry;
    private final RetryRegistry retryRegistry;
    private final BulkheadRegistry bulkheadRegistry;

    public Resilience4jConfig(
            CircuitBreakerRegistry circuitBreakerRegistry,
            RetryRegistry retryRegistry,
            BulkheadRegistry bulkheadRegistry) {
        this.circuitBreakerRegistry = circuitBreakerRegistry;
        this.retryRegistry = retryRegistry;
        this.bulkheadRegistry = bulkheadRegistry;
    }

    @PostConstruct
    public void registerEventListeners() {
        registerCircuitBreakerEventListeners();
        registerRetryEventListeners();
        registerBulkheadEventListeners();
    }

    /**
     * CircuitBreaker 이벤트 리스너 등록
     */
    private void registerCircuitBreakerEventListeners() {
        circuitBreakerRegistry.circuitBreaker("externalApi").getEventPublisher()
                .onSuccess(event -> log.debug("CircuitBreaker Success: {}", event))
                .onError(event -> log.warn("CircuitBreaker Error: {}", event))
                .onStateTransition(event -> log.info("CircuitBreaker State Transition: {} -> {}",
                        event.getStateTransition().getFromState(),
                        event.getStateTransition().getToState()))
                .onSlowCallRateExceeded(event -> log.warn("CircuitBreaker Slow Call Rate Exceeded: {}", event))
                .onFailureRateExceeded(event -> log.warn("CircuitBreaker Failure Rate Exceeded: {}", event));
    }

    /**
     * Retry 이벤트 리스너 등록
     */
    private void registerRetryEventListeners() {
        retryRegistry.retry("externalApi").getEventPublisher()
                .onRetry(event -> log.info("Retry attempt #{} for: {}",
                        event.getNumberOfRetryAttempts(),
                        event.getName()))
                .onSuccess(event -> log.debug("Retry Success after {} attempts",
                        event.getNumberOfRetryAttempts()))
                .onError(event -> log.error("Retry failed after {} attempts: {}",
                        event.getNumberOfRetryAttempts(),
                        event.getLastThrowable().getMessage()));
    }

    /**
     * Bulkhead 이벤트 리스너 등록
     */
    private void registerBulkheadEventListeners() {
        bulkheadRegistry.bulkhead("externalApi").getEventPublisher()
                .onCallPermitted(event -> log.debug("Bulkhead Call Permitted: {}", event))
                .onCallRejected(event -> log.warn("Bulkhead Call Rejected: {}", event))
                .onCallFinished(event -> log.debug("Bulkhead Call Finished: {}", event));
    }
}
