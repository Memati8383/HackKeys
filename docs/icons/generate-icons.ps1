# Regenerates the HackKeys icon set: the SVGs in this folder and the matching
# Android vector drawables in app/src/main/res/drawable.
# Run from anywhere:  powershell -ExecutionPolicy Bypass -File docs/icons/generate-icons.ps1
$ErrorActionPreference = 'Stop'
$root = Split-Path (Split-Path $PSScriptRoot -Parent) -Parent
$svgDir = $PSScriptRoot
$xmlDir = Join-Path $root 'app\src\main\res\drawable'
New-Item -ItemType Directory -Force -Path $svgDir | Out-Null

# Icon DSL: S = stroked path, F = filled path, C = filled circle
$icons = @(
  @{ n='keyboard'; w=2.0; p=@(
      @{t='S'; d='M6,5.5 H18 A3.5,3.5 0 0 1 21.5,9 V15 A3.5,3.5 0 0 1 18,18.5 H6 A3.5,3.5 0 0 1 2.5,15 V9 A3.5,3.5 0 0 1 6,5.5 Z'},
      @{t='C'; cx=7.1;  cy=9.3;  r=0.95},
      @{t='C'; cx=10.3; cy=9.3;  r=0.95},
      @{t='C'; cx=13.5; cy=9.3;  r=0.95},
      @{t='C'; cx=16.7; cy=9.3;  r=0.95},
      @{t='C'; cx=7.1;  cy=12.4; r=0.95},
      @{t='C'; cx=10.3; cy=12.4; r=0.95},
      @{t='C'; cx=13.5; cy=12.4; r=0.95},
      @{t='S'; d='M8.7,15.5 H15.3'}) }
  @{ n='look'; w=2.0; p=@(
      @{t='S'; d='M2.6,12 C4.9,7.3 8.3,4.9 12,4.9 C15.7,4.9 19.1,7.3 21.4,12 C19.1,16.7 15.7,19.1 12,19.1 C8.3,19.1 4.9,16.7 2.6,12 Z'},
      @{t='S'; d='M15.1,12 A3.1,3.1 0 1 1 8.9,12 A3.1,3.1 0 1 1 15.1,12 Z'}) }
  @{ n='sliders'; w=2.0; p=@(
      @{t='S'; d='M3,7 H21'},
      @{t='S'; d='M3,12 H21'},
      @{t='S'; d='M3,17 H21'},
      @{t='C'; cx=15.6; cy=7;  r=2.1},
      @{t='C'; cx=8.4;  cy=12; r=2.1},
      @{t='C'; cx=13.4; cy=17; r=2.1}) }
  @{ n='clipboard'; w=2.0; p=@(
      @{t='S'; d='M6.6,4.6 H17.4 A2.4,2.4 0 0 1 19.8,7 V19.1 A2.4,2.4 0 0 1 17.4,21.5 H6.6 A2.4,2.4 0 0 1 4.2,19.1 V7 A2.4,2.4 0 0 1 6.6,4.6 Z'},
      @{t='S'; d='M8.6,4.6 V3.3 A1.1,1.1 0 0 1 9.7,2.2 H14.3 A1.1,1.1 0 0 1 15.4,3.3 V4.6'},
      @{t='S'; d='M8.4,10 H15.6'},
      @{t='S'; d='M8.4,13.4 H15.6'},
      @{t='S'; d='M8.4,16.8 H12.9'}) }
  @{ n='code'; w=2.0; p=@(
      @{t='S'; d='M9.2,7.2 L4.4,12 L9.2,16.8'},
      @{t='S'; d='M14.8,7.2 L19.6,12 L14.8,16.8'},
      @{t='S'; d='M13.7,5.6 L10.3,18.4'}) }
  @{ n='archive'; w=2.0; p=@(
      @{t='S'; d='M4.2,3.9 H19.8 A1.3,1.3 0 0 1 21.1,5.2 V7.6 A1.3,1.3 0 0 1 19.8,8.9 H4.2 A1.3,1.3 0 0 1 2.9,7.6 V5.2 A1.3,1.3 0 0 1 4.2,3.9 Z'},
      @{t='S'; d='M4.6,8.9 V18.9 A2.3,2.3 0 0 0 6.9,21.2 H17.1 A2.3,2.3 0 0 0 19.4,18.9 V8.9'},
      @{t='S'; d='M9.4,13 H14.6'}) }
  @{ n='shield'; w=2.0; p=@(
      @{t='S'; d='M12,2.7 L20,5.8 V11 C20,16 16.5,19.3 12,21.3 C7.5,19.3 4,16 4,11 V5.8 Z'},
      @{t='S'; d='M8.3,11.9 L10.9,14.5 L15.8,9.3'}) }
  @{ n='trash'; w=2.0; p=@(
      @{t='S'; d='M3.6,6.4 H20.4'},
      @{t='S'; d='M9.3,6.4 V4.7 A1.2,1.2 0 0 1 10.5,3.5 H13.5 A1.2,1.2 0 0 1 14.7,4.7 V6.4'},
      @{t='S'; d='M6.4,6.4 L7.3,19.5 A1.7,1.7 0 0 0 9,21.1 H15 A1.7,1.7 0 0 0 16.7,19.5 L17.6,6.4'},
      @{t='S'; d='M10.2,10.1 V17.4'},
      @{t='S'; d='M13.8,10.1 V17.4'}) }
  @{ n='info'; w=2.0; p=@(
      @{t='S'; d='M20.6,12 A8.6,8.6 0 1 1 3.4,12 A8.6,8.6 0 1 1 20.6,12 Z'},
      @{t='C'; cx=12; cy=8; r=1.05},
      @{t='S'; d='M12,11.2 V16.6'}) }
  @{ n='check'; w=2.2; p=@(
      @{t='S'; d='M4.6,12.6 L9.7,17.7 L19.4,6.9'}) }
  @{ n='plus'; w=2.0; p=@(
      @{t='S'; d='M12,4.8 V19.2'},
      @{t='S'; d='M4.8,12 H19.2'}) }
  @{ n='minus'; w=2.0; p=@(
      @{t='S'; d='M4.8,12 H19.2'}) }
  @{ n='mic'; w=2.0; p=@(
      @{t='S'; d='M9,5.1 A3,3 0 0 1 15,5.1 V10.9 A3,3 0 0 1 9,10.9 Z'},
      @{t='S'; d='M5.6,11.3 V11.6 C5.6,15.1 8.4,17.9 12,17.9 C15.6,17.9 18.4,15.1 18.4,11.6 V11.3'},
      @{t='S'; d='M12,17.9 V20.9'},
      @{t='S'; d='M8.7,20.9 H15.3'}) }
  @{ n='chevron'; w=2.2; p=@(
      @{t='S'; d='M9.4,6.2 L15.4,12 L9.4,17.8'}) }
  @{ n='close'; w=2.0; p=@(
      @{t='S'; d='M6.4,6.4 L17.6,17.6'},
      @{t='S'; d='M17.6,6.4 L6.4,17.6'}) }
  @{ n='arrow'; w=2.0; p=@(
      @{t='S'; d='M4.5,12 H19.3'},
      @{t='S'; d='M13.7,6.5 L19.3,12 L13.7,17.5'}) }
  @{ n='download'; w=2.0; p=@(
      @{t='S'; d='M12,3.6 V15.1'},
      @{t='S'; d='M7.2,10.3 L12,15.1 L16.8,10.3'},
      @{t='S'; d='M4.6,15.8 V18.8 A1.8,1.8 0 0 0 6.4,20.6 H17.6 A1.8,1.8 0 0 0 19.4,18.8 V15.8'}) }
  @{ n='upload'; w=2.0; p=@(
      @{t='S'; d='M12,15.4 V3.9'},
      @{t='S'; d='M7.2,8.7 L12,3.9 L16.8,8.7'},
      @{t='S'; d='M4.6,15.8 V18.8 A1.8,1.8 0 0 0 6.4,20.6 H17.6 A1.8,1.8 0 0 0 19.4,18.8 V15.8'}) }
  @{ n='lock'; w=2.0; p=@(
      @{t='S'; d='M6.2,10 H17.8 A2.6,2.6 0 0 1 20.4,12.6 V18.4 A2.6,2.6 0 0 1 17.8,21 H6.2 A2.6,2.6 0 0 1 3.6,18.4 V12.6 A2.6,2.6 0 0 1 6.2,10 Z'},
      @{t='S'; d='M7.7,10 V7.5 A4.3,4.3 0 0 1 16.3,7.5 V10'},
      @{t='C'; cx=12; cy=15.3; r=1.15}) }
  @{ n='globe'; w=2.0; p=@(
      @{t='S'; d='M20.6,12 A8.6,8.6 0 1 1 3.4,12 A8.6,8.6 0 1 1 20.6,12 Z'},
      @{t='S'; d='M12,3.4 A4.1,8.6 0 0 0 12,20.6 A4.1,8.6 0 0 1 12,3.4 Z'},
      @{t='S'; d='M3.9,9.4 H20.1'},
      @{t='S'; d='M3.9,14.6 H20.1'}) }
  @{ n='terminal'; w=2.0; p=@(
      @{t='S'; d='M6,4.8 H18 A3.2,3.2 0 0 1 21.2,8 V16 A3.2,3.2 0 0 1 18,19.2 H6 A3.2,3.2 0 0 1 2.8,16 V8 A3.2,3.2 0 0 1 6,4.8 Z'},
      @{t='S'; d='M6.7,9.2 L9.7,12 L6.7,14.8'},
      @{t='S'; d='M12.7,14.8 H17'}) }
  @{ n='file'; w=2.0; p=@(
      @{t='S'; d='M6.3,2.9 H13.8 L19.1,8.2 V20.3 A1.3,1.3 0 0 1 17.8,21.6 H6.3 A1.3,1.3 0 0 1 5,20.3 V4.2 A1.3,1.3 0 0 1 6.3,2.9 Z'},
      @{t='S'; d='M13.8,2.9 V8.2 H19.1'}) }
  @{ n='spark'; w=2.0; p=@(
      @{t='F'; d='M12,2.5 C12.6,8.7 15.3,11.4 21.5,12 C15.3,12.6 12.6,15.3 12,21.5 C11.4,15.3 8.7,12.6 2.5,12 C8.7,11.4 11.4,8.7 12,2.5 Z'}) }
  @{ n='logo'; w=2.2; p=@(
      @{t='S'; d='M6.4,7.4 L12.4,12.4 L6.4,17.4'},
      @{t='S'; d='M14.4,17.4 H18.6'}) }
)

