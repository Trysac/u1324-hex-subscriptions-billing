package io.github.trysac.hex_subscriptions_billing.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.core.importer.Location;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.Test;

/**
 * Architecture rules of the hexagon, mirroring the u1327 rule set: the domain is pure Java,
 * dependencies point inward, ports are interfaces and adapters are never called from the inside.
 */
class DomainPurityTest {

  private static final String BASE = "io.github.trysac.hex_subscriptions_billing";

  /** Skips every class compiled from {@code src/test}, whatever the build calls its output dir. */
  private static final class ExcludeTestClasses implements ImportOption {

    @Override
    public boolean includes(Location location) {
      return !(location.contains("test-classes") || location.contains("/build/classes/java/test"));
    }
  }

  @Test
  void domainImportsNothingOutsideJavaAndItself() {
    // Acceptance literal: the domain imports nothing outside "java.*".
    JavaClasses classes =
        new ClassFileImporter().withImportOption(new ExcludeTestClasses()).importPackages(BASE);
    ArchRule domainIsPure =
        noClasses()
            .that()
            .resideInAPackage("..domain..")
            .should()
            .dependOnClassesThat()
            .resideOutsideOfPackages("java..", BASE + ".domain..");
    domainIsPure.check(classes);
  }

  @Test
  void applicationOnlyDependsOnDomainAndItself() {
    JavaClasses classes =
        new ClassFileImporter().withImportOption(new ExcludeTestClasses()).importPackages(BASE);
    classes()
        .that()
        .resideInAPackage("..application..")
        .should()
        .onlyDependOnClassesThat()
        .resideInAnyPackage("..application..", "..domain..", "java..")
        .check(classes);
  }

  @Test
  void portsAreInterfaces() {
    JavaClasses classes =
        new ClassFileImporter().withImportOption(new ExcludeTestClasses()).importPackages(BASE);
    classes()
        .that()
        .resideInAPackage("..application..port..")
        .should()
        .beInterfaces()
        .check(classes);
  }

  @Test
  void adaptersAreNeverCalledFromDomainOrApplication() {
    JavaClasses classes =
        new ClassFileImporter().withImportOption(new ExcludeTestClasses()).importPackages(BASE);
    noClasses()
        .that()
        .resideInAnyPackage("..domain..", "..application..")
        .should()
        .dependOnClassesThat()
        .resideInAPackage("..adapters..")
        .check(classes);
  }

  @Test
  void adaptersAndBootstrapOnlyReachInward() {
    JavaClasses classes =
        new ClassFileImporter().withImportOption(new ExcludeTestClasses()).importPackages(BASE);
    classes()
        .that()
        .resideInAnyPackage("..adapters..", "..bootstrap..")
        .should()
        .onlyDependOnClassesThat()
        .resideInAnyPackage(
            "..adapters..", "..bootstrap..", "..application..", "..domain..", "java..")
        .check(classes);
  }
}
