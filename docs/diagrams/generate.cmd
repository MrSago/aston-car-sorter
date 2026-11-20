@echo off
setlocal EnableExtensions EnableDelayedExpansion

for /f "tokens=2 delims=:" %%C in ('chcp') do set "OLD_CP=%%C"
set "OLD_CP=%OLD_CP: =%"
set "OLD_CP=%OLD_CP:.=%"
chcp 65001 > nul
set "RC=0"

set "PLANTUML_VERSION=1.2024.3"
set "DIAGRAMS_DIR=%~dp0"
set "DIAGRAMS_DIR=%DIAGRAMS_DIR:~0,-1%"
for %%I in ("%DIAGRAMS_DIR%\..\..") do set "REPO_DIR=%%~fI"
set "SRC_DIR=%DIAGRAMS_DIR%\src"
set "RENDER_DIR=%DIAGRAMS_DIR%\render"

if defined PLANTUML_JAR (
  set "JAR=%PLANTUML_JAR%"
) else (
  set "JAR=%REPO_DIR%\target\plantuml\plantuml-%PLANTUML_VERSION%.jar"
  if not exist "!JAR!" (
    call mvn -q -f "%REPO_DIR%\pom.xml" dependency:copy "-Dartifact=net.sourceforge.plantuml:plantuml:%PLANTUML_VERSION%" "-DoutputDirectory=%REPO_DIR%\target\plantuml"
  )
)
if not exist "%JAR%" (
  >&2 echo PlantUML не найден: %JAR%
  set "RC=1"
  goto finish
)

set "SOURCES="
set /a COUNT=0
for /r "%SRC_DIR%" %%F in (*.puml) do (
  set SOURCES=!SOURCES! "%%~fF"
  set /a COUNT+=1
)
if %COUNT% equ 0 (
  >&2 echo Нет диаграмм в %SRC_DIR%
  set "RC=1"
  goto finish
)

java -jar "%JAR%" -charset UTF-8 -checkonly %SOURCES%
if errorlevel 1 (
  set "RC=1"
  goto finish
)

if exist "%RENDER_DIR%" rmdir /s /q "%RENDER_DIR%"
for /r "%SRC_DIR%" %%D in (.) do (
  set "DIR=%%~fD"
  set "FILES="
  for %%F in ("!DIR!\*.puml") do set FILES=!FILES! "%%~fF"
  if defined FILES (
    set "OUT=%RENDER_DIR%!DIR:%SRC_DIR%=!"
    if not exist "!OUT!" mkdir "!OUT!"
    java -jar "%JAR%" -charset UTF-8 -tpng -failfast2 -o "!OUT!" !FILES!
    if errorlevel 1 (
      set "RC=1"
      goto finish
    )
  )
)

echo Готово: %COUNT% диаграмм в docs\diagrams\render

:finish
chcp %OLD_CP% > nul
exit /b %RC%
