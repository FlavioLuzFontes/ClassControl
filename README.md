# ClassControl — Diário de Classe Digital & Gestão Escolar

Sistema desktop desenvolvido em **Java 17+**, **JavaFX** e **MySQL** para gestão acadêmica e pedagógica multi-escola (modelo SaaS Multi-Tenant).

## Funcionalidades Principais

* **Arquitetura Multi-Escola (Multi-Tenant):** Isolamento completo de dados por unidade escolar (`idEscola`), permitindo gerenciar múltiplas instituições no mesmo banco de dados centralizado.
* **Autenticação e Controle de Acesso por Perfil:**
  * **Mantenedor (Administrador Master):** Acesso global para cadastrar novas escolas clientes e criar os gestores iniciais de cada unidade.
  * **Gestão Local (Diretor / Coordenador / Secretaria):** Gestão de usuários, turmas, matrículas e relatórios restritos exclusivamente à sua unidade escolar.
  * **Docente (Professor):** Acesso focado nos módulos pedagógicos (Alunos, Conteúdos da Aula, Frequência, Notas e Relatórios).
* **Diário de Classe Completo:** Lançamento de conteúdos ministrados, chamada diária, avaliações/notas e emissão de relatórios com travas de segurança contra perda de alterações não salvas.

## Tecnologias Utilizadas

* **Linguagem & Interface:** Java, JavaFX (FXML + CSS)
* **Banco de Dados:** MySQL 8 (JDBC)
* **Segurança de Rede (Deploy):** Preparado para operação em servidor cloud/local protegido via VPN privada (Tailscale)

## Estrutura do Projeto

* `classcontrol` — Classe principal e inicialização da aplicação JavaFX
* `classcontrol.model` — Entidades de domínio e gerenciador de sessão (`SessaoUsuario`)
* `classcontrol.dao` — Camada de persistência JDBC com filtros por unidade escolar
* `classcontrol.controller` — Controladores das telas e regras de permissão
* `classcontrol.view` — Interfaces gráficas FXML e folhas de estilo CSS