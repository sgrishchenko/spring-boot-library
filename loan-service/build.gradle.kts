plugins {
	id("library.spring-boot")
}

version = "0.0.1-SNAPSHOT"

dependencies {
	implementation(libs.spring.boot.actuator)
	implementation(libs.spring.boot.opentelemetry)
	implementation(libs.spring.boot.restclient)
	implementation(libs.spring.boot.webmvc)
	implementation(libs.spring.boot.data.jdbc)
	implementation(libs.spring.boot.flyway)
	runtimeOnly(libs.flyway.postgresql)
	runtimeOnly(libs.postgresql)
	implementation(libs.spring.boot.aspectj)
	implementation(libs.resilience4j.spring.boot)
	implementation(libs.kotlin.reflect)
	implementation(libs.jackson.kotlin)
	testImplementation(libs.spring.boot.actuator.test)
	testImplementation(libs.spring.boot.opentelemetry.test)
	testImplementation(libs.spring.boot.restclient.test)
	testImplementation(libs.spring.boot.webmvc.test)
	testImplementation(libs.spring.boot.testcontainers)
	testImplementation(libs.testcontainers.postgresql)
	testImplementation(libs.wiremock)
	testImplementation(libs.kotlin.test.junit5)
	testRuntimeOnly(libs.junit.platform.launcher)
}

