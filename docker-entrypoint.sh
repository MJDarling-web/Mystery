#!/bin/sh
set -eu

PORT="${PORT:-8080}"
case "$PORT" in
    ''|*[!0-9]*)
        echo "PORT must be a number." >&2
        exit 1
        ;;
esac

CATALINA_OPTS="${CATALINA_OPTS:-} -Dhttp.port=${PORT}"
export CATALINA_OPTS
exec /usr/local/tomcat/bin/catalina.sh run
