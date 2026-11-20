package com.aston.carsorter.port;
import java.util.stream.Stream;

public interface DataReader {
	Stream<String> readLines(int count);
}
