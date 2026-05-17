package com.betatrem.auth_architecture_tests;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

class TransportBoundaryTest {

    @Test
    void transport_adapters_should_not_depend_on_jpa_lane() {
        var classes = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages(
                        "com.betatrem.auth_infrastructure_web",
                        "com.betatrem.auth_infrastructure_grpc");

        noClasses()
                .that()
                .resideInAnyPackage("..auth_infrastructure_web..", "..auth_infrastructure_grpc..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage("..auth_infrastructure_jpa..")
                .check(classes);
    }
}
