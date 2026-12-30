#
# AI Boot 运行镜像
# 参照 User Boot Dockerfile，保持基础镜像、时区与启动参数风格一致
#
FROM eclipse-temurin:17-jre

# 维护者信息
LABEL maintainer="alex <734663446@qq.com>"

# 时区设置（ENV TZ 对 Java 生效；同时复制 zoneinfo 让系统时区文件同步）
ENV TZ=Asia/Shanghai
RUN if [ -f "/usr/share/zoneinfo/${TZ}" ]; then \
      cp "/usr/share/zoneinfo/${TZ}" /etc/localtime && echo "${TZ}" > /etc/timezone; \
    else \
      echo "warn: /usr/share/zoneinfo/${TZ} not found, fallback to ENV TZ=${TZ}"; \
    fi

ARG JAR_FILE=./*.jar

COPY ${JAR_FILE} ai_boot-1.0-SNAPSHOT.jar

ENTRYPOINT ["java", "-XX:MaxRAMPercentage=70", "-jar", "ai_boot-1.0-SNAPSHOT.jar"]
CMD ["--spring.profiles.active=prod"]

EXPOSE 32010
