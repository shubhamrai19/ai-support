plugins {
	java
	id("org.springframework.boot") version "3.5.3"
	id("io.spring.dependency-management") version "1.1.7"
}

group = "com.ecommerce"
version = "0.0.1-SNAPSHOT"

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(21)
	}
}

repositories {
	mavenCentral()
}

val langchain4jVersion = "1.13.1-beta23"
val jjwtVersion = "0.12.6"

dependencies {
	implementation("org.springframework.boot:spring-boot-starter-web")
	implementation("org.springframework.boot:spring-boot-starter-data-jpa")
	implementation("org.springframework.boot:spring-boot-starter-security")
	implementation("org.springframework.boot:spring-boot-starter-validation")
	implementation("org.springframework.boot:spring-boot-starter-data-redis")
	implementation("org.springframework.boot:spring-boot-starter-cache")

	runtimeOnly("org.postgresql:postgresql")
	implementation("org.flywaydb:flyway-core")
	implementation("org.flywaydb:flyway-database-postgresql")

	compileOnly("org.projectlombok:lombok")
	annotationProcessor("org.projectlombok:lombok")

	implementation("io.jsonwebtoken:jjwt-api:$jjwtVersion")
	runtimeOnly("io.jsonwebtoken:jjwt-impl:$jjwtVersion")
	runtimeOnly("io.jsonwebtoken:jjwt-jackson:$jjwtVersion")

	implementation("dev.langchain4j:langchain4j-spring-boot-starter:$langchain4jVersion")
	implementation("dev.langchain4j:langchain4j-google-ai-gemini-spring-boot-starter:$langchain4jVersion")
	testImplementation("org.springframework.boot:spring-boot-starter-test")
	testImplementation("org.springframework.security:spring-security-test")
	testRuntimeOnly("com.h2database:h2")
	testCompileOnly("org.projectlombok:lombok")
	testAnnotationProcessor("org.projectlombok:lombok")
}

tasks.withType<Test> {
	useJUnitPlatform()
}

tasks.named<Test>("test") {
	group = "verification"
	description = "Runs all tests except the API seeder agent"
	useJUnitPlatform {
		excludeTags("api-seeder")
	}
}

val unitTests by tasks.registering(Test::class) {
	group = "verification"
	description = "JUnit agent: runs unit and integration tests (excludes API seeder)"
	testClassesDirs = sourceSets.test.get().output.classesDirs
	classpath = sourceSets.test.get().runtimeClasspath
	dependsOn(tasks.testClasses)
	shouldRunAfter(tasks.classes)
	useJUnitPlatform {
		excludeTags("api-seeder")
	}
}

val seedViaApi by tasks.registering(Test::class) {
	group = "verification"
	description = "API seeder agent: hits REST APIs to insert ~100 DB records"
	testClassesDirs = sourceSets.test.get().output.classesDirs
	classpath = sourceSets.test.get().runtimeClasspath
	dependsOn(tasks.testClasses)
	shouldRunAfter(tasks.classes)
	useJUnitPlatform {
		includeTags("api-seeder")
	}
}
