---
name: verificar-kit-visual
description: Verifica o kit visual do RenanRemote (tema, teclas, ícones, ilustrações, faixa de envio, cartões e o ícone do app). Use ao mexer em ui/theme, ui/kit, nas fontes, nos ic_launcher_* ou no DESIGN.md.
---

# Verificar o kit visual

1. `source ~/.cloud-setup/env.sh && ./gradlew :app:testDebugUnitTest :app:assembleDebug --console=plain`.
2. Abra cada `app/build/prints/kit-*.png` afetado e compare com `DESIGN.md` e
   `docs/features/controle-universal/prints/prototipo.png`: corte de texto, tecla desalinhada,
   ilustração torta ou vazia reprovam.
3. Sempre olhe `kit-320.png` (tela de 320 dp) e `kit-fonte-grande.png` (fonte 1,3×): são os que quebram primeiro.
4. Peça nova ou ícone novo entra na galeria (`KitScreenshotTest`); regra de toque nova, em `KeyBehaviorTest`.
5. Ícone do app (`res/drawable/ic_launcher_*.xml`, `res/mipmap-anydpi-v26/ic_launcher.xml`): `kit-icone-do-app.png`
   desenha as camadas reais como o launcher recorta (os 72 dp do meio), em quadrado arredondado e círculo, sobre
   fundo escuro e claro, e o temático embaixo. Reprova: desenho cortado pela forma, seta encostando no anel,
   quadrado sumindo no fundo escuro. Só o teste: `./gradlew :app:testDebugUnitTest --tests '*KitScreenshotTest.iconeDoApp'`.

Só no aparelho (não verificado na VM): vibração, fluidez do brilho e das animações, pose com as animações do
sistema desligadas, o ícone na tela inicial do POCO e o ícone temático do Android 13+.
