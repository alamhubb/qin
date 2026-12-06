$ErrorActionPreference = "Stop"

$packageDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$workspaceDir = (Resolve-Path (Join-Path $packageDir "..\..")).Path
$slimeDir = (Resolve-Path (Join-Path $workspaceDir "..\slime")).Path
$sourceDir = Join-Path $packageDir "src\java"
$buildDir = Join-Path $packageDir "build\classes"
$generatedFile = Join-Path $sourceDir "com\qin\parser\QinParserStaticEnhanced.java"
$classpathFile = Join-Path $packageDir ".qin\classpath.json"

if (-not (Test-Path -LiteralPath $classpathFile)) {
    throw "Missing Qin parser classpath: $classpathFile"
}

$dependencyClasspath = (Get-Content -Raw -Encoding UTF8 -LiteralPath $classpathFile | ConvertFrom-Json).classpath
$classpath = @($buildDir) + @($dependencyClasspath)
$classpathText = $classpath -join [IO.Path]::PathSeparator
$grammarSources = @(
    $sourceDir,
    (Join-Path $slimeDir "java-slime\slime-parser\src\main\java")
) -join [IO.Path]::PathSeparator

New-Item -ItemType Directory -Force -Path $buildDir | Out-Null

$sourceFiles = Get-ChildItem -LiteralPath $sourceDir -Recurse -Filter "*.java" -File |
    Where-Object { $_.FullName -ne $generatedFile } |
    Select-Object -ExpandProperty FullName
$argFile = Join-Path $packageDir "build\qin-parser-grammar-sources.txt"
[IO.File]::WriteAllLines($argFile, [string[]]$sourceFiles, [Text.UTF8Encoding]::new($false))

& javac --enable-preview --release 25 -encoding UTF-8 -cp $classpathText -d $buildDir "@$argFile"
if ($LASTEXITCODE -ne 0) {
    throw "Qin parser grammar compilation failed with exit code $LASTEXITCODE"
}

& java --enable-preview "-Dfile.encoding=UTF-8" -cp $classpathText `
    com.subhuti.codegen.SubhutiStaticEnhancedGenerator `
    com.qin.parser.QinParser `
    com.qin.parser.QinParserStaticEnhanced `
    $grammarSources `
    $buildDir `
    $generatedFile
if ($LASTEXITCODE -ne 0) {
    throw "Qin static parser generation failed with exit code $LASTEXITCODE"
}

& javac --enable-preview --release 25 -encoding UTF-8 -cp $classpathText -d $buildDir $generatedFile
if ($LASTEXITCODE -ne 0) {
    throw "Generated Qin parser compilation failed with exit code $LASTEXITCODE"
}

Write-Host "Generated static Qin parser: $generatedFile"
