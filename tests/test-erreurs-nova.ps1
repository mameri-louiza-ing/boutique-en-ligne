# NOVA - Tests de refus via API Gateway (Windows PowerShell 5.1+)
# Aucun arret de service, aucune modification SQL, aucun effacement.
$ErrorActionPreference = 'Stop'
$base = 'http://localhost:8090'
$results = New-Object 'System.Collections.Generic.List[object]'

function Call-Api([string]$method, [string]$path, $body = $null) {
    try {
        $params = @{ Uri = "$base$path"; Method = $method; UseBasicParsing = $true; TimeoutSec = 20; ErrorAction = 'Stop' }
        if ($null -ne $body) {
            $params.ContentType = 'application/json; charset=utf-8'
            $params.Body = ConvertTo-Json -InputObject $body -Compress
        }
        $r = Invoke-WebRequest @params
        $data = $null
        if ($r.Content) {
            try { $data = ConvertFrom-Json -InputObject $r.Content -ErrorAction Stop } catch { }
        }
        return [pscustomobject]@{ Status = [int]$r.StatusCode; Data = $data }
    } catch {
        $status = 0
        if ($_.Exception.Response) { $status = [int]$_.Exception.Response.StatusCode }
        return [pscustomobject]@{ Status = $status; Data = $null }
    }
}
function Read-List([string]$path) {
    $r = Call-Api 'GET' $path
    if ($r.Status -ne 200) { Write-Host "GET $path : HTTP $($r.Status)" -ForegroundColor Yellow }
    return $r
}
function Add-Result($name, $expected, $actual, $state, $note = '') {
    $results.Add([pscustomobject]@{ Test=$name; Attendu=$expected; Obtenu=$actual; Resultat=$state; Detail=$note })
}
function Skip-Test($name, $expected, $note) {
    Add-Result $name $expected '-' 'NON TESTE' $note
}
function Run-Refusal($name, $path, $body, [int]$expected) {
    $r = Call-Api 'POST' $path $body
    $actual = if ($r.Status -eq 0) { 'Connexion KO' } else { [string]$r.Status }
    $state = if ($r.Status -eq $expected) { 'OK' } else { 'ECHEC' }
    $note = if ($r.Status -ge 200 -and $r.Status -lt 300) { 'Attention : requete acceptee, verifier les donnees.' } else { '' }
    Add-Result $name $expected $actual $state $note
}
function Missing-Id($items) {
    $id = [long]2147483647
    while ($id -in @($items | ForEach-Object { $_.id })) { $id-- }
    return $id
}

Write-Host "`n========== NOVA - VALIDATION DES ERREURS ==========" -ForegroundColor Cyan
Write-Host "Gateway : $base | $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')"
Write-Host 'Ne pas creer de commandes ou modifier les stocks pendant ce test.'

$cr = Read-List '/api/customers'
$pr = Read-List '/api/products'
$or = Read-List '/orders'
$rr = Read-List '/api/reviews'
$par = Read-List '/api/payments'
$dr = Read-List '/api/deliveries'
$prom = Read-List '/api/promotions'
$customers = @($cr.Data | Where-Object { $null -ne $_ -and $_.id -gt 0 })
$products = @($pr.Data | Where-Object { $null -ne $_ -and $_.id -gt 0 -and $null -ne $_.stock })
$orders = @($or.Data | Where-Object { $null -ne $_ -and $_.id -gt 0 })
$c = $customers | Select-Object -First 1
$p = $products | Where-Object { $_.stock -ge 1 -and $_.stock -lt 2147483647 } | Sort-Object @{Expression={if ($_.name -eq 'Webcam HD') {0} else {1}}},stock | Select-Object -First 1
if ($null -eq $p) { $p = $products | Where-Object { $_.stock -ge 0 -and $_.stock -lt 2147483647 } | Select-Object -First 1 }

