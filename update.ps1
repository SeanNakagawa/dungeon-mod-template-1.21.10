# Gets the newest version of the mod from GitHub. run.bat calls this before every launch.
# Your worlds and settings (the run folder) are never touched.
# If anything goes wrong, such as no internet, the version you already have is used.
$ErrorActionPreference = 'Stop'
$ProgressPreference = 'SilentlyContinue'
$repo = 'SeanNakagawa/dungeon-mod-template-1.21.10'
$here = $PSScriptRoot
$marker = Join-Path $here '.version'
$temp = $null
try {
    [Net.ServicePointManager]::SecurityProtocol = [Net.ServicePointManager]::SecurityProtocol -bor [Net.SecurityProtocolType]::Tls12
    if (Test-Path (Join-Path $here '.git')) {
        Write-Host 'This is a git copy. Use git pull to update it.'
        exit 0
    }
    Write-Host 'Checking for updates...'
    $latest = (Invoke-RestMethod "https://api.github.com/repos/$repo/commits/dungeon-26.3" -TimeoutSec 15 -Headers @{ 'User-Agent' = 'dungeon-mod' }).sha
    if ($latest -notmatch '^[0-9a-f]{40}$') { throw 'GitHub gave an unexpected answer.' }
    $current = if (Test-Path $marker) { (Get-Content $marker -Raw).Trim() } else { '' }
    if ($latest -eq $current) {
        Write-Host 'You have the newest version.'
        exit 0
    }
    Write-Host 'Downloading the new version...'
    $temp = Join-Path ([IO.Path]::GetTempPath()) ('dungeon-mod-' + [Guid]::NewGuid())
    New-Item -ItemType Directory $temp | Out-Null
    $zip = Join-Path $temp 'mod.zip'
    Invoke-WebRequest "https://github.com/$repo/archive/$latest.zip" -OutFile $zip -UseBasicParsing -TimeoutSec 120
    Expand-Archive $zip (Join-Path $temp 'new')
    $new = (Get-ChildItem (Join-Path $temp 'new') -Directory | Select-Object -First 1).FullName
    if (-not (Test-Path (Join-Path $new 'src/main/resources/fabric.mod.json'))) { throw 'The download was incomplete.' }

    # Put the new source next to the old one first, then swap, so a failed copy can't leave half a mod.
    $src = Join-Path $here 'src'
    $fresh = Join-Path $here 'src.new'
    $old = Join-Path $here 'src.old'
    if (Test-Path $fresh) { Remove-Item $fresh -Recurse -Force }
    if (Test-Path $old) { Remove-Item $old -Recurse -Force }
    Copy-Item (Join-Path $new 'src') $fresh -Recurse
    if (Test-Path $src) { Move-Item $src $old }
    try { Move-Item $fresh $src } catch { if (Test-Path $old) { Move-Item $old $src }; throw }
    if (Test-Path $old) { Remove-Item $old -Recurse -Force }
    Get-ChildItem $new -Force | Where-Object { $_.Name -ne 'src' } | ForEach-Object {
        Copy-Item $_.FullName $here -Recurse -Force
    }
    Set-Content $marker $latest
    Write-Host 'Updated!'
} catch {
    Write-Host "Couldn't update: $($_.Exception.Message)"
    Write-Host 'Starting the version you already have.'
} finally {
    if ($temp -and (Test-Path $temp)) { Remove-Item $temp -Recurse -Force -ErrorAction SilentlyContinue }
}
exit 0
