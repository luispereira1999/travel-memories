# Design: ecrãs, ícone, cores das despesas, estados e movimento

Ler ao fazer um ecrã, o ícone ou uma animação. As cores de base, as letras e as regras gerais ficam no `CLAUDE.md`.

## Ecrãs

Estão no link do `CLAUDE.md`, com uma página por zona da app. Cada ecrã é o ficheiro `project/<nome>.dc.html`, e o modo escuro é `project/<nome>-escuro.dc.html`. Antes de fazer um ecrã, ler também os estados dele.

| Página | Ecrã | Ficheiro | Estados e ecrãs ligados |
| --- | --- | --- | --- |
| Entrar e conta | Entrada | `Main` | |
| | Entrar com email | `Entrar` | dados errados: `Entrar-erro`; sem internet, igual em criar conta e recuperar: `Entrar-sem-internet` |
| | Criar conta | `Criar-conta` | erros nos campos: `Criar-conta-erro` |
| | Recuperar acesso | `Recuperar` | email enviado: `Recuperar-enviado` |
| | Perfil | `Perfil` | apagar conta: `Apagar-conta` |
| | Editar nome e email | `Editar-conta` | email diferente, que pede a palavra-passe: `Editar-conta-email`; erros nos campos: `Editar-conta-erro`; link enviado: `Editar-conta-enviado`; conta Google: `Editar-conta-google` |
| | Mudar palavra-passe | `Mudar-palavra-passe` | erros nos campos: `Mudar-palavra-passe-erro`; atual errada: `Mudar-palavra-passe-errada`; feito, de volta ao perfil: `Palavra-passe-mudada` |
| Viagens | As tuas viagens | `Viagens` | sem nenhuma a decorrer: `Viagens-proximas`; mais viagens por fazer: `Viagens-varias-proximas`; vazio: `Sem-viagens`; `A-carregar`; `Sem-internet` |
| | Nova viagem | `Nova-viagem` | acabada de abrir: `Nova-viagem-vazia`; erros nos campos: `Nova-viagem-erro`; juntar cidade: `Nova-viagem-cidade`; datas: `Nova-viagem-datas`; moeda: `Nova-viagem-moeda`; com foto: `Nova-viagem-capa`; sair: `Nova-viagem-sair`; editar: `Editar-viagem`; datas que deixam dias de fora: `Editar-viagem-dias` |
| Dentro da viagem | Viagem, dia a dia | `Viagem` | dia vazio: `Viagem-dia-vazio`; menu: `Menu-viagem`; `Apagar-viagem` |
| | Escrever no diário | `Diario` | acabado de abrir: `Diario-vazio`; guardar sem texto: `Diario-erro`; dia que já tem texto: `Diario-dia-com-texto`; editar: `Editar-texto`; removido, com "Anular": `Texto-removido` |
| | Despesas | `Despesas` | ainda sem despesas: `Despesas-vazia`; várias moedas: `Despesas-moedas` |
| | Nova despesa | `Nova-despesa` | acabada de abrir: `Nova-despesa-vazia`; erros: `Nova-despesa-erro`; moeda: `Nova-despesa-moeda`; dia: `Nova-despesa-dia`; sair: `Nova-despesa-sair`; editar: `Editar-despesa`; removida, com "Anular": `Despesa-removida` |
| Fotos | Juntar fotos | `Fotos` | acabado de abrir: `Fotos-vazia`; `Fotos-a-preparar`; dia e legenda de uma foto: `Fotos-foto`; um dia para várias: `Fotos-dia`; falta o dia ao guardar: `Fotos-sem-dia`; fotos que falharam: `Fotos-falha`; sair: `Fotos-sair`; aviso depois de guardar: `Aviso-copia` |
| | Fotos da viagem | `Fotos-viagem` | ainda sem fotos: `Fotos-viagem-vazia`; removida, com "Anular": `Foto-removida`; telemóvel novo: `Fotos-em-falta` |
| | Ver foto | `Foto` | sem legenda: `Foto-sem-legenda`; foto deitada: `Foto-deitada`; escrever a legenda: `Foto-legenda`; mudar o dia: `Foto-dia`; removida, com "Anular" no dia a dia: `Viagem-foto-removida` |
| Ícone e arranque | Ícone | `Icone`, só um | |
| | Arranque | `Arranque` | |

