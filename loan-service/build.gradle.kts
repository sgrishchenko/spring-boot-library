plugins {
	alias(libs.plugins.kotlin.jvm)
	alias(libs.plugins.kotlin.spring)
	alias(libs.plugins.spring.boot)
	alias(libs.plugins.spring.dependency.management)
}

version = "0.0.1-SNAPSHOT"

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(25)
	}
}

repositories {
	mavenCentral()
}

dependencies {
	implementation(libs.spring.boot.actuator)
	implementation(libs.spring.boot.opentelemetry)
	implementation(libs.spring.boot.restclient)
	implementation(libs.spring.boot.webmvc)
	implementation(libs.spring.boot.aspectj)
	implementation(libs.resilience4j.spring.boot)
	implementation(libs.kotlin.reflect)
	implementation(libs.jackson.kotlin)
	testImplementation(libs.spring.boot.actuator.test)
	testImplementation(libs.spring.boot.opentelemetry.test)
	testImplementation(libs.spring.boot.restclient.test)
	testImplementation(libs.spring.boot.webmvc.test)
	testImplementation(libs.wiremock)
	testImplementation(libs.kotlin.test.junit5)
	testRuntimeOnly(libs.junit.platform.launcher)
}

kotlin {
	compilerOptions {
		freeCompilerArgs.addAll("-Xjsr305=strict", "-Xannotation-default-target=param-property")
	}
}

tasks.withType<Test> {
	useJUnitPlatform()
}
