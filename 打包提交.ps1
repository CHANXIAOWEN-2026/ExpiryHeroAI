# Build with a JDK on PATH. Example: .\打包提交.ps1 -GroupNo G05
param(
    [Parameter(Mandatory)]
    [ValidatePattern('^[\p{L}\d][\p{L}\d _-]*$')]
    [string]$GroupNo,

    [ValidatePattern('^[\p{L}\d][\p{L}\d _-]*$')]
    [string]$TrackNo = 'T7',

    [ValidatePattern('^[\p{L}\d][\p{L}\d _-]*$')]
    [string]$ProjectName = 'ExpiryHeroAI'
)

$ErrorActionPreference = 'Stop'
$javac = (Get-Command javac -CommandType Application | Select-Object -First 1).Source
$java = (Get-Command java -CommandType Application | Select-Object -First 1).Source
Add-Type -AssemblyName System.IO.Compression.FileSystem

# Compile to a fresh folder so no installed IDE or prebuilt class can affect the test.
function Build-Classes($project, $classes) {
    [void][IO.Directory]::CreateDirectory($classes)
    $sources = @(Get-ChildItem -LiteralPath (Join-Path $project 'src') -Filter '*.java' -Recurse -File)
    $paths = @($sources | ForEach-Object { $_.FullName })
    & $javac --release 17 -encoding UTF-8 -Xlint:all -Werror -d $classes @paths
    if ($LASTEXITCODE -ne 0) { throw 'Java compilation failed.' }
}

# Run the actual menu in its own kitchen. It reads and writes text files in that folder.
function Invoke-Kitchen($classes, $kitchen, $answers) {
    Push-Location -LiteralPath $kitchen
    try {
        $output = $answers | & $java '-Dfile.encoding=UTF-8' -cp $classes expiryhero.ConsoleApp
        if ($LASTEXITCODE -ne 0) { throw 'The extracted program did not exit normally.' }
        return ($output -join [Environment]::NewLine)
    } finally {
        Pop-Location
    }
}

# Create one temporary workspace for this run, separate from all personal kitchen files.
$tempRoot = [IO.Path]::GetFullPath([IO.Path]::GetTempPath())
$runName = 'expiryhero-package-' + [Guid]::NewGuid().ToString('N')
$work = Join-Path $tempRoot $runName
[void][IO.Directory]::CreateDirectory($work)
try {
    $source = Join-Path $PSScriptRoot 'ExpiryHeroAI'
    $stage = Join-Path $work 'stage'
    $project = Join-Path $stage 'ExpiryHeroAI'
    $sourcesDir = Join-Path $project 'src'
    $netbeansDir = Join-Path $project 'nbproject'
    $samples = Join-Path $stage 'sample-data'
    $kitchen = Join-Path $work 'empty-kitchen'
    foreach ($folder in @($sourcesDir, $netbeansDir, $samples, $kitchen)) {
        [void][IO.Directory]::CreateDirectory($folder)
    }

    # Only copy this project's sources, portable NetBeans settings and blank key template.
    $localSrc = (Get-Item -LiteralPath (Join-Path $source 'src')).FullName
    foreach ($file in (Get-ChildItem -LiteralPath $localSrc -Recurse -File -Filter '*.java')) {
        $relative = $file.FullName.Substring($localSrc.Length + 1)
        $dest = Join-Path $sourcesDir $relative
        [void][IO.Directory]::CreateDirectory([IO.Path]::GetDirectoryName($dest))
        Copy-Item -LiteralPath $file.FullName -Destination $dest
    }
    foreach ($name in @('project.xml', 'project.properties', 'build-impl.xml', 'genfiles.properties')) {
        Copy-Item -LiteralPath (Join-Path $source "nbproject/$name") -Destination $netbeansDir
    }
    $template = Join-Path $source 'config.example.txt'
    if (Select-String -LiteralPath $template -Pattern '^\s*API_KEY\s*=\s*\S') {
        throw 'Clear the API_KEY in config.example.txt before packaging.'
    }
    foreach ($name in @('build.xml', 'manifest.mf', 'config.example.txt')) {
        Copy-Item -LiteralPath (Join-Path $source $name) -Destination $project
    }
    Copy-Item -LiteralPath (Join-Path $PSScriptRoot 'README.md') -Destination $stage

    # Menu 15 makes date-relative groceries. Record a quiz attempt and an offline sharing draft.
    $seedClasses = Join-Path $work 'seed-classes'
    Build-Classes $project $seedClasses
    $seed = Invoke-Kitchen $seedClasses $kitchen @('15','8','11','1','16','2','0')
    if ($seed -notmatch 'Demo kitchen loaded: 5 lots') { throw 'The demo kitchen failed to load.' }
    foreach ($name in @('groceries.txt', 'waste_log.txt', 'report.txt', 'progress.txt', 'share_list.txt')) {
        $file = Get-Item -LiteralPath (Join-Path $kitchen $name)
        if ($file.Length -eq 0) { throw "The demo kitchen produced an empty $name." }
        Copy-Item -LiteralPath $file.FullName -Destination $samples
    }

    # Verify the actual ZIP in a second folder before publishing it under the requested name.
    $zipName = '{0}_{1}_{2}.zip' -f $GroupNo, $TrackNo, $ProjectName
    $candidate = Join-Path $work $zipName
    [IO.Compression.ZipFile]::CreateFromDirectory($stage, $candidate)
    $unpacked = Join-Path $work 'unpacked'
    [IO.Compression.ZipFile]::ExtractToDirectory($candidate, $unpacked)
    $testClasses = Join-Path $work 'verified-classes'
    Build-Classes (Join-Path $unpacked 'ExpiryHeroAI') $testClasses
    $check = Invoke-Kitchen $testClasses (Join-Path $unpacked 'sample-data') @('2','8','12','14','0')
    foreach ($expected in @('Kitchen: 5 lots', 'Tofu', 'Used: 1 unit | RM 3.50', 'Discarded: 1 unit | RM 1.50', '1 attempt', 'SDG 2')) {
        if (-not $check.Contains($expected)) { throw "ZIP verification failed: $expected" }
    }

    $outputDir = Join-Path $PSScriptRoot 'release'
    [void][IO.Directory]::CreateDirectory($outputDir)
    $outputZip = Join-Path $outputDir $zipName
    Copy-Item -LiteralPath $candidate -Destination $outputZip -Force
    Write-Output "Verified extracted project and sample kitchen: $outputZip"
} finally {
    # Remove only the unique temporary folder created by this run.
    $resolved = (Resolve-Path -LiteralPath $work).ProviderPath
    if ($resolved -eq [IO.Path]::GetFullPath((Join-Path $tempRoot $runName))) {
        Remove-Item -LiteralPath $resolved -Recurse -Force
    }
}