## Ícone e arranque

- O desenho está em [`icon.svg`](icon.svg), já nas medidas do ícone adaptável (108 x 108, dentro da zona segura). É um só caminho com a regra `evenodd`: o avião é um buraco no carimbo. Está centrado pelo peso do desenho, não pela caixa à volta: não o voltar a centrar.
- Android: fundo `#0B6B66` e carimbo branco. O mesmo carimbo, sem o fundo, serve de `monochrome`.
- iOS: só os 72 x 72 do centro, para o carimbo não ficar pequeno, em quadrado e sem cantos redondos, porque o sistema corta-os.
- Notificações: só o avião. Nesse tamanho, o carimbo não se percebe.
- Arranque: carimbo parado, na cor principal, sobre o fundo da app. Sem animação, para não atrasar a entrada.

## Cores das despesas

Dez cores não se distinguem entre si, sobretudo para quem é daltónico. Por isso há cinco grupos com cor fixa, e o ícone e o nome distinguem a categoria.

| Grupo | Categorias | Claro | Escuro |
| --- | --- | --- | --- |
| Alojamento | Alojamento | `#007E62` | `#12B3A2` |
| Alimentação | Alimentação | `#B8730A` | `#C98F24` |
| Transporte | Transporte | `#2C84D4` | `#4E8FDD` |
| Atividades | Arte, Lazer, Desporto, Educação | `#B5489F` | `#B0529E` |
| Outras | Saúde, Presentes, Outro | `#5E7370` | `#8FA5A1` |

- Ícone sobre a cor: `#FFFFFF` no claro, `#06201E` no escuro.
- Cada grupo tem também uma forma: pentágono no Alojamento, bolacha na Alimentação, quatro pontas no Transporte, quadrado redondo nas Atividades e círculo nas Outras.
- A barra mantém sempre a ordem da tabela, com um espaço entre partes. O nome e o valor de cada grupo estão sempre à vista, e as partes a zero não aparecem.
- O coral fica só para criar e para o que é de agora: o dia de hoje e a viagem a decorrer. A única exceção é a bolacha da inicial, no "Perfil".

## Outras cores

O que os ecrãs precisam e a tabela do `CLAUDE.md` não tem. Estão todas em `Color.kt`.

| Uso | Claro | Escuro |
| --- | --- | --- |
| Texto e desenhos sobre o gradiente | `#08343F` | `#EAF8F8` |
| Texto e desenhos sobre a foto da entrada | `#0E3B42` | `#FFFFFF` |
| Aviso de sem internet: fundo e texto | `#C3E6F7` e `#0B4258` | `#184B5E` e `#CDEBF7` |
| Blocos a carregar | `#BFE2DA` | `#235055` |
| Barras dentro de um bloco a carregar | `#F4FBF9` | `#15393D` |
| Véu entre uma foto de capa e o texto branco | `#082228`, de 66% no topo do texto a 94% no fundo | igual |

## Estados

