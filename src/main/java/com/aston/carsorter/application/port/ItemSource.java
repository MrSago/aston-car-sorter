//интерфейс запроса данных.
package com.aston.carsorter.application.port;

@FunctionalInterface
public interface ItemSource<T> {

    LoadResult<T> load(LoadRequest request);
}
