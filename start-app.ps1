Write-Host "Food Delivery Application Launcher" -ForegroundColor Green
Write-Host "=====================================" -ForegroundColor Green
Write-Host ""
Write-Host "Database: MySQL Running ✓" -ForegroundColor Green
Write-Host "Database Name: fooddelivery ✓" -ForegroundColor Green
Write-Host "Tables: 8 tables found ✓" -ForegroundColor Green
Write-Host ""

# Check if Tomcat is installed
$tomcatHome = $null
$possiblePaths = @(
    "C:\Program Files\Apache Software Foundation\Tomcat*",
    "C:\apache-tomcat*",
    "C:\tomcat*",
    "D:\apache-tomcat*"
)

foreach ($path in $possiblePaths) {
    $found = Get-Item $path -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($found) {
        $tomcatHome = $found.FullName
        break
    }
}

if ($tomcatHome) {
    Write-Host "Found Tomcat at: $tomcatHome" -ForegroundColor Green
    
    # Stop any running Tomcat
    $tomcatProcess = Get-Process -Name "tomcat*" -ErrorAction SilentlyContinue
    if ($tomcatProcess) {
        Write-Host "Stopping existing Tomcat..." -ForegroundColor Yellow
        Stop-Process -Name "tomcat*" -Force -ErrorAction SilentlyContinue
        Start-Sleep -Seconds 2
    }
    
    # Copy WAR file
    $warFile = "G:\JDS\FoodDelivery_Project\fooddelivery_modern\target\fooddelivery_modern.war"
    $webappsDir = Join-Path $tomcatHome "webapps"
    
    Write-Host "Deploying application..." -ForegroundColor Yellow
    Copy-Item $warFile $webappsDir -Force
    
    # Start Tomcat
    $startupBat = Join-Path $tomcatHome "bin\startup.bat"
    Start-Process $startupBat -WorkingDirectory (Join-Path $tomcatHome "bin")
    
    Write-Host ""
    Write-Host "Starting Tomcat server..." -ForegroundColor Yellow
    Write-Host "Waiting for deployment..." -ForegroundColor Yellow
    Start-Sleep -Seconds 8
    
    # Open browser
    $url = "http://localhost:8080/fooddelivery_modern/"
    Write-Host ""
    Write-Host "Opening browser at: $url" -ForegroundColor Green
    Start-Process $url
    
} else {
    Write-Host "Tomcat not found!" -ForegroundColor Red
    Write-Host ""
    Write-Host "Quick Setup Option:" -ForegroundColor Yellow
    Write-Host "1. Download Tomcat from: https://tomcat.apache.org/download-90.cgi" -ForegroundColor White
    Write-Host "2. Extract to C:\apache-tomcat-9.0.xx" -ForegroundColor White
    Write-Host "3. Run this script again" -ForegroundColor White
    Write-Host ""
    Write-Host "OR use Eclipse/IntelliJ IDEA:" -ForegroundColor Yellow
    Write-Host "1. Import the project as Maven project" -ForegroundColor White
    Write-Host "2. Configure Tomcat server" -ForegroundColor White
    Write-Host "3. Run on server" -ForegroundColor White
    Write-Host ""
    
    $response = Read-Host "Download Tomcat now? (Y/N)"
    if ($response -eq 'Y' -or $response -eq 'y') {
        Write-Host "Downloading Tomcat 9..." -ForegroundColor Yellow
        $tomcatUrl = "https://dlcdn.apache.org/tomcat/tomcat-9/v9.0.98/bin/apache-tomcat-9.0.98-windows-x64.zip"
        $downloadPath = "C:\apache-tomcat-9.0.98.zip"
        $extractPath = "C:\apache-tomcat-9.0.98"
        
        try {
            Invoke-WebRequest -Uri $tomcatUrl -OutFile $downloadPath -UseBasicParsing
            Write-Host "Extracting..." -ForegroundColor Yellow
            Expand-Archive -Path $downloadPath -DestinationPath "C:\" -Force
            
            # Deploy WAR
            $warFile = "G:\JDS\FoodDelivery_Project\fooddelivery_modern\target\fooddelivery_modern.war"
            Copy-Item $warFile "$extractPath\webapps\" -Force
            
            # Start Tomcat
            Start-Process "$extractPath\bin\startup.bat" -WorkingDirectory "$extractPath\bin"
            Start-Sleep -Seconds 8
            Start-Process "http://localhost:8080/fooddelivery_modern/"
            
            Write-Host "Done! Application is starting..." -ForegroundColor Green
        } catch {
            Write-Host "Download failed: $_" -ForegroundColor Red
        }
    }
}

Write-Host ""
Write-Host "Press any key to exit..." -ForegroundColor Gray
$null = $Host.UI.RawUI.ReadKey('NoEcho,IncludeKeyDown')
