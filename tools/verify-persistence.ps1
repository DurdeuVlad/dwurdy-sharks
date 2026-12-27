$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $PSScriptRoot
$entityDir = Join-Path $root 'src/main/java/com/dwurdy/sharks/entity'
$tameable = Get-Content (Join-Path $entityDir 'TameableShark.java') -Raw
if ($tameable -notmatch 'removeWhenFarAway\s*\([^)]*\)\s*\{\s*return\s+!this\.isTame\(\);') {
    throw 'Tamable shark despawn guard is missing or no longer tame-aware.'
}
foreach ($name in @('LandSharkEntity', 'NurseSharkEntity')) {
    if ((Get-Content (Join-Path $entityDir "$name.java") -Raw) -notmatch 'extends Tameable(Shark|Swimmer)') { throw "$name must extend TameableShark." }
}

if ((Get-Content (Join-Path $entityDir 'TameableSwimmer.java') -Raw) -notmatch 'extends TameableShark') { throw 'TameableSwimmer must extend TameableShark.' }

$persistenceCalls = Get-ChildItem $entityDir -Filter '*.java' -File -Recurse |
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
