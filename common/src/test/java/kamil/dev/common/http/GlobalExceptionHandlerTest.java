package kamil.dev.common.http;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import jakarta.persistence.EntityNotFoundException;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for GlobalExceptionHandler - covers all exception handlers including
 * the ones added in this session (MethodArgumentTypeMismatchException,
 * IllegalArgumentException with message).
 */
@ExtendWith(MockitoExtension.class)
class GlobalExceptionHandlerTest {

    @InjectMocks
    private GlobalExceptionHandler handler;

    @Test
    void handleEntityNotFoundException_returns404() {
        var ex = new EntityNotFoundException("Task not found: 99");

        var response = handler.handleEntityNotFoundException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().message()).contains("Entity not found error");
    }

    @Test
    void handleIllegalArgumentException_returns400WithMessage() {
        var ex = new IllegalArgumentException("endDate must be greater than or equal to startDate");

        var response = handler.handleIllegalArgumentException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().message())
                .isEqualTo("endDate must be greater than or equal to startDate");
    }

    @Test
    void handleIllegalArgumentException_nullMessage_returnsDefaultMessage() {
        var ex = new IllegalArgumentException((String) null);

        var response = handler.handleIllegalArgumentException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().message()).isEqualTo("Bad request error");
    }

    @Test
    void handleIllegalStateException_returns400() {
        var ex = new IllegalStateException("Invalid state");

        var response = handler.handleIllegalArgumentException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().message()).isEqualTo("Invalid state");
    }

    @Test
    void handleTypeMismatch_returns400WithParameterNameAndValue() {
        var ex = new MethodArgumentTypeMismatchException(
                "asdf", Boolean.class, "filterByAssignee", null, null);

        var response = handler.handleTypeMismatch(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().message())
                .isEqualTo("Invalid parameter value for 'filterByAssignee': asdf");
    }

    @Test
    void handleGenericException_returns500() {
        var ex = new RuntimeException("Unexpected error");

        var response = handler.handleGenericException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().message()).isEqualTo("Internal server error");
    }

    @Test
    void errorResponse_containsTimestamp() {
        var ex = new IllegalArgumentException("test error");

        var response = handler.handleIllegalArgumentException(ex);

        assertThat(response.getBody().time()).isNotNull();
        assertThat(response.getBody().time()).isBeforeOrEqualTo(LocalDateTime.now());
    }
}
