package com.aston.carsorter.application.port;

import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class PortInterfacesTest {

    @Test
    void sourceAndSinkAcceptTypedLambdas() {
        LoadResult<String> result = new LoadResult<>(List.of("Audi"), List.of());
        ItemSource<String> source = request -> result;
        LoadRequest request = new LoadRequest.Generated(1);
        assertSame(result, source.load(request));

        AtomicReference<List<String>> received = new AtomicReference<>();
        ItemSink<String> sink = received::set;
        List<String> items = result.items();
        sink.append(items);
        assertSame(items, received.get());
    }
}
