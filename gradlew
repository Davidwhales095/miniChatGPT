
#!/usr/bin/env sh
APP_HOME=$(cd "`dirname "$0"`"; pwd)
DEFAULT_JVM_OPTS=""
JAVA_CMD="${JAVA_HOME:+$JAVA_HOME/bin/}java"
CLASSPATH="$APP_HOME/gradle/wrapper/gradle-wrapper.jar"
exec "$JAVA_CMD" $DEFAULT_JVM_OPTS $JAVA_OPTS $GRADLE_OPTS -classpath "$CLASSPATH" org.gradle.wrapper.GradleWrapperMain "$@"
