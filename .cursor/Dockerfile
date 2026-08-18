# Base image for the AI Messenger Android app Cloud Agent environment.
#
# Provides the stable, slow-to-install system toolchain:
#   - JDK 21 (required by Android Gradle Plugin 9.1.1 and by Robolectric when
#     running unit tests against SDK 36 — SDK 36 requires Java 21)
#   - Android SDK: platform-tools, platforms;android-36, build-tools;36.0.0
#   - Gradle 9.3.1 (matches the version used by .github/workflows/build-debug-apk.yml)
#
# Repository-dependent work (dependency cache warm-up, debug keystore, SDK
# location) lives in .cursor/install.sh so it runs after the source checkout.
FROM eclipse-temurin:21-jdk-jammy

ENV DEBIAN_FRONTEND=noninteractive

# System packages needed for git checkout, downloads, and native strip during builds.
RUN apt-get update \
    && apt-get install -y --no-install-recommends \
        git \
        curl \
        unzip \
        ca-certificates \
    && rm -rf /var/lib/apt/lists/*

# Cloud Agent default user (matches "user": "ubuntu" in environment.json).
RUN useradd --create-home --uid 1000 --shell /bin/bash ubuntu

# ---------------------------------------------------------------------------
# Android SDK
# ---------------------------------------------------------------------------
ENV ANDROID_HOME=/opt/android-sdk
ENV ANDROID_SDK_ROOT=/opt/android-sdk
ARG ANDROID_CMDLINE_TOOLS=11076708

RUN mkdir -p "${ANDROID_HOME}/cmdline-tools" \
    && curl -fsSL -o /tmp/cmdtools.zip \
        "https://dl.google.com/android/repository/commandlinetools-linux-${ANDROID_CMDLINE_TOOLS}_latest.zip" \
    && unzip -q /tmp/cmdtools.zip -d /tmp/cmdtools \
    && mv /tmp/cmdtools/cmdline-tools "${ANDROID_HOME}/cmdline-tools/latest" \
    && rm -rf /tmp/cmdtools.zip /tmp/cmdtools

ENV PATH="${PATH}:${ANDROID_HOME}/cmdline-tools/latest/bin:${ANDROID_HOME}/platform-tools"

RUN yes | sdkmanager --licenses > /dev/null \
    && sdkmanager "platform-tools" "platforms;android-36" "build-tools;36.0.0"

# ---------------------------------------------------------------------------
# Gradle
# ---------------------------------------------------------------------------
ARG GRADLE_VERSION=9.3.1

RUN curl -fsSL -o /tmp/gradle.zip \
        "https://services.gradle.org/distributions/gradle-${GRADLE_VERSION}-bin.zip" \
    && unzip -q /tmp/gradle.zip -d /opt/gradle \
    && rm -f /tmp/gradle.zip

ENV GRADLE_HOME=/opt/gradle/gradle-${GRADLE_VERSION}
ENV PATH="${PATH}:${GRADLE_HOME}/bin"

# Let the agent user own the SDK so AGP can add missing components on demand.
RUN chown -R ubuntu:ubuntu "${ANDROID_HOME}"

USER ubuntu
