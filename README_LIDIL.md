# Lidil — aplicação Android (Kotlin + Jetpack Compose)

## Estrutura principal
- `data/`: contrato `StockRepository` e implementação `FakeStockRepository`.
- `models/`: Product, Supplier, Coupon e Campaign.
- `domain/`: funções auxiliares de stock, validade e formatação monetária.
- `ui/viewmodel/`: AuthViewModel, StockViewModel, HomeViewModel, RestockViewModel, CartViewModel, CouponViewModel, SupplierViewModel, ExpiryViewModel e CampaignViewModel.
- `ui/home/`: ecrãs de gestão, loja, carrinho, detalhe e listagens.
- `ui/components/`: identidade visual, logótipo, top bar e bottom bar.

## Fluxo de compra (modo demonstração)
1. Na página **Compra**, pesquisar produtos e adicioná-los ao carrinho.
2. Abrir **Ver carrinho** para aumentar/diminuir quantidades e consultar o subtotal.
3. Aplicar `LIDIL10` (10% em compras de pelo menos 30 €) ou `FRESCOS5` (5 € de desconto).
4. Selecionar **Finalizar compra**. O stock é atualizado no Fake Repository.
5. A janela de confirmação apresenta a fatura simplificada e permite chamar a impressão Android.

A fatura é apenas demonstrativa e não é um documento fiscal.

## Dados e autenticação
O projeto continua a usar dados locais fictícios (`FakeStockRepository`). Login, registo e recuperação validam os campos, mas a criação/autenticação real de contas e o envio de email só ficam disponíveis depois da integração Firebase.

## Compilação
Abrir a pasta `Lidil` no Android Studio e sincronizar o Gradle. A compilação não foi confirmada neste ambiente porque o Gradle Wrapper necessita de descarregar Gradle 9.6.0 e o ambiente não teve acesso a `services.gradle.org`.
