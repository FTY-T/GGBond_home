# ============================================================
# 游戏屋 · 接口验收脚本
# 用法：pwsh -File acceptance.ps1
# 前提：后端已启动在 8088，数据库已建好
# ============================================================
$ErrorActionPreference = 'Continue'
$BASE = 'http://localhost:8088'
$TMP = Join-Path $env:TEMP ('gh-accept-' + [guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $TMP -Force | Out-Null

$script:results = @()
$script:pass = 0
$script:fail = 0

function Req($method, $path, $body, $token) {
    $a = @('-s', '--noproxy', '*', '-X', $method, "$BASE$path")
    if ($token) { $a += @('-H', "token: $token") }
    if ($null -ne $body -and $body -ne '') {
        $f = Join-Path $TMP ([guid]::NewGuid().ToString('N') + '.json')
        [System.IO.File]::WriteAllText($f, $body, (New-Object System.Text.UTF8Encoding($false)))
        $a += @('-H', 'Content-Type: application/json', '--data-binary', "@$f")
    }
    $out = & curl.exe @a 2>$null
    try { return $out | ConvertFrom-Json } catch { return [pscustomobject]@{ code = -1; msg = 'no-json' } }
}

function Check($name, $cond, $detail) {
    if ($cond) {
        $script:pass++
        $script:results += [pscustomobject]@{ 项 = $name; 结果 = 'PASS'; 说明 = $detail }
    } else {
        $script:fail++
        $script:results += [pscustomobject]@{ 项 = $name; 结果 = 'FAIL'; 说明 = $detail }
    }
}

function Section($t) {
    Write-Host ""
    Write-Host "--- $t ---" -ForegroundColor Cyan
}

# ============================================================
Section 'A. 公开接口（游客可访问）'
# ============================================================
$r = Req 'GET' '/news/list?pageNum=1&pageSize=5' $null $null
Check 'A1 资讯列表' ($r.code -eq 200 -and $r.data.total -gt 0) "code=$($r.code) total=$($r.data.total)"

$newsId = $r.data.records[0].id
$r = Req 'GET' "/news/detail/$newsId" $null $null
Check 'A2 资讯详情' ($r.code -eq 200 -and $r.data.id -eq $newsId) "code=$($r.code)"

$r = Req 'GET' '/guide/list?pageNum=1&pageSize=5' $null $null
Check 'A3 攻略列表（游客）' ($r.code -eq 200) "code=$($r.code) total=$($r.data.total)"

$r = Req 'GET' '/badge/list' $null $null
Check 'A4 徽章规则（游客）' ($r.code -eq 200 -and $r.data.Count -ge 5) "code=$($r.code) 规则=$($r.data.Count)"

$r = Req 'GET' '/record/timeline' $null $null
Check 'A5 未登录访问打卡 -> 401' ($r.code -eq 401) "code=$($r.code)"

# ============================================================
Section 'B. 注册与登录'
# ============================================================
$u1 = 'acc' + (Get-Random -Maximum 99999)
$tok1 = $null

$r = Req 'POST' '/user/register' ('{"username":"' + $u1 + '","password":"123456","nickname":"验收用户A"}') $null
Check 'B1 注册新用户' ($r.code -eq 200) "code=$($r.code) msg=$($r.msg)"

$r = Req 'POST' '/user/register' ('{"username":"' + $u1 + '","password":"123456"}') $null
Check 'B2 重复注册 -> 400' ($r.code -eq 400) "code=$($r.code) msg=$($r.msg)"

$r = Req 'POST' '/user/register' '{"username":"ab","password":"1"}' $null
Check 'B3 注册参数校验 -> 400' ($r.code -eq 400) "code=$($r.code) msg=$($r.msg)"

$r = Req 'POST' '/user/login' ('{"username":"' + $u1 + '","password":"123456"}') $null
$tok1 = $r.data.token
$uid1 = $r.data.user.id
Check 'B4 登录成功发 token' ($r.code -eq 200 -and $tok1.Length -gt 20) "code=$($r.code) userId=$uid1"

$r = Req 'POST' '/user/login' ('{"username":"' + $u1 + '","password":"wrong"}') $null
Check 'B5 错误密码 -> 400' ($r.code -eq 400) "code=$($r.code) msg=$($r.msg)"

# ============================================================
Section 'C. 用户资料与乐观锁'
# ============================================================
$r = Req 'GET' '/user/me' $null $tok1
Check 'C1 获取当前用户' ($r.code -eq 200 -and $r.data.username -eq $u1) "code=$($r.code)"
$ver = $r.data.version

$r = Req 'PUT' '/user/profile' ('{"nickname":"改过的昵称","version":' + $ver + '}') $tok1
Check 'C2 修改昵称' ($r.code -eq 200 -and $r.data.nickname -eq '改过的昵称') "code=$($r.code) 新版本=$($r.data.version)"

$r = Req 'PUT' '/user/profile' ('{"nickname":"并发覆盖","version":' + $ver + '}') $tok1
Check 'C3 旧版本号再改 -> 409' ($r.code -eq 409) "code=$($r.code) msg=$($r.msg)"

$r = Req 'PUT' '/user/profile' '{"nickname":"x","version":0}' $null
Check 'C4 未登录改资料 -> 401' ($r.code -eq 401) "code=$($r.code)"

# ============================================================
Section 'D. 打卡'
# ============================================================
$r = Req 'POST' '/record' ('{"newsId":' + $newsId + ',"content":"第一次打这个 boss，被教育了三次","shot":""}') $tok1
Check 'D1 第一条打卡' ($r.code -eq 200) "code=$($r.code)"

Start-Sleep -Milliseconds 300
$r = Req 'POST' '/record' ('{"newsId":' + $newsId + ',"content":"摸清出招规律后一把过","shot":""}') $tok1
Check 'D2 第二条打卡' ($r.code -eq 200) "code=$($r.code)"

$r = Req 'GET' "/record/my/$newsId" $null $tok1
Check 'D3 打卡列表与连续统计' ($r.code -eq 200 -and $r.data.count -eq 2 -and $r.data.streak -ge 1) "count=$($r.data.count) streak=$($r.data.streak)"

$r = Req 'POST' '/record' '{"newsId":1,"content":""}' $tok1
Check 'D4 空内容打卡 -> 400' ($r.code -eq 400) "code=$($r.code) msg=$($r.msg)"

# ============================================================
Section 'E. 攻略草稿生成'
# ============================================================
$u2 = 'acc' + (Get-Random -Maximum 99999)
[void](Req 'POST' '/user/register' ('{"username":"' + $u2 + '","password":"123456"}') $null)
$tok2 = (Req 'POST' '/user/login' ('{"username":"' + $u2 + '","password":"123456"}') $null).data.token

$r = Req 'POST' "/guide/draft?newsId=$newsId" $null $tok2
Check 'E1 不足 2 条打卡 -> 400' ($r.code -eq 400) "code=$($r.code) msg=$($r.msg)"

$r = Req 'POST' "/guide/draft?newsId=$newsId" $null $tok1
$gid = $r.data.id
$hasTail = $r.data.body -like '*总结与心得*'
Check 'E2 生成草稿' ($r.code -eq 200 -and $r.data.auditStatus -eq 0) "guideId=$gid 状态=$($r.data.auditStatus)"
Check 'E3 草稿含模板结尾' $hasTail '应包含「总结与心得」'
Check 'E4 草稿标题自动生成' ($r.data.title -like '*游玩记录*') "标题=$($r.data.title)"

# ============================================================
Section 'F. 攻略审核流转'
# ============================================================
$adm = (Req 'POST' '/user/login' '{"username":"admin","password":"admin123"}' $null).data.token

$before = (Req 'GET' '/guide/list?pageNum=1&pageSize=50' $null $null).data.total
$r = Req 'POST' "/guide/$gid/submit" $null $tok1
Check 'F1 提交审核' ($r.code -eq 200) "code=$($r.code) msg=$($r.msg)"

$during = (Req 'GET' '/guide/list?pageNum=1&pageSize=50' $null $null).data.total
Check 'F2 待审时公开列表不可见' ($during -eq $before) "提交前=$before 提交后=$during"

$r = Req 'GET' '/admin/guide/list?pageNum=1&pageSize=50&status=1' $null $adm
$found = @($r.data.records | Where-Object { $_.id -eq $gid }).Count -eq 1
Check 'F3 管理员待审队列可见' ($r.code -eq 200 -and $found) "code=$($r.code) total=$($r.data.total)"

$rm = [System.Uri]::EscapeDataString('内容与游戏不符')
$r = Req 'POST' ("/admin/guide/$gid/reject?remark=" + $rm) $null $adm
Check 'F4 审核驳回' ($r.code -eq 200) "code=$($r.code) msg=$($r.msg)"

$r = Req 'GET' "/guide/detail/$gid" $null $tok1
Check 'F5 作者可见驳回理由' ($r.code -eq 200 -and $r.data.auditStatus -eq 3) "状态=$($r.data.auditStatus) 理由=$($r.data.auditRemark)"
$ver2 = $r.data.version

$r = Req 'POST' '/guide' ('{"id":' + $gid + ',"newsId":' + $newsId + ',"title":"修改后的标题","body":"补充内容","version":' + $ver2 + '}') $tok1
Check 'F6 驳回后可修改，状态回草稿' ($r.code -eq 200 -and $r.data.auditStatus -eq 0) "code=$($r.code) 状态=$($r.data.auditStatus)"

[void](Req 'POST' "/guide/$gid/submit" $null $tok1)
$r = Req 'POST' "/admin/guide/$gid/pass" $null $adm
Check 'F7 审核通过' ($r.code -eq 200) "code=$($r.code) msg=$($r.msg)"

$after = (Req 'GET' '/guide/list?pageNum=1&pageSize=50' $null $null).data.total
Check 'F8 通过后公开列表可见' ($after -eq $before + 1) "总数 $before -> $after"

$r = Req 'DELETE' "/guide/$gid" $null $tok1
Check 'F9 已发布攻略不可删除' ($r.code -ne 200) "code=$($r.code) msg=$($r.msg)"

# ============================================================
Section 'G. 评论双层审核'
# ============================================================
$r = Req 'POST' '/comment' ('{"targetType":2,"targetId":' + $gid + ',"content":"这个思路很清晰，感谢分享"}') $tok2
Check 'G1 正常评论直接通过' ($r.code -eq 200 -and $r.data.comment.auditStatus -eq 2) "risk=$($r.data.comment.riskLevel) audit=$($r.data.comment.auditStatus)"

$r = Req 'POST' '/comment' ('{"targetType":2,"targetId":' + $gid + ',"content":"这关卡真垃圾，坑人"}') $tok2
$grayId = $r.data.comment.id
Check 'G2 灰区评论进人工队列' ($r.code -eq 200 -and $r.data.comment.auditStatus -eq 1) "risk=$($r.data.comment.riskLevel) audit=$($r.data.comment.auditStatus)"

$r = Req 'POST' '/comment' ('{"targetType":2,"targetId":' + $gid + ',"content":"你这傻逼会不会玩，加微信代练"}') $tok2
Check 'G3 违规评论直接拦截 -> 400' ($r.code -eq 400) "code=$($r.code) msg=$($r.msg)"

$r = Req 'GET' ("/comment/list?targetType=2&targetId=$gid") $null $null
$hasGray = @($r.data | Where-Object { $_.id -eq $grayId }).Count -eq 1
Check 'G4 灰区评论不在公开列表' (-not $hasGray) "公开评论数=$($r.data.Count)"

$r = Req 'POST' "/admin/comment/$grayId/pass" $null $adm
Check 'G5 管理员放行灰区评论' ($r.code -eq 200) "code=$($r.code) msg=$($r.msg)"

$r = Req 'GET' ("/comment/list?targetType=2&targetId=$gid") $null $null
$nowHas = @($r.data | Where-Object { $_.id -eq $grayId }).Count -eq 1
Check 'G6 放行后出现在公开列表' $nowHas "公开评论数=$($r.data.Count)"

# ============================================================
Section 'H. 收藏'
# ============================================================
$r = Req 'POST' "/favorite/$gid" $null $tok2
Check 'H1 收藏' ($r.code -eq 200 -and $r.data.favorited) "favorited=$($r.data.favorited) count=$($r.data.count)"

$r = Req 'POST' "/favorite/$gid" $null $tok2
Check 'H2 再点取消收藏' ($r.code -eq 200 -and -not $r.data.favorited) "favorited=$($r.data.favorited)"

[void](Req 'POST' "/favorite/$gid" $null $tok2)
$r = Req 'GET' '/favorite/my' $null $tok2
$inList = @($r.data | Where-Object { $_.id -eq $gid }).Count -eq 1
Check 'H3 我的收藏包含该条' ($r.code -eq 200 -and $inList) "数量=$($r.data.Count)"

$r = Req 'GET' "/favorite/check/$gid" $null $tok2
Check 'H4 收藏状态查询' ($r.code -eq 200 -and $r.data -eq $true) "已收藏=$($r.data)"

# ============================================================
Section 'I. 徽章'
# ============================================================
$r = Req 'GET' '/badge/list' $null $tok1
$owned = @($r.data | Where-Object { $_.owned }).Count
Check 'I1 打卡后获得徽章' ($owned -ge 1) "已获得=$owned"

$r = Req 'POST' '/record' ('{"newsId":' + $newsId + ',"content":"第三次打卡"}') $tok1
$newCnt = @($r.data.newBadges).Count
Check 'I2 徽章不重复发放' ($newCnt -eq 0) "本次新徽章=$newCnt"

# ============================================================
Section 'J. 用户管理'
# ============================================================
$r = Req 'GET' '/admin/user/list?pageNum=1&pageSize=5' $null $adm
Check 'J1 用户列表' ($r.code -eq 200 -and $r.data.total -ge 3) "total=$($r.data.total)"
Check 'J2 列表不含密码字段' ($null -eq $r.data.records[0].password) '应为 null'

$r = Req 'GET' '/admin/user/list' $null $tok1
Check 'J3 普通用户访问 -> 403' ($r.code -eq 403) "code=$($r.code)"

$r = Req 'GET' '/admin/user/list' $null $null
Check 'J4 未登录访问后台 -> 401' ($r.code -eq 401) "code=$($r.code)"

$r = Req 'PUT' "/admin/user/$uid1/status?status=0" $null $adm
Check 'J5 禁用用户' ($r.code -eq 200) "code=$($r.code) msg=$($r.msg)"

$r = Req 'POST' '/user/login' ('{"username":"' + $u1 + '","password":"123456"}') $null
Check 'J6 被禁用后无法登录' ($r.code -eq 400) "code=$($r.code) msg=$($r.msg)"

[void](Req 'PUT' "/admin/user/$uid1/status?status=1" $null $adm)
$r = Req 'POST' '/user/login' ('{"username":"' + $u1 + '","password":"123456"}') $null
Check 'J7 启用后可登录' ($r.code -eq 200) "code=$($r.code)"
$tok1 = $r.data.token

$r = Req 'PUT' '/admin/user/1/status?status=0' $null $adm
Check 'J8 不能禁用自己' ($r.code -eq 400) "code=$($r.code) msg=$($r.msg)"

# ============================================================
Section 'K. 参数校验'
# ============================================================
$r = Req 'POST' '/guide' '{"newsId":1,"title":"","body":"x"}' $tok1
Check 'K1 攻略标题为空 -> 400' ($r.code -eq 400) "code=$($r.code)"

$r = Req 'POST' '/comment' ('{"targetType":2,"targetId":' + $gid + ',"content":""}') $tok1
Check 'K2 评论内容为空 -> 400' ($r.code -eq 400) "code=$($r.code)"

$r = Req 'POST' '/user/login' '{bad json}' $null
Check 'K3 畸形 JSON -> 400' ($r.code -eq 400) "code=$($r.code) msg=$($r.msg)"

# ============================================================
Section 'L. 图片上传'
# ============================================================
$txt = Join-Path $TMP 'evil.txt'
Set-Content -Path $txt -Value 'not an image' -Encoding ASCII
$out = & curl.exe -s --noproxy '*' -X POST "$BASE/upload/image" -H "token: $tok1" -F "file=@$txt" 2>$null
$r = $out | ConvertFrom-Json
Check 'L1 非图片被拒 -> 400' ($r.code -eq 400) "code=$($r.code) msg=$($r.msg)"

$png = Join-Path $TMP 'ok.png'
$b64 = 'iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg=='
[System.IO.File]::WriteAllBytes($png, [Convert]::FromBase64String($b64))
$out = & curl.exe -s --noproxy '*' -X POST "$BASE/upload/image" -H "token: $tok1" -F "file=@$png" 2>$null
$r = $out | ConvertFrom-Json
Check 'L2 正常图片上传' ($r.code -eq 200 -and $r.data.url) "url=$($r.data.url)"

# ============================================================
Remove-Item $TMP -Recurse -Force -ErrorAction SilentlyContinue

Write-Host ""
Write-Host "============================================" -ForegroundColor Yellow
Write-Host ("  验收结果：通过 {0} 项，失败 {1} 项" -f $script:pass, $script:fail) -ForegroundColor Yellow
Write-Host "============================================" -ForegroundColor Yellow

$script:results | Format-Table -AutoSize -Wrap
if ($script:fail -gt 0) {
    Write-Host ""
    Write-Host "失败明细：" -ForegroundColor Red
    $script:results | Where-Object { $_.结果 -eq 'FAIL' } | Format-Table -AutoSize -Wrap
} else {
    Write-Host "全部通过。" -ForegroundColor Green
}
