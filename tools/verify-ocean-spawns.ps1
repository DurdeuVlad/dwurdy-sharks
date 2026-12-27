$ErrorActionPreference = 'Stop'

# Regression guard for issue #14: natural wild spawning is ocean-only.
# 1. biome_modifier JSONs may only list ocean biomes or tag references.
#    Two animals may also name the shallows: the sea lion, which lives on land,
#    and the leopard shark.
# 2. The one place that registers spawn placements must gate on the
#    dwurdysharks:shark_spawning_oceans biome tag, so a JSON mistake alone
#    can never reintroduce river/swamp/beach spawns.

$root = Split-Path -Parent $PSScriptRoot
$modDir = Join-Path $root 'src/main/resources/data/dwurdysharks/forge/biome_modifier'

$ocean = @('ocean','deep_ocean','frozen_ocean','deep_frozen_ocean','cold_ocean',
           'deep_cold_ocean','lukewarm_ocean','deep_lukewarm_ocean','warm_ocean')
$shallows = @('beach','stony_shore','mangrove_swamp')
$shoreAnimals = @('sea_lion_biome_modifier.json','leopard_shark_biome_modifier.json')

$badJson = Get-ChildItem $modDir -Filter '*.json' -File | Where-Object {
    $biomes = (Get-Content $_.FullName -Raw | ConvertFrom-Json).biomes
    if ($biomes -is [string]) { $biomes = @($biomes) }
    # Modded oceans: an intersection is ocean-only as soon as one of its terms is the ocean tag.
    if ($biomes -isnot [string] -and $biomes -isnot [array]) {
        return -not ($biomes.type -eq 'forge:and' -and $biomes.values -contains '#dwurdysharks:shark_spawning_oceans')
    }
    $allowed = if ($shoreAnimals -contains $_.Name) { $ocean + $shallows } else { $ocean }
    $biomes | Where-Object { -not $_.StartsWith('#') -and ($allowed -notcontains ($_.Split(':')[-1])) }
}
if ($badJson) {
    throw "Non-ocean biomes in spawn modifiers: $(($badJson | ForEach-Object { $_.Name }) -join ', ')"
}

$entities = Get-Content (Join-Path $root 'src/main/java/com/dwurdy/sharks/init/DwurdySharksModEntities.java') -Raw
if ([regex]::Matches($entities, 'event\.register\(').Count -ne 2 -or $entities -notmatch 'event\.register\(SEA_LION\.get\(\)') {
    throw 'All water spawns must go through registerWaterSpawn, which checks the ocean biome tag. Only the sea lion lives on land.'
}
if ($entities -notmatch 'OCEAN_ONLY\.get\(\) \|\| isAtHome\(type, level\.getBiome\(pos\)\)') {
    throw 'registerWaterSpawn no longer checks the biome together with the oceanOnly setting.'
}
if ($entities -notmatch 'return biome\.is\(DwurdySharksBiomeTags\.SHARK_SPAWNING_OCEANS\) \|\| type == LEOPARD_SHARK\.get\(\) && biome\.is\(DwurdySharksBiomeTags\.SHALLOWS\);') {
    throw 'isAtHome must allow the ocean biome tag, and the shallows for the leopard shark only.'
}

Write-Output 'Ocean-only spawn guard passed.'