- **Remover uma foto, uma despesa ou um texto:** sai logo, sem perguntar, e aparece "Anular" durante 8 segundos, ou mais se o sistema pedir mais tempo para ler. Só depois se apagam as cópias da app e do Drive.
- **Apagar uma viagem ou a conta:** pergunta sempre e diz o que desaparece. Quem entrou com Google confirma com o Google em vez da palavra-passe. Sem cópia no Drive, essa parte não aparece.
- **Erros nos campos:** só ao carregar no botão, junto ao campo, a dizer como resolver. O erro sai quando a pessoa corrige.
- **Entrar:** a mensagem nunca diz se o email existe, nem ao entrar nem ao recuperar o acesso.
- **Sem internet:** só o aviso discreto. Nada fica bloqueado, exceto entrar, criar conta, recuperar o acesso, editar a conta, mudar a palavra-passe e apagar a conta. Em todos, o aviso diz "Sem internet. Liga-te para continuares." e o botão continua ativo, para se poder tentar outra vez.
- **A carregar:** só na primeira entrada num telemóvel novo, e só se demorar mais de 300 ms.
- **Ordem das viagens:** a decorrer, próximas, anteriores. Sem nenhuma a decorrer, a próxima ocupa o lugar grande.
- **Mais viagens por fazer:** as que não cabem no lugar grande ficam em "Próximas viagens", por cima das anteriores, duas a duas e em capas pequenas.
- **Só com viagens anteriores:** o design não tem este caso. Por agora mostra-se só a grelha, sem o lugar grande.
- **Mais de três viagens anteriores:** as três mais recentes ficam como no design; as outras seguem por baixo, duas a duas, em capas pequenas.
- **Letra grande e desenhos:** o texto nunca fica por cima de um desenho. O cartão cresce; na app sem viagens, o desenho encolhe e, se não couber, desaparece.
- **Fotos só neste telemóvel:** o aviso aparece uma vez, depois de guardar as primeiras fotos. Se o Google Drive ainda não existir nessa versão, fica só o aviso, com "Percebi".

### Mensagens ao entrar, criar conta e recuperar

Uma mensagem de campo fica por baixo dele. As que não são de nenhum campo ficam por cima do botão.

| Caso | Onde | Mensagem |
| --- | --- | --- |
| Nome vazio | Criar conta e editar, no nome | Escreve o teu nome. |
| Email vazio | Os três e editar, no email | Escreve o teu email. |
| Email mal escrito | Os três e editar, no email | Confirma o email, por exemplo nome@exemplo.pt. |
| Palavra-passe vazia | Entrar, editar, mudar e apagar conta, na palavra-passe | Escreve a palavra-passe. |
| Palavra-passe vazia ou curta | Criar conta, na palavra-passe; mudar, na nova | Usa 8 caracteres ou mais. |
| Dados errados | Entrar, na palavra-passe | O email ou a palavra-passe não estão certos. |
| Email já usado | Criar conta, no email | Já há uma conta com este email. Entra ou usa outro. |
| Palavra-passe errada | Editar, mudar e apagar conta, na palavra-passe | A palavra-passe não está certa. |
| Falha do servidor | Todos, por cima do botão | Não foi possível ligar ao servidor. Tenta daqui a pouco. |
| Demasiadas tentativas | Todos, por cima do botão | Demasiadas tentativas. Espera uns minutos e tenta outra vez. |

- **Mínimo de 8 caracteres:** só ao criar conta e na palavra-passe nova. Nos outros casos, basta estar preenchida.
- **A enviar:** o botão mostra um indicador e diz "A entrar…", "A criar conta…" ou "A enviar…". Não aceita outro toque. Com o movimento reduzido fica só o texto.
- **Enviar outra vez:** passa a "Email enviado" e fica parado 30 segundos.
- **Foto de "Entrar":** fica com a altura que o formulário deixa livre. Se for pouca, com letra grande ou teclado aberto, desaparece.

### Perfil e Apagar conta

- **Viagens e países:** contam todas as viagens, mas só os países das que já começaram. Um destino que não é um país, como "Açores", não conta. Sem nenhum país, ficam só as viagens.
- **Nome comprido ou letra grande:** o nome e o email passam para baixo da inicial, para nenhuma palavra se partir.
- **Cópia no Google Drive:** se a app ainda não a tiver, a parte dela não aparece. Desligada, diz "As fotos estão só neste telemóvel".
- **Aspeto:** muda logo e fica guardado. "Automático" segue o telemóvel. Se as três palavras não couberem lado a lado, ficam umas por baixo das outras.
- **Idioma:** abre a página do idioma da app nas definições do sistema. Só existe a partir do Android 13: antes disso, a linha não aparece e a app segue o telemóvel.
- **Quem entrou com Google:** não vê "Mudar palavra-passe" e, ao apagar a conta, lê "A seguir, confirmas com a tua conta Google."
- **O que desaparece:** só se diz o que a conta tem. Sem nada, fica só "Não dá para anular."
- **A apagar:** o botão diz "A apagar…" e o painel não se fecha. As viagens e as fotos da app só se apagam depois de o servidor confirmar, e depois volta à entrada.
- **Mensagens:** as de "Entrar". A de sem internet fica por cima do campo.

