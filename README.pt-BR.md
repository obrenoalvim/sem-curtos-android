<div align="center">

<img src=".github/logo.svg" alt="Logo do Feed Exit para Android" width="120" height="120">

# Feed Exit para Android

**Sai do Reels e do Shorts assim que eles abrem. Conversas, stories e vídeos normais continuam funcionando.**<br>
Um app Android para Instagram, YouTube, Brave e Chrome, sem permissão de internet.

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![GitHub stars](https://img.shields.io/github/stars/obrenoalvim/feed-exit-android?style=flat&logo=github&color=3b82f6)](https://github.com/obrenoalvim/feed-exit-android/stargazers)
[![Android 12+](https://img.shields.io/badge/Android-12%2B-3DDC84?logo=android&logoColor=white)](#instalar)
[![Kotlin](https://img.shields.io/badge/Kotlin-Compose-7F52FF?logo=kotlin&logoColor=white)](app/src/main/java/com/feedexit)

[English](README.md) · **Português**

[O que faz](#o-que-faz) · [Instalar](#instalar) · [Manter ligado](#manter-ligado) · [Se parar](#se-parar-de-funcionar) · [Como funciona](#como-funciona) · [Limites](#limites) · [Perguntas frequentes](#perguntas-frequentes)

<img src=".github/social-preview.png" alt="feed-exit-android: Reels and Shorts close the moment they open." width="860">

</div>

---

O app não altera o Instagram nem o YouTube. Ele percebe que uma tela de vídeo curto abriu e sai dela por você.

## O que faz

| Você abre | O app |
|---|---|
| A aba Reels do Instagram | Vai para o Início do Instagram |
| Um Reels pelo Explorar ou por link | Volta |
| Um vídeo que mandaram para você em uma conversa do Instagram | Deixa assistir, a menos que você desligue isso no app |
| A prévia de um vídeo, segurando o dedo nele no Explorar | Fecha a prévia |
| Início, Explorar ou perfil do Instagram, com **Só conversas** ligado | Vai para as conversas |
| Um vídeo no feed do Instagram | Cobre e, quando você para nele, rola até o próximo post |
| Shorts no YouTube | Volta |
| Instagram, YouTube ou um navegador depois do tempo escolhido em **Limite por dia** | Avisa um minuto antes e depois fecha o app até o dia seguinte. No Instagram, as conversas continuam abertas e não gastam tempo. Vídeo curto continua bloqueado mesmo com tempo sobrando |
| Um app de banco que você escolheu | Se desliga para o banco abrir |
| Endereço de Shorts, Reels, TikTok ou Kwai no Brave, Chrome, Edge ou Vivaldi | Volta |
| O Spotlight do Snapchat | Volta |
| O app do TikTok, TikTok Lite, Douyin ou Kwai | Vai para a tela inicial do celular |

## Instalar

### 1. Instale o APK

1. No celular, baixe o arquivo `.apk` da [última versão](https://github.com/obrenoalvim/feed-exit-android/releases/latest).
2. Abra o arquivo. Na primeira vez, o Android pede para você permitir instalações pelo navegador.
3. Aceite o aviso sobre app de fora da loja e toque em **Instalar**.

**Já tem uma versão que você compilou?** Desinstale antes, porque o Android só atualiza um app assinado com a mesma chave. Você vai precisar refazer as suas opções.

### 2. Ligue a acessibilidade

O app não faz nada até você fazer isto. O Android só deixa dar essa permissão à mão.

1. Abra o **Feed Exit** no celular. Ele mostra **Bloqueio desligado**.
2. Toque em **Abrir acessibilidade**.
3. Entre em **Apps baixados** e escolha **Feed Exit**.
4. Ligue a chave e aceite o aviso.
5. Volte para o app. Agora ele mostra **Bloqueio ligado**.

O Android mostra um aviso amplo, sobre controle total do aparelho, igual para qualquer serviço de acessibilidade. Este app usa a permissão para achar a tela de vídeo curto, ler a barra de endereço do navegador e voltar.

**A chave está apagada ou o Android diz "Configuração restrita"?** As versões recentes bloqueiam essa permissão em apps instalados fora da loja. Abra **Configurações > Apps > Feed Exit**, toque no menu de três pontos, escolha **Permitir configurações restritas** e repita os passos acima.

### 3. Confira se funciona

Abra a aba Reels do Instagram. Você deve cair no Início. Depois abra o Shorts no YouTube, que deve fechar.

## Idioma

O app vem em português e inglês e segue o idioma do celular. No Android 13 ou mais novo, dá para escolher outro em **Idioma**, dentro do app.

## Manter ligado

Alguns celulares matam o serviço para poupar bateria ou quando você limpa os apps recentes. O app não aparece nos recentes, para não ser derrubado ao deslizar o cartão.

Se faltar alguma permissão, a tela do app mostra a seção **Manter ligado**, com um atalho para cada uma:

- **Início automático** (Xiaomi, Redmi e POCO): ache o Feed Exit na lista e ligue. **O HyperOS desliga esta opção toda vez que o app é atualizado**, e o app te avisa quando isso acontece. Com ela ligada, o Android religa o serviço sozinho; sem ela, ele fica parado até você desligar e ligar a chave.
- **Bateria sem restrição:** toque e aceite.
- **Notificações:** para avisar que o Início automático foi desligado ou que o serviço caiu. Com o Início automático desligado, o HyperOS também impede o aviso de queda.

Com a permissão `WRITE_SECURE_SETTINGS`, explicada abaixo, ele se religa sozinho em vez de avisar.

## Se parar de funcionar

A chave da acessibilidade pode continuar ligada com o serviço morto. Aconteceu no meu celular depois de limpar os apps recentes.

1. Abra **Configurações > Acessibilidade > Apps baixados > Feed Exit**.
2. **Desligue** a chave, espere 2 segundos e **ligue** de novo.
3. Repasse a parte [Manter ligado](#manter-ligado), porque uma daquelas opções pode estar desligada.

Com um computador por perto, este comando mostra o estado real:

```bash
adb shell dumpsys accessibility | grep -E "Bound services|Crashed services"
```

O Feed Exit precisa aparecer em `Bound services`. Se estiver em `Crashed services`, desligue e ligue a chave.

Se o serviço está em `Bound services` e o Reels ou o Shorts continua abrindo, o Instagram ou o YouTube mudou as telas. Abra uma issue com a versão do app.

**O app do banco reclamou da acessibilidade?** Em **Apps de banco**, escolha o app. Quando ele abre, o Feed Exit desativa o próprio serviço de acessibilidade por inteiro: ele sai da lista do sistema e não lê nada até você sair do banco. Se o banco reclamar mesmo assim, abra pelo botão **Pausar e abrir**, que desativa antes. Se ainda reclamar, use o banco em um perfil separado, como o **Segundo espaço** do HyperOS.

Para ele se religar sozinho cerca de 1 minuto depois de você sair do banco, dê estas duas permissões uma vez pelo computador. Elas continuam valendo quando o app atualiza. A primeira também permite mudar outras configurações do sistema; o app só a usa para se religar. A segunda mostra qual app está aberto; o app só a usa para perceber que você saiu do banco.

```bash
adb shell pm grant com.feedexit android.permission.WRITE_SECURE_SETTINGS
adb shell appops set com.feedexit GET_USAGE_STATS allow
```

No HyperOS, os comandos só funcionam com **Depuração USB (configurações de segurança)** ligada.

## Como funciona

Um serviço de acessibilidade recebe as mudanças de tela do Instagram, YouTube, TikTok, Kwai, Snapchat, Brave, Chrome, Edge e Vivaldi. Se você escolher apps de banco, recebe também o aviso de que eles abriram e se desliga sem ler a tela.

- **Instagram:** procura o elemento `clips_viewer_view_pager`. Na aba Reels, toca no Início; fora dela, volta. Se o vídeo mostra quem mandou (`sender_username_or_fullname`), ele veio de uma conversa e fica aberto enquanto a opção do app estiver ligada. Na prévia do Explorar, procura o `peek_container`. Com **Só conversas** ligado, toca em `direct_tab` quando outra aba está aberta. No feed, cobre cada `video_container` e, quando você para em um, desliza para depois dele no sentido em que você rolava.
- **YouTube:** procura o elemento `reel_recycler`.
- **Navegadores:** lê a barra de endereço e compara com os padrões de `Enderecos.kt`.

## Limites

- Testei por USB em um celular, um POCO X7 Pro com Android 15: Instagram, YouTube, Brave e Chrome. TikTok, Kwai, Snapchat, Edge e Vivaldi não foram testados.
- O Android não deixa um app remover partes de outro. Por isso os vídeos do feed são cobertos e pulados, não apagados. Uma faixa pode aparecer durante a rolagem e atrás da barra de abas. Vídeo dentro de carrossel não é coberto.
- O vídeo curto pode aparecer por um instante antes de o app sair dele.
- O Instagram e o YouTube podem trocar o nome desses elementos em uma atualização. O comando `adb shell dumpsys activity com.instagram.android` mostra os nomes atuais.

## Compilar por conta própria

Você precisa do JDK 17, do Android SDK (plataforma 37) e de um cabo USB.

### Prepare o celular

1. Abra **Configurações > Sobre o telefone** e toque 7 vezes no número da versão. Em Xiaomi, Redmi e POCO, toque em **Versão do OS**.
2. Abra as **Opções do desenvolvedor** e ligue **Depuração USB**.
3. Em Xiaomi, Redmi e POCO, ligue também **Instalar via USB** na mesma tela.
4. Conecte o cabo e aceite no celular o aviso "Permitir depuração USB?".

### Compile e instale

```bash
git clone https://github.com/obrenoalvim/feed-exit-android
cd feed-exit-android
./gradlew :app:installDebug
```

O Gradle acha o SDK pela variável `ANDROID_HOME` ou por um arquivo `local.properties` com `sdk.dir=/caminho/do/sdk`.

Deixe o celular desbloqueado. Os Xiaomi pedem para você confirmar a instalação e cancelam em poucos segundos. Se aparecer `INSTALL_FAILED_USER_RESTRICTED`, rode o comando de novo e aceite o aviso.

Agora pode desligar a depuração USB e a **Instalar via USB**. O app não precisa delas para rodar.

## Testes

```bash
./gradlew :app:testDebugUnitTest
```

Os testes conferem quais endereços contam como vídeo curto e quando um limite diário acaba. Para ver cada vez que o app age, rode `adb logcat -s FeedExit`.

---

## Perguntas frequentes

**Ele pode mandar o que está na minha tela para alguém?**
O app não tem permissão de internet. Ele guarda no celular só as suas opções, os apps de banco escolhidos e o tempo do dia em cada app com limite. No registro do sistema, anota o nome do app de onde saiu.

**Ele altera o Instagram ou mexe na minha conta?**
Não. Ele usa a mesma ação de voltar que você usaria.

**Precisa de root?**
Não.

## Mais ferramentas do mesmo autor

- [**feed-exit**](https://github.com/obrenoalvim/feed-exit): a extensão para Chrome e Brave, que também esconde os vídeos curtos do feed.
- [**smartPomodoro**](https://github.com/obrenoalvim/smartPomodoro): um Pomodoro que percebe quando você está trabalhando.

## Como contribuir

Achou um bug ou teve uma ideia? Abra uma issue ou um PR. Veja o [CONTRIBUTING.pt-BR.md](CONTRIBUTING.pt-BR.md) e o [changelog](CHANGELOG.md).

## Licença

[MIT](LICENSE)

---

<div align="center">

Se ele devolveu uma noite sua, uma ⭐ ajuda outras pessoas a encontrar o projeto.

<sub>**Topics:** android · kotlin · jetpack-compose · accessibility-service · youtube-shorts · instagram-reels · block-shorts · block-reels · digital-wellbeing · focus · productivity</sub>

</div>
