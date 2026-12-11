package com.ead.authuser.controllers;

import com.ead.authuser.clients.CourseClient;
import com.ead.authuser.dtos.CourseRecordDto;
import com.ead.authuser.dtos.UserCourseRecordDto;
import com.ead.authuser.models.UserCourseModel;
import com.ead.authuser.models.UserModel;
import com.ead.authuser.services.UserCourseService;
import com.ead.authuser.services.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.UUID;

@RestController
public class UserCourseController {

    final CourseClient courseClient;
    final UserService  userService;
    final UserCourseService userCourseService;

    public UserCourseController(CourseClient courseClient,
                                UserService userService,
                                UserCourseService userCourseService) {

        this.courseClient = courseClient;
        this.userService = userService;
        this.userCourseService = userCourseService;
    }

    @GetMapping("/users/{userId}/courses")
    public ResponseEntity<Page<CourseRecordDto>> getAllCoursesByUser(
        @PageableDefault(sort = "courseId", direction = Sort.Direction.ASC) Pageable pageasble,
        @PathVariable UUID userId) {

        var response = courseClient.getAllCoursesByUser(userId, pageasble);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PostMapping("/users/{userId}/courses/subscription")
    public ResponseEntity<Object> saveSubscriptionUserInCourse(
        @PathVariable UUID userId,
        @RequestBody @Valid UserCourseRecordDto userCourseRecordDto) {

        Optional<UserModel> userModelOptional = userService.findById(userId);

        if (userCourseService.existsByUserAndCourseId(userModelOptional.get(), userCourseRecordDto.courseId())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Error: Subscription already exists!");
        }

        UserCourseModel userCourseModel = userCourseService.save(
            userModelOptional.get().convertToUserCourseModel(userCourseRecordDto.courseId()));

        return ResponseEntity.status(HttpStatus.CREATED).body(userCourseModel);
    }
}
