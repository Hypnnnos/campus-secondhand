# ============================================================
# 提交打包脚本
# 课程要求：只提交源码，不含依赖库、编译产物、图片，zip <= 50MB
# 用法：powershell -ExecutionPolicy Bypass -File .\package.ps1
# ============================================================
$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$out = Join-Path $root 'campus-secondhand-submit.zip'
$staging = Join-Path $env:TEMP ('campus-secondhand-' + [guid]::NewGuid().ToString('N'))

if (Test-Path $out) { Remove-Item $out -Force }
New-Item -ItemType Directory -Path $staging | Out-Null

function Copy-ItemSafe($source, $dest) {
    if (Test-Path $source) {
        $parent = Split-Path -Parent $dest
        if (!(Test-Path $parent)) { New-Item -ItemType Directory -Path $parent -Force | Out-Null }
        Copy-Item $source -Destination $dest -Recurse -Force
    } else {
        Write-Warning "跳过不存在的路径: $source"
    }
}

# 后端：只复制 pom.xml 和 src
Copy-ItemSafe (Join-Path $root 'backend\pom.xml') (Join-Path $staging 'backend\pom.xml')
Copy-ItemSafe (Join-Path $root 'backend\src') (Join-Path $staging 'backend\src')

# 前端：只复制源码与配置
foreach ($f in @('package.json', 'package-lock.json', 'vite.config.js', 'index.html')) {
    Copy-ItemSafe (Join-Path $root "frontend\$f") (Join-Path $staging "frontend\$f")
}
Copy-ItemSafe (Join-Path $root 'frontend\src') (Join-Path $staging 'frontend\src')

# 数据库脚本、文档、说明
Copy-ItemSafe (Join-Path $root 'sql') (Join-Path $staging 'sql')
Copy-ItemSafe (Join-Path $root 'docs') (Join-Path $staging 'docs')
Copy-ItemSafe (Join-Path $root 'README.md') (Join-Path $staging 'README.md')
Copy-ItemSafe (Join-Path $root '.gitignore') (Join-Path $staging '.gitignore')
Copy-ItemSafe (Join-Path $root 'package.ps1') (Join-Path $staging 'package.ps1')

Compress-Archive -Path (Join-Path $staging '*') -DestinationPath $out -CompressionLevel Optimal
Remove-Item $staging -Recurse -Force

$size = (Get-Item $out).Length / 1MB
Write-Host ''
Write-Host '打包完成：' -ForegroundColor Green
Write-Host "  文件：$out"
Write-Host "  大小：$([math]::Round($size, 2)) MB"
if ($size -gt 50) { Write-Warning '超过 50MB，请检查是否误打包了 node_modules / target / uploads' }
Write-Host '  内容：backend/src、pom.xml、frontend/src、package.json、sql、docs、README'
Write-Host '  不包含：node_modules、dist、target、uploads、图片、日志、IDE 配置'
