# Set Java 25 for this terminal
$env:JAVA_HOME = "C:\Program Files\Java\jdk-25.0.2"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"

# MySQL configuration
$env:DB_USERNAME = "root"

# Ask for MySQL password securely
$securePassword = Read-Host "Enter MySQL root password" -AsSecureString
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new("", $securePassword).Password

# Start Spring Boot
.\mvnw.cmd spring-boot:run