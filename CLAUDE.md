# Travel Memories

App para guardar viagens: fotos, diário e despesas de cada dia. É um projeto de portefólio que está a ser **refeito de raiz**, com novo design e mais funcionalidades.

Android primeiro, iOS depois. Publicar na Play Store não está nos planos para já.

A **versão antiga** (Android, Fragments e XML, Firebase) está na tag `v1.0` e lê-se com `git show v1.0:app/<ficheiro>`. Serve de referência para as funcionalidades, não para a arquitetura nem para o aspeto.

## Estado atual

**Última atualização:** 2027-01-02

> Escreve o estado, não o histórico. Ao acabar uma tarefa, atualiza a data, tira o que ficou feito e acrescenta o que se descobriu, no mesmo commit. Uma linha por pendente, com o ficheiro e o porquê.

**Em curso:** nada. Estão feitos o ícone, o arranque, as cores das despesas no tema, as transições e os ecrãs "Entrada", "Entrar com email", "Criar conta", "Recuperar acesso" e "As tuas viagens", com os estados deles e respostas ou dados de exemplo. Estão também os ecrãs "Nova viagem" e "Editar viagem", com a foto de capa da galeria ou da câmara, o "Viagem, dia a dia", com o menu e o "Apagar viagem", os separadores "Fotos" e "Despesas", o "Juntar fotos", o "Ver foto", com a legenda, o dia e o remover com "Anular", o "Nova despesa" e o "Editar despesa", e o "Escrever no diário", novo e a editar, com rascunho, todos com o "Anular". Está também o "Perfil", com o aspeto e o idioma a funcionar, o "Apagar conta", o "Editar nome e email" e o "Mudar palavra-passe", com uma conta de exemplo. As viagens ainda só ficam em memória.

**Por fazer:**

