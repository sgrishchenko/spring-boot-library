rootProject.name = "spring-boot-library"

pluginManagement {
	includeBuild("build-logic")
}

include("book-service", "loan-service", "gateway")
