$ErrorActionPreference = 'Stop'

# Guards the fixes that keep an ocean full of sharks cheap (issues #12, #13, #16, #17, #18). What the animals do is
# checked by the game tests and the behaviour record; this script checks how the code goes about it.

$root = Split-Path -Parent $PSScriptRoot
$src = Join-Path $root 'src/main/java/com/dwurdy/sharks'
$entityDir = Join-Path $src 'entity'
$fail = 0
function Fail($msg) { Write-Host "FAIL: $msg"; $script:fail = 1 }
function Read-Source($file) { Get-Content $file.FullName -Raw }

$entityFiles = Get-ChildItem $entityDir -Filter '*.java' -File -Recurse
if ($entityFiles.Count -lt 40) { Fail "only $($entityFiles.Count) source files under $entityDir, so this script looks in the wrong place" }

# 1. A listener for the tick of every entity in the world runs for cows and arrows too. Animals tick in their own class.
Get-ChildItem $src -Filter '*.java' -File -Recurse |
    Where-Object { (Read-Source $_) -match 'EntityTickEvent' } |
    ForEach-Object { Fail "$($_.Name) listens to the tick of every entity" }

# 2. Prey lists are entity type tags searched once by HuntPreyGoal, not one goal per species.
$entityFiles | Where-Object { (Read-Source $_) -match 'new NearestAttackableTargetGoal' } |
    ForEach-Object { Fail "$($_.Name) adds a target goal per class; use HuntPreyGoal with a tag" }

# 3. The size of every species is fixed, so nothing has to recompute it. Only the angelshark gets flat, at the moment
#    it buries itself.
$entityFiles | Where-Object { $_.Name -ne 'AngelsharkEntity.java' } | Where-Object { (Read-Source $_) -match 'refreshDimensions\(' } |
    ForEach-Object { Fail "$($_.Name) recomputes its dimensions" }

# 4. A behaviour that searches the surroundings takes turns, or a goal waits until searchAt. GuardianAlarm and SpawnLimits run once, when an
#    animal spawns, TailWhip once per blow, and SeekingTrident only for a trident in flight.
Get-ChildItem (Join-Path $entityDir 'behavior') -Filter '*.java' -File |
    Where-Object { @('Nearby.java', 'GuardianAlarm.java', 'SpawnLimits.java', 'TailWhip.java', 'SeekingTrident.java') -notcontains $_.Name } |
    Where-Object { $s = Read-Source $_; $s -match 'getEntitiesOfClass|Nearby\.closest' -and $s -notmatch 'Nearby\.isTurnOf|searchAt' } |
    ForEach-Object { Fail "$($_.Name) searches on every tick" }

# 5. Work that runs every tick must not queue more work: a beached shark once held 600 entries.
#    SpawnLimits does it once, for a thalassoger that a raid has counted already.
Get-ChildItem (Join-Path $entityDir 'behavior') -Filter '*.java' -File |
    Where-Object { $_.Name -ne 'SpawnLimits.java' -and (Read-Source $_) -match 'queueServerWork' } |
    ForEach-Object { Fail "$($_.Name) queues delayed work" }

if ($fail -eq 0) { Write-Host 'Performance guard passed.' } else { exit 1 }
