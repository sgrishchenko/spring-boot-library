plugins {
	id("library.spring-cloud")
}

version = "0.0.1-SNAPSHOT"

dependencies {
	implementation(libs.spring.boot.actuator)
	implementation(libs.spring.boot.opentelemetry)
	implementation(libs.kotlin.reflect)
	implementation(libs.spring.cloud.gateway)
	testImplementation(libs.spring.boot.actuator.test)
	testImplementation(libs.spring.boot.opentelemetry.test)
	testImplementation(libs.spring.boot.webmvc.test)
	testImplementation(libs.wiremock)
	testImplementation(libs.kotlin.test.junit5)
	testRuntimeOnly(libs.junit.platform.launcher)
}

