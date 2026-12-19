<!--
  - SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
  - SPDX-License-Identifier: AGPL-3.0-or-later
-->
# Experimento: rebranding visual "Nextcloud" → "arqivo"

Branch: `experiment/arqivo-rebrand` (a partir de `master` @ `4a10583`).
Variante testada: `gplayDebug` (`applicationId` `com.nextcloud.client`), instalada por cima da versão anterior.

Fonte da identidade: `~/Documents/manual-marca/arqivo-identidade-04/` (logo, ícones, tokens, fontes, grafismos).

> Escopo: **só a camada visual do app em inglês**. Servidor, protocolo, identificadores técnicos,
> traduções (`values-*`) e lógica de tema do servidor **não** foram alterados.

## 1. O que foi modificado

### Identidade e cores
- `values/setup.xml`: `app_name` e nome da pasta raiz → `arqivo`; `primary` `#0B5D52` (Verde), `primary_dark` `#08483F`,
  `color_accent` `#0B5D52`; cores de texto do login.
- `values/colors.xml`, `values-night/colors.xml`, `values/themes.xml`, `values-night/themes.xml`, `values/styles.xml`,
  `values/dims.xml`: paleta do manual (Carvão, Névoa, Areia, Âmbar), raios de 16 dp (cards) / 8 dp (controles),
  botões preenchidos Verde + texto branco (7,77:1).
- Tema escuro: **o manual não tem tema escuro.** Como Verde sobre Carvão dá só 1,96:1, foi criada uma cor derivada
  `#65B6A8` (`arqivo_primary_foreground`, 6,38:1 sobre Carvão). **Não está no manual**, precisa de aprovação.
- Âmbar Terra (`#C97A1E`) não foi usado em controles genéricos claros (2,91:1 sobre Névoa, reprova).

### Logos e ícones
- Ícone adaptativo: `ic_launcher_background/foreground.xml`, novo `ic_launcher_monochrome.xml`,
  `mipmap-anydpi/ic_launcher.xml`, `mipmap-*dpi/ic_launcher.png`, `ic_launcher-web*.png`.
- `drawable/logo.xml` e `drawable/nextcloud_logo.xml` (logo horizontal, usado no login/drawer/splash).
  O nome do arquivo `nextcloud_logo` foi mantido de propósito, para não mexer em referências.
- `drawable/notification_icon.xml` (símbolo compacto monocromático).
- Fontes: `res/font/{inter,nunito}.ttf` + `inter_family.xml`, `nunito_family.xml`.
- Arquivos-fonte (SVG) da arte em `drawable_resources/arqivo/`.
- Vetores que usavam o azul antigo (`#0082c9`, `#006aa3`, `#007cc2`) agora usam `@color/arqivo_primary_foreground`:
  `file_zip`, `folder`, `ic_checkbox_marked`, `ic_list_empty_create_folder`.

### Telas
- Splash, login (retrato e paisagem), login por deep link, cabeçalho do drawer.
- Tela inicial sem conta (`FirstRunActivity.kt`): ver seção 6.
- Folhas de compartilhamento/ações (`file_details_*`, `file_list_actions_bottom_sheet_fragment`,
  `fragment_gallery_bottom_sheet`): cores/raios do novo sistema.
- Textos em `values/strings.xml` com a marca (Assistant, bateria, onboarding etc.).

### Pontos de conflito com o upstream
Mudanças de lógica (não só recursos) que vão gerar conflito em merges do upstream: `FirstRunActivity.kt`
e `AuthenticatorActivity.kt` (seção 6).

## 2. O que continua com a marca Nextcloud (o que falta)

### 2.1 Assets
| Item | Local | Situação |
|---|---|---|
| Ícones das variantes `qa` e `versionDev` | `app/src/{qa,versionDev}/res/mipmap-*` | Ainda Nextcloud |
| Logos legados | `drawable_resources/{logo,logo_dev,logo_qa,nextcloud-logo,nextcloud-splash-logo}.svg` | Ainda Nextcloud (fonte de design, não usados no app) |
| Imagens de loja / screenshots | `app/src/{generic,versionDev}/fastlane/metadata/en-US/images/{1..8,icon}.png` | Ainda Nextcloud; precisam de **novos screenshots** com o app rebrandizado |
| Ilustrações do onboarding | `FeatureFragment` / `whatsnew` | O onboarding de slides foi removido da tela inicial; o "What's new" ainda usa o mecanismo upstream |
| Animação de splash | — | Estática; sem especificação no manual |
| Imagens geradas por IA do pacote | `07-documentacao/` (`family.png`, `objetos.png`) | Não usadas; origem/direito de uso a confirmar |
| Variantes monocromáticas de ícone de loja (Play 512, feature graphic) | — | Não geradas |

