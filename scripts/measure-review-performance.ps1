param(
    [string]$BaseUrl = 'http://127.0.0.1:8081',
    [ValidateRange(1, 100)][int]$Limit = 20,
    [ValidateRange(1, 100)][int]$Warmup = 5,
    [ValidateRange(1, 1000)][int]$Runs = 30,
    [ValidateSet('Query', 'Assembly')][string]$Comparison = 'Query'
)

$ErrorActionPreference = 'Stop'
$endpoint = $BaseUrl.TrimEnd('/') + '/api/v1/assignments/performance/reviews'
$culture = [Globalization.CultureInfo]::InvariantCulture
$caseQueries = if ($Comparison -eq 'Query') {
    [ordered]@{
        BASELINE = 'strategy=BASELINE&assembly=SEQUENTIAL'
        OPTIMIZED = 'strategy=OPTIMIZED&assembly=SEQUENTIAL'
    }
} else {
    [ordered]@{
        SEQUENTIAL = 'strategy=OPTIMIZED&assembly=SEQUENTIAL'
        PARALLEL = 'strategy=OPTIMIZED&assembly=PARALLEL'
    }
}
$caseNames = @($caseQueries.Keys)
$samples = @{}
foreach ($caseName in $caseNames) {
    $samples[$caseName] = [System.Collections.Generic.List[object]]::new()
}

function Invoke-ReviewMeasurement([string]$Case) {
    $uri = "${endpoint}?$($caseQueries[$Case])&limit=$Limit"
    $response = Invoke-WebRequest -Uri $uri -TimeoutSec 15
    $segments = @{}
    foreach ($entry in ($response.Headers['Server-Timing'] -join ',' -split ',')) {
        if ($entry -match '^\s*(query|assembly);dur=(\d+(?:\.\d+)?)\s*$') {
            $segments[$Matches[1]] = [double]::Parse($Matches[2], $culture)
        }
    }
    if ($segments.Count -ne 2 -or -not $response.Headers['X-Response-Time-Ms'] -or
            -not $response.Headers['X-Fetched-Rows']) {
        throw "시간 또는 조회 건수 헤더가 없습니다 ($Case)."
    }
    [pscustomobject]@{
        Body = $response.Content
        QueryMs = $segments['query']
        AssemblyMs = $segments['assembly']
        TotalMs = [double]::Parse(($response.Headers['X-Response-Time-Ms'] -join ''), $culture)
        FetchedRows = [int]($response.Headers['X-Fetched-Rows'] -join '')
    }
}

for ($pair = 0; $pair -lt ($Warmup + $Runs); $pair++) {
    # 번갈아 먼저 실행해 순서에 따른 캐시 영향을 줄인다.
    $order = if ($pair % 2 -eq 0) { $caseNames } else { $caseNames[1], $caseNames[0] }
    $results = @{}
    foreach ($caseName in $order) {
        $results[$caseName] = Invoke-ReviewMeasurement $caseName
    }
    if ($results[$caseNames[0]].Body -cne $results[$caseNames[1]].Body) {
        throw "응답 JSON이 다릅니다. 측정 중 데이터 변경 여부를 확인하세요 (요청 쌍 $($pair + 1))."
    }
    if ($pair -ge $Warmup) {
        foreach ($caseName in $order) {
            $samples[$caseName].Add($results[$caseName])
        }
    }
}

foreach ($caseName in $caseNames) {
    $rows = $samples[$caseName] | Measure-Object -Property FetchedRows -Average
    foreach ($metric in 'QueryMs', 'AssemblyMs', 'TotalMs') {
        $sorted = @($samples[$caseName].$metric | Sort-Object)
        $p95Index = [int][Math]::Ceiling($sorted.Count * 0.95) - 1
        [pscustomobject]@{
            Comparison = $Comparison
            Case = $caseName
            Segment = $metric
            Samples = $sorted.Count
            AverageMs = [Math]::Round(($sorted | Measure-Object -Average).Average, 3)
            P95Ms = $sorted[$p95Index]
            AverageFetchedRows = [Math]::Round($rows.Average, 1)
            SameJson = $true
        }
    }
}
