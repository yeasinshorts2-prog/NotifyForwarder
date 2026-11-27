#!/usr/bin/env sh

APP_HOME=$(pwd)
CLASSPATH="$APP_HOME/gradle/wrapper/gradle-wrapper.jar"

exec java -Xmx512m -Xms128m -classpath "$CLASSPATH" org.gradle.wrapper.GradleWrapperMain "$@"
