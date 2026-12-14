package com.example.demo.client;

import com.example.demo.dto.DepartmentInfo;
import com.example.demo.exception.DepartmentServiceUnavailableException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Optional;

// Sends HTTP requests to the other microservice; the rest of our code just calls a Java method.
@Component
public class DepartmentClient {

    private final RestClient restClient;

    public DepartmentClient(@Value("${department.service.url:http://localhost:8081}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    public Optional<DepartmentInfo> findByName(String name) {
        try {
            return Optional.ofNullable(restClient.get()
                    .uri("/api/departments/{name}", name)
                    .retrieve()
                    .body(DepartmentInfo.class));
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        } catch (RestClientException e) {
            throw new DepartmentServiceUnavailableException("department-service is unavailable", e);
        }
    }
}
