FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Run as a non-root user for least privilege
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

COPY --chown=appuser:appgroup target/shopcalc.jar /app/shopcalc.jar

# Default RegNo; overridden at runtime via docker run -e REG_NO=...
ENV REG_NO=SP23-BSE-142

EXPOSE 8080

USER appuser

ENTRYPOINT ["java", "-Xmx128m", "-jar", "/app/shopcalc.jar"]
