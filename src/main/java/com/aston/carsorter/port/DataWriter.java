package com.aston.carsorter.port;

import java.io.IOException;

public interface DataWriter {
	void append(String text) throws IOException;
}
