package kamil.dev.common.http;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;

/**
 * Converters for query parameters shared across all services.
 */
@Configuration
public class QueryParamConverters {

    /**
     * Converts query param strings to Long. The literal "null" (case-insensitive)
     * or blank string is converted to {@code null} so that {@code ?assigneeId=null}
     * means "tasks without an assignee" instead of a type mismatch error.
     */
    @Bean
    Converter<String, Long> stringToLongConverter() {
        return value -> {
            if (value == null || value.isBlank() || "null".equalsIgnoreCase(value)) {
                return null;
            }
            return Long.valueOf(value);
        };
    }
}