foreach ($icon in $icons) {
  $w = $icon.w
  $svg = New-Object System.Text.StringBuilder
  [void]$svg.AppendLine('<svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none">')
  foreach ($part in $icon.p) {
    if ($part.t -eq 'C') {
      [void]$svg.AppendLine("  <circle cx=""$($part.cx)"" cy=""$($part.cy)"" r=""$($part.r)"" fill=""currentColor""/>")
    } elseif ($part.t -eq 'F') {
      [void]$svg.AppendLine("  <path d=""$($part.d)"" fill=""currentColor""/>")
    } else {
      [void]$svg.AppendLine("  <path d=""$($part.d)"" stroke=""currentColor"" stroke-width=""$w"" stroke-linecap=""round"" stroke-linejoin=""round""/>")
    }
  }
  [void]$svg.AppendLine('</svg>')
  $svgPath = Join-Path $svgDir ("$($icon.n).svg")
  [System.IO.File]::WriteAllText($svgPath, $svg.ToString(), (New-Object System.Text.UTF8Encoding($false)))

  $xml = New-Object System.Text.StringBuilder
  [void]$xml.AppendLine('<?xml version="1.0" encoding="utf-8"?>')
  [void]$xml.AppendLine("<!-- HackKeys custom icon: $($icon.n). 24-unit grid, tinted at runtime. -->")
  [void]$xml.AppendLine('<vector xmlns:android="http://schemas.android.com/apk/res/android"')
  [void]$xml.AppendLine('    android:width="24dp"')
  [void]$xml.AppendLine('    android:height="24dp"')
  [void]$xml.AppendLine('    android:viewportWidth="24"')
  [void]$xml.AppendLine('    android:viewportHeight="24">')
  foreach ($part in $icon.p) {
    if ($part.t -eq 'C') {
      $d = "M$($part.cx - $part.r),$($part.cy) a$($part.r),$($part.r) 0 1 0 $($part.r * 2),0 a$($part.r),$($part.r) 0 1 0 -$($part.r * 2),0 Z"
      [void]$xml.AppendLine('    <path')
      [void]$xml.AppendLine("        android:fillColor=""#FF000000""")
      [void]$xml.AppendLine("        android:pathData=""$d"" />")
    } elseif ($part.t -eq 'F') {
      [void]$xml.AppendLine('    <path')
      [void]$xml.AppendLine("        android:fillColor=""#FF000000""")
      [void]$xml.AppendLine("        android:pathData=""$($part.d)"" />")
    } else {
      [void]$xml.AppendLine('    <path')
      [void]$xml.AppendLine("        android:fillColor=""#00000000""")
      [void]$xml.AppendLine("        android:strokeColor=""#FF000000""")
      [void]$xml.AppendLine("        android:strokeWidth=""$w""")
      [void]$xml.AppendLine('        android:strokeLineCap="round"')
      [void]$xml.AppendLine('        android:strokeLineJoin="round"')
      [void]$xml.AppendLine("        android:pathData=""$($part.d)"" />")
    }
  }
  [void]$xml.AppendLine('</vector>')
  $xmlPath = Join-Path $xmlDir ("ic_hk_$($icon.n).xml")
  [System.IO.File]::WriteAllText($xmlPath, $xml.ToString(), (New-Object System.Text.UTF8Encoding($false)))
}

"Generated $($icons.Count) SVG + $($icons.Count) vector drawables."