### Editar nome e email, e Mudar palavra-passe

- **Só o nome:** guarda logo, sem palavra-passe, e volta ao perfil. Sem nada mudado, o botão só volta.
- **Email diferente:** aparecem a explicação do link e a palavra-passe. Saem se o email voltar a ser o da conta.
- **O email só muda quando se abre o link** enviado para o novo. É assim no Firebase, que também não diz se o email já tem conta: por isso o ecrã diz "Se … estiver livre", e não há erro de email já usado. Até lá, o perfil mostra o antigo.
- **Conta Google:** só se muda o nome, e o título é "Editar nome". O email está em texto, sem campo.
- **Sair de editar:** só pergunta se alguma coisa mudou. De mudar a palavra-passe, nunca pergunta.
- **A enviar:** "A guardar…" e "A mudar…". Não se sai a meio, para não ficar a dúvida do que mudou.
- **Mudar palavra-passe:** abre com o teclado na atual. Não se repete a nova, porque o olho deixa vê-la.
- **"Esqueci-me da palavra-passe":** abre "Recuperar acesso" com o email da conta, e no fim volta ao perfil.
- **Ao mudar:** volta ao perfil, com "Palavra-passe mudada" durante 4 segundos, ou mais se o sistema pedir.

### Nova viagem

- **Destino:** texto livre. O visto só aparece quando é um país conhecido, e é daí que vem a moeda sugerida. Nos outros casos sugere-se a moeda do telemóvel.
- **Datas:** um só calendário para o início e o fim, para o fim nunca ficar antes do início. Uma viagem de um dia é válida, e basta tocar nesse dia. O lápis deixa escrever as datas, que é mais rápido numa viagem antiga. Com o telemóvel deitado o calendário não cabe, e ficam só os campos para escrever.
- **Mensagens:** "Escreve o destino, por exemplo Japão." e "Escolhe as datas da viagem."
- **Capa:** opcional. Trocar ou retirar é logo e sem "Anular", porque ainda nada se guardou e a original está na galeria. Se a foto nova falhar, fica a anterior. Uma foto já conta como alguma coisa preenchida.
- **Capa a preparar:** passados 300 ms aparece "A preparar a foto…". Quem carregar logo em "Criar viagem" espera por ela no botão, e se falhar a viagem não se cria sem a pessoa saber.
- **Mensagens da capa**, por baixo dela: "Não foi possível usar esta foto. Escolhe outra.", "Não foi possível abrir a câmara. Escolhe uma foto da galeria." e, sem ser um erro, "A foto fica na viagem, mas não foi possível guardá-la na galeria."
- **Aviso "Fotos só neste telemóvel":** não aparece com a capa, só em "Juntar fotos".
- **Cidades:** o "+" abre um campo por baixo das que já lá estão. Depois de juntar uma, fica aberto para a seguinte e fecha-se ao sair dele vazio. Uma cidade escrita e por juntar também entra na viagem.
- **Moeda:** quem escolhe outra fica com ela, mesmo que mude o destino. Escolher a sugerida volta a seguir o destino.
- **Sair:** só pergunta se houver alguma coisa preenchida. O gesto de voltar faz o mesmo que o X.
- **Botão "Criar viagem":** na cor principal. O coral fica no botão que abre o ecrã.
- **Ao criar:** volta a "As tuas viagens", onde a viagem nova aparece no sítio dela.

### Editar viagem

É o formulário de "Nova viagem" já preenchido, com as mesmas mensagens. Só muda isto:

