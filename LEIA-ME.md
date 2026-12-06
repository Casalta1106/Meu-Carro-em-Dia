# Meu Carro em Dia

App para acompanhar as manutenções do carro por quilometragem e tempo, com plano sugerido para o Renault Fluence 2.0 (2011-2016) e um plano genérico.

## Pastas
- `web/`: o app completo (HTML único, offline, dados só no aparelho). Também funciona como PWA em HTTPS.
- `android/`: projeto Android (WebView) que embute o app e adiciona notificações do Android.
- `.github/workflows/build-apk.yml`: gera o APK a cada push na `main` e publica em Releases (`apk-latest`).

## Baixar o APK
GitHub > aba Releases > `Meu_Carro_em_Dia.apk`. No celular, permita instalar de fontes desconhecidas.

## Avisos
- O app agenda uma notificação para o dia em que o primeiro item entra em "Em breve" (por data, ou por km usando a média de km por mês).
- Com itens vencendo, avisa de manhã e repete a cada 7 dias até você atualizar o app.
- Se o Android pedir, permita notificações. Em Ajustes, toque em "Ativar notificações".

## Plano de manutenção
Os intervalos do Fluence vêm de fontes públicas (FAQ da Renault Brasil, página de revisão preço fechado e planos de oficina). O manual do proprietário remete ao Manual de Garantia e Manutenção. Confira os valores com a concessionária e ajuste (toque no item > Editar).

## Depois de mudar `web/index.html`
O workflow copia `web/index.html` para `android/app/src/main/assets/` antes de compilar.
