#!/usr/bin/env bash
# Uso: bash scripts/acceptance-tests.sh [full|smoke]
#   smoke -> solo salud y métricas
#   full  -> además flujo completo: registro, login, categoría y producto
# No se detiene en el primer error: muestra cada paso con su código HTTP y respuesta.
set -uo pipefail

MODE="${1:-full}"
NS="${NAMESPACE:-comercio}"
PASS=0
FAIL=0
TMP=$(mktemp -d)

check() { # nombre esperado obtenido
  if [ "$2" = "$3" ]; then
    echo "  OK   $1"; PASS=$((PASS+1))
  else
    echo "  FALLA $1 (esperado: $2, obtenido: $3)"; FAIL=$((FAIL+1))
  fi
}

# call METODO URL [TOKEN] [JSON] -> deja HTTP_CODE y BODY
call() {
  local method=$1 url=$2 token=${3:-} data=${4:-}
  local args=(-sS -m 30 -o "$TMP/body" -w '%{http_code}' -X "$method" "$url" -H 'Content-Type: application/json')
  [ -n "$token" ] && args+=(-H "Authorization: Bearer $token")
  [ -n "$data" ] && args+=(-d "$data")
  : > "$TMP/body"
  HTTP_CODE=$(curl "${args[@]}" 2>"$TMP/err") || HTTP_CODE="000 (curl: $(cat "$TMP/err"))"
  BODY=$(cat "$TMP/body")
}

show() { # etiqueta -> imprime código y respuesta recortada
  echo "     -> $1: HTTP $HTTP_CODE | $(echo "$BODY" | head -c 300)"
}

# Acceso a los servicios dentro del cluster
kubectl -n "$NS" port-forward svc/ms-auth 18082:8082 >/dev/null 2>&1 &
kubectl -n "$NS" port-forward svc/ms-categoria 18083:8083 >/dev/null 2>&1 &
kubectl -n "$NS" port-forward svc/ms-producto 18084:8084 >/dev/null 2>&1 &
trap 'kill $(jobs -p) 2>/dev/null || true' EXIT

for p in 18082 18083 18084; do
  for i in $(seq 1 30); do
    curl -s -o /dev/null "http://localhost:$p/actuator/health" && break
    sleep 1
  done
done

AUTH=http://localhost:18082
CAT=http://localhost:18083
PROD=http://localhost:18084

