plugins {
	java
	id("org.springframework.boot") version "4.2.0"
	id("io.spring.dependency-management") version "1.1.7"
}

group = "com.thriveq.crm"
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
    implementation("org.springframework.boot:spring-boot-starter-webflux")
	implementation("org.springframework.boot:spring-boot-starter-validation")
	testImplementation("org.springframework.boot:spring-boot-starter-test")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    implementation("org.springframework.boot:spring-boot-starter-security")
    compileOnly ("org.projectlombok:lombok:1.18.48")
    annotationProcessor ("org.projectlombok:lombok:1.18.48")
    implementation ("org.springframework.boot:spring-boot-starter-data-r2dbc")
    runtimeOnly   ("org.postgresql:r2dbc-postgresql")
	implementation ("org.postgresql:r2dbc-postgresql")
	implementation ("org.springframework.boot:spring-boot-starter-mail")

	// Kafka
	implementation("org.springframework.boot:spring-boot-starter-kafka")
	implementation("com.fasterxml.jackson.core:jackson-databind")

	implementation("org.slf4j:slf4j-api:2.0.9")
	implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310")

	implementation("tools.jackson.core:jackson-databind")
}

tasks.withType<Test> {
	useJUnitPlatform()
}
