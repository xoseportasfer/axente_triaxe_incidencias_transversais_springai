@echo off
setlocal

set "JAVA_HOME=C:\Program Files\Java\jdk-20.0.1"
set "MAVEN_HOME=C:\_programas\apache-maven-3.8.1"
set "PATH=%MAVEN_HOME%\bin;%PATH%"

if "%~1"=="" (
  set "TICKET=Usuarios no pueden autenticarse; errores 502 y timeout desde 08:10"
) else (
  set "TICKET=%~1"
)

echo ==========================================
echo Spring AI Triage Multiagente
echo JAVA_HOME: %JAVA_HOME%
echo MAVEN_HOME: %MAVEN_HOME%
echo TICKET: %TICKET%
echo ==========================================

call "%MAVEN_HOME%\bin\mvn.cmd" spring-boot:run "-Dspring-boot.run.jvmArguments=-Dtriage.workflow.cli-enabled=true" "-Dspring-boot.run.arguments=%TICKET%"

endlocal
