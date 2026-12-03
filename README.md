# NatalShop — E-commerce Natalino em Console (Java)

Aplicação de comércio eletrônico em modo console desenvolvida em **Java 17+** seguindo a arquitetura **MVC em 3 camadas**, persistência em arquivos **CSV** e quatro **Design Patterns** clássicos (GoF).

## Arquitetura do Projeto

```text
NatalShop/
├── data/
│   ├── produtos.csv          # Catálogo e estoque persistidos
│   └── pedidos.csv           # Histórico de pedidos e estados
└── src/br/com/natalshop/
    ├── Main.java             # Ponto de entrada e injeção de dependências
    ├── model/                # Entidades e regras de domínio
    ├── pattern/
    │   ├── factory/          # Factory Method (criação por categoria)
    │   ├── strategy/         # Strategy (cupons de desconto e frete)
    │   ├── state/            # State (ciclo de vida e bloqueios do pedido)
    │   └── observer/         # Observer (notificações de mudança de status)
    ├── repository/           # Leitura e gravação em CSV (UTF-8)
    ├── service/              # Regras de negócio (Catálogo, Estoque, Pedido)
    ├── controller/           # Orquestração entre View e Services
    └── view/                 # Interface interativa via terminal
Design Patterns Aplicados
Factory Method (pattern.factory): CriadorProduto delega a criação de instâncias de Produto para subclasses especializadas (CriadorArvoreNatal, CriadorIluminacao, CriadorEnfeite, CriadorAcessorio) conforme a categoria selecionada.

Strategy (pattern.strategy): DescontoStrategy encapsula as regras de cálculo de desconto e frete (SemDescontoStrategy, Natal10Strategy, Luz15Strategy e FreteGratisStrategy), permitindo trocar a política promocional em tempo de execução.

State (pattern.state): PedidoState gerencia as transições válidas do pedido (CRIADO → PAGO → EM_PREPARACAO → ENVIADO → ENTREGUE) e bloqueia cancelamentos após o início da preparação (EmPreparacaoState, EnviadoState, EntregueState).

Observer (pattern.observer): NotificadorConsoleObserver observa alterações de estado em Pedido e dispara alertas automáticos ao cliente no console a cada transição.

Diagrama de Classes Simplificado
+-------------------+       +-------------------+       +--------------------+
|    ConsoleView    | ----> |  LojaController   | ----> |   PedidoService    |
+-------------------+       +-------------------+       +--------------------+
                                     |                     |       |       |
                                     v                     v       |       v
                            +-------------------+   +-----------+  |  +------------------+
                            |  CatalogoService  |   |  Pedido   |  |  | PedidoRepository |
                            +-------------------+   +-----------+  |  +------------------+
                                     |                |       |    |
                                     v                v       v    v
                            +-------------------+  [State] [Observer] [Strategy]
                            | ProdutoRepository |
                            +-------------------+
Como Executar
Certifique-se de ter o JDK 17 ou superior instalado.

Abra o projeto na IDE (VS Code / IntelliJ / Eclipse) e execute br.com.natalshop.Main.

Os arquivos data/produtos.csv e data/pedidos.csv são criados e atualizados automaticamente.