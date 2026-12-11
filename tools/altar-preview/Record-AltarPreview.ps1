[CmdletBinding()]
param(
    [string] $Recipe = 'maledict:spirit_infusion/incursus_blade',
    [ValidateRange(0, 4)]
    [int] $Obelisks = 2,
    [string] $Ffmpeg = 'ffmpeg',
    [switch] $Offline
)

$ErrorActionPreference = 'Stop'
$recorder = Get-Command -Name $Ffmpeg -CommandType Application -ErrorAction Stop | Select-Object -First 1
$repo = (Resolve-Path -LiteralPath (Join-Path $PSScriptRoot '../..')).Path
$runName = (Get-Date -Format 'yyyyMMdd-HHmmss') + '-' + ([Guid]::NewGuid().ToString('N').Substring(0, 8))
$run = New-Item -ItemType Directory -Path (Join-Path $repo "build/altar-preview/$runName") -Force
Set-Content -LiteralPath (Join-Path $run.FullName 'options.txt') -Value 'onboardAccessibility:false' -Encoding Ascii
$initFile = Join-Path $PSScriptRoot 'preview.gradle'
$gradleArgs = @('runClient', '--console=plain', '-I', $initFile,
    "-Dmaledict.altarPreview.dir=$($run.FullName)", "-Dmaledict.altarPreview.recipe=$Recipe",
    "-Dmaledict.altarPreview.obelisks=$Obelisks", "-Dmaledict.altarPreview.ffmpeg=$($recorder.Source)")
if ($Offline) { $gradleArgs += '--offline' }

Push-Location -LiteralPath $repo
try {
    & .\gradlew.bat @gradleArgs
    if ($LASTEXITCODE -ne 0) { throw "Minecraft preview failed. See the logs in $($run.FullName)." }
    $video = Get-Item -LiteralPath (Join-Path $run.FullName 'altar-preview.mp4')
    if ($video.Length -eq 0) { throw "The preview recording is empty. See $($run.FullName)/capture.log." }
    Write-Host $video.FullName
} finally {
    Pop-Location
}
