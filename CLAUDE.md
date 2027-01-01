# Travel Memories

App para guardar viagens: fotos, diário e despesas de cada dia. É um projeto de portefólio que está a ser **refeito de raiz**, com novo design e mais funcionalidades.

## Estado

- O código em `app/` é a **versão antiga** (Android, Fragments e XML, Firebase). Serve de referência para as funcionalidades, não para a arquitetura nem para o aspeto.
- O design novo está desenhado (14 ecrãs, claro e escuro) e aguarda aprovação final. Confirmar com o Luís antes de começar o código novo.
- Android primeiro, iOS depois. Publicar na Play Store não está nos planos para já.

## Regras de trabalho

- Falar e escrever em **português europeu**, tratando por "tu".
- **Nunca fazer commit nem push.** Quem os faz é o Luís: enviar os comandos no chat, em PowerShell, um por bloco.
- As mensagens de commit e os pull requests não levam `Co-Authored-By` nem outra assinatura automática.
- Nos comandos, indicar os ficheiros (`git add <ficheiro>`), nunca `git add .`: a pasta `Trabalho/` é só local e não vai para o GitHub.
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

## Comandos

Por preencher quando existir a base da app nova.
