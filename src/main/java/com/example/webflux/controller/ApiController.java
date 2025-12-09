package com.example.webflux.controller;

import com.example.webflux.dto.Post;
import com.example.webflux.dto.User;
import com.example.webflux.service.ExternalApiService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ApiController {

    private final ExternalApiService externalApiService;

    /**
     * 모든 게시글 조회
     * GET /api/posts
     */
    @GetMapping("/posts")
    public Flux<Post> getAllPosts() {
        return externalApiService.getAllPosts();
    }

    /**
     * 특정 게시글 조회
     * GET /api/posts/{id}
     */
    @GetMapping("/posts/{id}")
    public Mono<Post> getPostById(@PathVariable Long id) {
        return externalApiService.getPostById(id);
    }

    /**
     * 사용자 정보 조회
     * GET /api/users/{id}
     */
    @GetMapping("/users/{id}")
    public Mono<User> getUserById(@PathVariable Long id) {
        return externalApiService.getUserById(id);
    }

    /**
     * Health Check
     * GET /api/health
     */
    @GetMapping("/health")
    public Mono<String> health() {
        return Mono.just("OK");
    }
}
