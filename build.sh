#!/usr/bin/env sh
# Build and run without Maven (JDK 17+). Tests need Maven: mvn test
set -e
rm -rf build && mkdir -p build
javac -d build $(find src/main/java -name '*.java')
echo "Built into ./build. Run: java -cp build vectordraw.cli.Main [script.txt]"
