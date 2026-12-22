# Compilação, instalação e assinatura

## Compilar

```powershell
# local.properties (não versionado): sdk.dir=C\:\\Users\\<usuario>\\AppData\\Local\\Android\\Sdk
.\gradlew.bat testDebugUnitTest --rerun-tasks --console=plain
.\gradlew.bat :app:assembleDebug --console=plain
```

APK: `app/build/outputs/apk/debug/app-debug.apk`. Teste standalone do núcleo de regras:

```powershell
javac -encoding UTF-8 -d build/standalone app/src/main/java/br/com/requeue/pvp/FlowRules.java tests_standalone/FlowRulesTest.java
java -cp build/standalone FlowRulesTest
```

## Instalar

```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

Depois: Configurações, Acessibilidade, ativar PvP Requeue. Abra o Pokémon GO e a Liga de Batalha GO.

## Assinatura (essencial)

O APK é assinado com a chave de depuração do Android Gradle Plugin (`~/.android/debug.keystore`, alias `androiddebugkey`, validade até 2056). **Quem compilar com outra chave não consegue atualizar por cima do app instalado** (`INSTALL_FAILED_UPDATE_INCOMPATIBLE`) e precisa desinstalar, perdendo preferências e marcas visuais. Por isso o backup da chave é guardado criptografado, fora deste repositório. Para conferir:

```powershell
java -jar <sdk>\build-tools\35.0.1\lib\apksigner.jar verify --print-certs app-debug.apk
```

O SHA-256 esperado do certificado está registrado em `docs/COMPATIBILIDADE_E_TESTES.md`. A chave nunca deve ser versionada.
