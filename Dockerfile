FROM eclipse-temurin:17-jdk AS build
WORKDIR /src
ADD https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.47.2.0/sqlite-jdbc-3.47.2.0.jar /libs/sqlite-jdbc.jar
COPY dist/lib/mysql-connector-java-8.0.22.jar /libs/mysql.jar
COPY web/WebApp.java web/WebApp.java
RUN javac -d /out -cp "/libs/*" web/WebApp.java

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /out /app/build/web
COPY --from=build /libs /app/lib
COPY web/public /app/web/public
ENV PORT=8090
ENV DB_URL=jdbc:sqlite:/tmp/project4.db
EXPOSE 8090
CMD ["sh", "-c", "java -cp \"/app/build/web:/app/lib/*\" airline.web.WebApp"]
