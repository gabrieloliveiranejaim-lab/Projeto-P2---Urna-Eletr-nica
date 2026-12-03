# Projeto 2: Urna eletrônica (Entrega 4: Versão final)

Simulação de uma eleição em Java, com **telas (Swing)**, **banco de dados SQLite** e
**boletim de urna em arquivo TXT**. Os eleitores votam em candidatos usando uma urna,
cada pessoa só pode votar uma vez, e o **voto é secreto**: depois de votar, ninguém
consegue saber em quem a pessoa votou.

**Integrantes:** Gabriel Oliveira Nejaim  Pedro Gabriel Ferreira de Souza Victor Vinicius Andrade Santana 



## Telas

| Tela | O que faz |
|---|---|
| Menu principal | Cadastrar eleitor, candidato e urna; Votar; Encerrar urna / Apuração; Sair |
| Cadastros | Três abas (Eleitor, Candidato, Urna) |
| Identificação | Escolhe a urna e identifica o eleitor por título ou CPF |
| Votação | Campo do número, candidato escolhido na tela e botões **Confirma**, **Corrige** e **Branco** |
| Apuração | Encerra a urna e mostra os votos de cada candidato, brancos, nulos, total geral, **porcentagem e vencedor**, e gera o boletim TXT |

Os erros aparecem em caixas de mensagem e o programa continua funcionando.



## Como rodar

Precisa do **JDK** e do driver do SQLite (`.jar`) dentro da pasta `driver/` (veja
`driver/README.md`). Na pasta do projeto:

Windows:
```
mkdir out
javac -encoding UTF-8 -d out -sourcepath src src\app\Main.java
java -cp "out;driver\*" app.Main
```

Linux / Mac:
```
mkdir -p out
javac -encoding UTF-8 -d out -sourcepath src src/app/Main.java
java -cp "out:driver/*" app.Main
```

Na primeira execução o programa cria `banco/urna.db` e as tabelas. Nas seguintes, lê o
que já estiver lá. Os boletins saem na pasta `boletins/`.

A versão de console da Entrega 3 continua disponível (`app.MainConsole`): troque `app.Main`
por `app.MainConsole` no comando `java` (e compile `src/app/MainConsole.java` em vez de `Main.java`).

## Roteiro rápido de uso

1. **Cadastrar candidato** (pelo menos dois) e **eleitor** (os candidatos também votam).
2. **Cadastrar urna**: escolha a seção e os candidatos que concorrem nela.
3. **Votar**: escolha a urna, identifique o eleitor, digite o número e aperte **Confirma**
   (ou use **Branco**; **Corrige** apaga a escolha). Número que não existe vira voto nulo, com aviso.
4. **Encerrar urna / Apuração**: encerre a urna para ver o resultado e gerar o boletim.

## Organização em camadas (pacotes)

| Pacote | Responsabilidade | Principais classes |
|---|---|---|
| `modelo` | Regras e dados do problema | `Pessoa`, `Eleitor`, `Candidato`, `Urna` (com `Voto` interno), `TipoVoto` e as exceções |
| `dao` | Gravar e ler: banco SQLite e boletim TXT | `BancoDados`, `Boletim` |
| `servico` | Junta o modelo e o banco; é o que as telas usam | `Sistema` |
| `gui` | Telas Swing | `JanelaPrincipal`, `PainelMenu`, `PainelCadastros`, `PainelIdentificacao`, `PainelVotacao`, `PainelApuracao` |
| `app` | Ponto de partida | `Main` (telas) e `MainConsole` (console) |

## Banco de dados

Tabelas: `eleitor`, `candidato`, `urna`, `urna_candidato` e `voto` (veja `urna_eletronica.sql`).
O `ja_votou` fica em `eleitor`. A tabela `voto` só tem `id`, `urna_id`, `tipo` e `candidato_id`
(vazio em branco e nulo): **nenhuma coluna diz quem votou**.

## Regras

- **RN2.1** cada eleitor vota no máximo uma vez (campo `ja_votou`, também garantido pelo banco).
- **RN2.2** voto secreto: nenhuma ligação entre voto e eleitor.
- **RN2.3** urna encerrada não aceita voto.
- **RN2.4** o `Voto` só é criado dentro da `Urna` (classe interna com construtor `private`).
- **RN2.5** gravar o voto e marcar `ja_votou` acontecem juntos, na mesma transação.
- **RN2.6** só eleitor cadastrado vota e só candidato ligado à urna aparece nela.
- **RF2.7 (extra)** a porcentagem de cada candidato é calculada sobre o **total geral** de votos
  da urna (candidatos + brancos + nulos). Em caso de empate, a tela mostra todos os empatados.
