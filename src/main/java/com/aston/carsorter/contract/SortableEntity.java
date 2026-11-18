package com.aston.carsorter.contract;

public interface SortableEntity {
	Object getField(int fieldIndex);
	int getFieldsCount();
}