- Sentir a vibração num telemóvel, nos pontos em baixo que a pedem: a app já a pede bem, mas no telemóvel de testes a vibração ao toque estava desligada nas definições do sistema, e o Android ignorava-a. Ligá-la antes de testar. Para ver se um pedido foi aceite: `adb shell dumpsys vibrator_manager`, à procura de `travelmemories`.
- Ver num telemóvel os ecrãs de entrar, criar conta e recuperar o acesso, e sentir a vibração quando há um erro. Ver também se, com a conta Google do telemóvel, a palavra-passe se guarda e se preenche: no emulador só se experimentou com um serviço de teste.
- Ver "Viagem, dia a dia" num telemóvel: com fotos reais, a capa a crescer ao abrir e ao voltar (também com o gesto), e a vibração ao apagar. No emulador só se viu com imagens de teste.
- Experimentar "Nova viagem" num Android 7 a 9: as datas dependem do "core library desugaring", e a câmara pede autorização para pôr a foto na galeria (`PhotoPicker.android.kt`).
- Ver "Juntar fotos" num telemóvel: com fotos e câmara reais, muitas de uma vez, e a vibração ao guardar e ao faltar o dia. No emulador só se viu com imagens de teste.
- Quando os dados ficarem guardados, guardar também que já se viu o aviso "As fotos estão só neste telemóvel" (`AppNavigation.kt`): por agora volta a cada arranque.
- Ver o separador "Fotos" num telemóvel: com fotos reais, se desliza sem engasgos com muitas, e como soa no TalkBack. No emulador o resto já se viu, com 188 imagens de teste, mas a fluidez não se consegue avaliar lá.
- Fazer o estado "Fotos em falta", de um telemóvel novo (`Fotos-em-falta` no design), quando houver login e Firestore: por agora, uma foto que falte é um bloco liso (`PhotoMosaic.kt`).
- Ver "Ver foto" num telemóvel: com fotos reais, a foto a crescer e a voltar (também com o gesto), deslizar para os lados e para baixo, e a vibração ao remover. No emulador só se viu com imagens de teste.
- Ampliar a foto com dois dedos em "Ver foto" (`PhotoScreen.kt`): não está no design, e falta decidir como se junta ao deslizar.
- Quando os dados ficarem guardados, apagar ao arrancar as cópias que já não são de nenhuma viagem: se o sistema fechar a app nos 8 segundos do "Anular" (`Removal.kt`), a cópia da foto removida fica esquecida.
- Fazer subir os ecrãs com X, como diz o movimento em `docs/design.md`: por agora entram da direita, como os outros.
- Ver "Editar viagem" num telemóvel (`TripFormScreen.kt`): com uma capa real e uma tirada na câmara, também com o TalkBack e o gesto de voltar. No emulador falta ver o "Anular" depois de mudar as datas, e fotos e rascunhos a mudar de dia (só estão nos testes).
- Ver o separador "Despesas", "Nova despesa" e "Editar despesa" num telemóvel, também com o TalkBack, e sentir a vibração ao guardar, ao remover e quando há um erro. No emulador falta ver: a despesa nova a aparecer no sítio dela, e a barra dos totais ao guardar (só se viu ao remover); a barra do "Anular" a sair ao fim do tempo (`TripExpenses.kt`); rodar o telemóvel com o formulário preenchido ou um painel aberto (`ExpenseScreen.kt`); mudar o dia de uma despesa e guardar; e os títulos dos dias em "Fotos", que ganharam uma folga à direita (`DayTitle`, em `AddPhotosScreen.kt`).
- Ver "Escrever no diário" num telemóvel (`DiaryScreen.kt`): com fotos reais e um texto comprido, também com o TalkBack, e com o gesto de voltar, e sentir a vibração ao guardar, ao remover e quando falta o texto. No emulador falta ver: escrever outro texto no mesmo dia antes de carregar em "Anular" (só está nos testes), rodar com o painel do dia aberto, e o texto novo a aparecer aos poucos, que nas capturas não se percebe.
- Ver o "Anular" de uma foto que fica fora do ecrã, no separador "Fotos": a lista só agora recebe para onde ir (`News`, em `AppNavigation.kt`). Com um texto e com uma despesa já se viu no emulador.
- Quando os dados ficarem guardados, guardar também os rascunhos do diário (`textDraft`, em `TripStore.kt`): por agora perdem-se ao fechar a app, embora o ecrã diga "Rascunho guardado".
- Ver "Perfil" e "Apagar conta" num telemóvel (`ProfileScreen.kt`), também com o TalkBack, e sentir a vibração ao apagar e quando há um erro. No emulador falta ver: o idioma e o aspeto antes do Android 13, onde a linha "Idioma" não aparece e, até ao 11, o arranque segue a cor do telemóvel e não a da app. Também falta ver: "Terminar sessão"; no painel, a falha do servidor e as demasiadas tentativas; apagar até ao fim uma conta Google; a cópia feita ontem; letra aumentada no claro e em inglês; o painel deitado até ao "Cancelar" e com o teclado; o movimento reduzido; e a cor do arranque com o aspeto diferente do do telemóvel.
- Ver no escuro os outros painéis, sobretudo os que chegam ao topo: a linha de cima mudou em todos (`AppSheet.kt`) e só se viu no de apagar a conta.
- Ver "Editar nome e email" e "Mudar palavra-passe" num telemóvel (`EditAccountScreen.kt`, `ChangePasswordScreen.kt`), também com o TalkBack, e sentir a vibração ao guardar e quando há um erro. Ver se, com a conta Google do telemóvel, a palavra-passe nova substitui a antiga. No emulador falta ver: o "Enviar outra vez" do email novo; a falha do servidor e as demasiadas tentativas; "Mudar palavra-passe" em inglês; o painel "Sair sem guardar?" no escuro e com letra grande; os dois ecrãs com o telemóvel deitado, também ao rodar com o formulário preenchido; "Editar nome" (conta Google) no escuro e com letra grande; "Confirma o novo email" no escuro; e, com letra grande, o aviso "Palavra-passe mudada" e o "Recuperar acesso" aberto com a sessão iniciada, que também falta ver a olho com letra normal.
- Confirmar no emulador o que mudou em peças comuns ao fazer esses dois ecrãs: a mensagem de erro a ficar acima do teclado (`AppTextField.kt`) em "Nova viagem", "Nova despesa" e no painel de apagar a conta; a barra do "Anular" (`UndoBar.kt`); e "Recuperar acesso" sem sessão até "Voltar a entrar" (`EmailSentScreen.kt`).
- Decidir o que acontece à cópia que já está no Drive quando se desliga (`DriveCopy.kt`): o "Perfil" diz "As fotos estão só neste telemóvel", mas o "Apagar conta" ainda a menciona.
- Guardar o código do país em cada viagem (`countriesVisited`, em `World.kt`): por agora reconhece-se pelo nome, e quem muda a app para inglês deixa de ver contados os destinos escritos em português.
- Pôr a foto da entrada em `composeResources/drawable/` e usá-la no `WelcomeScreen.kt` e no `SignInScreen.kt`, onde está uma cor lisa à espera dela. A licença tem de dar para um repositório público.
- Tirar o `SampleTrips.kt` quando houver dados: leva as viagens de exemplo, a fila de botões que serve para ver cada estado no telemóvel, o sítio onde ficam as viagens criadas e o `PrepareSamplePhotos`, que com dados a sério apagava as fotos de quem usa a app. Com ele saem as imagens de `composeResources/files/sample/` e o `addSample` do `PhotoStore.kt`. Os dados entram pelo `TripStore.kt`.
- Ligar o Firebase (login e Firestore). O login e o apagar da conta entram pelo `AccessService.kt`, e com ele saem o `SampleAccess.kt` e o `SampleProfile.kt`. Ao apagar, o Firebase pede um login recente, e os textos têm de sair antes da conta, para não ficarem esquecidos. Ao mudar o email (`verifyBeforeUpdateEmail`), ver o que acontece à sessão depois de se abrir o link, e se o "Enviar outra vez" falha por o login já não ser recente. Falta também decidir o que "Terminar sessão" faz ao que ainda não se enviou. Na consola, pôr o mínimo da palavra-passe em 8 caracteres, como na app: por omissão aceita 6. O `README.md` diz que o projeto antigo já não está ativo: confirmar na consola e, se for verdade, criar um novo. O `google-services.json` vai ficar no repositório público, por isso são as regras de acesso do Firestore que protegem os dados.
- Criar a pasta `iosApp/`, num Mac com o Xcode. O `shared/` já tem o ponto de entrada (`MainViewController.kt`). Está parado, porque o Luís não tem Mac: até lá, o código do iOS é só o mínimo para compilar, e as fotos não funcionam (`Photos.ios.kt`). Só aí se fazem o ícone do iOS e o das notificações, que `docs/design.md` descreve.

