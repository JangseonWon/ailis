param(
    [string[]]$Services = @()
)

$JENKINS_URL = "http://172.19.208.111:8081"
$JENKINS_USER = "admin"
$JENKINS_TOKEN = "11c62942034555ca4a12170ccfd4e8f1c7"
$JOOQ_USER = "ailis_user"
$JOOQ_PASSWORD = "ailis!2025"
$BUILD_TIMEOUT_SECONDS = 600  # 빌드 타임아웃 10분

$DEFAULT_PARAMS = @{
    BRANCH_NAME = "develop"
    DEPLOY_REMOTE_NAME = "k8s-manager"
    DEPLOY_REMOTE_HOST = "172.19.207.198"
    DEPLOY_CREDENTIALS_ID = "k8s-manager-credential"
}

# dev-deploy 폴더 내 job 이름 (dev-{원본 job명})
$ALL_SERVICES = @(
    @{ Key = "fo-base-service";  Job = "dev-fo-base-service-deploy";  NeedsJooq = $true  }
    @{ Key = "fo-sales-service"; Job = "dev-fo-sales-service-deploy"; NeedsJooq = $true  }
    @{ Key = "fo-tst-service";   Job = "dev-fo-tst-service-deploy";   NeedsJooq = $true  }
    @{ Key = "fo-gateway";       Job = "dev-fo-gateway-deploy";       NeedsJooq = $false }
    @{ Key = "fo-ui";            Job = "dev-fo-ui-deploy";            NeedsJooq = $false }
)

# 인자가 있으면 필터링, 없으면 전체
if ($Services.Count -gt 0) {
    $TARGET_SERVICES = $ALL_SERVICES | Where-Object { $Services -contains $_.Key }
    $notFound = $Services | Where-Object { $ALL_SERVICES.Key -notcontains $_ }
    if ($notFound) {
        Write-Host "[경고] 알 수 없는 서비스: $($notFound -join ', ')" -ForegroundColor Yellow
        Write-Host "       사용 가능: $($ALL_SERVICES.Key -join ', ')" -ForegroundColor Yellow
    }
} else {
    $TARGET_SERVICES = $ALL_SERVICES
}

function Write-Step($msg) {
    Write-Host ""
    Write-Host ">>> $msg" -ForegroundColor Cyan
}

function Write-OK($msg) {
    Write-Host "    [OK] $msg" -ForegroundColor Green
}

function Write-NG($msg) {
    Write-Host "    [FAIL] $msg" -ForegroundColor Red
}

function Write-Info($msg) {
    Write-Host "    [..] $msg" -ForegroundColor Gray
}

function Get-AuthHeaders {
    $authBytes = [Text.Encoding]::ASCII.GetBytes("${JENKINS_USER}:${JENKINS_TOKEN}")
    $base64Auth = [Convert]::ToBase64String($authBytes)
    $headers = @{ Authorization = "Basic $base64Auth" }

    $crumbUrl = "${JENKINS_URL}/crumbIssuer/api/json"
    try {
        $crumb = Invoke-RestMethod -Uri $crumbUrl -Method Get -Headers $headers
        $headers[$crumb.crumbRequestField] = $crumb.crumb
    } catch { }

    return $headers
}

