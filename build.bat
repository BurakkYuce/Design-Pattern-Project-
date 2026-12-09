@echo off
rem Build without Maven (JDK 17+). Tests need Maven: mvn test
if exist build rmdir /s /q build
mkdir build
dir /s /b src\main\java\*.java > sources.txt
javac -d build @sources.txt
del sources.txt
echo Built into .\build. Run: java -cp build vectordraw.cli.Main [script.txt]
