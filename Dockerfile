# The API in a small image: docker compose up. Images are pinned by digest; Dependabot moves the pins forward.
FROM eclipse-temurin:25-jdk@sha256:a3004be8af9de358fb952d3535a3c3475d16d32430b9dff29f91a6fb8f9c8677 AS build
WORKDIR /app
COPY . .
RUN ./gradlew --no-daemon --console=plain installDist

FROM eclipse-temurin:25-jre@sha256:daac5882d913911e9e6a8636545b89fa774963a97a2f18f57825d288246ff15a
WORKDIR /app
COPY --from=build /app/build/install/orbel /opt/orbel
COPY database/migrations database/migrations
RUN useradd --system orbel && mkdir storage && chown orbel storage
USER orbel
# Every interface of the container: compose.yaml publishes the port on this computer only.
ENV APP_ENV=production APP_DEBUG=false HOST=0.0.0.0 PORT=8000 PATH=/opt/orbel/bin:$PATH
EXPOSE 8000
VOLUME /app/storage
HEALTHCHECK --interval=10s --timeout=3s --start-period=5s CMD curl --fail --silent --output /dev/null "http://127.0.0.1:$PORT/health"
CMD ["orbel", "serve"]
