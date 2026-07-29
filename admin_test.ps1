$handler = New-Object System.Net.Http.HttpClientHandler
$handler.UseCookies = $true
$handler.CookieContainer = New-Object System.Net.CookieContainer
$client = [System.Net.Http.HttpClient]::new($handler)

$loginBody = [System.Net.Http.FormUrlEncodedContent]::new(@{ username = 'admin'; password = 'admin123' })
$loginResponse = $client.PostAsync('http://localhost:8081/auth/login', $loginBody).Result
Write-Host "LOGIN:" $loginResponse.StatusCode.value__

Write-Host "COOKIES:"
$handler.CookieContainer.GetCookies([Uri] 'http://localhost:8081') | ForEach-Object { Write-Host "  $($_.Name)=$($_.Value); HttpOnly=$($_.HttpOnly); Path=$($_.Path); Secure=$($_.Secure)" }

$dashboardResponse = $client.GetAsync('http://localhost:8081/admin/dashboard').Result
Write-Host "DASHBOARD:" $dashboardResponse.StatusCode.value__
$content = $dashboardResponse.Content.ReadAsStringAsync().Result
Write-Host "LENGTH:" $content.Length
if ($content.Length -gt 0) { Write-Host "BODY-START:" $content.Substring(0, [Math]::Min(500, $content.Length)) }
