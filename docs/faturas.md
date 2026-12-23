# Importar fatura com IA

Na aba **Orçamento**, escolha **Importar fatura com IA**. Entre com sua conta
Google, informe o mês de vencimento e o nome do cartão, selecione um PDF de até
10 MB e autorize o envio. Não é necessário informar uma chave pessoal Gemini.

O PDF completo, inclusive dados pessoais e financeiros, é enviado ao Google
Gemini por meio do Firebase AI Logic. Consulte as condições, a política de dados e os custos do projeto
antes de autorizar: dependendo do plano, o Google pode usar os dados para
melhorar seus produtos.

Revise o valor total e cada parcela comparando com a fatura. É possível
corrigir, adicionar ou remover parcelas antes de confirmar. O total é lançado
uma única vez no mês escolhido; as parcelas restantes geram previsões nos meses
seguintes, sem incluir novas compras, juros ou outros valores futuros.

Use sempre o mesmo nome para o mesmo cartão. Ao confirmar outra fatura desse
cartão, o valor do mês substitui a previsão ou fatura existente e as previsões
anteriores para meses futuros são recalculadas. Faturas confirmadas e previsões
de faturas mais recentes são preservadas. Despesas manuais não são removidas;
evite cadastrar a mesma fatura manualmente e por importação.

## Gastos Cartão

Na aba **Gastos Cartão**, cadastre cada cartão com os dias de fechamento e
vencimento e informe as compras pelo valor total, data e número de parcelas.
O valor é dividido em centavos entre as parcelas; eventuais centavos restantes
são atribuídos às primeiras. Compras feitas no dia do fechamento entram na
fatura que fecha nesse dia; compras posteriores entram na próxima. Se o
vencimento for posterior ao fechamento, ocorre no mesmo mês; caso contrário,
no mês seguinte. Dias que não existem no mês usam o último dia daquele mês.
As parcelas aparecem nas despesas e no saldo do mês de vencimento, e a visão
geral mostra o total mensal de cada cartão.

Para cadastrar várias compras no mesmo cartão, escolha **Importar compras
CSV** nesse cartão e use **Baixar CSV de exemplo** para salvar um modelo. Use
um arquivo UTF-8 com até 1.000.000 caracteres, 500 compras e três colunas,
na ordem `compra,vezes,valor_parcela` (o cabeçalho é opcional): descrição, número de
parcelas e **valor de cada parcela**. O separador pode ser vírgula ou ponto e
vírgula; valores com vírgula decimal em arquivos separados por vírgula devem
ser colocados entre aspas. Por exemplo:

```csv
compra,vezes,valor_parcela
Notebook,3,100.50
"Livro, edição especial",2,"25,00"
```

Todas as compras recebem a data do dia em que o arquivo é selecionado. Revise
as compras antes de confirmar; se houver erro, nenhuma linha será importada.
Importar novamente o mesmo arquivo cria compras duplicadas.

Compras cadastradas e faturas importadas são independentes: importar uma
fatura que contém compras já cadastradas contabiliza esses valores duas vezes.

O login é necessário apenas para a análise de faturas. Os dados financeiros
continuam armazenados localmente no aparelho, não são sincronizados com a
conta Google e são compartilhados entre as contas usadas no mesmo aplicativo.

## Configuração do Firebase

1. Crie um projeto no [Firebase Console](https://console.firebase.google.com/)
   e registre um aplicativo Android com o ID `com.gestaoDeFinanca`.
2. No Android Studio, execute `.\gradlew.bat signingReport` e cadastre o SHA-1
   do certificado usado para testes em **Configurações do projeto → Geral**.
   Para publicação, cadastre também os certificados de assinatura de produção.
3. Em **Authentication → Sign-in method**, habilite o provedor Google e
   configure o e-mail de suporte. Baixe o `google-services.json` atualizado
   após habilitar o login e salve-o em `app\google-services.json`. Esse arquivo
   deve conter o cliente OAuth de aplicativo web; refaça o download após
   alterações no cadastro. Reconstrua o aplicativo.
4. Em **AI Services → AI Logic**, conclua a configuração selecionando
   **Gemini Developer API** e habilite as APIs solicitadas.
5. Configure **App Check** para o aplicativo. A versão debug usa o provedor
   de depuração: execute o aplicativo, obtenha o token privado no Logcat
   (`DebugAppCheckProvider`) e registre-o em **App Check → Apps → Manage debug
   tokens**. Não compartilhe nem versione o token ou uma build de depuração.
6. Para distribuição, registre o SHA-256 e configure o provedor **Play
   Integrity** no App Check e no Google Play Console, com as opções adequadas
   ao canal de distribuição. A versão release usa esse provedor; o provedor
   debug não é incluído nela.

Sem `google-services.json`, o projeto ainda compila e as funções locais seguem
disponíveis, mas login e análise de faturas ficam indisponíveis. O acesso real
depende da configuração do projeto, do dispositivo, das cotas e das permissões.
