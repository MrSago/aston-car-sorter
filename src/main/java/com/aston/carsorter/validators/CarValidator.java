package com.aston.carsorter.validators;

import java.time.Year;

import com.aston.carsorter.exception.ValidationException;

public final class CarValidator {
	private static final int MIN_YEAR = 1886; // Интересный факт, первый автомобиль был создан в этом году 🤓
	
	private CarValidator() {
		// ЗАПРЕЩАЮ создание экземпляров класса
	}
	
	public static void validate(int power, String model, int year) {
		if(power <= 0) {
			throw new ValidationException("Мощность должна быть больше 0! Текущее значение: " + power);
		}
		
		if(model == null || model.trim().isEmpty()) {
			throw new ValidationException("Модель данных не может быть пустой!");
		}
		
		if (model.chars().anyMatch(c -> c == ';' || c == '\n' || c == '\r')) {
		    throw new ValidationException("Модель не должна содержать символы ';' или переносы строк.");
		}
		
        int currentYear = Year.now().getValue();
        
        if (year < MIN_YEAR || year > currentYear) {
            throw new ValidationException(String.format("Год выпуска должен быть в диапазоне от %d до %d. Получено: %d", MIN_YEAR, currentYear, year));
        }

	}
}

