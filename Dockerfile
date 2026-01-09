# Stage 1: Build the application
FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml ./
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Create a custom Java Runtime Environment (JRE) with jlink
# We use the JDK image again to have access to jlink
FROM eclipse-temurin:21-jdk-alpine AS jre-build
RUN $JAVA_HOME/bin/jlink \
         --add-modules java.base,java.logging,java.naming,java.desktop,java.management,java.security.jgss,java.instrument,jdk.unsupported,java.sql,java.rmi,java.xml,jdk.crypto.ec,jdk.naming.dns \
         --strip-debug \
         --no-man-pages \
         --no-header-files \
         --compress=2 \
         --output /javaruntime

# Stage 3: Create the final minimal image
FROM alpine:latest
WORKDIR /app
ENV JAVA_HOME=/opt/java-runtime
ENV PATH="${JAVA_HOME}/bin:${PATH}"

# Security: Create a non-root user and group 'spring'
RUN addgroup -S spring && adduser -S spring -G spring

# Copy the custom JRE
COPY --from=jre-build /javaruntime $JAVA_HOME

# Copy the application JAR
COPY --from=build /app/target/*.jar app.jar

# Security: Change ownership to the non-root user
RUN chown -R spring:spring /app

# Switch to the non-root user
USER spring:spring

EXPOSE 8080
ENTRYPOINT ["java","-Djava.security.egd=file:/dev/./urandom","-jar","app.jar"]