# Compile the Java files
Write-Host "Compiling Java files..."
if (!(Test-Path "bin")) { New-Item -ItemType Directory -Force -Path "bin" | Out-Null }
javac -cp "lib/sqlite-jdbc-3.41.2.2.jar" src/pages/*.java src/*.java -d bin

# Check if compilation was successful
if ($LASTEXITCODE -eq 0) {
    Write-Host "Compilation successful. Starting ClinicApp..."
    # Run the compiled Main class with the JDBC driver on the classpath
    # The semi-colon ; is the classpath separator on Windows
    java -cp "bin;lib/sqlite-jdbc-3.41.2.2.jar" ClinicApp
} else {
    Write-Host "Compilation failed." -ForegroundColor Red
}
