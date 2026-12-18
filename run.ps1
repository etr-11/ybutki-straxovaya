$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
$env:PYTHONPATH=".deps;python"
if (!(Test-Path .deps/regex)) {
    python -m pip install -r requirements.txt --target .deps
    if ($LASTEXITCODE) {throw "pip"}
}
python -m pytest -q python/tests
if ($LASTEXITCODE) {throw "Python"}
python sql/test_schema.py
if ($LASTEXITCODE) {throw "SQLite"}
$jdk=Get-ChildItem 'C:\Program Files\Java\jdk-*\bin' -ErrorAction SilentlyContinue | Sort-Object FullName -Descending | Select-Object -First 1
$compiler=if ($jdk) {"$jdk\javac.exe"} else {"javac"}
$runtime=if ($jdk) {"$jdk\java.exe"} else {"java"}
$files=Get-ChildItem java/src/claims/*.java,java/test/claims/*.java
& $compiler --release 21 -encoding UTF-8 -d out $files.FullName
if ($LASTEXITCODE) {throw "javac"}
& $runtime -ea -cp out claims.Tests
if ($LASTEXITCODE) {throw "Java"}
python python/claims_dates.py
