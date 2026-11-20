package com.aston.carsorter.handleUnitTest;

public class TestRunner {
	public static void main(String[] args) {
        System.out.println("Запуск тестов домена...\n");

        try {
            CarBuilderTest.run();
            CarTest.run();
            CarValidatorTest.run();
            CustomListTest.run();
            ValidationExceptionTest.run();
            DataLoadExceptionTest.run();
            ComplexDomainTest.run();

            System.out.println("\nВсе тесты прошли ✔");
        } catch (AssertionError e) {
            System.err.println("\n❌ ТЕСТ УПАЛ: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
