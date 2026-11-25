// Объединяет разбор и форматирование одного типа данных.
package com.aston.carsorter.infrastructure.io;

public interface LineCodec<T> extends LineParser<T>, LineFormatter<T> {}
