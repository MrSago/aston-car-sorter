package com.aston.carsorter.infrastructure.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.aston.carsorter.domain.ValidationException;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class LineInterfacesTest {

    @Test
    void parserAcceptsTypedLambdaAndReportsFieldError() {
        LineParser<Integer> parser = line -> {
            if (line.isEmpty()) {
                throw new ValidationException("value", "пустое значение");
            }
            return Integer.parseInt(line);
        };

        assertEquals(12, parser.parse("12"));
        ValidationException error = assertThrows(ValidationException.class, () -> parser.parse(""));
        assertEquals("value", error.field());
        assertEquals("пустое значение", error.getMessage());
    }

    @Test
    void formatterAcceptsTypedLambda() {
        LineFormatter<Integer> formatter = item -> "число: " + item;
        assertEquals("число: 12", formatter.format(12));
    }

    @Test
    void generatorAcceptsZeroArgumentLambda() {
        AtomicInteger counter = new AtomicInteger();
        Generator<Integer> generator = counter::incrementAndGet;

        assertEquals(1, generator.next());
        assertEquals(2, generator.next());
    }

    @Test
    void codecIsBothParserAndFormatter() {
        LineCodec<Integer> codec = new LineCodec<>() {
            @Override
            public Integer parse(String line) {
                return Integer.parseInt(line);
            }

            @Override
            public String format(Integer item) {
                return item.toString();
            }
        };
        LineParser<Integer> parser = codec;
        LineFormatter<Integer> formatter = codec;

        assertSame(codec, parser);
        assertSame(codec, formatter);
        assertEquals(42, parser.parse("42"));
        assertEquals("42", formatter.format(42));
    }
}
