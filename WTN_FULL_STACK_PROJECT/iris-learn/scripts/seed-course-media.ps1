# Uploads all 10 narrated MP4 video classes, 10 module PDF study notes,
# Assignment PDF, and sample Java code file into Course 1 via API Gateway.
$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
$base = "http://127.0.0.1:8080/api"

$auth = Invoke-RestMethod "$base/auth/login" -Method POST -ContentType "application/json" `
    -Body '{"email":"instructor@irislearn.local","password":"Instructor@123!"}' -TimeoutSec 10
$token = $auth.accessToken

$existing = Invoke-RestMethod "$base/content/course/1" -Headers @{ Authorization = "Bearer $token" } -TimeoutSec 10
$existingNames = @($existing | ForEach-Object { $_.originalFilename })

function Upload-Item($path, $title, $contentType, $orderIndex, $mimeType) {
    $fileName = [System.IO.Path]::GetFileName($path)
    if ($existingNames -contains $fileName) {
        Write-Host "[SKIP] Already uploaded: $fileName" -ForegroundColor DarkGray
        return
    }
    $out = curl.exe -s -o /dev/null -w "%{http_code}" -X POST "$base/content/upload" `
        -H "Authorization: Bearer $token" `
        -F "courseId=1" `
        -F "title=$title" `
        -F "contentType=$contentType" `
        -F "orderIndex=$orderIndex" `
        -F "file=@$path;type=$mimeType"
    if ($out -eq "201" -or $out -eq "200") {
        Write-Host "[OK $out] $contentType -> $fileName" -ForegroundColor Green
    } else {
        Write-Host "[FAIL $out] $contentType -> $fileName" -ForegroundColor Red
    }
}

$videos = @(
    @{ f = "mod01-introduction-to-java.mp4";       t = "Module 01 Video: Introduction to Java";          o = 1 },
    @{ f = "mod02-variables-and-data-types.mp4";   t = "Module 02 Video: Variables & Data Types";        o = 2 },
    @{ f = "mod03-conditional-statements.mp4";     t = "Module 03 Video: Conditional Statements";        o = 3 },
    @{ f = "mod04-loops-and-iteration.mp4";        t = "Module 04 Video: Loops and Iteration";           o = 4 },
    @{ f = "mod05-object-oriented-programming.mp4";t = "Module 05 Video: Object-Oriented Programming";   o = 5 },
    @{ f = "mod06-classes-and-objects.mp4";        t = "Module 06 Video: Classes and Objects";           o = 6 },
    @{ f = "mod07-inheritance.mp4";                t = "Module 07 Video: Inheritance in Java";           o = 7 },
    @{ f = "mod08-polymorphism.mp4";               t = "Module 08 Video: Polymorphism & Interfaces";     o = 8 },
    @{ f = "mod09-exception-handling.mp4";         t = "Module 09 Video: Exception Handling";            o = 9 },
    @{ f = "mod10-java-collections.mp4";           t = "Module 10 Video: Java Collections Framework";    o = 10 }
)

foreach ($v in $videos) {
    $p = Join-Path $root "sample-course\java-programming\videos\$($v.f)"
    Upload-Item $p $v.t "VIDEO" $v.o "video/mp4"
}

$pdfs = @(
    @{ f = "01-Introduction-to-Java.pdf";          t = "Module 01 Study Notes (PDF)"; o = 11 },
    @{ f = "02-Java-Variables-and-Data-Types.pdf"; t = "Module 02 Study Notes (PDF)"; o = 12 },
    @{ f = "03-Conditional-Statements.pdf";        t = "Module 03 Study Notes (PDF)"; o = 13 },
    @{ f = "04-Loops.pdf";                         t = "Module 04 Study Notes (PDF)"; o = 14 },
    @{ f = "05-Object-Oriented-Programming.pdf";   t = "Module 05 Study Notes (PDF)"; o = 15 },
    @{ f = "06-Classes-and-Objects.pdf";           t = "Module 06 Study Notes (PDF)"; o = 16 },
    @{ f = "07-Inheritance.pdf";                   t = "Module 07 Study Notes (PDF)"; o = 17 },
    @{ f = "08-Polymorphism.pdf";                  t = "Module 08 Study Notes (PDF)"; o = 18 },
    @{ f = "09-Exception-Handling.pdf";            t = "Module 09 Study Notes (PDF)"; o = 19 },
    @{ f = "10-Java-Collections.pdf";              t = "Module 10 Study Notes (PDF)"; o = 20 }
)

foreach ($d in $pdfs) {
    $p = Join-Path $root "sample-course\java-programming\documents\$($d.f)"
    Upload-Item $p $d.t "PDF" $d.o "application/pdf"
}

Upload-Item (Join-Path $root "sample-course\java-programming\assignments\Assignment-01-OOP-Student-Management-CLI.pdf") `
    "Assignment 01 Brief: OOP Student Management CLI (PDF)" "PDF" 21 "application/pdf"

Upload-Item (Join-Path $root "sample-course\java-programming\documents\StudentManagementDemo.java") `
    "Sample Java 21 Code: StudentManagementDemo.java" "DOCUMENT" 22 "text/plain"

$final = Invoke-RestMethod "$base/content/course/1" -Headers @{ Authorization = "Bearer $token" } -TimeoutSec 10
Write-Host "`nTotal materials live in Course 1: $($final.Count)" -ForegroundColor Cyan
