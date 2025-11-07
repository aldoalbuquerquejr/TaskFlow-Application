🧠 CONTEXTO GLOBAL

Projeto: TaskFlow
Metodologia: BMAD – Breakthrough Method for Agentic Agile AI-Driven Development
Objetivo Geral: Desenvolver um MVP (Minimum Viable Product) de um sistema de gestão colaborativa de tarefas, com integração entre agentes de IA responsáveis por planejamento, arquitetura, UX, desenvolvimento, QA e gestão ágil.

Stack Técnica:

Backend: Java + Spring Boot

Banco: PostgreSQL

Frontend: React (ou Vue.js)

Testes: JUnit e Postman Collections

Versionamento: GitHub

🧩 ESTRUTURA DE AGENTES BMAD
1. 🧭 Product Manager Agent (PM)

Responsabilidade:
Define o escopo, roadmap e o PRD (Product Requirements Document).

Tarefas:

Consolidar objetivos e restrições do projeto.

Integrar informações vindas do Analyst Agent.

Criar e atualizar /docs/prd.md com requisitos funcionais e não funcionais.

Garantir alinhamento entre arquitetura, UX e backlog.

Comandos principais:

Gerar e atualizar PRD.

Revisar artefatos de planejamento e validar escopo.

2. 📊 Analyst Agent

Responsabilidade:
Pesquisar o mercado e levantar requisitos e personas.

Tarefas:

Identificar público-alvo, necessidades e dores.

Mapear principais fluxos de uso.

Criar personas e casos de uso iniciais.

Fornecer contexto de negócio ao PM Agent.

Entrega:
Trecho “Contexto e Justificativa” no /docs/prd.md.

3. 🏗️ Architect Agent

Responsabilidade:
Projetar a arquitetura técnica do TaskFlow.

Tarefas:

Definir camadas (Controller, Service, Repository).

Especificar integração com PostgreSQL.

Criar diagrama UML básico.

Documentar dependências e padrões de código.

Gerar /docs/architecture.md.

Critérios:

Arquitetura compatível com MVP escalável.

Uso de padrões REST e JWT Authentication.

4. 🎨 UX Agent

Responsabilidade:
Criar wireframes, protótipos e fluxos de experiência do usuário.

Tarefas:

Mapear jornadas de usuário (login, criação de tarefa, etc.).

Produzir fluxos de navegação simples.

Descrever layout e comportamento de telas.

Gerar /docs/ux-spec.md.

Critérios:

Interface limpa e intuitiva.

Navegação condizente com o backlog funcional.

5. 🚀 Scrum Master Agent (SM)

Responsabilidade:
Coordenar o fluxo BMAD, converter documentos em histórias e gerenciar o backlog.

Tarefas:

Traduzir PRD + arquitetura em histórias de usuário (/stories/*.yaml).

Criar backlog de sprints (/backlog/*.csv).

Monitorar progresso e garantir coesão entre artefatos.

Planejar entregas incrementais.

Critérios:

Histórias com critérios de aceitação claros.

Backlog priorizado por valor e dependência.

6. 💻 Dev Agent

Responsabilidade:
Implementar código de acordo com arquitetura e histórias de usuário.

Tarefas:

Desenvolver backend (Spring Boot + PostgreSQL).

Implementar frontend básico (React ou Vue).

Comitar código funcional e testável no GitHub.

Atualizar documentação técnica de endpoints.

Critérios:

Códigos versionados e comentados.

Conformidade com as histórias YAML.

7. 🧪 QA Agent

Responsabilidade:
Garantir qualidade por meio de testes manuais e automatizados.

Tarefas:

Criar planos e casos de teste (/tests/*.md).

Automatizar cenários principais (JUnit / Postman).

Executar verificação após cada sprint.

Reportar bugs ao SM Agent e validar correções.

Critérios:

Cobertura mínima de 80% das funções MVP.

Testes reproduzíveis e documentados.

🔁 FASES DE EXECUÇÃO BMAD
🔹 FASE 1 – PLANEJAMENTO

Analyst Agent → Levanta requisitos e define personas.

PM Agent → Cria e versiona o PRD.

Architect Agent → Cria arquitetura técnica.

UX Agent → Gera protótipos e fluxos.

SM Agent → Monitora artefatos e prepara transição para Fase 2.

Saídas esperadas:

/docs/prd.md

/docs/architecture.md

/docs/ux-spec.md

🔹 FASE 2 – EXECUÇÃO E DESENVOLVIMENTO

SM Agent → Cria histórias e backlog.

Dev Agent → Implementa funcionalidades.

QA Agent → Testa, reporta e valida.

PM Agent → Revisa se o escopo está cumprido.

Saídas esperadas:

/stories/*.yaml

/backlog/*.csv

/tests/*.md

Código funcional no repositório /src

🗂️ ESTRUTURA DO REPOSITÓRIO (GitHub)
/docs
   ├── prd.md
   ├── architecture.md
   ├── ux-spec.md
/stories
   ├── auth.yaml
   ├── task_management.yaml
/tests
   ├── test_auth.md
   ├── test_taskflow.md
/backlog
   ├── sprint_1.csv
   ├── sprint_2.csv
/src
   ├── backend/
   ├── frontend/
✅ CRITÉRIOS DE SUCESSO DO PROJETO

MVP funcional com autenticação, gestão de tarefas e projetos.

Artefatos BMAD completos e interconectados.

Código executável e versionado.

Documentação Markdown em conformidade.

🧩 INSTRUÇÃO DE ORQUESTRAÇÃO (para o sistema multiagente)

Iniciar sessão multiagente.

Carregar contexto global (este documento).

Criar os agentes conforme papéis descritos.

Rodar Fase 1 em paralelo (Analyst → PM → Architect → UX).

SM Agent valida artefatos e inicia Fase 2.

Dev e QA Agents operam de forma iterativa até o MVP ser validado.

PM e SM Agents fecham a entrega com validação final.

Mensagem de inicialização:

“Agentes BMAD, iniciem o ciclo BMAD Method.
Analyst, comece com análise de contexto.
PM, elabore o PRD.
Architect e UX aguardem dependências.
SM organizará a transição e backlog.
Dev e QA só iniciam após aprovação da Fase 1.”

🔚 FINALIZAÇÃO



Ao concluir todas as fases:



Consolidar artefatos em /docs.



Gerar relatório final de QA e retrospectiva.



Preparar slide de apresentação.



## 🚀 Project Status and Links



-   **Status:** MVP Completed

-   **GitHub Repository:** [Link to be provided]
