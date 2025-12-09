package com.example.webflux.service;

import com.example.webflux.dto.Post;
import com.example.webflux.dto.User;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Slf4j
@Service
public class ExternalApiService {

    private final WebClient webClient;

    public ExternalApiService(@Qualifier("jsonPlaceholderWebClient") WebClient webClient) {
        this.webClient = webClient;
    }

    /**
     * 모든 게시글 조회 (CircuitBreaker + Retry + Bulkhead 적용)
     */
    @CircuitBreaker(name = "externalApi", fallbackMethod = "getAllPostsFallback")
    @Retry(name = "externalApi")
    @Bulkhead(name = "externalApi")
    public Flux<Post> getAllPosts() {
        log.info("Calling external API to get all posts");
        return webClient.get()
                .uri("/posts")
                .retrieve()
                .bodyToFlux(Post.class)
                .doOnError(error -> log.error("Error fetching posts: {}", error.getMessage()))
                .doOnComplete(() -> log.info("Successfully fetched all posts"));
    }

    /**
     * 특정 게시글 조회 (CircuitBreaker + Retry 적용)
     */
    @CircuitBreaker(name = "externalApi", fallbackMethod = "getPostByIdFallback")
    @Retry(name = "externalApi")
    public Mono<Post> getPostById(Long id) {
        log.info("Calling external API to get post with id: {}", id);
        return webClient.get()
                .uri("/posts/{id}", id)
                .retrieve()
                .bodyToMono(Post.class)
                .doOnError(error -> log.error("Error fetching post {}: {}", id, error.getMessage()))
                .doOnSuccess(post -> log.info("Successfully fetched post: {}", id));
    }

    /**
     * 사용자 정보 조회 (CircuitBreaker + Retry + Bulkhead 적용)
     */
    @CircuitBreaker(name = "externalApi", fallbackMethod = "getUserByIdFallback")
    @Retry(name = "externalApi")
    @Bulkhead(name = "externalApi")
    public Mono<User> getUserById(Long id) {
        log.info("Calling external API to get user with id: {}", id);
        return webClient.get()
                .uri("/users/{id}", id)
                .retrieve()
                .bodyToMono(User.class)
                .doOnError(error -> log.error("Error fetching user {}: {}", id, error.getMessage()))
                .doOnSuccess(user -> log.info("Successfully fetched user: {}", id));
    }

    /**
     * getAllPosts의 Fallback 메서드
     */
    private Flux<Post> getAllPostsFallback(Exception e) {
        log.warn("Fallback triggered for getAllPosts: {}", e.getMessage());
        return Flux.just(new Post(0L, 0L, "Fallback Post", "Service is temporarily unavailable"));
    }

    /**
     * getPostById의 Fallback 메서드
     */
    private Mono<Post> getPostByIdFallback(Long id, Exception e) {
        log.warn("Fallback triggered for getPostById({}): {}", id, e.getMessage());
        return Mono.just(new Post(id, 0L, "Fallback Post", "Service is temporarily unavailable"));
    }

    /**
     * getUserById의 Fallback 메서드
     */
    private Mono<User> getUserByIdFallback(Long id, Exception e) {
        log.warn("Fallback triggered for getUserById({}): {}", id, e.getMessage());
        return Mono.just(new User(id, "Fallback User", "fallback", "fallback@example.com"));
    }
}
