# Catálogo de Animes

Aplicação acadêmica com frontend React + TypeScript e API Java + Spring Boot.
O sistema não terá autenticação nem entidade de usuário: favoritos e
acompanhamentos serão persistidos para o único usuário da aplicação.

## Requisitos

- Java 21 ou superior
- Maven 3.8+
- Node.js 22+
- MySQL/MariaDB do XAMPP

## Banco de dados

Inicie o MySQL pelo painel do XAMPP. O backend usa, por padrão, o banco
`anime_catalog`, usuário `root` e senha vazia. A URL está configurada para
criar o banco caso ainda não exista.

Se sua instalação usa outros valores, configure `DB_URL`, `DB_USERNAME` e
`DB_PASSWORD` no ambiente antes de iniciar o backend.

## Iniciar o backend

```bash
cd backend
mvn spring-boot:run
```

O backend inicia em `http://localhost:8080`.

## Endpoints da Etapa 2

- `GET /api/animes`
- `GET /api/animes/{id}`
- `POST /api/animes`
- `POST /api/animes` com `multipart/form-data`: partes `anime` (JSON) e `cover` (imagem)
- `PUT /api/animes/{id}`
- `PUT /api/animes/{id}` com `multipart/form-data` para substituir a capa
- `DELETE /api/animes/{id}`
- `GET /api/covers/{filename}`
- `GET /api/genres`
- `GET /api/genres/{id}`
- `POST /api/genres`
- `PUT /api/genres/{id}`
- `DELETE /api/genres/{id}`

## Endpoints da Etapa 3

- `GET /api/favorites`
- `GET /api/animes/{animeId}/favorite`
- `POST /api/animes/{animeId}/favorite`
- `DELETE /api/animes/{animeId}/favorite`
- `GET /api/tracking`
- `GET /api/tracking?status=WATCHING|PLANNING|COMPLETED`
- `GET /api/tracking/anime/{animeId}`
- `POST /api/tracking/anime/{animeId}`
- `PUT /api/tracking/anime/{animeId}`
- `DELETE /api/tracking/anime/{animeId}`

## Pesquisa combinada da Etapa 4

`GET /api/animes` aceita os parâmetros opcionais:

- `title`
- `genreId`
- `releaseYear`
- `studio`
- `episodes`
- `status` (`WATCHING`, `PLANNING` ou `COMPLETED`)
- `favorite` (`true` ou `false`)

Os filtros podem ser combinados. Exemplo:

```text
/api/animes?title=naruto&genreId=2&releaseYear=2002&status=COMPLETED&favorite=true
```

## Iniciar o frontend

```bash
cd frontend
npm install
npm run dev
```

O Vite informa o endereço local do frontend no terminal.

O frontend usa `http://localhost:8080/api` por padrão. Para outra URL, defina
`VITE_API_URL` no ambiente do Vite.

Na página do catálogo, cada anime pode ser favoritado ou adicionado a “Meus
Animes”. As páginas Favoritos e Meus Animes refletem os dados persistidos no
banco. Em “Meus Animes” é possível mudar o status, editar a nota de 0 a 10 ou
remover o anime do acompanhamento. O formulário permite cadastrar um gênero
quando ainda não houver nenhum disponível e exibe os erros de validação da API
junto aos respectivos campos.

## Capas dos animes

No cadastro, selecione a imagem da capa diretamente no explorador de arquivos.
São aceitos arquivos JPG, PNG e GIF de até 5 MB. No modo de edição, é possível
manter a capa existente ou escolher outra. As imagens ficam no diretório
`backend/uploads/anime-covers` e são servidas pela API; use `APP_UPLOAD_DIR`
para configurar outro local de armazenamento.
