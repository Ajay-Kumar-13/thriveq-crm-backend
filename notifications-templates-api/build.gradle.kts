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
	testImplementation("org.springframework.boot:spring-boot-starter-test")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
	implementation("org.springframework.boot:spring-boot-starter-security")
    compileOnly ("org.projectlombok:lombok:1.18.34")
    annotationProcessor ("org.projectlombok:lombok:1.18.34")
    implementation ("org.springframework.boot:spring-boot-starter-data-r2dbc")
    runtimeOnly   ("org.postgresql:r2dbc-postgresql")
	implementation ("org.postgresql:r2dbc-postgresql")
	implementation("org.slf4j:slf4j-api:2.0.9")
	implementation("tools.jackson.core:jackson-databind")
}

tasks.withType<Test> {
	useJUnitPlatform()
}
