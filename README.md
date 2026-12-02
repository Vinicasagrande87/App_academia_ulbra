# Ulbra Gym

App da academia da Ulbra: o aluno vê o treino montado pelo professor, marca os treinos que fez e
acompanha a mensalidade; o professor cadastra alunos e monta as fichas de treino.

## O que o app faz

**Aluno**
- Vê a ficha de treino de cada dia da semana, com carga, repetições e vídeo do exercício
- Cronômetro de descanso de 60 segundos entre as séries (o celular vibra no fim)
- Marca o treino como concluído e guarda o **histórico de treinos** no celular
- Tira uma **foto de perfil com a câmera**
- Escolhe um plano, a forma de pagamento e acompanha se a mensalidade está em dia
- Atualiza os próprios dados (peso, altura, telefone...)

**Professor**
- Cadastra alunos, com o endereço preenchido pelo CEP (ViaCEP)
- Monta e edita a ficha de treino de cada aluno
- Confirma pagamentos e preenche a anamnese (ficha de saúde)

**Admin**
- Tudo do professor, mais o cadastro de professores, exercícios e planos

Em todos os perfis, o login tem a opção **"Lembrar meu e-mail"**.

## Telas

- **Login**: e-mail, senha e "Lembrar meu e-mail"
- **Início**: atalhos para cada área e aviso quando o plano está vencendo
- **Meus Treinos**: ficha por dia da semana, cronômetro e "Concluir treino"
- **Histórico de Treinos**: treinos concluídos, com data e hora
- **Planos e Pagamentos**: planos disponíveis e situação da mensalidade
- **Meu Perfil**: foto e dados do aluno
- **Área do professor e do admin**: alunos, fichas de treino, pagamentos, anamnese, exercícios, professores e planos

## Como rodar

1. Instale o Android Studio (versão atual).
2. Clone o repositório:
   ```
   git clone https://github.com/Vinicasagrande87/App_academia_ulbra.git
   ```
3. Abra a pasta no Android Studio e espere o Gradle sincronizar.
4. Escolha um emulador (Android 8.0 ou mais novo) e toque em **Run**.

O app precisa de internet no emulador: os dados vêm do servidor da academia
(`https://ulbra-gym.vercel.app`). Para entrar, use uma conta cadastrada no sistema.
No emulador, a foto de perfil usa a câmera virtual.

## Onde ficam os dados

| O quê | Onde |
|---|---|
| Alunos, treinos, planos e pagamentos | Servidor na internet (API Node + Supabase na Vercel), via Retrofit |
| Endereço pelo CEP | API pública do ViaCEP |
| Histórico de treinos concluídos | Banco Room no celular |
| "Lembrar meu e-mail" | DataStore no celular |
| Foto de perfil | Arquivo dentro do app, no celular |

## Feito com

Kotlin, Jetpack Compose, Material 3, Navigation, Room, DataStore, Retrofit e câmera (Activity Result API).

## Autor

Vinicius Casagrande · Programação para Dispositivos Móveis · ULBRA 2026/2
