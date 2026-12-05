# Finalidade: Configurar, somente neste terminal, as variáveis de ambiente exigidas pelo servidor.
# Uso: . .\scripts\configurar-sessao.ps1 [-Protocolo soap|rest]  (inicie o Tomcat/servidor a partir deste mesmo terminal)
param([ValidateSet('soap','rest')][string]$Protocolo = 'soap')
$ErrorActionPreference = 'Stop'

function Read-Segredo([string]$rotulo) {
    [System.Net.NetworkCredential]::new('', (Read-Host $rotulo -AsSecureString)).Password
}

$senhaBanco = Read-Segredo 'Senha do MySQL (usuário restaurante)'
$senhaAdmin = Read-Segredo 'Senha ADMIN (mínimo 12 caracteres)'
$senhaGarcom = Read-Segredo 'Senha GARCOM (distinta, mínimo 12 caracteres)'
if ($senhaAdmin.Length -lt 12 -or $senhaGarcom.Length -lt 12 -or $senhaAdmin -ceq $senhaGarcom) {
    throw 'As senhas ADMIN e GARCOM devem ser distintas e ter pelo menos 12 caracteres.'
}

$env:DB_URL = "jdbc:mysql://localhost:3306/restaurante_${Protocolo}?connectionTimeZone=UTC"
$env:DB_USER = 'restaurante'
$env:DB_PASSWORD = $senhaBanco
$env:RESTAURANTE_ADMIN_PASSWORD = $senhaAdmin
$env:RESTAURANTE_GARCOM_PASSWORD = $senhaGarcom
$env:PUBLIC_BASE_URL = if ($Protocolo -eq 'soap') { 'http://localhost:8080/restaurante' } else { 'http://localhost:8081' }
Write-Host 'Variáveis configuradas somente neste terminal. Para celular, ajuste PUBLIC_BASE_URL para o IP acessível.'
