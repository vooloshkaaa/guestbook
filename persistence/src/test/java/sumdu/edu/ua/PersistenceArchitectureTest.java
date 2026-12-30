package sumdu.edu.ua;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.*;
import org.junit.jupiter.api.Test;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.*;

class PersistenceArchitectureTest {
    private final JavaClasses all = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("sumdu.edu.ua");
    @Test void repositoriesOnlyInPersistence() {
        classes().that().haveSimpleNameEndingWith("Repository").should().resideInAPackage("..persistence..").check(all);
    }
}
