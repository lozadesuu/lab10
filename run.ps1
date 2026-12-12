[CmdletBinding(DefaultParameterSetName = 'Interactive')]
param(
    [Parameter(Mandatory)]
    [string] $JdkHome,

    [Parameter(Mandatory, ParameterSetName = 'Demo')]
    [switch] $Demo,

    [Parameter(Mandatory, ParameterSetName = 'Verify')]
    [switch] $Verify
)

$ErrorActionPreference = 'Stop'
$jdk = (Resolve-Path -LiteralPath $JdkHome).ProviderPath
$java = Join-Path $jdk 'bin/java.exe'
$javac = Join-Path $jdk 'bin/javac.exe'
if (-not ((Test-Path -LiteralPath $java -PathType Leaf) -and (Test-Path -LiteralPath $javac -PathType Leaf))) {
    throw 'В папке -JdkHome должны быть bin/java.exe и bin/javac.exe из JDK 21.'
}

$javaVersion = & $java --version
if ($LASTEXITCODE -ne 0 -or $javaVersion[0] -notmatch '^(openjdk|java) 21(?:[.\s+-]|$)') {
    throw 'Для запуска требуется Java 21. Проверьте путь -JdkHome.'
}
$javacVersion = & $javac -version
if ($LASTEXITCODE -ne 0 -or $javacVersion -notmatch '^javac 21(?:[.\s+-]|$)') {
    throw 'Для сборки требуется javac версии 21. Проверьте путь -JdkHome.'
}

$sources = @(Get-ChildItem -LiteralPath (Join-Path $PSScriptRoot 'src/main/java') -Recurse -Filter '*.java' -File)
if ($Verify) {
    $sources += @(Get-ChildItem -LiteralPath (Join-Path $PSScriptRoot 'src/test/java') -Recurse -Filter '*.java' -File)
}

$tempRoot = (Resolve-Path -LiteralPath ([IO.Path]::GetTempPath())).ProviderPath
$classDirectory = Join-Path $tempRoot ('university-is-lab10-' + [guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $classDirectory | Out-Null
$inputEncoding = $null
$outputEncoding = $null
try {
    Write-Output "Компилятор: $javacVersion"
    & $javac --release 21 -encoding UTF-8 -d $classDirectory @($sources.FullName)
    if ($LASTEXITCODE -ne 0) {
        throw "Компиляция завершилась с кодом $LASTEXITCODE."
    }
    Write-Output 'Компиляция для Java 21 завершилась успешно.'

    $utf8 = [Text.UTF8Encoding]::new($false)
    if (-not [Console]::IsInputRedirected) {
        $inputEncoding = [Console]::InputEncoding
        [Console]::InputEncoding = $utf8
    }
    if (-not [Console]::IsOutputRedirected) {
        $outputEncoding = [Console]::OutputEncoding
        [Console]::OutputEncoding = $utf8
    }

    $application = @(switch ($PSCmdlet.ParameterSetName) {
        'Verify' { 'university.LabChecks' }
        'Demo' { 'university.ConsoleApp'; '--demo' }
        default { 'university.ConsoleApp' }
    })
    & $java '-Dstdout.encoding=UTF-8' '-Dstderr.encoding=UTF-8' -cp $classDirectory @application
    if ($LASTEXITCODE -ne 0) {
        throw "JVM завершилась с кодом $LASTEXITCODE."
    }
} finally {
    if ($inputEncoding) { [Console]::InputEncoding = $inputEncoding }
    if ($outputEncoding) { [Console]::OutputEncoding = $outputEncoding }
    $resolvedDirectory = (Resolve-Path -LiteralPath $classDirectory).ProviderPath
    if ((Split-Path -LiteralPath $resolvedDirectory) -eq $tempRoot -and
            (Split-Path -Leaf $resolvedDirectory) -match '^university-is-lab10-[a-f0-9]{32}$') {
        Remove-Item -LiteralPath $resolvedDirectory -Recurse -Force
    }
}
