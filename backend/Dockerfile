# 构建阶段
FROM maven:3.9-eclipse-temurin-21 AS builder
WORKDIR /build
# 走阿里云镜像，国内拉依赖才不至于卡住
COPY settings.xml .
COPY pom.xml .
RUN mvn -B -s settings.xml dependency:go-offline
COPY src ./src
RUN mvn -B -s settings.xml clean package -DskipTests

# 运行阶段
FROM eclipse-temurin:21-jre
WORKDIR /app
ENV TZ=Asia/Shanghai
COPY --from=builder /build/target/grade-management.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