- **Dias fora das datas novas:** nada se apaga. Se tiverem fotos, texto, rascunho ou despesas, ao guardar pergunta-se antes, com o que lá está e duas opções: "Guardar e mudar de dia" e "Escolher outras datas".
- **Para onde vão:** para o dia mais próximo. Se as datas novas não têm nenhum dia em comum com as antigas, mantêm o número: o dia 3 continua no dia 3 ou, se já não existir, no último. Uma foto tirada noutro dia da viagem volta a esse dia.
- **Dois textos no mesmo dia:** ficam os dois, um por baixo do outro, também nos rascunhos.
- **Capa:** a antiga só se apaga depois de guardar.
- **Moeda:** não muda com o destino, porque trocar "Japão" por "Tóquio" passava a viagem para outra moeda.
- **Sair:** só pergunta se alguma coisa mudou.
- **Ao guardar:** volta à viagem.

### Viagem, dia a dia

- **Dia em que abre:** hoje. Se a viagem não está a decorrer, o primeiro dia.
- **Cidade do dia:** "Hoje em Roma" só quando a viagem tem uma cidade. Com várias, a app não sabe em qual se esteve, e fica "Hoje".
- **Linha dos dias:** o dia escolhido é uma bolacha, em coral se for hoje e na cor principal nos outros. Hoje mantém o contorno coral quando se está a ver outro dia. O escolhido fica sempre inteiro à vista.
- **Dias que ainda não chegaram:** também dá para juntar, por exemplo um hotel já pago.
- **Dia vazio:** "O que não queres esquecer de hoje?" ou, nos outros dias, "O que não queres esquecer deste dia?".
- **Fotos do dia:** uma ocupa a largura toda e duas ficam lado a lado. Com mais de três, a terceira diz quantas faltam, por exemplo "+2".
- **Despesas do dia:** um total por moeda, sem converter, com a da viagem primeiro. Tocar abre o separador "Despesas".
- **Apagar viagem:** o título é "Apagar a viagem “Itália”?", com aspas, porque "a Itália" não serve para todos os destinos. Só se diz o que a viagem tem, e a capa conta como foto.
- **Horas e bateria:** têm um véu da cor do fundo por trás, para se lerem sobre qualquer capa.
- **Letra grande:** os separadores perdem o desenho e, na barra de baixo, o desenho passa para cima do texto.

### Juntar fotos

- **Dia de cada foto:** o da data dela. Uma foto tirada na hora vai para hoje ou, se a viagem não está a decorrer, para o dia que estava à vista.
- **Sem data ou fora das datas da viagem:** ficam num cartão coral, no fim. "Escolher" dá o mesmo dia a todas, e tocar numa muda só essa.
- **Título:** "7 fotos, já por dias". Se nenhuma ficou arrumada, "3 fotos por arrumar".
- **Ordem:** os dias do mais recente para o mais antigo e, em cada dia, as fotos pela hora. Veem-se todas, com as que passam de três em filas por baixo.
- **Escolher mais:** até 50 de cada vez. Uma foto já escolhida não se repete.
- **Dia e legenda:** o que se muda fica logo, sem ser preciso carregar em "Pronto". "Retirar foto" é logo e sem "Anular", como na capa de "Nova viagem".
- **Guardar:** só quando todas têm dia. Se ainda houver fotos a preparar, o botão espera por elas, e se alguma falhar não se guarda sem a pessoa saber.
- **Fotos que falharam:** o aviso fica no topo e as outras seguem.
- **Foto tirada que não chegou à galeria:** a nota por cima do botão passa a dizê-lo, e ao sair avisa-se que se perde.
- **Sair:** só pergunta se houver fotos.
- **Ao guardar:** volta à viagem, no dia que estava à vista. Se esse não recebeu fotos, no primeiro que recebeu.

### Fotos da viagem

