---
name: verificar-kit-visual
description: Verifica o kit visual do RenanRemote (tema, teclas, ícones, ilustrações, faixa de envio e cartões). Use ao mexer em ui/theme, ui/kit, nas fontes ou no DESIGN.md.
---

# Verificar o kit visual

1. `source ~/.cloud-setup/env.sh && ./gradlew :app:testDebugUnitTest :app:assembleDebug --console=plain`.
2. Abra cada `app/build/prints/kit-*.png` afetado e compare com `DESIGN.md` e
   `docs/features/controle-universal/prints/prototipo.png`: corte de texto, tecla desalinhada,
   ilustração torta ou vazia reprovam.
3. Sempre olhe `kit-320.png` (tela de 320 dp) e `kit-fonte-grande.png` (fonte 1,3×): são os que quebram primeiro.
4. Peça nova ou ícone novo entra na galeria (`KitScreenshotTest`); regra de toque nova, em `KeyBehaviorTest`.

Só no aparelho (não verificado na VM): vibração, fluidez do brilho e das animações, pose com as animações do
sistema desligadas.
