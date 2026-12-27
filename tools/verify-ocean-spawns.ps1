$ErrorActionPreference = 'Stop'

# Regression guard for issue #14: natural wild spawning is ocean-only.
# 1. biome_modifier JSONs may only list ocean biomes or tag references.
# 2. The one place that registers spawn placements must gate on the
#    dwurdysharks:shark_spawning_oceans biome tag, so a JSON mistake alone
#    can never reintroduce river/swamp/beach spawns.

$root = Split-Path -Parent $PSScriptRoot
$modDir = Join-Path $root 'src/main/resources/data/dwurdysharks/forge/biome_modifier'

$ocean = @('ocean','deep_ocean','frozen_ocean','deep_frozen_ocean','cold_ocean',
           'deep_cold_ocean','lukewarm_ocean','deep_lukewarm_ocean','warm_ocean')

$badJson = Get-ChildItem $modDir -Filter '*.json' -File | Where-Object {
    $biomes = (Get-Content $_.FullName -Raw | ConvertFrom-Json).biomes
    if ($biomes -is [string]) { $biomes = @($biomes) }
    # Modded oceans: an intersection is ocean-only as soon as one of its terms is the ocean tag.
    if ($biomes -isnot [string] -and $biomes -isnot [array]) {
        return -not ($biomes.type -eq 'forge:and' -and $biomes.values -contains '#dwurdysharks:shark_spawning_oceans')
    }
    $biomes | Where-Object { -not $_.StartsWith('#') -and ($ocean -notcontains ($_.Split(':')[-1])) }
}
if ($badJson) {
    throw "Non-ocean biomes in spawn modifiers: $(($badJson | ForEach-Object { $_.Name }) -join ', ')"
}

$entities = Get-Content (Join-Path $root 'src/main/java/com/dwurdy/sharks/init/DwurdySharksModEntities.java') -Raw
if ([regex]::Matches($entities, 'event\.register\(').Count -ne 1) {
    throw 'All water spawns must go through registerWaterSpawn, which checks the ocean biome tag.'
}
if ($entities -notmatch 'OCEAN_ONLY\.get\(\) \|\| level\.getBiome\(pos\)\.is\(DwurdySharksBiomeTags\.SHARK_SPAWNING_OCEANS\)') {
    throw 'registerWaterSpawn no longer checks the ocean biome tag together with the oceanOnly setting.'
}

Write-Output 'Ocean-only spawn guard passed.'
