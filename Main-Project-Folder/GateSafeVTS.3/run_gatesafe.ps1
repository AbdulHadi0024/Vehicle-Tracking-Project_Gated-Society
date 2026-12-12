$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot

$sourceFiles = Get-ChildItem -LiteralPath (Join-Path $PSScriptRoot 'src') -Filter '*.java' -Recurse |
    ForEach-Object { $_.FullName }
$outputDirectory = Join-Path $PSScriptRoot 'out'
New-Item -ItemType Directory -Path $outputDirectory -Force | Out-Null

& javac -encoding UTF-8 -d $outputDirectory $sourceFiles
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}

& java -cp $outputDirectory main.Main
exit $LASTEXITCODE
