package com.aston.carsorter;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import java.net.URISyntaxException;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class ArchitectureTest {

    private static final String ROOT = "com.aston.carsorter";
    private static final String COLLECTION = ROOT + ".collection..";
    private static final String SORTING = ROOT + ".sorting..";
    private static final String COUNTING = ROOT + ".counting..";
    private static final String DOMAIN = ROOT + ".domain..";
    private static final String DOMAIN_CAR = ROOT + ".domain.car..";
    private static final String DOMAIN_USER = ROOT + ".domain.user..";
    private static final String APPLICATION = ROOT + ".application..";
    private static final String PORT = ROOT + ".application.port..";
    private static final String INFRASTRUCTURE = ROOT + ".infrastructure..";
    private static final String UI = ROOT + ".ui..";
    private static final String JAVA = "java..";
    private static final String JAVAFX = "javafx..";

    private static JavaClasses classes;

    @BeforeAll
    @SuppressWarnings("unused")
    static void importMainClasses() throws URISyntaxException {
        Path location = Path.of(
                App.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        classes = new ClassFileImporter().importPath(location);
    }

    @Test
    void collectionDependsOnlyOnJdk() {
        classes()
                .that()
                .resideInAPackage(COLLECTION)
                .should()
                .onlyDependOnClassesThat()
                .resideInAnyPackage(JAVA, COLLECTION)
                .check(classes);
    }

    @Test
    void sortingDependsOnlyOnJdkAndCollection() {
        classes()
                .that()
                .resideInAPackage(SORTING)
                .should()
                .onlyDependOnClassesThat()
                .resideInAnyPackage(JAVA, COLLECTION, SORTING)
                .check(classes);
    }

    @Test
    void countingDependsOnlyOnJdkAndCollection() {
        classes()
                .that()
                .resideInAPackage(COUNTING)
                .should()
                .onlyDependOnClassesThat()
                .resideInAnyPackage(JAVA, COLLECTION, COUNTING)
                .check(classes);
    }

    @Test
    void domainDependsOnlyOnJdk() {
        classes()
                .that()
                .resideInAPackage(DOMAIN)
                .should()
                .onlyDependOnClassesThat()
                .resideInAnyPackage(JAVA, DOMAIN)
                .check(classes);
    }

    @Test
    void entitiesDoNotKnowEachOther() {
        noClasses()
                .that()
                .resideInAPackage(DOMAIN_CAR)
                .should()
                .dependOnClassesThat()
                .resideInAPackage(DOMAIN_USER)
                .check(classes);
        noClasses()
                .that()
                .resideInAPackage(DOMAIN_USER)
                .should()
                .dependOnClassesThat()
                .resideInAPackage(DOMAIN_CAR)
                .check(classes);
    }

    @Test
    void portsDependOnlyOnJdk() {
        classes()
                .that()
                .resideInAPackage(PORT)
                .should()
                .onlyDependOnClassesThat()
                .resideInAnyPackage(JAVA, PORT)
                .check(classes);
    }

    @Test
    void applicationDoesNotKnowInfrastructureOrUi() {
        noClasses()
                .that()
                .resideInAPackage(APPLICATION)
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(INFRASTRUCTURE, UI, JAVAFX)
                .check(classes);
    }

    @Test
    void infrastructureDoesNotKnowUi() {
        noClasses()
                .that()
                .resideInAPackage(INFRASTRUCTURE)
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(UI, JAVAFX)
                .check(classes);
    }

    @Test
    void uiDoesNotKnowInfrastructure() {
        noClasses()
                .that()
                .resideInAPackage(UI)
                .should()
                .dependOnClassesThat()
                .resideInAPackage(INFRASTRUCTURE)
                .check(classes);
    }
}
