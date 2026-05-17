package com.betatrem.auth_architecture_tests;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

class ServiceJpaContainmentTest {

    @Test
    void jpa_repository_interfaces_should_stay_in_the_service_jpa_lane() {
        JavaClasses classesToCheck = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.betatrem.auth_infrastructure_persistence");

        classes()
                .that()
                .areAssignableTo(org.springframework.data.jpa.repository.JpaRepository.class)
                .should()
                .resideInAnyPackage("..auth_infrastructure_persistence..")
                .check(classesToCheck);
    }
}
