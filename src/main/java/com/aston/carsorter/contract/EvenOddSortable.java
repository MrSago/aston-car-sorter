package com.aston.carsorter.contract;

public interface EvenOddSortable extends SortableEntity {
	int getNumericField(int fieldIndex);
	
	default boolean isEvenField(int fieldIndex) {
		return getNumericField(fieldIndex) % 2 == 0;
	}
}
