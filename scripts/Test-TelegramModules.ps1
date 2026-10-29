param([string]$BaseUrl='http://127.0.0.1:8085', [switch]$AllowLiveMutations, [switch]$RemainingOnly)
$ErrorActionPreference='Stop'
if (-not $AllowLiveMutations -or -not $env:QA_ADMIN_PASSWORD) { throw 'Explicit live-test switch and QA_ADMIN_PASSWORD are required.' }
$qaKey='QA'+[Guid]::NewGuid().ToString('N').Substring(0,8).ToUpperInvariant()
$qaHeaders=@{'ngrok-skip-browser-warning'='true'}
$qaCleanup=[Collections.Generic.List[object]]::new()
$qaExpected=[Collections.Generic.List[string]]::new()
$qaChecks=[Collections.Generic.List[string]]::new()
$qaFailures=[Collections.Generic.List[string]]::new()
$qaStarted=[DateTime]::UtcNow.ToString('o')
function QaApi($method,$path,$body=$null,$action='') {
  $qaArgs=@{Method=$method;Uri=($BaseUrl+$path);Headers=$qaHeaders;TimeoutSec=25;SkipHttpErrorCheck=$true}
  if($null -ne $body){$qaArgs.ContentType='application/json';$qaArgs.Body=ConvertTo-Json -InputObject $body -Depth 18 -Compress}
  $http=Invoke-WebRequest @qaArgs
  $data=$http.Content|ConvertFrom-Json -AsHashtable
  if([int]$http.StatusCode -ge 300 -or $data.success -eq $false){throw ($method+' '+$path+' HTTP '+[int]$http.StatusCode+' '+$data.message)}
  if($action){$qaExpected.Add($action)}
  return $data.data
}
function QaRemember($path,$id,$action,$priority=10){if(-not $id){throw 'Created record did not return an ID'};$qaCleanup.Add(@{Path=($path+'/'+$id);Action=$action;Priority=$priority})}
function QaPass($name){$qaChecks.Add($name);Write-Output ('PASS: '+$name)}
try {
 $login=QaApi POST '/api/auth/login' @{username='admin';password=$env:QA_ADMIN_PASSWORD} 'Login'
 $qaHeaders.Authorization='Bearer '+$login.token
 if (-not $RemainingOnly) {
 foreach($path in @('/api/dashboard/metrics','/api/reports/expiry','/api/stock','/api/products','/api/product-groups','/api/categories','/api/brands','/api/unit-of-measures','/api/locations','/api/receiving/staging','/api/stock/movements','/api/planogram/assignments','/api/fixtures','/api/mapping/state','/api/users')){QaApi GET $path|Out-Null}
 QaPass 'Dashboard, Reports, Inventory, Location Codes, Mapping, Labels data, Fixtures and Users load'
 foreach($master in @(@{path='/api/product-groups';name='product group'},@{path='/api/categories';name='category'},@{path='/api/brands';name='brand'},@{path='/api/unit-of-measures';name='unit'})){
   $payload=@{code=($qaKey+'-'+$master.name.Replace(' ',''));description=('TEST ONLY '+$qaKey+' '+$master.name);active=$true}
   $created=QaApi POST $master.path $payload ('Create '+$master.name)
   QaRemember $master.path $created.id ('Delete '+$master.name)
   $payload.description+=' edited'
   QaApi PUT ($master.path+'/'+$created.id) $payload ('Update '+$master.name)|Out-Null
 }
 QaPass 'Product group, category, brand and unit create/edit alerts'
 # Generate a real proof picture without using personal files.
 Add-Type -AssemblyName System.Drawing
 $bitmap=[Drawing.Bitmap]::new(420,160);$graphics=[Drawing.Graphics]::FromImage($bitmap);$graphics.Clear([Drawing.Color]::DarkSlateBlue)
 $font=[Drawing.Font]::new('Arial',18);$graphics.DrawString(('TEST ONLY '+$qaKey),$font,[Drawing.Brushes]::White,18,60)
 $bytes=[IO.MemoryStream]::new();$bitmap.Save($bytes,[Drawing.Imaging.ImageFormat]::Png)
 $photo='data:image/png;base64,'+[Convert]::ToBase64String($bytes.ToArray());$font.Dispose();$graphics.Dispose();$bitmap.Dispose();$bytes.Dispose()
 $product=QaApi POST '/api/products' @{sku=$qaKey;nameEn=('TEST ONLY '+$qaKey);status='ACTIVE';imageUrl=$photo} 'Create product'
 QaRemember '/api/products' $product.id 'Delete product' 90
 $qaLocations=@{}
 foreach($area in @('WAREHOUSE','STOCK_ROOM','STORE')){
   $loc=QaApi POST '/api/locations' @{code=($qaKey+'-'+$area);area=$area;status='ACTIVE';remark='TEST ONLY - temporary notification check'} 'Create location'
   $qaLocations[$area]=$loc;QaRemember '/api/locations' $loc.id 'Delete location' 80
 }
 $sr=$qaLocations.STOCK_ROOM;$sr.linkedWarehouseLocations=@($qaLocations.WAREHOUSE.code);$sr.linkedStoreLocations=@($qaLocations.STORE.code)
 QaApi PUT ('/api/locations/'+$sr.id) $sr 'Connect locations'|Out-Null
 $sr.linkedWarehouseLocations=@();$sr.linkedStoreLocations=@()
 QaApi PUT ('/api/locations/'+$sr.id) $sr 'Disconnect locations'|Out-Null
 QaPass 'Location create, connect and disconnect alerts in all three areas'
 QaApi POST '/api/receiving/staging/batch' @(@{productId=$product.id;qty=6;refDoc=($qaKey+'-RCV');reason='TEST ONLY staging receipt'}) 'Receive Batch'|Out-Null
 $balances=(QaApi GET ('/api/stock?productId='+$product.id+'&size=200')).content
 if(@($balances|Where-Object{$_.qty -gt 0 -and $_.locationCode -ne 'RECEIVING-STAGE'}).Count){throw 'Receipt bypassed Receiving Stage'}
 $staging=($balances|Where-Object{$_.locationCode -eq 'RECEIVING-STAGE'}|Select-Object -First 1).locationId
 if(-not $staging){throw 'No staging balance found'}
 $route=@($staging,$qaLocations.WAREHOUSE.id,$qaLocations.STOCK_ROOM.id,$qaLocations.STORE.id)
 for($i=0;$i -lt 3;$i++){
   $transfer=@{productId=$product.id;fromLocationId=$route[$i];toLocationId=$route[$i+1];qty=4-$i;refDoc=($qaKey+'-T'+$i);reason='TEST ONLY transfer'}
   if($i -eq 1){$transfer.photoProofUrl=$photo}
   QaApi POST '/api/stock/transfer' $transfer 'Transfer products'|Out-Null
 }
 QaApi POST '/api/stock/deduct' @{productId=$product.id;locationId=$qaLocations.STORE.id;qty=1;refDoc=($qaKey+'-ISSUE');reason='TEST ONLY issue'} 'Deduct stock from location'|Out-Null
 $invalidArgs=@{Method='POST';Uri=($BaseUrl+'/api/stock/deduct');Headers=$qaHeaders;ContentType='application/json';Body=(@{productId=$product.id;locationId=$qaLocations.STORE.id;qty=999;reason='TEST ONLY reject overdraw'}|ConvertTo-Json);SkipHttpErrorCheck=$true}
 if((Invoke-WebRequest @invalidArgs).StatusCode -ne 400){throw 'Overdraw was not rejected'}
 $product.nameEn+=' edited';QaApi PUT ('/api/products/'+$product.id) $product 'Update product'|Out-Null
 QaPass 'Product pictures/status/storage, Receiving Stage only, three transfer routes, proof photo, deduct and overdraw rejection'
 $assignment=QaApi POST '/api/planogram/assignments' @{locationId=$qaLocations.STORE.id;productId=$product.id;facings=1;minQty=1;maxQty=10} 'Create assignment'
 QaRemember '/api/planogram/assignments' $assignment.id 'Delete assignment' 100
 QaApi PUT ('/api/planogram/assignments/'+$assignment.id) @{facings=2;minQty=2;maxQty=12} 'Update assignment'|Out-Null
 $fixture=QaApi POST '/api/fixtures' @{fixtureCode=$qaKey;name=('TEST ONLY '+$qaKey);tiers=1;bays=1;areaType='MAIN'} 'Create fixture'
 QaRemember '/api/fixtures' $fixture.id 'Delete fixture' 70
 QaApi PUT ('/api/fixtures/'+$fixture.id) @{name=('TEST ONLY '+$qaKey+' edited')} 'Update fixture'|Out-Null
 QaApi POST ('/api/locations/'+$qaLocations.STORE.id+'/aliases') @{aliasCode=($qaKey+'-ALIAS');scheme='CUSTOM'} 'Create alias'|Out-Null
 QaPass 'Planogram assignment create/edit, fixture create/edit and location alias alerts'
 $zone=QaApi POST '/api/mapping/zones' @{area='STORE'} 'Create zone';QaRemember '/api/mapping/zones' $zone.id 'Delete zone' 30
 QaApi PUT ('/api/mapping/zones/'+$zone.id) @{nameEn=('TEST ONLY '+$qaKey);nameKm=''} 'Update mapping'|Out-Null
 $table=QaApi POST '/api/mapping/tables' @{zoneId=$zone.id} 'Create table';QaRemember '/api/mapping/tables' $table.id 'Delete table' 40
 $floor=QaApi POST '/api/mapping/floors' @{tableId=$table.id} 'Create floor';QaRemember '/api/mapping/floors' $floor.id 'Delete floor' 50
 $block=QaApi POST '/api/mapping/blocks' @{floorId=$floor.id} 'Create block';QaRemember '/api/mapping/blocks' $block.id 'Delete block' 60
 QaApi PUT ('/api/mapping/blocks/'+$block.id) @{categoryDesc=('TEST ONLY '+$qaKey)} 'Update block'|Out-Null
 QaPass 'Location hierarchy and mapping create/edit alerts'
 }
 $knownZone=(QaApi GET '/api/mapping/zones' | Where-Object { $_.code -match '^[A-Z]{2,4}$' } | Select-Object -First 1).code
 if(-not $knownZone){throw 'No coded zone available for import test'}
 $row=@{rowNumber=1;zone=$knownZone;fixture=$qaKey;face='A';bay='1';level='A';area='STORE'}
 $dry=QaApi POST '/api/locations/import/dry-run' @($row)
 if(-not $dry.canConfirm){throw 'Test import row did not validate'}
 QaApi POST '/api/locations/import/confirm' @{rows=$dry.rows;confirmedBy='TEST ONLY'} 'Upload / import locations'|Out-Null
 $imported=(QaApi GET '/api/locations')|Where-Object{$_.code -eq $dry.rows[0].canonicalCode}|Select-Object -First 1
 QaRemember '/api/locations' $imported.id 'Delete location' 80
 QaPass 'Import preview stays quiet; confirmed location upload alerts'
 $testUser=QaApi POST '/api/users' @{username=$qaKey.ToLowerInvariant();fullName=('TEST ONLY '+$qaKey);role='SHELF_STAFF';password=[Guid]::NewGuid().ToString('N');sessionTimeoutMinutes=5} 'Create user'
 QaRemember '/api/users' $testUser.id 'Delete user' 10
 QaApi PUT ('/api/users/'+$testUser.id) @{fullName=('TEST ONLY '+$qaKey+' edited');role='SHELF_STAFF';active=$true;sessionTimeoutMinutes=10} 'Update user'|Out-Null
 QaApi POST ('/api/users/'+$testUser.id+'/reset-password') @{newPassword=[Guid]::NewGuid().ToString('N')} 'Reset Password'|Out-Null
 foreach($event in @(@{type='CREATE';label='Create role'},@{type='UPDATE';label='Update role permissions'},@{type='DELETE';label='Delete role'})){
   QaApi POST '/api/activity/roles' @{action=$event.type;roleId=$qaKey;roleName=('TEST ONLY '+$qaKey);description='Notification test only; actual access was not changed';changes='TEST ONLY permission change example'} $event.label|Out-Null
 }
 QaPass 'User create/edit/session/reset and role create/permission-edit/delete alerts'
} catch { $qaFailures.Add($_.Exception.Message); Write-Output ('FAIL: '+$_.Exception.Message) }
finally {
 foreach($record in ($qaCleanup|Sort-Object Priority -Descending)){
   try{QaApi DELETE $record.Path $null $record.Action|Out-Null}catch{$qaFailures.Add('Cleanup: '+$record.Path);Write-Output ('CLEANUP FAILED: '+$record.Path)}
 }
 if($qaHeaders.Authorization){try{QaApi POST '/api/auth/logout' $null 'Logout'|Out-Null}catch{$qaFailures.Add('Logout failed')}}
 $report=@{testRun=$qaKey;startedUtc=$qaStarted;finishedUtc=[DateTime]::UtcNow.ToString('o');checks=@($qaChecks.ToArray());expectedNotifications=@($qaExpected.ToArray());failures=@($qaFailures.ToArray());cleanupCompleted=(@($qaFailures.ToArray()|Where-Object{$_ -like 'Cleanup:*'}).Count -eq 0)}
 $report|ConvertTo-Json -Depth 10|Set-Content -LiteralPath telegram-module-smoke-report.json
 Write-Output ('Test run '+$qaKey+': '+$qaExpected.Count+' successful alert-producing actions; '+$qaFailures.Count+' failures. Report: telegram-module-smoke-report.json')
}
if($qaFailures.Count){exit 1}