function Jenkins-TriggerAndWait($jobName, $needsJooq) {
    Write-Step "$jobName - Jenkins 빌드 트리거"
    $headers = Get-AuthHeaders

    $url = "${JENKINS_URL}/job/${jobName}/buildWithParameters"
    $body = $DEFAULT_PARAMS.Clone()
    if ($needsJooq) {
        $body["JOOQ_USER"] = $JOOQ_USER
        $body["JOOQ_PASSWORD"] = $JOOQ_PASSWORD
    }

    # 트리거 요청 (Location 헤더에서 큐 URL 추출)
    $queueUrl = $null
    try {
        $response = Invoke-WebRequest -Uri $url -Method Post -Headers $headers -Body $body -UseBasicParsing
        $queueUrl = $response.Headers["Location"]
    } catch {
        $code = $_.Exception.Response.StatusCode.value__
        if ($code -eq 201 -or $code -eq 302) {
            $queueUrl = $_.Exception.Response.Headers["Location"]
        }
        if (-not $queueUrl) {
            Write-NG "빌드 트리거 실패 (HTTP $code): $_"
            return $false
        }
    }

    if (-not $queueUrl) {
        Write-NG "큐 URL을 가져오지 못했습니다"
        return $false
    }

    $queueApiUrl = ($queueUrl -replace "/$", "") + "/api/json"
    Write-OK "빌드 트리거 완료 → 큐 대기 중..."

    # 큐에서 빌드 번호 확정 대기 (최대 2분)
    $buildUrl = $null
    $queueStart = Get-Date
    while (-not $buildUrl) {
        if ((New-TimeSpan -Start $queueStart -End (Get-Date)).TotalSeconds -gt 120) {
            Write-NG "큐 대기 타임아웃 (2min)"
            return $false
        }
        Start-Sleep -Seconds 5
        try {
            $queueInfo = Invoke-RestMethod -Uri $queueApiUrl -Method Get -Headers $headers
            if ($queueInfo.cancelled) {
                Write-NG "빌드가 큐에서 취소되었습니다"
                return $false
            }
            $buildUrl = $queueInfo.executable.url
        } catch { }

        if (-not $buildUrl) {
            $sec = [int](New-TimeSpan -Start $queueStart -End (Get-Date)).TotalSeconds
            Write-Info "큐 대기 중... (${sec}sec)"
        }
    }

    $buildApiUrl = ($buildUrl -replace "/$", "") + "/api/json"
    Write-OK "빌드 시작 → $buildUrl"

    # 빌드 완료 폴링 (타임아웃: $BUILD_TIMEOUT_SECONDS초)
    $buildStart = Get-Date
    $result = $null
    while (-not $result) {
        if ((New-TimeSpan -Start $buildStart -End (Get-Date)).TotalSeconds -gt $BUILD_TIMEOUT_SECONDS) {
            $min = $BUILD_TIMEOUT_SECONDS / 60
            Write-NG "빌드 타임아웃 (${min}min)"
            return $false
        }
        Start-Sleep -Seconds 10
        try {
            $buildInfo = Invoke-RestMethod -Uri $buildApiUrl -Method Get -Headers $headers
            $result = $buildInfo.result
            $elapsed = [int](New-TimeSpan -Start $buildStart -End (Get-Date)).TotalSeconds
            if (-not $result) {
                Write-Info "빌드 진행 중... (${elapsed}sec)"
            }
        } catch { }
    }

    if ($result -eq "SUCCESS") {
        Write-OK "빌드 성공!"
        return $true
    } else {
        Write-NG "빌드 결과: $result → $buildUrl"
        return $false
    }
}

# ── 메인 ──────────────────────────────────────────────
Write-Host ""
Write-Host "[ FO DEV 배포 시작 ]" -ForegroundColor Yellow
if ($TARGET_SERVICES.Count -eq 0) {
    Write-Host "배포할 서비스가 없습니다." -ForegroundColor Red
    exit 1
}
Write-Host "대상: $($TARGET_SERVICES.Key -join ', ')" -ForegroundColor Yellow

$failed = @()
foreach ($svc in $TARGET_SERVICES) {
    $buildOk = Jenkins-TriggerAndWait $svc.Job $svc.NeedsJooq
    if (-not $buildOk) { $failed += $svc.Job }
}

Write-Host ""
Write-Host "[ 결과 ]" -ForegroundColor Yellow
if ($failed.Count -eq 0) {
    Write-Host "전체 배포 완료!" -ForegroundColor Green
} else {
    Write-Host "실패한 서비스:" -ForegroundColor Red
    foreach ($f in $failed) { Write-Host "  - $f" -ForegroundColor Red }
}
