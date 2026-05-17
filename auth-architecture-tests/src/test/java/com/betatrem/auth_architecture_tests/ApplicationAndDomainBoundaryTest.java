package com.betatrem.auth_architecture_tests;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

class ApplicationAndDomainBoundaryTest {

    @Test
    void domain_and_application_should_not_depend_on_transport_or_persistence_frameworks() {
        var classes = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.betatrem.auth_domain", "com.betatrem.auth_application");

        noClasses()
                .that()
                .resideInAnyPackage("..auth_domain..", "..auth_application..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(
                        "org.springframework.web..",
                        "org.springframework.data.jpa..",
                        "jakarta.persistence..",
                        "com.betatrem.auth_infrastructure..",
                        "com.betatrem.auth_infrastructure_grpc..",
                        "com.betatrem.shared_services_infrastructure..")
                .check(classes);
    }
}
