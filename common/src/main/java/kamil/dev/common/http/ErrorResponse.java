package kamil.dev.common.http;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonPropertyOrder({ "status", "message" })
public record ErrorResponse(String message, LocalDateTime time) {
    public String getStatus() {
        return "failure";
    }
}
