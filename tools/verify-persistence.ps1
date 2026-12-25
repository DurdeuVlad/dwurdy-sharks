$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $PSScriptRoot
$entityDir = Join-Path $root 'src/main/java/net/mcreator/sharks/entity'
$land = Get-Content (Join-Path $entityDir 'LandSharkEntity.java') -Raw
$nurse = Get-Content (Join-Path $entityDir 'NurseSharkEntity.java') -Raw

foreach ($source in @($land, $nurse)) {
    if ($source -notmatch 'removeWhenFarAway\s*\([^)]*\)\s*\{\s*return\s+!this\.isTame\(\);') {
        throw 'Tamable shark despawn guard is missing or no longer tame-aware.'
    }
}

$persistenceCalls = Get-ChildItem $entityDir -Filter '*.java' -File |
    Select-String -Pattern 'setPersistenceRequired\s*\('
if ($persistenceCalls) {
    $paths = ($persistenceCalls | ForEach-Object { $_.Path }) -join ', '
    throw "Unconditional entity persistence call found in: $paths"
}

$metadata = Get-Content (Join-Path $root 'src/main/resources/META-INF/neoforge.mods.toml') -Raw
if ($metadata -notmatch 'modId="dwurdysharks"') { throw 'The mod id must remain dwurdysharks.' }
if ($metadata -notmatch 'modId="neoforge"\s+type="required"\s+versionRange="\[26\.1\.2\.71,26\.1\.3\)"') {
    throw 'NeoForge 26.1.2 must remain the declared target range.'
}
if ($metadata -notmatch 'modId="geckolib"\s+type="required"\s+versionRange="\[5\.5\.1,6\)"') {
    throw 'GeckoLib 5.5 must remain a required dependency.'
}

Write-Output 'Persistence regression guard passed.'
