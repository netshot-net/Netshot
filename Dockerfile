ARG NETSHOT_VERSION=0.0.1-dev
ARG GRAALVM_VERSION=25.0.5.1
# GraalPy standalone (used to create virtualenvs), matching the polyglot version of pom.xml
# as closely as possible: GraalPy 25.0.x standalones are not published for every polyglot version
ARG GRAALPY_VERSION=25.0.3
ARG NODE_VERSION=26
ARG DEBIAN_VERSION=13
# Stage providing the WebUI production build (/build/webui/dist) to the jar: webui-builder, or
# webui-none (empty) for the dev stack, whose WebUI is served by Vite (no rebuild of the jar on a WebUI change)
ARG WEBUI_STAGE=webui-builder

FROM node:${NODE_VERSION}-alpine AS webui-builder
WORKDIR /build/webui
COPY src/main/resources/webui/package.json src/main/resources/webui/package-lock.json ./
RUN npm ci
COPY src/main/resources/webui ./
RUN npm run build

FROM debian:${DEBIAN_VERSION} AS webui-none
RUN mkdir -p /build/webui/dist

FROM ${WEBUI_STAGE} AS webui

FROM debian:${DEBIAN_VERSION} AS debian-graalvm
ARG GRAALVM_VERSION
RUN apt-get -y update && apt-get -y install wget fontconfig
WORKDIR /usr/lib/jvm
RUN wget --quiet https://gds.oracle.com/download/graal/${GRAALVM_VERSION%%.*}/archive/graalvm-jdk-${GRAALVM_VERSION}_linux-x64_bin.tar.gz && \ 
    tar xvzf graalvm-jdk-${GRAALVM_VERSION}_linux-x64_bin.tar.gz && \
    rm -f graalvm-jdk-${GRAALVM_VERSION}_linux-x64_bin.tar.gz && \
    JDIR=$(ls -d graalvm-jdk-${GRAALVM_VERSION}* | tail -n 1) && \
    update-alternatives --install /usr/bin/java java /usr/lib/jvm/${JDIR}/bin/java 92100

FROM debian-graalvm AS debian-graalvm-graalpy
ARG GRAALPY_VERSION
WORKDIR /build
RUN wget --quiet https://github.com/oracle/graalpython/releases/download/graal-${GRAALPY_VERSION}/graalpy-community-${GRAALPY_VERSION}-linux-amd64.tar.gz && \
    tar xzf graalpy-community-${GRAALPY_VERSION}-linux-amd64.tar.gz && \
    rm -f graalpy-community-${GRAALPY_VERSION}-linux-amd64.tar.gz && \
    mv graalpy-community-${GRAALPY_VERSION}-linux-amd64 graalpy

FROM debian-graalvm-graalpy AS builder
WORKDIR /build
COPY pom.xml mvnw /build/
COPY .mvn /build/.mvn
# Runs the packaging on the POM alone, to also download the dependencies of the plugins
# (which dependency:resolve-plugins doesn't), in a layer which only changes with pom.xml
RUN ./mvnw dependency:resolve dependency:resolve-plugins -B && \
    ./mvnw package -B -q -Dmaven.test.skip && \
    rm -rf target
# Without the WebUI and docs sources, not to rebuild the jar when they change (the WebUI comes
# from the webui stage), except the two files the tests read (OpenAPI snapshot, configuration reference)
COPY --exclude=src/main/resources/webui --exclude=docs . /build
COPY src/main/resources/webui/src/api/openapi.json /build/src/main/resources/webui/src/api/
COPY docs/content/configuration-reference.md /build/docs/content/
COPY --from=webui /build/webui/dist /build/src/main/resources/webui/dist
# Declared here, so that a new version doesn't invalidate the cached layers above
ARG NETSHOT_VERSION
RUN sed -i -r "s/VERSION = \".*\";/VERSION = \"$NETSHOT_VERSION\";/g" \
       src/main/java/net/netshot/netshot/platform/runtime/BuildInfo.java
RUN ./mvnw package -Dmaven.test.skip

FROM debian-graalvm
RUN mkdir /usr/local/netshot /var/log/netshot
COPY --from=builder /build/graalpy /usr/lib/graalpy
COPY --from=builder /build/target/netshot.jar /usr/local/netshot/netshot.jar
COPY dist/netshot.conf.docker /etc/netshot.conf
EXPOSE 8080
CMD ["/usr/bin/java", "-jar", "/usr/local/netshot/netshot.jar"]
