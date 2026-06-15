# Maven Wrapper Script for Windows
# Download Maven if not exists

@REM Check if Maven is installed
where mvn >nul 2>&1
if %errorlevel% neq 0 (
    echo Maven is not installed. Please install Maven first.
    echo Download from: https://maven.apache.org/download.cgi
    exit /b 1
)

@REM Clean and compile the project
echo Building EduQuest Backend...
call mvn clean compile

@REM Run tests
echo Running tests...
call mvn test

@REM Package the application
echo Packaging application...
call mvn package -DskipTests

@REM Run the application
echo Starting EduQuest Backend...
call mvn spring-boot:run
