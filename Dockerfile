# ONE Dockerfile for the whole platform. Choose what to build with SERVICE (build-arg / Render environment variable):
#   SERVICE = auth-service | movie-service | theater-service | show-service | booking-service |
#             notification-service | chatbot-service | api-gateway | frontend
#
# Render (manual setup): Root Directory = (empty), Dockerfile Path = Dockerfile, add env var  SERVICE=<name>
#   (Render passes service environment variables to Docker builds as build args.)
# Local:  docker build --build-arg SERVICE=auth-service -t cinebook/auth-service .
ARG SERVICE=api-gateway

# ---------- builders (only the ones needed for the chosen SERVICE are executed) ----------
FROM maven:3.9-eclipse-temurin-21 AS maven-build
ARG SERVICE
WORKDIR /workspace
COPY . .
RUN mvn -B -q -pl "${SERVICE}" -am -DskipTests package

FROM node:20-alpine AS node-build
WORKDIR /app
COPY frontend/package.json ./
RUN npm install --no-audit --no-fund
COPY frontend/ ./
RUN npm run build

# ---------- runtime bases ----------
FROM eclipse-temurin:21-jre-alpine AS jre
RUN addgroup -S -g 10001 app && adduser -S -u 10001 -G app app
WORKDIR /app
# container profile = no Eureka, DNS service names; small-heap JVM flags for 512 MB - 1 GB containers
ENV SPRING_PROFILES_ACTIVE=container \
    JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=65 -XX:MaxMetaspaceSize=160m -XX:ReservedCodeCacheSize=64m -XX:+UseSerialGC -XX:TieredStopAtLevel=1 -Xss512k"
USER 10001
ENTRYPOINT ["java", "-jar", "/app/app.jar"]

# ---------- one final stage per service ----------
FROM nginx:1.27-alpine AS final-frontend
ENV PORT=8080 \
    API_HOSTPORT=api-gateway:9090
COPY frontend/nginx.conf.template /etc/nginx/templates/default.conf.template
COPY --from=node-build /app/dist /usr/share/nginx/html
EXPOSE 8080

FROM jre AS final-auth-service
COPY --from=maven-build /workspace/auth-service/target/auth-service-1.0.0.jar /app/app.jar
EXPOSE 9001

FROM jre AS final-movie-service
COPY --from=maven-build /workspace/movie-service/target/movie-service-1.0.0.jar /app/app.jar
EXPOSE 9002

FROM jre AS final-theater-service
COPY --from=maven-build /workspace/theater-service/target/theater-service-1.0.0.jar /app/app.jar
EXPOSE 9003

FROM jre AS final-show-service
COPY --from=maven-build /workspace/show-service/target/show-service-1.0.0.jar /app/app.jar
EXPOSE 9004

FROM jre AS final-booking-service
COPY --from=maven-build /workspace/booking-service/target/booking-service-1.0.0.jar /app/app.jar
EXPOSE 9005

FROM jre AS final-notification-service
COPY --from=maven-build /workspace/notification-service/target/notification-service-1.0.0.jar /app/app.jar
EXPOSE 9006

FROM jre AS final-chatbot-service
COPY --from=maven-build /workspace/chatbot-service/target/chatbot-service-1.0.0.jar /app/app.jar
EXPOSE 9007

FROM jre AS final-api-gateway
COPY --from=maven-build /workspace/api-gateway/target/api-gateway-1.0.0.jar /app/app.jar
EXPOSE 9090

# ---------- selected by SERVICE ----------
FROM final-${SERVICE}
