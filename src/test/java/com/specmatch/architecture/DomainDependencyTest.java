package com.specmatch.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import java.util.List;

/** 코드 아키텍처 문서의 도메인 의존 방향 검사 */
@AnalyzeClasses(packages = "com.specmatch", importOptions = ImportOption.DoNotIncludeTests.class)
class DomainDependencyTest {

    @ArchTest
    static final ArchRule core_는_도메인을_모른다 = noClasses()
            .that()
            .resideInAPackage("com.specmatch.core..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage(
                    "com.specmatch.posting..",
                    "com.specmatch.match..",
                    "com.specmatch.user..",
                    "com.specmatch.inquiry..");

    @ArchTest
    static final ArchRule posting_은_match_에_의존하지_않는다 = noClasses()
            .that()
            .resideInAPackage("com.specmatch.posting..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage("com.specmatch.match..", "com.specmatch.user..");

    @ArchTest
    static final ArchRule match_는_user_에_의존하지_않는다 = noClasses()
            .that()
            .resideInAPackage("com.specmatch.match..")
            .should()
            .dependOnClassesThat()
            .resideInAPackage("com.specmatch.user..");

    /** 다른 도메인에서는 repository, domain 만 쓰고 그 밖의 계층은 참조하지 않는다 */
    @ArchTest
    static void 다른_도메인의_내부_계층을_참조하지_않는다(JavaClasses classes) {
        for (String domain : List.of("posting", "match", "user", "inquiry")) {
            classes()
                    .that()
                    .resideInAnyPackage(
                            "com.specmatch." + domain + ".controller..",
                            "com.specmatch." + domain + ".service..",
                            "com.specmatch." + domain + ".dto..",
                            "com.specmatch." + domain + ".client..",
                            "com.specmatch." + domain + ".messaging..",
                            "com.specmatch." + domain + ".scheduler..")
                    .should()
                    .onlyHaveDependentClassesThat()
                    .resideInAPackage("com.specmatch." + domain + "..")
                    .allowEmptyShould(true)
                    .check(classes);
        }
    }
}
