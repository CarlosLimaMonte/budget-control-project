# Budget Control

O Budget Control permite registrar receitas e despesas pelo navegador ou pelo WhatsApp. No dashboard, cada usuário pode consultar o saldo de um período e acompanhar quanto já gastou do limite mensal de cada categoria.

## Funcionalidades

- Cadastro e login com JWT e controle de acesso às movimentações de cada usuário.
- Criação, edição, consulta e exclusão de receitas e despesas.
- Resumo financeiro com receitas, despesas e saldo, com filtros por período.
- Tela de limites mensais por categoria e indicação do consumo ao cadastrar uma despesa.
- Vinculação do WhatsApp por código de confirmação e registro de movimentações por mensagem.

## Como executar localmente

O backend usa Java, Spring Boot, Spring Security e Spring Data JPA. O frontend usa React e Vite. Para desenvolvimento, use Git, JDK 17 e Node.js 22.12 ou superior com npm. O projeto inclui o Maven Wrapper.

Os comandos abaixo usam PowerShell.

### 1. Inicie a API

```powershell
git clone https://github.com/CarlosLimaMonte/budget-control-project.git
cd budget-control-project
cd BudgetControl
$env:SPRING_PROFILES_ACTIVE = "dev"
$env:WHATSAPP_VERIFY_TOKEN = "token-apenas-para-teste-local"
.\mvnw.cmd spring-boot:run
```

A API usa `http://localhost:8080`. O perfil `dev` utiliza H2 em memória. Os dados são apagados ao encerrar a aplicação. O token de exemplo permite iniciar a API para testar a interface sem configurar a Meta.

### 2. Inicie o frontend

Em outro terminal, a partir da raiz do repositório, execute

```powershell
cd BudgetControlFrontEnd/budget-control-front
npm ci
npm run dev -- --port 5174 --strictPort
```

Acesse [http://localhost:5174](http://localhost:5174) e crie uma conta. A porta 5174 está entre as origens permitidas pelo CORS da API.

### 3. Experimente os limites mensais

Na tela de limites, defina R$ 500 para Mercado no mês atual. Registre uma despesa de R$ 125 nessa categoria e no mesmo mês. O consumo esperado é de 25%, com R$ 375 disponíveis.

## Integração opcional com WhatsApp

Para receber mensagens reais, configure as variáveis abaixo antes de iniciar os serviços.

| Variável | Serviço | Uso |
| --- | --- | --- |
| `WHATSAPP_VERIFY_TOKEN` | API | Token escolhido por você para validar o webhook na Meta |
| `WHATSAPP_APP_SECRET` | API | Segredo do aplicativo da Meta para validar a assinatura das mensagens |
| `VITE_WHATSAPP_NUMBER` | Frontend | Número de destino do WhatsApp Business com código do país e DDD, somente dígitos |

Configure na Meta uma URL HTTPS pública que encaminhe para `/webhooks/whatsapp` na API. Use o mesmo token de verificação nos dois lados e assine o campo `messages`. Mantenha o segredo do aplicativo apenas no backend.

1. Na tela **WhatsApp**, informe seu número com código do país e DDD. A interface espera 12 dígitos.
2. Gere o código e envie `vincular 12345678` ao número comercial, substituindo os oito dígitos pelo código recebido na tela.
3. Após a confirmação do vínculo, envie uma mensagem no formato `tipo valor categoria descrição`.

```text
gasto 42,90 MERCADO Compras da semana
receita 850 FREELA Desenvolvimento de site
```

O valor deve ser positivo. Consulte as categorias aceitas para [despesas](BudgetControl/src/main/java/com/portfolio/BudgetControl/EnumClass/CategoryExpenses.java) e [receitas](BudgetControl/src/main/java/com/portfolio/BudgetControl/EnumClass/CategoryIncomes.java).

## Testes

Na pasta `BudgetControl`, com as variáveis do perfil `dev` definidas, execute

```powershell
.\mvnw.cmd test
```

Os [testes de serviço](BudgetControl/src/test/java/com/portfolio/BudgetControl/service) usam JUnit e Mockito. Os cenários incluem criação e consulta de movimentações, restrições de acesso entre usuários, edição e exclusão de despesas e resumos sem movimentações.

## Persistência com MySQL

O perfil `prod` usa o banco `budget_control` no MySQL em `localhost:3306`. Confira o usuário e a URL em [application-prod.properties](BudgetControl/src/main/resources/application-prod.properties). Defina `SPRING_PROFILES_ACTIVE=prod`, `PASSWORD_BD`, `JWT_SECRET` e `WHATSAPP_VERIFY_TOKEN`. Para receber mensagens, configure também `WHATSAPP_APP_SECRET`.

## Próximos passos

- Ampliar os testes de limites mensais e do webhook.
- Documentar os endpoints da API com OpenAPI.
- Adicionar gráficos de evolução das receitas e despesas.

## Autor

[Carlos Eduardo](https://github.com/CarlosLimaMonte)

Desenvolvi o Budget Control para praticar a construção de APIs em Java com Spring Boot e a integração com React e WhatsApp. Usei IA como apoio ao aprendizado, à revisão de código e à implementação da interface.
