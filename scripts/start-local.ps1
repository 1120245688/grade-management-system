$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$ideaJbr = 'D:\javastudy\IDEA\IntelliJ IDEA 2025.3.3\jbr'
$ideaMaven = 'D:\javastudy\IDEA\IntelliJ IDEA 2025.3.3\plugins\maven\lib\maven3\bin\mvn.cmd'
$nodeFallback = 'C:\Users\fengs\AppData\Local\Doubao\User Data\sandbox_runtime\bases\443d029cf52a32ab98529bf54f395ce1\node\npm.cmd'
if (Test-Path $ideaJbr) { $env:JAVA_HOME = $ideaJbr }
$mvn = if (Test-Path $ideaMaven) { $ideaMaven } else { (Get-Command mvn.cmd -ErrorAction Stop).Source }
$npm = if (Get-Command npm.cmd -ErrorAction SilentlyContinue) { (Get-Command npm.cmd).Source } elseif (Test-Path $nodeFallback) { $nodeFallback } else { throw '未找到 Node.js，请先安装 Node 20 或更高版本。' }
$env:Path = "$env:JAVA_HOME\bin;$([IO.Path]::GetDirectoryName($npm));$env:Path"
Write-Host '正在启动 Spring Boot 后端（8080）...' -ForegroundColor Cyan
Start-Process -FilePath $mvn -ArgumentList 'spring-boot:run' -WorkingDirectory (Join-Path $root 'backend')
Write-Host '正在启动 Vue 前端（5173）...' -ForegroundColor Cyan
Start-Process -FilePath $npm -ArgumentList 'run','dev' -WorkingDirectory (Join-Path $root 'frontend')
Write-Host '首次启动需要下载依赖，请稍候。浏览器将在 15 秒后打开。' -ForegroundColor Yellow
Start-Sleep -Seconds 15
Start-Process 'http://localhost:5173'
Write-Host '账号：admin / T2024001 / 2024010101，密码均为 123456' -ForegroundColor Green
