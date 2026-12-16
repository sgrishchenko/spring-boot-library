plugins {
	`kotlin-dsl`
}

fun plugin(plugin: Provider<PluginDependency>): Provider<String> =
	plugin.map { "${it.pluginId}:${it.pluginId}.gradle.plugin:${it.version.requiredVersion}" }

dependencies {
	implementation(plugin(libs.plugins.kotlin.jvm))
	implementation(plugin(libs.plugins.kotlin.spring))
	implementation(plugin(libs.plugins.spring.boot))
	implementation(plugin(libs.plugins.spring.dependency.management))
}