### 2.2 Texto e identificadores
- `strings.xml`: ainda há `Nextcloud` em placeholders (`placeholder_search_in_nextcloud`, `placeholder_random_link`,
  `placeholder_random_account`, `placeholder_sso`, `placeholder_example_mail`), em `store_full_desc`,
  `single_sign_on_request_token` e em `ecosystem_apps_notes/talk/more` (nomes de **outros** produtos).
- **66 pastas `values-*`** (traduções) ainda dizem "Nextcloud". Por regra do projeto (`AGENTS.md`) não são editadas
  à mão; o fluxo é pelo Transifex. Em português (`values-pt-rBR`) o app continua dizendo "Nextcloud".
- `setup.xml`: URLs de ajuda, privacidade, código-fonte, Play Store, beta, tradução e relatório de problemas
  (linhas ~33, 88, 90, 95, 99–100, 115–125, 154–156) e `android@nextcloud.com` (logger, linha ~150) seguem apontando
  para o Nextcloud.
- `GlideHelper.kt:226` (user-agent) e `EcosystemAppsBanner.kt:69` (busca "Nextcloud" na loja).
- `applicationId` (`com.nextcloud.client`), `account_type`, `authorities`, nomes de banco: mantidos de propósito.
  Trocar o `applicationId` instala como **outro app** (perde contas/dados locais) e muda provedores/sync.
- Push: `gplay` aponta para `https://push-notifications.nextcloud.com` (proxy do Nextcloud) e Firebase de terceiros.
  Um app com outro `applicationId` precisa do **próprio** projeto Firebase e de um proxy próprio.

### 2.3 Design
- Cor primária do **servidor** continua tendo prioridade sobre o tema local
  (`ServerThemeImpl.kt:27–33`, `MaterialSchemesProviderImpl.kt:31–64`, `ServerBrandingColors.kt:25–28`).
  Para um rebranding rígido é preciso decidir se a cor do servidor ainda manda; o manual diz que a marca do provedor
  vive no tema do servidor, não no app.
- Tipografia: fontes foram adicionadas, mas não há `Typography` central no Compose; telas Compose (Assistant etc.) ainda usam a fonte do sistema.
- `color/card_border_selector.xml:9` ainda usa `@color/primary` no escuro (1,96:1).
- Tema escuro derivado (ver acima) precisa de especificação oficial.
- Testes de captura (Shot): todas as imagens de referência vão mudar → regenerar com `scripts/updateScreenshots.sh`.
- Falta revisar telas legadas que usam cores hardcoded fora do conjunto já trocado.
- Revisão visual no aparelho (Galaxy A06, 720×1600): a versão antiga dos slides (cortes, contraste baixo, sem wordmark)
  foi substituída pela tela com logo + botão de login. Drawer, lista de arquivos, tema escuro e ícone na tela inicial
  **ainda não** foram revisados.
- O manual pede teste em máscaras de ícone de vários aparelhos e piloto de acessibilidade (`validacao.md`).

### 2.4 Pacote da marca
- `04-brand-strategy.md`, `05-brand-system.md`, `06-brand-book.md` em `~/Documents/manual-marca/` são da identidade
  antiga **"Quintal Cloud"** e estão desatualizados em relação a `arqivo-identidade-04/`.
- `01.jpeg`, `02.jpeg`, `05.jpeg` são explorações de **outras** identidades, não o símbolo final.
- Slogan "Seus arquivos em um só lugar." está **sem aprovação** e só existe em português; não foi usado na UI em inglês.

## 3. O que fazer para cumprir a licença

> Isto é um levantamento técnico, **não é parecer jurídico**. Confirmar com advogado antes de distribuir.

### 3.1 Marca registrada do Nextcloud (a parte mais crítica)
Política em <https://nextcloud.com/trademarks/>. Para clientes móveis modificados:
- **Não usar o termo "Nextcloud" no nome do app** nem nenhuma marca Nextcloud além de uso nominativo justo.
- **Deixar claro que o app não é o cliente oficial** e que contém modificações.
- Produto "seriamente modificado" deve **remover nome e logos Nextcloud da UI** e não usá-los em divulgação/documentação.
- Não usar domínios contendo "nextcloud" sem permissão.
- Pode ser exigida a retirada das lojas.