## Comandos

Em PowerShell, na raiz do projeto. Se o Gradle não encontrar o SDK, abrir o projeto uma vez no Android Studio cria o `local.properties`.

| Para | Comando |
| --- | --- |
| Compilar | `.\gradlew :androidApp:assembleDebug` |
| Instalar no emulador ou telemóvel ligado | `.\gradlew :androidApp:installDebug` |
| Testar | `.\gradlew :shared:testAndroidHostTest` |
| Procurar problemas no Android | `.\gradlew :androidApp:lintDebug` |
| Confirmar que o código partilhado compila para iOS | `.\gradlew :shared:compileKotlinIosArm64` |

## Regras de trabalho

- Falar e escrever em **português europeu**, tratando por "tu".
- **Nunca fazer commit nem push.** Quem os faz é o Luís: enviar os comandos no chat, em PowerShell, um por bloco.
- Trabalha-se na branch `dev`. A `main` fica com a versão estável.
- As mensagens de commit e os pull requests não levam `Co-Authored-By` nem outra assinatura automática.
- Nos comandos, indicar os ficheiros (`git add <ficheiro>`), nunca `git add .`: a pasta `Trabalho/` é só local e não vai para o GitHub.
- Os ficheiros do repositório têm nome em inglês e os comentários são em português europeu. Os do design ficam com os nomes que já têm.
- Cada ficheiro `.kt` começa por uma descrição de uma ou duas frases, com `@author Luís Pereira` e `@updatedAt dd-mm-aaaa`, como no `App.kt`. Quem muda o ficheiro atualiza a data.
- O repositório é público: não pôr dados pessoais, chaves nem palavras-passe em nenhum ficheiro.

## Tecnologia decidida

- Kotlin Multiplatform com Compose Multiplatform, para partilhar o código e os ecrãs entre Android e iOS.
- Firebase **só** para login (email e Google) e textos (Firestore), dentro do plano grátis Spark.
- Não usar Firebase Storage: obriga a ter cartão associado.
- A app tem de funcionar sem internet e sincronizar depois.

## Fotos

- Escolhem-se com o seletor do sistema, sem pedir acesso a toda a galeria.
- A app guarda uma cópia comprimida no telemóvel. A original fica intacta na galeria.
- As fotos tiradas na app também ficam na galeria.
- Cópia de segurança opcional no Google Drive da própria pessoa. Pode ficar para uma segunda fase.
- Remover uma foto na app **nunca** apaga a da galeria. Apaga a cópia da app e a do Drive, e dá para anular.

## Primeira versão

- Tudo o que a app antiga faz, corrigido e a funcionar sem internet.
- Fotos da galeria e da câmara, organizadas por dia.
- Entrar com Google e recuperar a palavra-passe.
- Despesas com moeda e totais por categoria.
- Modo claro e escuro, em português e inglês.

Mais tarde: mapa, localização nas fotos, lembretes, exportar para PDF e viagens partilhadas.

