Add-Type -AssemblyName System.Drawing

$w = 512
$h = 512
$inner = 480
$bx = 16
$by = 16
$radius = 110
$d = $radius * 2

$bmp = [System.Drawing.Bitmap]::new($w, $h)
$g = [System.Drawing.Graphics]::FromImage($bmp)
$g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
$g.TextRenderingHint = [System.Drawing.Text.TextRenderingHint]::AntiAliasGridFit
$g.Clear([System.Drawing.Color]::Transparent)

$purple   = [System.Drawing.Color]::FromArgb(0xA8, 0x55, 0xF7)
$purpleD  = [System.Drawing.Color]::FromArgb(0x6D, 0x28, 0xD9)
$pink     = [System.Drawing.Color]::FromArgb(0xE8, 0x79, 0xF9)
$bg       = [System.Drawing.Color]::FromArgb(0x16, 0x18, 0x22)
$bgDark   = [System.Drawing.Color]::FromArgb(0x0E, 0x10, 0x16)

# Rounded badge
$rect = [System.Drawing.Rectangle]::new($bx, $by, $inner, $inner)
$path = [System.Drawing.Drawing2D.GraphicsPath]::new()
$path.AddArc($bx, $by, $d, $d, 180, 90)
$path.AddArc($bx + $inner - $d, $by, $d, $d, 270, 90)
$path.AddArc($bx + $inner - $d, $by + $inner - $d, $d, $d, 0, 90)
$path.AddArc($bx, $by + $inner - $d, $d, $d, 90, 90)
$path.CloseFigure()

$bgBrush = [System.Drawing.Drawing2D.LinearGradientBrush]::new($rect, $bg, $bgDark, 60.0)
$g.FillPath($bgBrush, $path)
$borderPen = [System.Drawing.Pen]::new($purple, 8)
$g.DrawPath($borderPen, $path)
$bgBrush.Dispose(); $borderPen.Dispose()

# Subtle inner glow line
$innerRect = [System.Drawing.Rectangle]::new($bx + 14, $by + 14, $inner - 28, $inner - 28)
$innerPath = [System.Drawing.Drawing2D.GraphicsPath]::new()
$ir = $radius - 14
$idr = $ir * 2
$innerPath.AddArc($innerRect.X, $innerRect.Y, $idr, $idr, 180, 90)
$innerPath.AddArc($innerRect.Right - $idr, $innerRect.Y, $idr, $idr, 270, 90)
$innerPath.AddArc($innerRect.Right - $idr, $innerRect.Bottom - $idr, $idr, $idr, 0, 90)
$innerPath.AddArc($innerRect.X, $innerRect.Bottom - $idr, $idr, $idr, 90, 90)
$innerPath.CloseFigure()
$innerPen = [System.Drawing.Pen]::new([System.Drawing.Color]::FromArgb(0x33, 0xA8, 0x55, 0xF7), 3)
$g.DrawPath($innerPen, $innerPath)
$innerPen.Dispose(); $innerPath.Dispose()

# "seyrix" — purple gradient, slight italic, dark drop shadow
$font = [System.Drawing.Font]::new("Segoe UI", 118, ([System.Drawing.FontStyle]::Bold -bor [System.Drawing.FontStyle]::Italic))
$fmt = [System.Drawing.StringFormat]::new()
$fmt.Alignment = [System.Drawing.StringAlignment]::Center
$fmt.LineAlignment = [System.Drawing.StringAlignment]::Center
$textRect = [System.Drawing.RectangleF]::new(0, $by + 120, $w, 220)

# Shadow
$shadowBrush = [System.Drawing.SolidBrush]::new([System.Drawing.Color]::FromArgb(0x99, 0x00, 0x00, 0x00))
$g.TranslateTransform(0, 6)
$g.DrawString("seyrix", $font, $shadowBrush, $textRect, $fmt)
$g.ResetTransform()
$shadowBrush.Dispose()

# Gradient text
$textBounds = $g.MeasureString("seyrix", $font)
$gradRect = [System.Drawing.Rectangle]::new([int]($w/2 - $textBounds.Width/2), [int]($by + 120), [int]$textBounds.Width, [int]$textBounds.Height)
$gradBrush = [System.Drawing.Drawing2D.LinearGradientBrush]::new($gradRect, $purple, $pink, 0.0)
$g.DrawString("seyrix", $font, $gradBrush, $textRect, $fmt)
$gradBrush.Dispose(); $font.Dispose(); $fmt.Dispose()

# Small sparkle pixels accent
$px = [System.Drawing.SolidBrush]::new($pink)
$g.FillRectangle($px, 108, 150, 10, 10)
$g.FillRectangle($px, 396, 330, 7, 7)
$g.FillRectangle($px, 420, 140, 6, 6)
$px.Dispose()

$g.Dispose()
$path.Dispose()

$outDir = "D:\minecraft-launcher\src\main\resources"
New-Item -ItemType Directory -Force -Path $outDir | Out-Null
$bmp.Save("$outDir\logo.png", [System.Drawing.Imaging.ImageFormat]::Png)

# Icon = full square logo
$icon = [System.Drawing.Icon]::FromHandle($bmp.GetHicon())
New-Item -ItemType Directory -Force -Path "D:\minecraft-launcher\build" | Out-Null
$fs = [System.IO.File]::Create("D:\minecraft-launcher\build\seyrix.ico")
$icon.Save($fs)
$fs.Close()
$icon.Dispose(); $bmp.Dispose()

Write-Output "done"