Para este repositório isso significa:
1. Remover os **assets restantes** da seção 2.1 (ícones qa/versionDev, imagens fastlane, SVGs legados).
2. Trocar os textos restantes da seção 2.2 (inclusive nas traduções, via fluxo de tradução próprio).
3. Substituir URLs de ajuda/privacidade/suporte/loja por URLs **do arqivo**.
4. Em `REUSE.toml`, os PNGs de `qa`/`versionDev` e as imagens fastlane continuam anotados como
   `LicenseRef-NextcloudTrademarks`. Ao substituí-los, trocar a anotação para `LicenseRef-ArqivoBrand`.
   (Os ícones de `main` já foram movidos para `LicenseRef-ArqivoBrand`.)
   Arquivos `.license` ao lado de recursos dentro de `res/` **quebram o build** (o AAPT exige `.xml`/`.png`),
   por isso a licença dos PNGs e das fontes fica em `REUSE.toml`.
5. Incluir um aviso visível na tela "Sobre": *"Aplicativo independente baseado no código aberto do cliente Nextcloud
   para Android. Não é o cliente oficial do Nextcloud nem é endossado pela Nextcloud GmbH."*
   (Citar o nome apenas de forma descritiva; confirmar redação com jurídico.)
6. Atenção a links para outros apps Nextcloud (Notes, Talk) no `EcosystemAppsBanner`: a política desaconselha para produto
   muito modificado.

### 3.2 Licença de código (AGPL-3.0-or-later / GPL-2.0-only)
O código do cliente é AGPL-3.0-or-later (novo) e GPL-2.0-only (partes antigas); 849 arquivos têm `AGPL-3.0-or-later OR GPL-2.0-only`.
- **Distribuir o APK** (loja, link, para outras pessoas) obriga a **oferecer o código-fonte correspondente completo**
  sob a mesma licença, incluindo as suas modificações (esta branch).
- **Manter** os cabeçalhos de copyright/SPDX existentes e o texto da licença (`LICENSE.txt`, `LICENSES/`).
- **Indicar as modificações** (histórico git público basta; mencionar no README/NOTICE do fork).
- Manter a tela **Sobre/licença** funcionando e fazer `sourcecode_url` (hoje `https://github.com/nextcloud/android`)
  apontar para o **repositório do fork**; revisar também `license_url` (hoje GPL-2.0, enquanto o código novo é AGPL-3.0).
- Se um dia o app for oferecido como serviço de rede: a AGPL também cobre acesso por rede ao código modificado.
- A marca arqivo **não** pode ser coberta pela AGPL de forma que dê direito de reuso da marca; o texto
  `LICENSES/LicenseRef-ArqivoBrand.txt` (placeholder) separa **código aberto** de **identidade proprietária**.
  Se o fork for público, qualquer pessoa pode reusar o código, mas **não** a marca arqivo.

### 3.3 Licenças dos assets novos
- Fontes **Inter** e **Nunito**: SIL OFL 1.1. Texto em `LICENSES/OFL-1.1.txt` (copiado do pacote Inter) e anotação em
  `REUSE.toml`. Falta incluir o texto específico do Nunito (`OFL-Nunito.txt` do pacote).
- Arte arqivo (SVG/PNG): `SPDX-FileCopyrightText: 2026 arqivo (titular legal a definir)` /
  `LicenseRef-ArqivoBrand` (cabeçalho nos vetores, `REUSE.toml` nos PNGs; texto em `LICENSES/LicenseRef-ArqivoBrand.txt`).
  **Falta**: definir o titular legal e rodar `reuse lint` (não foi executado).
- Imagens geradas por IA: confirmar termos de uso e titularidade antes de usar.

### 3.4 Registro e pendências jurídicas do pacote da marca (`validacao.md`)
- Busca de anterioridade/INPI para **nome, símbolo e slogan**.
- Titular legal da marca e da distribuição.
- Aprovação formal do design e do slogan.
- Política de privacidade e termos próprios.
- Licenças de software de terceiros (dependências do app: lista via `./gradlew` + `LICENSES/`).
- Aviso/link de acesso ao código-fonte na tela Sobre.
- Política de nomes da Google Play: nome do app, ícone e descrição não podem sugerir ser o app oficial de terceiros.

## 4. Como reverter / testar
- Reverter: `git checkout master` (a branch fica separada do `master`).
- Instalar: `./gradlew installGplayDebug` (usar `unset CI`, JDK 21; o build debug passa pelo R8 e leva ~16 min).
  Ou instalar o APK pronto: `adb install -r app/build/outputs/apk/gplay/debug/app-gplay-debug.apk`.
- Idioma: o aparelho está em en-US, o app aparece em inglês.

## 5. Correções feitas durante o build
- `values-night/themes.xml`: estilos `Theme.ownCloud`, `Theme.ownCloud.Toolbar.Drawer` e `FallbackThemingTheme`
  precisavam de `parent` explícito (sem ele o AAPT procura o pai `Theme` e falha).
- Arquivos `.license` ao lado de recursos em `res/` quebram o AAPT; a licença desses arquivos passou para `REUSE.toml`.