echo "== Salud de los servicios =="
for pair in "ms-auth:$AUTH" "ms-categoria:$CAT" "ms-producto:$PROD"; do
  name=${pair%%:*}; url=${pair#*:}
  call GET "$url/actuator/health"
  check "$name /actuator/health = UP" "UP" "$(echo "$BODY" | jq -r .status 2>/dev/null)"
done

echo "== Métricas Prometheus =="
for pair in "ms-auth:$AUTH" "ms-categoria:$CAT" "ms-producto:$PROD"; do
  name=${pair%%:*}; url=${pair#*:}
  call GET "$url/actuator/prometheus"
  check "$name /actuator/prometheus = 200" "200" "$HTTP_CODE"
done

if [ "$MODE" = "full" ]; then
  echo "== Seguridad =="
  call GET "$CAT/api/categorias"
  check "GET /api/categorias sin token = 401" "401" "$HTTP_CODE"

  SUFFIX=$RANDOM$RANDOM
  ADMIN="admin_ci_$SUFFIX"
  USER_NAME="user_ci_$SUFFIX"
  PW="Pw-$(openssl rand -hex 8)"

  echo "== Flujo de negocio =="
  call POST "$AUTH/auth/register" "" "{\"username\":\"$ADMIN\",\"password\":\"$PW\"}"
  show "registro admin"
  check "registro de usuario admin = 200" "200" "$HTTP_CODE"
  call POST "$AUTH/auth/register" "" "{\"username\":\"$USER_NAME\",\"password\":\"$PW\"}"
  show "registro usuario"
  check "registro de usuario normal = 200" "200" "$HTTP_CODE"

  # El registro crea siempre ROLE_USER: se promueve al usuario admin directamente en la base de datos
  DB_PASS=$(kubectl -n "$NS" get secret db-credentials -o jsonpath='{.data.root-password}' | base64 -d)
  OUT=$(kubectl -n "$NS" exec deploy/mysql -- mysql -h 127.0.0.1 -uroot -p"$DB_PASS" \
    -e "UPDATE \`ms-user\`.usuario SET role='ROLE_ADMIN' WHERE username='$ADMIN'; SELECT username, role FROM \`ms-user\`.usuario WHERE username='$ADMIN';" 2>&1)
  RC=$?
  echo "     -> promoción a admin (mysql rc=$RC): $(echo "$OUT" | grep -v 'Using a password' | tr '\n' ' ' | head -c 300)"
  check "promoción a ROLE_ADMIN en la base de datos (rc)" "0" "$RC"

  call POST "$AUTH/auth/login" "" "{\"username\":\"$ADMIN\",\"password\":\"$PW\"}"
  show "login admin"
  ADMIN_TOKEN=$(echo "$BODY" | jq -r '.data.accessToken // empty' 2>/dev/null)
  call POST "$AUTH/auth/login" "" "{\"username\":\"$USER_NAME\",\"password\":\"$PW\"}"
  show "login usuario"
  USER_TOKEN=$(echo "$BODY" | jq -r '.data.accessToken // empty' 2>/dev/null)
  check "login admin devuelve token" "true" "$([ -n "$ADMIN_TOKEN" ] && echo true || echo false)"
  check "login usuario devuelve token" "true" "$([ -n "$USER_TOKEN" ] && echo true || echo false)"

  call POST "$CAT/api/categorias" "$USER_TOKEN" '{"nombre":"Prohibida","descripcion":"No deberia crearse"}'
  show "usuario normal crea categoría"
  # Nota: GlobalExceptionHandler de ms-categoria captura AccessDeniedException como RuntimeException
  # y responde 404 "Access Denied" en vez de 403. Se acepta cualquiera de los dos mientras no se corrija.
  DENEGADO="no"
  if [ "$HTTP_CODE" = "403" ] || { [ "$HTTP_CODE" = "404" ] && echo "$BODY" | grep -q "Access Denied"; }; then DENEGADO="si"; fi
  check "usuario normal NO puede crear categoría (acceso denegado)" "si" "$DENEGADO"

  call POST "$CAT/api/categorias" "$ADMIN_TOKEN" "{\"nombre\":\"Categoria CI $SUFFIX\",\"descripcion\":\"Creada por las pruebas de aceptacion\"}"
  show "admin crea categoría"
  CAT_ID=$(echo "$BODY" | jq -r '.data.id // empty' 2>/dev/null)
  check "admin crea categoría" "true" "$([ -n "$CAT_ID" ] && echo true || echo false)"

  call POST "$PROD/api/productos" "$USER_TOKEN" "{\"nombre\":\"Producto CI\",\"descripcion\":\"Creado por las pruebas\",\"precio\":1990,\"sku\":\"CI-$SUFFIX\",\"categoriaId\":${CAT_ID:-0}}"
  show "usuario crea producto"
  check "producto creado (ms-producto consulta a ms-categoria)" "Categoria CI $SUFFIX" "$(echo "$BODY" | jq -r '.data.categoria.nombre // empty' 2>/dev/null)"

  call GET "$PROD/api/productos" "$USER_TOKEN"
  show "listado de productos"
  check "listado de productos incluye el SKU" "1" "$(echo "$BODY" | jq "[.data[]? | select(.sku==\"CI-$SUFFIX\")] | length" 2>/dev/null)"
fi

echo
echo "Resultado: $PASS pruebas OK, $FAIL con falla"
[ "$FAIL" -eq 0 ]