- **Cabeçalho:** só "Dias" tem a capa. "Fotos" e "Despesas" têm o cabeçalho pequeno, que desliza com o resto.
- **Dias:** só os que têm fotos, do mais recente para o mais antigo. A capa não entra, porque não é de nenhum dia.
- **Filas:** de três fotos, ou de duas para nenhuma ficar sozinha: 4 são 2 + 2, e 7 são 3 + 2 + 2. Com três ou mais, o dia mais recente abre com uma foto grande.
- **Juntar fotos:** uma foto tirada na hora, numa viagem que não está a decorrer, vai para o dia escolhido em "Dias". Ao guardar, a lista vai para o dia que recebeu fotos.
- **Ao voltar de "Ver foto":** a lista só se mexe se a última foto vista não estiver à vista.
- **Anular:** a barra fica por baixo do botão "Juntar fotos", e a lista vai até à foto que voltou.

### Despesas

- **Total:** tudo o que se gastou, também o que já está pago para dias que não chegaram. Diz "Gastaste até agora", "Já gastaste" antes da viagem e "Gastaste nesta viagem" depois dela.
- **Média:** só com os dias que já chegaram, para um hotel pago para amanhã não a fazer subir. Não aparece antes da viagem nem no primeiro dia.
- **Várias moedas:** não se convertem. O valor grande, a média e a barra são da moeda da viagem ou, sem despesas nela, da primeira que houver. As outras aparecem por baixo do total, em cada grupo e em cada dia.
- **Grupos:** em duas colunas ou, se um nome e o valor não couberem, numa só.
- **Lista:** os dias do mais recente para o mais antigo, com a data por extenso, como nas fotos. Em cada dia, a última despesa que se juntou fica em cima.
- **Sem descrição:** o nome da categoria passa a título.
- **Letra grande:** o valor de cada despesa passa para baixo do nome.

### Nova despesa e Editar despesa

- **Ao abrir:** uma despesa nova abre com o teclado no valor e no dia escolhido em "Dias". Ao editar, o teclado fica fechado.
- **Valor:** aceita vírgula ou ponto e só as casas decimais da moeda. Se for comprido, encolhe para se ver inteiro.
- **Moeda:** a da viagem, até se escolher outra. Muda só nesta despesa.
- **Categoria:** nenhuma vem escolhida, para não se guardar a errada sem dar por isso. Só a escolhida tem cor e forma. Ficam quatro por linha ou, com letra grande, as que couberem.
- **Dia:** qualquer um da viagem, também os que ainda não chegaram.
- **Mensagens:** "Escreve o valor, por exemplo 14,50.", "Escolhe uma categoria." e, ao mudar para uma moeda com menos casas decimais, "Esta moeda não tem cêntimos. Escreve um valor inteiro." ou "Esta moeda só tem 2 casas decimais."
- **Ao guardar:** volta à viagem, e a lista vai até à despesa se ela não estiver à vista. Ao editar, mantém o lugar que tinha, a não ser que mude de dia.
- **Remover:** só ao editar, no caixote do lixo. Volta à viagem, com "Despesa removida" e o "Anular". Só há um "Anular" de cada vez, seja de uma foto, de uma despesa ou de um texto.
- **Sair:** só pergunta se alguma coisa mudou.

### Escrever no diário

- **Um texto por dia:** se o dia já tem texto, o botão "Texto" abre-o para editar.
- **Ao abrir:** um texto novo abre com o teclado. Ao editar, o teclado fica fechado.
- **Campo:** enche a altura livre e cresce com o texto. Quem desliza é o ecrã, e o "Guardar" fica sempre à vista.
- **Sair:** nunca pergunta. O que não se guardou fica em rascunho no dia em que se abriu, e a viagem mostra o texto antigo até se guardar. O aviso do rascunho só aparece com alterações por guardar e, ao editar, traz "Repor o texto guardado".
- **Mudar para um dia que já tem texto:** o novo fica por baixo do que lá está, e o ecrã avisa antes de se guardar.
- **Guardar vazio:** num texto novo, "Escreve alguma coisa. Uma frase chega." Ao editar, é o mesmo que remover.
- **Fotos deste dia:** as do dia escolhido, só para ver. O "+" abre "Juntar fotos" e volta ao texto.
- **Ao guardar:** a viagem abre no dia do texto e mostra-o.
- **Anular:** repõe o texto e o rascunho. Se entretanto se escreveu outro nesse dia, ficam os dois.

