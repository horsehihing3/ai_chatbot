@echo off
setlocal

echo ==========================================
echo   현대건설 AI 분양상담사 플랫폼 - 백엔드 실행
echo ==========================================
echo.

set "BASEDIR=%~dp0"
set "MAVEN_HOME=%BASEDIR%apache-maven-3.9.6"

:: Check if Maven is already downloaded
if not exist "%MAVEN_HOME%\bin\mvn.cmd" (
    echo Maven을 다운로드 중입니다... 잠시만 기다려 주세요.
    echo.
    
    :: Download Maven
    powershell -Command "& {[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; $ProgressPreference = 'SilentlyContinue'; Invoke-WebRequest -Uri 'https://dlcdn.apache.org/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.zip' -OutFile '%BASEDIR%maven.zip'}"
    
    if errorlevel 1 (
        echo [오류] Maven 다운로드에 실패했습니다.
        echo 네트워크 연결을 확인해 주세요.
        pause
        exit /b 1
    )
    
    echo Maven 압축 해제 중...
    powershell -Command "Expand-Archive -Path '%BASEDIR%maven.zip' -DestinationPath '%BASEDIR%' -Force"
    del "%BASEDIR%maven.zip"
    
    echo Maven 설치 완료!
    echo.
)

echo Spring Boot 애플리케이션을 시작합니다...
echo.

:: Run Maven
"%MAVEN_HOME%\bin\mvn.cmd" spring-boot:run

endlocal
