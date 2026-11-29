[CmdletBinding()]
param(
    [Parameter(Mandatory = $true)][string]$ApkPath,
    [Parameter(Mandatory = $true)][string]$Aapt2Path
)

$ErrorActionPreference = 'Stop'
$badging = @(& $Aapt2Path dump badging $ApkPath)
if ($LASTEXITCODE -ne 0) { throw 'Unable to inspect APK identity.' }
if (-not ($badging | Select-String -Quiet -Pattern "^package: name='com\.directmessage\.app'")) {
    throw 'APK package must be com.directmessage.app.'
}
if ($badging -notcontains "application-label:'DirectMessage'") {
    throw 'APK launcher label must be DirectMessage; refusing an old-branded artifact.'
}
$resourceDump = @(& $Aapt2Path dump resources $ApkPath)
if ($LASTEXITCODE -ne 0) { throw 'Unable to inspect APK resources.' }

# These names must survive shrinking because Firebase and account setup resolve them at runtime.
$requiredNames = @('google_app_id', 'google_api_key', 'project_id', 'gcm_defaultSenderId', 'default_web_client_id')
foreach ($resourceName in $requiredNames) {
    if (-not ($resourceDump | Select-String -Quiet -Pattern ("\bstring/" + [regex]::Escape($resourceName) + "(?:\s|$)"))) {
        throw "Required Firebase resource is missing from the APK: $resourceName"
    }
}
Write-Output 'Verified DirectMessage package/launcher label and Firebase/Google sign-in resources in the APK.'