### Ver foto

- **Ordem:** as fotos da viagem toda, com os dias do mais recente para o mais antigo e, em cada dia, pela hora.
- **Foto:** enche o espaço se perder até um quinto. Se perder mais, como uma deitada ou uma captura de ecrã, vê-se inteira sobre a cor dos blocos a carregar.
- **Texto:** a legenda é o título. Sem ela, é a data. A hora só aparece se for do dia em que a foto está.
- **Mudar dia:** o dia em que se toca fica logo, e a foto continua à vista. A legenda guarda-se ao fechar o painel, seja como for.
- **Remover:** volta à viagem, e o "Anular" fica por cima da barra de baixo. Remover outra foto acaba com o "Anular" da primeira.
- **Ao voltar:** a viagem fica no dia da última foto vista. Uma foto que não cabe na grelha do dia desvanece em vez de encolher.
- **Telemóvel deitado:** a foto fica à esquerda, e o texto e os botões à direita.

## Movimento

Mostra de onde as coisas vêm e para onde vão. Nunca faz esperar: a pessoa pode tocar a meio. O ressalto do Material 3 Expressive fica só para coisas pequenas, nunca para ecrãs inteiros.

| Quando | O que acontece | Duração |
| --- | --- | --- |
| Abrir um ecrã (Android) | O novo aparece e desliza 24 dp da direita; o antigo desvanece. Substitui os 700 ms de origem. | 300 ms |
| Voltar (Android) | O contrário, mais rápido. O gesto de voltar do sistema continua a funcionar. | 220 ms |
| Abrir e voltar (iOS) | Fica o deslize de origem, que é o habitual no iPhone. | 500 ms, já existe |
| Ecrãs com X, de criar e editar | Sobem 48 dp a aparecer; ao fechar, descem. | 300 e 200 ms |
| Abrir uma viagem | A capa do cartão cresce até ser o topo da viagem. O resto aparece a seguir. | 400 ms |
| Abrir uma foto | A foto cresce a partir da grelha e volta ao mesmo lugar. Desliza-se para os lados para mudar de foto e para baixo para fechar. | 350 ms |
| Mudar de separador | O fundo muda de forma e de cor; o conteúdo troca a desvanecer, sem deslizar. | 200 ms |
| Remover uma foto | Encolhe um pouco e desvanece, as outras fecham o espaço e sobe o "Anular". | 150 + 250 ms |
| Anular | A foto volta ao mesmo lugar. | 250 ms |
| Guardar algo novo | O ecrã fecha e o item novo aparece no sítio dele. | 250 ms |
| Barra das despesas | Ajusta-se quando um valor muda. Não se anima ao abrir o ecrã. | 300 ms |
| A carregar | Os blocos pulsam devagar entre 100% e 60%. | 1000 ms |

- Usar elementos partilhados (`SharedTransitionLayout`) na capa e na foto. Testar num iPhone antes de dar por feito.
- Com o movimento reduzido no sistema, tudo troca logo, os blocos não pulsam e nenhuma informação depende da animação.

### Vibração

| Quando | Tipo no Compose |
| --- | --- |
| Guardar viagem, fotos, despesa, texto, nome, email ou palavra-passe | `Confirm` |
| Remover, e apagar uma viagem ou a conta | `ContextClick` |
| Erro ao carregar no botão | `Reject` |

Só se sente com a vibração ao toque ligada nas definições do telemóvel. A app respeita essa escolha e não a contorna.

Em mais lado nenhum: se tudo vibra, deixa de dizer alguma coisa.

## Para depois

- Avião a percorrer o tracejado ao criar uma viagem, uma só vez e em menos de 1 segundo.
- Carimbo por país no perfil, resumo da viagem para partilhar e "Há um ano estavas em…".
