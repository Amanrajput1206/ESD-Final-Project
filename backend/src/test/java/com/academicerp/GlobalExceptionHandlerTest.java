package com.academicerp;

import com.academicerp.dto.ApiError;
import com.academicerp.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.transaction.CannotCreateTransactionException;

import java.sql.SQLIntegrityConstraintViolationException;

import static org.assertj.core.api.Assertions.assertThat;

/** Plain unit tests for handler paths that are hard to trigger through HTTP. */
class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();
    private final MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/courses");

    /** The DB UNIQUE key wins a race the service check lost: must be 409, not 500. */
    @Test
    void dbConstraintViolation_is409() {
        var ex = new DataIntegrityViolationException("dup",
                new SQLIntegrityConstraintViolationException("Duplicate entry 'CS777' for key 'courses.uq_courses_code'"));
        ResponseEntity<ApiError> response = handler.handleIntegrity(ex, request);
        assertThat(response.getStatusCode().value()).isEqualTo(409);
        assertThat(response.getBody().message()).doesNotContain("uq_courses_code"); // no DB internals leaked
    }

    @Test
    void databaseDown_is503() {
        ResponseEntity<ApiError> response =
                handler.handleDatabaseDown(new CannotCreateTransactionException("Connection refused"), request);
        assertThat(response.getStatusCode().value()).isEqualTo(503);
    }

    @Test
    void realBug_is500_withoutLeakingDetails() {
        ResponseEntity<ApiError> response = handler.handleOther(new NullPointerException("secret detail"), request);
        assertThat(response.getStatusCode().value()).isEqualTo(500);
        assertThat(response.getBody().message()).isEqualTo("An unexpected error occurred");
    }
}
