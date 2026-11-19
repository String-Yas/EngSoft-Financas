Write-Host "=== 1. TESTES UNITARIOS JUNIT 5 ==="
java -jar microservices\lib\junit-platform-console-standalone.jar execute --class-path "microservices\account-service\bin;microservices\budget-service\bin;microservices\subscription-service\bin" --scan-class-path

Write-Host "`n=== 2. TESTES DE API REST ==="

Write-Host "`n[API 1] GET /contas (Consulta com Sucesso)"
Invoke-RestMethod -Uri "http://localhost:8081/contas" | ConvertTo-Json

Write-Host "`n[API 2] POST /contas (Cadastro com Sucesso)"
$bodyConta = '{"id":"c-3","banco":"Banco Inter","agencia":"0001","numeroConta":"55555-5","saldo":1200.0}'
Invoke-RestMethod -Uri "http://localhost:8081/contas" -Method Post -Body $bodyConta -ContentType "application/json" | ConvertTo-Json

Write-Host "`n[API 3] POST /metas/LAZER/gastos (Alteracao de Saldo/Gasto na Meta)"
$bodyGasto = '{"valor":250.0}'
Invoke-RestMethod -Uri "http://localhost:8082/metas/LAZER/gastos" -Method Post -Body $bodyGasto -ContentType "application/json" | ConvertTo-Json

Write-Host "`n[API 4] GET /metas/alertas (Verificacao de Alertas de Teto de Gastos)"
Invoke-RestMethod -Uri "http://localhost:8082/metas/alertas" | ConvertTo-Json

Write-Host "`n[API 5] COMUNICACAO INTER-SERVICOS: POST /assinaturas/sub-2/processar-cobranca"
Invoke-RestMethod -Uri "http://localhost:8083/assinaturas/sub-2/processar-cobranca" -Method Post | ConvertTo-Json

Write-Host "`n[API 6] Verificacao do Extrato no Account Service apos a comunicacao inter-servicos"
Invoke-RestMethod -Uri "http://localhost:8081/contas/c-1/extrato" | ConvertTo-Json

Write-Host "`n[API 7] CASO DE ERRO 422: Saque com Saldo Insuficiente"
try {
    $bodySaque = '{"descricao":"Compra Excessiva","valor":99999.0,"tipo":"SAIDA"}'
    Invoke-RestMethod -Uri "http://localhost:8081/contas/c-1/lancamentos" -Method Post -Body $bodySaque -ContentType "application/json"
} catch {
    $resp = $_.Exception.Response
    Write-Host "Codigo retornado:" $resp.StatusCode.value__
    $stream = $resp.GetResponseStream()
    $reader = New-Object System.IO.StreamReader($stream)
    Write-Host "Corpo do Erro:" $reader.ReadToEnd()
}

Write-Host "`n[API 8] CASO DE ERRO 404: Consulta de Recurso Inexistente"
try {
    Invoke-RestMethod -Uri "http://localhost:8082/metas/CATEGORIA_INEXISTENTE"
} catch {
    $resp = $_.Exception.Response
    Write-Host "Codigo retornado:" $resp.StatusCode.value__
    $stream = $resp.GetResponseStream()
    $reader = New-Object System.IO.StreamReader($stream)
    Write-Host "Corpo do Erro:" $reader.ReadToEnd()
}
