# Use Java 25 for this script only.
$env:JAVA_HOME = "C:\Program Files\Java\jdk-25.0.2"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"

# Run Maven tests without cleaning target.
& .\mvnw.cmd test
if ($LASTEXITCODE -ne 0) {
    Write-Error "Maven test failed with exit code $LASTEXITCODE."
    exit $LASTEXITCODE
}

Write-Host "Maven tests completed successfully."
