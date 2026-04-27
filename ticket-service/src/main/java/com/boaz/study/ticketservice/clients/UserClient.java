package com.boaz.study.ticketservice.clients;

import com.boaz.study.ticketservice.dtos.UserDTO;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "user-service") // Le nom enregistré dans Eureka
public interface UserClient {

    @GetMapping("/api/users/{id}")
    @CircuitBreaker(name = "userServiceCB", fallbackMethod = "fallbackUser")
    @Retry(name = "userServiceRetry")
    UserDTO getUserById(@PathVariable("id") String id);

    // RES-003
    default UserDTO fallbackUser(String id, Throwable t) {
        return UserDTO.builder()
                .id(id)
                .username("Service Indisponible")
                .email("n/a")
                .build();
    }
}
