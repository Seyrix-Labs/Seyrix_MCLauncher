Add-Type -AssemblyName System.Drawing

$projectRoot = Split-Path -Parent $PSScriptRoot
$resourceDir = Join-Path $projectRoot 'src\main\resources'
$iconPng = Join-Path $resourceDir 'taskbar-icon.png'
$iconIco = Join-Path $resourceDir 'seyrix.ico'
New-Item -ItemType Directory -Force -Path $resourceDir | Out-Null

$size = 512
$bitmap = [System.Drawing.Bitmap]::new($size, $size, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
$graphics = [System.Drawing.Graphics]::FromImage($bitmap)
$graphics.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
$graphics.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality
$graphics.TextRenderingHint = [System.Drawing.Text.TextRenderingHint]::AntiAliasGridFit
$graphics.Clear([System.Drawing.Color]::Transparent)

# A single bold Seyrix initial stays legible in small taskbar and window-icon sizes.
$tile = [System.Drawing.Rectangle]::new(18, 18, 476, 476)
$corner = 112
$tilePath = [System.Drawing.Drawing2D.GraphicsPath]::new()
$tilePath.AddArc($tile.X, $tile.Y, $corner, $corner, 180, 90)
$tilePath.AddArc($tile.Right - $corner, $tile.Y, $corner, $corner, 270, 90)
$tilePath.AddArc($tile.Right - $corner, $tile.Bottom - $corner, $corner, $corner, 0, 90)
$tilePath.AddArc($tile.X, $tile.Bottom - $corner, $corner, $corner, 90, 90)
$tilePath.CloseFigure()

$tileBrush = [System.Drawing.Drawing2D.LinearGradientBrush]::new(
    $tile,
    [System.Drawing.Color]::FromArgb(255, 34, 24, 49),
    [System.Drawing.Color]::FromArgb(255, 15, 16, 24),
    55.0
)
$graphics.FillPath($tileBrush, $tilePath)
$borderPen = [System.Drawing.Pen]::new([System.Drawing.Color]::FromArgb(255, 133, 73, 214), 7)
$graphics.DrawPath($borderPen, $tilePath)

$font = [System.Drawing.Font]::new('Segoe UI', 330, [System.Drawing.FontStyle]::Bold, [System.Drawing.GraphicsUnit]::Pixel)
$format = [System.Drawing.StringFormat]::new()
$format.Alignment = [System.Drawing.StringAlignment]::Center
$format.LineAlignment = [System.Drawing.StringAlignment]::Center
$textRect = [System.Drawing.RectangleF]::new(38, 26, 436, 462)
$textBrush = [System.Drawing.Drawing2D.LinearGradientBrush]::new(
    $textRect,
    [System.Drawing.Color]::FromArgb(255, 233, 213, 255),
    [System.Drawing.Color]::FromArgb(255, 168, 85, 247),
    90.0
)
$graphics.DrawString('S', $font, $textBrush, $textRect, $format)

$bitmap.Save($iconPng, [System.Drawing.Imaging.ImageFormat]::Png)

# Build a multi-resolution ICO with a real image for each common Windows icon size.
$frames = @(16, 24, 32, 48, 64, 128, 256) | ForEach-Object {
    $edge = [int]$_
    $scaled = [System.Drawing.Bitmap]::new($edge, $edge, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
    $g = [System.Drawing.Graphics]::FromImage($scaled)
    $g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::HighQuality
    $g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $g.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality
    $g.DrawImage($bitmap, 0, 0, $edge, $edge)
    $g.Dispose()
    $memory = [System.IO.MemoryStream]::new()
    $scaled.Save($memory, [System.Drawing.Imaging.ImageFormat]::Png)
    $scaled.Dispose()
    [PSCustomObject]@{ Size = $edge; Bytes = $memory.ToArray() }
    $memory.Dispose()
}

$stream = [System.IO.File]::Create($iconIco)
$writer = [System.IO.BinaryWriter]::new($stream)
$writer.Write([UInt16]0)
$writer.Write([UInt16]1)
$writer.Write([UInt16]$frames.Count)
$offset = 6 + (16 * $frames.Count)
foreach ($frame in $frames) {
    $edgeByte = if ($frame.Size -eq 256) { [byte]0 } else { [byte]$frame.Size }
    $writer.Write($edgeByte)
    $writer.Write($edgeByte)
    $writer.Write([byte]0)
    $writer.Write([byte]0)
    $writer.Write([UInt16]1)
    $writer.Write([UInt16]32)
    $writer.Write([UInt32]$frame.Bytes.Length)
    $writer.Write([UInt32]$offset)
    $offset += $frame.Bytes.Length
}
foreach ($frame in $frames) { $writer.Write($frame.Bytes) }
$writer.Dispose()
$stream.Dispose()

$textBrush.Dispose()
$format.Dispose()
$font.Dispose()
$borderPen.Dispose()
$tileBrush.Dispose()
$tilePath.Dispose()
$graphics.Dispose()
$bitmap.Dispose()

Write-Output "Generated $iconPng and $iconIco"
