# My Business Card

App Android de cartão de visita digital, construído com **Kotlin** e **Jetpack Compose**. A aplicação apresenta um cartão pessoal (foto, nome, cargo, email, telefone), uma secção de **CV** e **Portfólio** com entradas editáveis, um formulário de contacto que envia email, e suporte a **Português/Inglês** com layout responsivo para telemóvel e tablet.

> Projeto desenvolvido no âmbito da unidade curricular de Desenvolvimento Móvel — Vilnius Tech (`lt.vilniustech.gsk.mkdfu_23`).

---

## Funcionalidades

- **Cartão de visita** com foto de perfil circular, nome, cargo, email e telefone.
- **Tirar/substituir foto** com a câmara do dispositivo (via `FileProvider`), guardada no armazenamento interno da app.
- **Mostrar/ocultar** a secção de detalhes.
- **Duas abas**: `CV` e `Portfólio`.
- **Adicionar entradas** (título, descrição e, no portfólio, URL de imagem) através de um diálogo.
- **Eliminar entradas** individualmente.
- **Persistência local** das entradas em `Preferences DataStore` (serializadas em JSON).
- **Imagens remotas** carregadas com Coil, com placeholders de *loading*/erro e botão de **retry**.
- **Formulário de contacto** que compõe um email (`ACTION_SENDTO`) com assunto e corpo pré-preenchidos, com validação de campos.
- **Alternância de idioma** PT ⇄ EN em tempo de execução (`AppCompatDelegate.setApplicationLocales`), com `locales_config` para o seletor de idioma do sistema.
- **Layout responsivo**: cartão e detalhes lado a lado em ecrãs ≥ 600 dp (tablet/landscape), empilhados em ecrãs estreitos.
- **Feedback ao utilizador** via `Toast` (sem app de câmara/email, campos por preencher).

---

## Stack técnica

| Camada       | Tecnologia                                                            |
|--------------|-----------------------------------------------------------------------|
| Linguagem    | Kotlin                                                                |
| UI           | Jetpack Compose + Material 3 (`material3`, `material-icons-extended`) |
| Build        | Gradle Kotlin DSL, AGP 9, plugin Compose                              |
| SDK          | `compileSdk 36`, `targetSdk 36`, `minSdk 24`                          |
| Java         | 17                                                                    |
| Persistência | AndroidX DataStore (Preferences) + `org.json`                         |
| Imagens      |                                                                       |
