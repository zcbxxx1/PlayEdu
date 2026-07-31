FROM registry.cn-hangzhou.aliyuncs.com/hzbs/node:20-alpine AS node-builder

COPY playedu-admin /app/admin
COPY playedu-pc /app/pc
COPY playedu-h5 /app/h5

WORKDIR /app/admin
RUN pnpm i && VITE_APP_URL=/api/ pnpm build

WORKDIR /app/pc
RUN pnpm i && VITE_APP_URL=/api/ pnpm build

WORKDIR /app/h5
RUN pnpm i && VITE_APP_URL=/api/ pnpm build

FROM registry.cn-hangzhou.aliyuncs.com/hzbs/eclipse-temurin:17 AS java-builder

ARG PLAYEDU_BUILD_STAMP=dev
COPY playedu-api /app
COPY docker/maven/settings.xml /root/.m2/settings.xml

WORKDIR /app

RUN sed -i 's/\r$//' /app/mvnw && chmod +x /app/mvnw && /app/mvnw -s /root/.m2/settings.xml -Dmaven.test.skip=true clean package

FROM registry.cn-hangzhou.aliyuncs.com/hzbs/eclipse-temurin:17 AS base

RUN apt-get update && apt-get install -y --no-install-recommends curl ffmpeg netcat-openbsd \
    && rm -rf /var/lib/apt/lists/*

COPY --from=java-builder /app/playedu-api/target/playedu-api.jar /app/api/app.jar

COPY --from=node-builder /app/admin/dist /app/admin
COPY --from=node-builder /app/pc/dist /app/pc
COPY --from=node-builder /app/h5/dist /app/h5

COPY docker/nginx/conf/nginx.conf /etc/nginx/sites-enabled/default
COPY docker/entrypoint.sh /app/entrypoint.sh
RUN chmod +x /app/entrypoint.sh

EXPOSE 9898
EXPOSE 9800
EXPOSE 9801
EXPOSE 9900

HEALTHCHECK --interval=15s --timeout=5s --start-period=90s --retries=6 CMD curl --fail --silent http://127.0.0.1:9898/api/v1/system/config > /dev/null || exit 1

CMD ["/app/entrypoint.sh"]