### Erros da versão antiga a não repetir

- A app fecha quando há campos vazios ou falta a foto.
- Apagar uma viagem ou a conta deixa dados esquecidos no Firebase.
- Se o envio de uma foto falha, a pessoa não é avisada.
- As fotos da câmara são sempre rodadas 90 graus.

## Design

Ecrãs (link privado): https://claude.ai/artifact/1JcqybRjvsu7hjPwuzroiJ

A prioridade é ser fácil e agradável de usar. Base: Material 3 Expressive.

Antes de fazer um ecrã, o ícone ou uma animação, ler [`docs/design.md`](docs/design.md): índice dos ecrãs, cores das despesas, estados, movimento e vibração.

**Manter o design arrumado:** um só link, com uma página por zona da app e cada estado (erro, vazio, sem internet) ao lado do seu ecrã, para se ver tudo o que um ecrã precisa antes de o fazer. As alternativas ficam numa página à parte só até se escolher: depois, a escolha escreve-se aqui ou em `docs/design.md` e a página apaga-se.

| Uso | Claro | Escuro |
| --- | --- | --- |
| Fundo | `#D9F0EA` | `#08262A` |
| Superfície dos campos | `#FFFFFF` | `#123539` |
| Cartões e botões secundários | `#F4FBF9` | `#15393D` |
| Texto | `#1B2A28` | `#E4F3F2` |
| Texto secundário | `#3F5551` | `#A3C0BF` |
| Bordas dos campos | `#5F8A82` | `#67949A` |
| Cor principal | `#0B6B66` | `#70DAD3` |
| Texto sobre a principal | `#FFFFFF` | `#04302D` |
| Ação de criar (coral) | `#EC8C6F` | `#EC8C6F` |
| Texto sobre o coral | `#3B1206` | `#3B1206` |
| Erro e remover | `#B3261E` | `#F2B8B5` |
| Gradiente | `#9FE3D3` → `#9ED6F2` | `#166A62` → `#1B5A80` |

- Fundos lisos. O gradiente aparece só na app sem viagens e na capa de uma viagem sem foto.
- Tipos de letra: Bricolage Grotesque nos títulos, Figtree no texto e Satisfy só no nome da app.
- Áreas de toque com 48 dp ou mais. Contraste mínimo de 4,5:1 no texto e 3:1 nas bordas dos campos.
- Textos curtos e claros, e uma ação principal por ecrã.
- Um ecrã só está feito depois de visto a correr, primeiro no emulador e depois num telemóvel: letra normal, letra aumentada com negrito, 360 dp de largura, claro e escuro, e fotos reais (escuras, claras e ao alto). O design só mostra a letra normal, uma largura e ilustrações, por isso as alturas não são fixas: o texto pode ocupar mais linhas e o ecrã desliza, sem cortar nada.

## Manter este ficheiro em dia

É lido inteiro em cada chat: uma linha a mais distrai, e uma linha antiga engana. Não há limite de tamanho: conta se cada linha faz falta e ainda é verdade.

- **Uma linha só fica se mudar o que se faz e se não se perceber ao ler o código.** O porquê de um só ficheiro é um comentário nesse ficheiro.
- **Cada coisa num sítio só.** O que já se fez está no `git log`. Um assunto comprido, que só interessa a algumas tarefas, vai para um ficheiro em `docs/`, e aqui fica o link e quando o ler.
- **Diz-se a regra e a razão numa frase**, sem contar como se descobriu. Quem muda uma regra apaga a antiga.
- **Quem mexe num assunto relê a secção dele** e, no mesmo commit, corrige ou tira o que deixou de ser verdade.
- **Ao lançar uma versão, confirmam-se no código as secções do que mudou** desde a anterior (`git diff --stat <versão anterior>...HEAD`), porque uma mudança pode desatualizar uma linha de outro assunto. Saem também os pendentes resolvidos. Um pendente parado há duas versões leva-se ao utilizador: faz-se ou sai.
- Cortar uma regra ou uma decisão do utilizador pede o sim dele. Encurtar sem mudar o sentido, não.

## Mudar de chat

O Claude avisa quando for altura de passar para um chat novo e vazio: ao fechar uma tarefa, nunca a meio, quando a conversa já vai longa ou a tarefa seguinte não precisa dela. Antes de avisar, grava no Estado atual o que o chat novo precisa de saber e deixa a primeira mensagem pronta a colar. Tudo o que ficou por ver ou por testar também se grava lá, porque o que só se diz no chat perde-se.
