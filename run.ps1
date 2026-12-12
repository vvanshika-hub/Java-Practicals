param([string]$Number = 'all')

$ErrorActionPreference = 'Stop'
if ($Number -notmatch '^(all|0?[1-9]|1[0-9]|20)$') {
    throw 'Choose a practical from 1 to 20 or use all.'
}

$javac = (Get-Command javac.exe -ErrorAction SilentlyContinue | Select-Object -First 1).Source
if (!$javac) {
    $installed = Join-Path $env:APPDATA 'Code\User\globalStorage\pleiades.java-extension-pack-jdk\java'
    foreach ($jdk in '25','21','17') {
        $candidate = Join-Path $installed "$jdk\bin\javac.exe"
        if (Test-Path -LiteralPath $candidate) { $javac = $candidate; break }
    }
}
if (!$javac) { throw 'Install JDK 17 or later, then reopen the terminal.' }
$java = Join-Path (Split-Path $javac) 'java.exe'
$driver = Get-ChildItem -Path "$PSScriptRoot\lib\mysql-connector-j-*.jar" -File -ErrorAction SilentlyContinue |
    Sort-Object Name -Descending | Select-Object -First 1
if (!$driver) { throw 'Put MySQL Connector/J in lib first. See README.md.' }

$classes = Join-Path $PSScriptRoot 'out'
New-Item -Path $classes -ItemType Directory -Force | Out-Null
$sources = (Get-ChildItem "$PSScriptRoot\practicals\Practical*.java").FullName
& $javac -encoding UTF-8 -d $classes "$PSScriptRoot\support\LabDb.java" $sources
if ($LASTEXITCODE) { throw 'Compilation failed.' }

$numbers = if ($Number -eq 'all') { 1..20 } else { [int]$Number }
$askPassword = $null -eq $env:MYSQL_PASSWORD
try {
    if ($askPassword) {
        $password = Read-Host 'MySQL password' -AsSecureString
        $env:MYSQL_PASSWORD = [System.Net.NetworkCredential]::new('', $password).Password
    }
    foreach ($n in $numbers) {
        $class = 'Practical{0:00}' -f $n
        $options = @()
        if ($Number -eq 'all' -and $n -in 11,13) { $options = @('--demo') }
        Write-Host "---- $class ----"
        & $java -cp "$classes;$($driver.FullName)" $class @options
        if ($LASTEXITCODE) { throw "$class did not finish." }
    }
} finally {
    if ($askPassword) {
        Remove-Item Env:\MYSQL_PASSWORD -ErrorAction SilentlyContinue
        if ($password) { $password.Dispose() }
    }
}
