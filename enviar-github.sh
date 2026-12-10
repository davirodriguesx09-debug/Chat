#!/data/data/com.termux/files/usr/bin/bash
set -euo pipefail

# Envia todos os arquivos desta pasta para um repositório GitHub.
# Execute no Termux, de dentro da pasta do projeto: bash enviar-github.sh

if ! command -v git >/dev/null 2>&1; then
  echo "Git não encontrado. Instalando..."
  pkg update -y
  pkg install git -y
fi

SOURCE_DIR="$(cd "$(dirname "$0")" && pwd)"
echo ""
echo "=== MobileBoost | Envio para GitHub ==="
echo ""
DEFAULT_REPO="https://github.com/davirodriguesx09-debug/Chat.git"
read -r -p "URL do repositório [$DEFAULT_REPO]: " REPO_URL
REPO_URL="${REPO_URL:-$DEFAULT_REPO}"
if [[ ! "$REPO_URL" =~ ^https://github\.com/[^/]+/[^/]+([.]git)?$ ]]; then
  echo "URL inválida. Use a URL HTTPS de um repositório GitHub."
  exit 1
fi

TMP_DIR="$(mktemp -d)"
cleanup() { rm -rf "$TMP_DIR"; }
trap cleanup EXIT

printf "\nBaixando/preparando o repositório...\n"
if ! git clone "$REPO_URL" "$TMP_DIR/repo"; then
  echo "Não foi possível clonar o repositório. Confira a URL e sua conexão."
  exit 1
fi

# Copia o conteúdo do projeto, incluindo arquivos ocultos como .github.
# Não copia metadados Git locais.
find "$SOURCE_DIR" -mindepth 1 -maxdepth 1 ! -name .git -exec cp -R -t "$TMP_DIR/repo" -- {} +
cd "$TMP_DIR/repo"

if [[ -z "$(git config user.name || true)" ]]; then
  read -r -p "Nome para os commits: " GIT_NAME
  git config user.name "$GIT_NAME"
fi
if [[ -z "$(git config user.email || true)" ]]; then
  read -r -p "E-mail para os commits: " GIT_EMAIL
  git config user.email "$GIT_EMAIL"
fi

git add -A
if git diff --cached --quiet; then
  echo "O repositório já está atualizado; nenhum arquivo novo para enviar."
  exit 0
fi

git commit -m "Update MobileBoost to 0.3.0 - Video Settings integration"
echo ""
echo "Agora o GitHub pode pedir seu usuário e um Personal Access Token."
echo "No campo de senha, use seu token com permissões de conteúdo do repositório e Actions/workflows, se o push alterar workflows."
echo "Nunca cole o token aqui no chat nem compartilhe em prints."
echo ""
git push -u origin HEAD

echo ""
echo "Envio concluído! Abra a aba Actions do repositório para acompanhar a compilação."
