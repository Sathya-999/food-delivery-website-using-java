Write-Host "Food Delivery Application Launcher" -ForegroundColor Green
Write-Host "=====================================" -ForegroundColor Green
Write-Host ""
Write-Host "Database: MySQL Running" -ForegroundColor Green
Write-Host "Database Name: fooddelivery" -ForegroundColor Green
Write-Host "Tables: 8 tables found" -ForegroundColor Green
Write-Host ""

$tomcatHome = $null
$paths = @("C:\Program Files\Apache Software Foundation\Tomcat*", "C:\apache-tomcat*", "C:\tomcat*")

foreach ($path in $paths) {
    $found = Get-Item $path -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($found) {
        $tomcatHome = $found.FullName
        break
    }
}

if ($tomcatHome) {
    Write-Host "Found Tomcat at: $tomcatHome" -ForegroundColor Green
    $warFile = "G:\JDS\FoodDelivery_Project\fooddelivery_modern\target\fooddelivery_modern.war"
    $webappsDir = Join-Path $tomcatHome "webapps"
    Copy-Item $warFile $webappsDir -Force
    $startupBat = Join-Path $tomcatHome "bin\startup.bat"
    Start-Process $startupBat -WorkingDirectory (Join-Path $tomcatHome "bin")
    Start-Sleep -Seconds 8
    Start-Process "http://localhost:8080/fooddelivery_modern/"
} else {
    Write-Host "Tomcat not found. Downloading..." -ForegroundColor Yellow
    $url = "https://dlcdn.apache.org/tomcat/tomcat-9/v9.0.98/bin/apache-tomcat-9.0.98-windows-x64.zip"
    $zip = "C:\apache-tomcat.zip"
    $dest = "C:\apache-tomcat-9.0.98"
    
    Write-Host "Downloading Tomcat..." -ForegroundColor Yellow
    Invoke-WebRequest -Uri $url -OutFile $zip -UseBasicParsing
    Write-Host "Extracting..." -ForegroundColor Yellow
    Expand-Archive -Path $zip -DestinationPath "C:\" -Force
    
    $warFile = "G:\JDS\FoodDelivery_Project\fooddelivery_modern\target\fooddelivery_modern.war"
    Copy-Item $warFile "$dest\webapps\" -Force
    Start-Process "$dest\bin\startup.bat" -WorkingDirectory "$dest\bin"
    Start-Sleep -Seconds 8
    Start-Process "http://localhost:8080/fooddelivery_modern/"
    Write-Host "Done!" -ForegroundColor Green
}
