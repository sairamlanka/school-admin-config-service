package com.school_admin_config_service.serviceImpl;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.school_admin_config_service.dto.SchoolResponse;
import com.school_admin_config_service.exception.ResourceNotFoundException;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Component
@Slf4j
public class SchoolWebClient {

    private final WebClient webClient;

    public SchoolWebClient(WebClient webClient) {
        this.webClient = webClient;
    }
    @Cacheable(value="schoolId", key="#root.args[0]")
    public SchoolResponse isSchoolExists(String schoolId) {

        try {
            return webClient.get()
                    .uri("http://localhost:8080/api/schools/{id}", schoolId)
                    .retrieve()
                    .onStatus(
                        HttpStatusCode::is4xxClientError,
                        response -> Mono.error(
                            new ResourceNotFoundException(
                                "School not found with id: " + schoolId
                            )
                        )
                    )
                    .onStatus(
                        HttpStatusCode::is5xxServerError,
                        response -> Mono.error(
                            new RuntimeException("School service unavailable")
                        )
                    )
                    .bodyToMono(SchoolResponse.class)
                    .block();
        } catch (Exception ex) {
            log.error("Error while calling School Service", ex);
            throw new ResourceNotFoundException(
                    "Unable to validate schoolId: " + schoolId);
        }
    }
    
}
