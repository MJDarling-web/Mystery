FROM maven:3.9-eclipse-temurin-11 AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests package

FROM tomcat:9.0-jdk11-temurin
ENV CATALINA_OPTS="-Dhibernate.hbm2ddl.auto=validate -Dmystery.log.dir=/usr/local/tomcat/logs"
RUN sed -i 's/port="8080"/port="${http.port}"/' /usr/local/tomcat/conf/server.xml
COPY --from=build /workspace/target/mystery.war /usr/local/tomcat/webapps/ROOT.war
COPY docker-entrypoint.sh /usr/local/bin/docker-entrypoint.sh
RUN chmod +x /usr/local/bin/docker-entrypoint.sh
EXPOSE 8080 10000
ENTRYPOINT ["/usr/local/bin/docker-entrypoint.sh"]
CMD ["sh", "-c", "CATALINA_OPTS=\"$CATALINA_OPTS -Dhttp.port=${PORT:-8080}\" catalina.sh run"
