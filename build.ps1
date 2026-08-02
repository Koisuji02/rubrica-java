# Compila il progetto e crea Rubrica.jar (runnable jar)
# Uso:  .\build.ps1        dalla cartella del progetto

$ErrorActionPreference = "Stop"

# --- individua gli strumenti del JDK -----------------------------------------
# javac e jar NON sono sempre nel PATH: su Windows il PATH punta spesso solo alla shim di Oracle (javapath), che contiene java.exe e javac.exe ma non jar.exe
if ($env:JAVA_HOME -and (Test-Path "$env:JAVA_HOME\bin\javac.exe")) {
    $javac = "$env:JAVA_HOME\bin\javac.exe"
    $jar   = "$env:JAVA_HOME\bin\jar.exe"
} else {
    $javac = "javac"
    $jar   = "jar"
}

$outputDir = "build\classes"
$jarName   = "Rubrica.jar"
$mainClass = "it.turing.rubrica.Main"

# --- pulizia ---
if (Test-Path "build") { Remove-Item "build" -Recurse -Force }
New-Item -ItemType Directory -Force $outputDir | Out-Null

# --- compilazione ---
# --release 8      = bytecode eseguibile da qualunque JVM dalla 8 in su (in questo modo seguo la traccia e non uso il jdk 21 che ho anche sul mio pc)
# -encoding UTF-8  = commenti e stringhe accentate leggibili ovunque
# escludo le classi *SmokeTest: sono strumenti di sviluppo, non vanno nel jar
$sources = Get-ChildItem -Path "src" -Recurse -Filter *.java |
           Where-Object { $_.Name -notlike "*SmokeTest.java" } |
           ForEach-Object { $_.FullName }

Write-Host "Compilo $($sources.Count) file sorgente..."
& $javac -encoding UTF-8 --release 8 -Xlint:-options -d $outputDir $sources
if ($LASTEXITCODE -ne 0) { throw "Compilazione fallita" }

# --- creazione del jar -------------------------------------------------------
Write-Host "Creo $jarName..."
& $jar --create --file $jarName --main-class $mainClass -C $outputDir .
if ($LASTEXITCODE -ne 0) { throw "Creazione del jar fallita" }

Write-Host "Fatto: $jarName ($((Get-Item $jarName).Length) byte)"
Write-Host "Prova con:  java -jar $jarName"