if ($c -and $p -and $cr.Status -eq 200 -and $pr.Status -eq 200 -and $or.Status -eq 200) {
    $cid = [long]$c.id; $productId = [long]$p.id
    $stock = [long]$p.stock
    $orderIds = (@($orders | ForEach-Object { $_.id } | Sort-Object) -join ',')
    $qty = $stock + 1
    Write-Host "Stock test : produit #$productId, disponible $stock, demande $qty."
    Run-Refusal 'Stock insuffisant' '/orders' @{customerId=$cid;productId=$productId;quantity=$qty} 409
    $postProduct = Call-Api 'GET' "/api/products/$productId"
    $postOrders = Read-List '/orders'
    $afterIds = (@($postOrders.Data | Where-Object { $null -ne $_ } | ForEach-Object { $_.id } | Sort-Object) -join ',')
    if ($postProduct.Status -eq 200 -and $postOrders.Status -eq 200 -and $null -ne $postProduct.Data.stock) {
        $afterStock = [long]$postProduct.Data.stock
        $invariant = if ($afterStock -eq $stock -and $afterIds -eq $orderIds) {'OK'} else {'ECHEC'}
        Add-Result 'Stock et commandes inchanges' 'Inchanges' "$stock -> $afterStock" $invariant "Nombre commandes : $($orders.Count) -> $(@($postOrders.Data | Where-Object { $null -ne $_ }).Count)"
    } else { Skip-Test 'Stock et commandes inchanges' 'Inchanges' 'Verification GET indisponible' }
    Run-Refusal 'Produit inexistant' '/orders' @{customerId=$cid;productId=(Missing-Id $products);quantity=1} 404
    Run-Refusal 'Client inexistant' '/orders' @{customerId=(Missing-Id $customers);productId=$productId;quantity=1} 404
    Run-Refusal 'Quantite nulle' '/orders' @{customerId=$cid;productId=$productId;quantity=0} 400
} else {
    Skip-Test 'Stock insuffisant' 409 'Client, produit ou commandes non disponibles'
    Skip-Test 'Stock et commandes inchanges' 'Inchanges' 'Prerequis absents'
    Skip-Test 'Produit inexistant' 404 'Prerequis absents'
    Skip-Test 'Client inexistant' 404 'Prerequis absents'
    Skip-Test 'Quantite nulle' 400 'Prerequis absents'
}

$customerIds = @($customers | ForEach-Object { $_.id })
$productIds = @($products | ForEach-Object { $_.id })
$confirmedIds = @($orders | Where-Object { $_.status -eq 'CONFIRMED' } | ForEach-Object { $_.id })
$review = $rr.Data | Where-Object { $null -ne $_ -and $_.customerId -in $customerIds -and $_.productId -in $productIds } | Select-Object -First 1
if ($rr.Status -eq 200 -and $review) {
    Run-Refusal 'Avis en double' '/api/reviews' @{customerId=$review.customerId;productId=$review.productId;rating=5;comment='Test de doublon NOVA'} 409
} else { Skip-Test 'Avis en double' 409 'Aucun avis avec client et produit existants' }
$payment = $par.Data | Where-Object { $null -ne $_ -and $_.orderId -in $confirmedIds } | Select-Object -First 1
if ($par.Status -eq 200 -and $payment) {
    Run-Refusal 'Paiement en double' '/api/payments' @{orderId=$payment.orderId} 409
} else { Skip-Test 'Paiement en double' 409 'Aucun paiement sur commande confirmee' }
$delivery = $dr.Data | Where-Object { $null -ne $_ -and $_.orderId -in $confirmedIds } | Select-Object -First 1
if ($dr.Status -eq 200 -and $delivery) {
    Run-Refusal 'Livraison en double' '/api/deliveries' @{orderId=$delivery.orderId;address='Adresse de test NOVA'} 409
} else { Skip-Test 'Livraison en double' 409 'Aucune livraison sur commande confirmee' }
if ($prom.Status -eq 200 -and $p) {
    $codes = @($prom.Data | Where-Object { $null -ne $_ } | ForEach-Object { $_.code })
    do { $code = 'TEST-' + [guid]::NewGuid().ToString('N').Substring(0,12) } while ($code -in $codes)
    Run-Refusal 'Code promotionnel inconnu' '/api/promotions/quote' @{code=$code;productId=$p.id;quantity=1} 404
} else { Skip-Test 'Code promotionnel inconnu' 404 'Produit ou promotions indisponibles' }

Write-Host "`n===================== BILAN =====================" -ForegroundColor Cyan
foreach ($t in $results) {
    $color = switch ($t.Resultat) { 'OK' {'Green'} 'ECHEC' {'Red'} default {'Yellow'} }
    Write-Host ('{0,-30} attendu: {1,-10} obtenu: {2,-14} {3}' -f $t.Test,$t.Attendu,$t.Obtenu,$t.Resultat) -ForegroundColor $color
    if ($t.Detail) { Write-Host "  $($t.Detail)" }
}
$ok = @($results | Where-Object { $_.Resultat -eq 'OK' }).Count
$ko = @($results | Where-Object { $_.Resultat -eq 'ECHEC' }).Count
$skip = @($results | Where-Object { $_.Resultat -eq 'NON TESTE' }).Count
$summary = "TOTAL : $ok OK / $ko ECHEC / $skip NON TESTE (8 refus + 1 controle)"
Write-Host $summary -ForegroundColor Cyan
Write-Host 'Le test de service arrete (503) reste manuel.'
$report = Join-Path $PSScriptRoot 'NOVA_resultats_tests.txt'
@("NOVA - $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss') - $base", ($results | Format-Table -AutoSize | Out-String -Width 180), $summary, '503 non teste : arret de service non effectue.') | Set-Content -LiteralPath $report -Encoding UTF8
Write-Host "Bilan enregistre : $report"