## 6. Tela inicial sem conta e login direto
Quando não há conta no aparelho:
- `FirstRunActivity` mostra só o logo arqivo (com nome) e o botão **Login** (`first_run_activity.xml`). Foram removidos
  o slideshow, "Sign up with provider" e "Host your own server" (e os recursos órfãos: strings `first_run_*`,
  `signup_with_provider`, `host_your_own_server`, estilo `OutlineLoginButton`, drawables `arqivo_waves`,
  `arqivo_cloud_pattern`, `arqivo_symbol_dark/light`, exceção de tint em `FeatureFragment.java`).
- Servidor fixo: `webview_login_url` em `values/setup.xml` = `https://arqivo-poc.navega.tech/index.php/login/v2`.
  O Login pula a tela de URL e abre direto o navegador do sistema no Login Flow v2 do servidor. O valor precisa ser a
  URL completa terminando em `/index.php/login/v2`.
- `AuthenticatorActivity.kt`: o início do login agora espera o retorno da `FirstRunActivity`
  (`onActivityResult` + `REQUEST_CODE_FIRST_RUN`). Sem isso, com URL fixa, o navegador abriria por cima da tela inicial.
- `show_provider_or_own_installation` continua `true` (se for `false` a tela inicial é pulada).
- Código do cadastro por provedor (`SignupWebViewLogin`, `EXTRA_USE_PROVIDER_AS_WEBLOGIN`, `provider_registration_server`)
  ficou, mas não é mais alcançável pela interface.
- Testado no aparelho: Login abre direto a página "Conectar à sua conta" de `arqivo-poc.navega.tech`. Essa página mostra o
  user-agent do app ("Nextcloud-android/35.2.0 …"), que ainda carrega a marca Nextcloud (ver `GlideHelper.kt:226`).
- Pendências: as 6 imagens de referência `FirstRunActivityIT_open*.png` em `app/screenshots/generic/debug/` ficaram
  desatualizadas (regenerar com `scripts/updateScreenshots.sh`); a URL fixa vale para todos os usuários do build
  (sem servidor alternativo, sem QR code, sem `enforce_servers`).

## 7. Logo do drawer
O cabeçalho do drawer usava o logo vindo do servidor (Theming do `arqivo-poc.navega.tech`). Esse logo é a versão para fundo
claro (verde sobre verde) e ficava invisível. Agora o drawer mantém o logo embutido (versão branca) por causa do bool
`show_server_logo_in_drawer=false` em `values/setup.xml` (`DrawerHeaderController.kt`); a cor de fundo continua vindo do
servidor. Com `true`, volta o comportamento original. Alternativa no servidor: subir o logo para fundo escuro no
Theming, mas ele também é usado na tela de login e em e-mails do servidor.

## 8. Itens removidos das Configurações
Removidos de **Configurações > Mais**: "Sincronizar calendário e contatos" (atalho de configuração do DAVx⁵;
`DavX5Launcher.kt` e a entrada `<queries>` do manifesto foram apagados), "Ajuda" e "Recomendar a um amigo". Removidos de
**Configurações > Sobre**: "Privacidade", "Obter código-fonte" e "Licença" (ficou só "arqivo Android app"). Também saíram
os flags/URLs de `values/setup.xml` e as strings de `values/strings.xml` que só esses itens usavam (as traduções em
`values-*` não foram tocadas). O backup diário de contatos/calendário, os logs e o Imprint continuam.

> **Atenção (licença):** tirar "Obter código-fonte" e "Licença" da interface conflita com o item 3.2. Para uso pessoal
> neste aparelho não há problema, mas **antes de distribuir o APK a terceiros** é preciso devolver um link para o código
> do fork (AGPL-3.0 §13), o texto da licença e uma política de privacidade própria do arqivo (o link removido apontava
> para `nextcloud.com/privacy`).

## 9. Status removido do diálogo de conta
Ao tocar na miniatura do perfil, o diálogo agora mostra só a conta atual, as outras contas, "Adicionar conta" e
"Gerenciar contas". Saíram "Status" (online/ausente/não perturbe/invisível) e "Mensagem de status", junto com os
bottom sheets, as tarefas que gravam o status no servidor, a lista de status predefinidos (e o download dela em
`RefreshFolderOperation`), os layouts, strings, dimens, cores, drawables e testes/screenshots que só eles usavam.

Continua no código, de propósito: `StatusDrawable` e `BitmapUtils.createAvatarWithStatus` (usados pelas sugestões de
busca do Android em `UsersAndGroupsSearchProvider`, que mostram o status de **outros** usuários) e as colunas
`user_status*` do banco de capacidades (esquema Room; mexer exigiria migração). Se quiser, dá para remover também.
