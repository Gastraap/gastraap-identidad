package com.gastraap.plantilla.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeClasses(packages = "com.gastraap.plantilla")
class ArchitectureTest {

  @ArchTest
  static final ArchRule DOMAIN_NO_DEBE_DEPENDER_DE_CAPAS_EXTERNAS =
      noClasses()
          .that()
          .resideInAPackage("..domain..")
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage("..application..", "..infrastructure..")
          .allowEmptyShould(true);

  @ArchTest
  static final ArchRule APPLICATION_NO_DEBE_DEPENDER_DE_INFRASTRUCTURE =
      noClasses()
          .that()
          .resideInAPackage("..application..")
          .should()
          .dependOnClassesThat()
          .resideInAPackage("..infrastructure..")
          .allowEmptyShould(true);

  @ArchTest
  static final ArchRule LAS_CAPAS_NO_DEBEN_TENER_DEPENDENCIAS_CICLICAS =
      slices().matching("com.gastraap.plantilla.(*)..").should().beFreeOfCycles();
}
