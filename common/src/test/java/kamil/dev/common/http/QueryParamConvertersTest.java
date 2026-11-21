package kamil.dev.common.http;

import org.junit.jupiter.api.Test;

import org.springframework.core.convert.converter.Converter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for QueryParamConverters.stringToLongConverter.
 * Covers the converter added in this session to handle "null" query param values.
 */
class QueryParamConvertersTest {

    private final Converter<String, Long> converter = new QueryParamConverters().stringToLongConverter();

    @Test
    void convert_validLong_returnsLong() {
        assertThat(converter.convert("42")).isEqualTo(42L);
        assertThat(converter.convert("0")).isEqualTo(0L);
        assertThat(converter.convert("999999")).isEqualTo(999999L);
    }

    @Test
    void convert_null_returnsNull() {
        assertThat(converter.convert(null)).isNull();
    }

    @Test
    void convert_blankString_returnsNull() {
        assertThat(converter.convert("")).isNull();
        assertThat(converter.convert("   ")).isNull();
    }

    @Test
    void convert_literalNull_returnsNull() {
        assertThat(converter.convert("null")).isNull();
        assertThat(converter.convert("NULL")).isNull();
        assertThat(converter.convert("Null")).isNull();
    }

    @Test
    void convert_invalidString_throwsNumberFormatException() {
        assertThatThrownBy(() -> converter.convert("abc"))
                .isInstanceOf(NumberFormatException.class);

        assertThatThrownBy(() -> converter.convert("12.5"))
                .isInstanceOf(NumberFormatException.class);
    }
}
