param([string]$MysqlBin='C:\Program Files\MySQL\MySQL Server 8.0\bin')
$ErrorActionPreference='Stop'
Set-Location (Split-Path -Parent $PSScriptRoot)
foreach ($module in 'backend/services', 'backend/discovery', 'backend/gateway') {
 $artifact=if($module -eq 'backend/services'){'library'}else{Split-Path $module -Leaf}
 if (!(Test-Path "$module/target/$artifact-1.0.jar")) {
  mvn -f $module package
  if($LASTEXITCODE){throw "Build failed for $module"}
 }
}
$dir=Join-Path (Get-Location) "local"
New-Item -ItemType Directory -Force $dir | Out-Null
function New-LocalKey { [guid]::NewGuid().ToString('N')+[guid]::NewGuid().ToString('N') }
if (!(Test-Path "$dir\settings.json")) {
 @{db=New-LocalKey;root=New-LocalKey;jwt=New-LocalKey;admin='Library123!'} | ConvertTo-Json | Set-Content "$dir\settings.json" -Encoding ascii
}
$config=Get-Content "$dir\settings.json" -Raw | ConvertFrom-Json
function Test-Listening($port) {
 $client=New-Object Net.Sockets.TcpClient
 try {$client.Connect('127.0.0.1',$port);return $true} catch {return $false} finally {$client.Dispose()}
}
function Start-FolioProcess($name,$exe,$params,$port) {
 if(Test-Listening $port){Write-Host "$name port $port already active";return}
 $p=Start-Process -FilePath $exe -ArgumentList $params -WindowStyle Hidden -PassThru -RedirectStandardOutput "$dir\$name.log" -RedirectStandardError "$dir\$name.err"
 $p.Id | Set-Content "$dir\$name.pid"
 Write-Host "Started $name $($p.Id)"
}
function Wait-FolioPort($port) {
 for($i=0;$i -lt 120;$i++){
  if(Test-Listening $port){return}
  Start-Sleep 1
 }
 throw "Port $port did not start. Check local logs."
}
$mysql="$MysqlBin\mysqld.exe"
$base="--no-defaults --datadir=""$dir\mysql"" --port=3307 --bind-address=127.0.0.1 --mysqlx=OFF --innodb-buffer-pool-size=64M --max-connections=65 --console"
if(!(Test-Path "$dir\mysql\mysql")){
 & $mysql --no-defaults "--datadir=$dir\mysql" --initialize-insecure --console
 if($LASTEXITCODE){throw 'MySQL initialization failed'}
}
@"
ALTER USER 'root'@'localhost' IDENTIFIED BY '$($config.root)';
CREATE DATABASE IF NOT EXISTS library CHARACTER SET utf8mb4;
CREATE USER IF NOT EXISTS 'library'@'localhost' IDENTIFIED BY '$($config.db)';
GRANT ALL PRIVILEGES ON library.* TO 'library'@'localhost';
"@ | Set-Content "$dir\init.sql" -Encoding ascii
Start-FolioProcess mysql $mysql "$base --init-file=""$dir\init.sql""" 3307
Wait-FolioPort 3307
$kafka="$dir\kafka_2.13-3.9.1"
if(!(Test-Path "$kafka\libs")){
 curl.exe -fSL https://archive.apache.org/dist/kafka/3.9.1/kafka_2.13-3.9.1.tgz -o "$dir\kafka.tgz"
 if($LASTEXITCODE){throw 'Kafka download failed'}
 tar.exe -xf "$dir\kafka.tgz" -C $dir
}
@"
process.roles=broker,controller
node.id=1
controller.quorum.voters=1@127.0.0.1:9093
listeners=PLAINTEXT://127.0.0.1:9092,CONTROLLER://127.0.0.1:9093
advertised.listeners=PLAINTEXT://127.0.0.1:9092
controller.listener.names=CONTROLLER
log.dirs=$($dir.Replace('\','/'))/broker
offsets.topic.replication.factor=1
transaction.state.log.replication.factor=1
transaction.state.log.min.isr=1
group.initial.rebalance.delay.ms=0
"@ | Set-Content "$dir\broker.properties" -Encoding ascii
if(!(Test-Path "$dir\broker\meta.properties")){
 $cluster=java -cp "$kafka\libs\*" kafka.tools.StorageTool random-uuid
 java -cp "$kafka\libs\*" kafka.tools.StorageTool format -t $cluster -c "$dir\broker.properties"
 if($LASTEXITCODE){throw 'Kafka storage format failed'}
}
Start-FolioProcess broker java "-Xmx256m -XX:+UseSerialGC -XX:ActiveProcessorCount=2 -cp ""$kafka\libs\*"" kafka.Kafka ""$dir\broker.properties""" 9092
Wait-FolioPort 9092
$jvm='-Xms32m -Xmx160m -XX:+UseSerialGC -XX:TieredStopAtLevel=1 -XX:ActiveProcessorCount=2 -Dfile.encoding=UTF-8'
function Start-FolioApp($name,$port,$jar) {
 $env:SERVICE=$name
 $env:SPRING_PROFILES_ACTIVE=$name
 $assets=if($name -eq 'book'){'--spring.web.resources.static-locations=file:./frontend/public/,classpath:/static/'}else{''}
 Start-FolioProcess $name java "$jvm -jar $jar $assets --server.address=127.0.0.1 --server.port=$port --eureka.instance.ip-address=127.0.0.1 --eureka.instance.hostname=localhost --eureka.client.registry-fetch-interval-seconds=5 --eureka.instance.lease-renewal-interval-in-seconds=5" $port
}
$env:REGISTRY='http://127.0.0.1:8761/eureka/'
$env:KAFKA='127.0.0.1:9092'
$env:DB_URL='jdbc:mysql://127.0.0.1:3307/library?allowPublicKeyRetrieval=true&useSSL=false'
$env:DB_USER='library'
$env:DB_PASSWORD=$config.db
$env:ADMIN_PASSWORD=$config.admin
$env:JWT_SECRET=$config.jwt
Start-FolioApp discovery 8761 backend/discovery/target/discovery-1.0.jar
Wait-FolioPort 8761
Start-FolioApp auth 8100 backend/services/target/library-1.0.jar
Start-FolioApp gateway 8081 backend/gateway/target/gateway-1.0.jar
Wait-FolioPort 8100
$port=8100
foreach($name in 'user','book','issue','reservation','fine','notification'){
 $port++
 Start-FolioApp $name $port backend/services/target/library-1.0.jar
 Start-Sleep 2
}
Wait-FolioPort 8106
$url='http://127.0.0.1:8081'
for($i=0;$i -lt 60;$i++){
 try {
  $registered=(Invoke-RestMethod http://127.0.0.1:8761/eureka/apps -Headers @{Accept='application/json'}).applications.application
  if($registered.Count -ge 8){
   $body=@{email='desk@library.test';password=$config.admin} | ConvertTo-Json
   $session=Invoke-RestMethod "$url/api/auth/login" -Method Post -ContentType application/json -Body $body
   foreach($path in 'me','books','holds','loans','admin/reports','notices'){
    Invoke-RestMethod "$url/api/$path" -Headers @{Authorization="Bearer $($session.token)"} | Out-Null
   }
   Write-Host "All services ready. Open $url"
   return
  }
 } catch {Write-Verbose $_}
 Start-Sleep 3
}
throw 'Services did not become ready. Check local/*.log'
