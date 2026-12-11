package com.ead.course.clients;

import com.ead.course.dtos.CourseUserRecordDto;
import com.ead.course.dtos.ResponsePageDto;
import com.ead.course.dtos.UserRecordDto;
import com.ead.course.exceptions.NotFoundException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.UUID;

import static org.springframework.http.MediaType.APPLICATION_JSON;

@Component
public class AuthUserClient {

    Logger logger = LogManager.getLogger(AuthUserClient.class);

    @Value("${ead.api.url.authuser}")
    String baseUrlSourse;

    final RestClient restClient;

    public AuthUserClient(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.build();
    }

    public Page<UserRecordDto> getAllUsersByCourse(UUID courseId, Pageable pageable) {
        String url = urlFormatter(courseId, pageable);

        try {
            return restClient
                .get()
                .uri(url)
                .retrieve()
                .body(new ParameterizedTypeReference<ResponsePageDto<UserRecordDto>>() { });

        } catch (RestClientException e) {
            logger.error("Error Request GET RestClient with cause: {}", e.getMessage());
            throw new RuntimeException("Error Request GET RestClient.");
        }
    }

    private String urlFormatter(UUID courseId, Pageable pageable) {
        return baseUrlSourse + "/users?courseId=" + courseId +
            "&page=" + pageable.getPageNumber() +
            "&size=" + pageable.getPageSize() +
            "&sort=" + pageable.getSort().toString().replaceAll(": ", ",");
    }

    public ResponseEntity<UserRecordDto> getOneUserById(UUID userId) {
        String url = baseUrlSourse + "/users/" + userId;

        var response = restClient
            .get()
            .uri(url)
            .retrieve()
            .onStatus(status -> status.value() == 404, (req, resp) -> {
                logger.error("Error User not found: {}", userId);
                throw new NotFoundException("Error User not found.");
            })
            .toEntity(UserRecordDto.class);

        return response;
    }

    public void postSubscriptionUserInCourse(UUID courseId, UUID userId) {
        String url = baseUrlSourse + "/users/" + userId + "/courses/subscription";

        try {
            var courseUserRecordDto = new CourseUserRecordDto(courseId, userId);

            restClient
                .post()
                .uri(url)
                .contentType(APPLICATION_JSON)
                .body(courseUserRecordDto)
                .retrieve()
                .toBodilessEntity();

        } catch (RestClientException e) {
            logger.error("Error Request POST RestClient with cause: {}", e.getMessage());
            throw new RuntimeException("Error Request POST RestClient.");
        }
    }
}
