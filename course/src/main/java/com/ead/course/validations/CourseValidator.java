package com.ead.course.validations;

import com.ead.course.clients.AuthUserClient;
import com.ead.course.dtos.CourseRecordDto;
import com.ead.course.enums.UserType;
import com.ead.course.services.CourseService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

import java.util.UUID;

@Component
public class CourseValidator implements Validator {

    Logger logger = LogManager.getLogger(CourseValidator.class);

    final Validator validator;
    final CourseService courseService;
    final AuthUserClient authUserClient;

    public CourseValidator(@Qualifier("defaultValidator") Validator validator,
                           CourseService courseService,
                           AuthUserClient authUserClient) {

        this.validator = validator;
        this.courseService = courseService;
        this.authUserClient = authUserClient;
    }

    @Override
    public boolean supports(Class<?> clazz) {
        return false;
    }

    @Override
    public void validate(Object object, Errors errors) {
        CourseRecordDto courseRecordDto = (CourseRecordDto) object;
        validator.validate(courseRecordDto, errors);

        if (!errors.hasErrors()) {
            validateCourseName(courseRecordDto, errors);
            validateUserInstructor(courseRecordDto.userInstructorId(), errors);
        }
    }

    private void validateCourseName(CourseRecordDto courseRecordDto, Errors errors) {
        if (courseService.existsByName(courseRecordDto.name())) {
            errors.rejectValue("name", "courseNameConflict", "Course Name is already Taken.");
            logger.error("Error validation courseName: {} ", courseRecordDto.name());
        }
    }

    private void validateUserInstructor(UUID userInstructorId, Errors errors) {
        var responseUserInstructor = authUserClient.getOneUserById(userInstructorId).getBody();

        if (responseUserInstructor.userType().equals(UserType.STUDENT) ||
            responseUserInstructor.userType().equals(UserType.USER)) {

            errors.rejectValue("userInstructorId", "UserInstructorError", "User must be INSTRUCTOR or ADMIN.");
            logger.error("Error validation userInstructorId: {} ", userInstructorId);
        }
    }
}
