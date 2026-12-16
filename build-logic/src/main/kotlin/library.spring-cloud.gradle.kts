plugins {
	id("library.spring-boot")
}

dependencyManagement {
	imports {
		val bom = extensions.getByType<VersionCatalogsExtension>()
			.named("libs").findLibrary("spring-cloud-bom").get().get()
		mavenBom("${bom.module}:${bom.versionConstraint.requiredVersion}")
	}
}
