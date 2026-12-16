rootProject.name = "spring-boot-library"

pluginManagement {
	includeBuild("build-logic")
}

dependencyResolutionManagement {
	repositories {
		mavenCentral()
	}
}

include("book-service", "loan-service", "gateway")
