# The API in a small image: docker compose up. Images are pinned by digest; Dependabot moves the pins forward.
FROM eclipse-temurin:21-jdk@sha256:a23dfdaf46f0fed2a5332565fe504fc02cfe0149ca68f6a58722ab96020cf68d AS build
WORKDIR /app
COPY . .
RUN ./gradlew --no-daemon --console=plain installDist

FROM eclipse-temurin:21-jre@sha256:29a28010cbba870b62ada5c495c258393aef8476c9ba886059de4901024bbd6b
WORKDIR /app
COPY --from=build /app/build/install/orbel /opt/orbel
COPY database/migrations database/migrations
RUN useradd --system orbel && mkdir storage && chown orbel storage
USER orbel
# Every interface of the container: compose.yaml publishes the port on this computer only.
ENV APP_ENV=production APP_DEBUG=false HOST=0.0.0.0 PORT=8000 PATH=/opt/orbel/bin:$PATH
# Java takes a quarter of the memory of the container otherwise: the bodies and the answers share a part of what it takes.
ENV JAVA_OPTS=-XX:MaxRAMPercentage=50
EXPOSE 8000
VOLUME /app/storage
HEALTHCHECK --interval=10s --timeout=3s --start-period=5s CMD curl --fail --silent --output /dev/null "http://127.0.0.1:$PORT/health"
CMD ["orbel", "serve"]
