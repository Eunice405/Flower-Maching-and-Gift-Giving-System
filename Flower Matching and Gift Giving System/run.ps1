$Out = "out"
New-Item -ItemType Directory -Force -Path $Out | Out-Null
$sources = Get-ChildItem -Recurse -Path "src/main/java" -Filter *.java | ForEach-Object { $_.FullName }
& javac -d $Out $sources
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
& java -cp $Out com.flowergift.App
