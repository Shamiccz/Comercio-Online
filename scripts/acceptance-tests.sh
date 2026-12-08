#!/usr/bin/env bash
# Uso: bash scripts/acceptance-tests.sh [full|smoke]
#   smoke -> solo salud y métricas
#   full  -> además flujo completo: registro, login, categoría y producto
set -euo pipefail

MODE="${1:-full}"
NS="${NAMESPACE:-comercio}"
PASS=0
FAIL=0

check() { # nombre esperado obtenido
  if [ "$2" = "$3" ]; then
    echo "  OK   $1"; PASS=$((PASS+1))
  else
    echo "  FALLA $1 (esperado: $2, obtenido: $3)"; FAIL=$((FAIL+1))
  fi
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
  check "$name /actuator/health = UP" "UP" "$(curl -s "$url/actuator/health" | jq -r .status)"
done

echo "== Métricas Prometheus =="
for pair in "ms-auth:$AUTH" "ms-categoria:$CAT" "ms-producto:$PROD"; do
  name=${pair%%:*}; url=${pair#*:}
  check "$name /actuator/prometheus = 200" "200" "$(curl -s -o /dev/null -w '%{http_code}' "$url/actuator/prometheus")"
done

if [ "$MODE" = "full" ]; then
  echo "== Seguridad =="
  check "GET /api/categorias sin token = 401" "401" "$(curl -s -o /dev/null -w '%{http_code}' "$CAT/api/categorias")"

  SUFFIX=$RANDOM$RANDOM
  ADMIN="admin_ci_$SUFFIX"
  USER_NAME="user_ci_$SUFFIX"
  PW="Pw-$(openssl rand -hex 8)"

  echo "== Flujo de negocio =="
  curl -s -X POST "$AUTH/auth/register" -H 'Content-Type: application/json' \
    -d "{\"username\":\"$ADMIN\",\"password\":\"$PW\"}" >/dev/null
  curl -s -X POST "$AUTH/auth/register" -H 'Content-Type: application/json' \
    -d "{\"username\":\"$USER_NAME\",\"password\":\"$PW\"}" >/dev/null

  # El registro crea siempre ROLE_USER: se promueve al usuario admin directamente en la base de datos
  DB_PASS=$(kubectl -n "$NS" get secret db-credentials -o jsonpath='{.data.root-password}' | base64 -d)
  kubectl -n "$NS" exec deploy/mysql -- mysql -uroot -p"$DB_PASS" \
    -e "UPDATE \`ms-user\`.usuario SET role='ROLE_ADMIN' WHERE username='$ADMIN'" 2>/dev/null

  ADMIN_TOKEN=$(curl -s -X POST "$AUTH/auth/login" -H 'Content-Type: application/json' \
    -d "{\"username\":\"$ADMIN\",\"password\":\"$PW\"}" | jq -r .data.accessToken)
  USER_TOKEN=$(curl -s -X POST "$AUTH/auth/login" -H 'Content-Type: application/json' \
    -d "{\"username\":\"$USER_NAME\",\"password\":\"$PW\"}" | jq -r .data.accessToken)
  check "login admin devuelve token" "true" "$([ -n "$ADMIN_TOKEN" ] && [ "$ADMIN_TOKEN" != null ] && echo true || echo false)"
  check "login usuario devuelve token" "true" "$([ -n "$USER_TOKEN" ] && [ "$USER_TOKEN" != null ] && echo true || echo false)"

  check "usuario normal NO puede crear categoría (403)" "403" "$(curl -s -o /dev/null -w '%{http_code}' -X POST "$CAT/api/categorias" \
    -H "Authorization: Bearer $USER_TOKEN" -H 'Content-Type: application/json' \
    -d '{"nombre":"Prohibida","descripcion":"No deberia crearse"}')"

  CAT_RESP=$(curl -s -X POST "$CAT/api/categorias" -H "Authorization: Bearer $ADMIN_TOKEN" \
    -H 'Content-Type: application/json' -d "{\"nombre\":\"Categoria CI $SUFFIX\",\"descripcion\":\"Creada por las pruebas de aceptacion\"}")
  CAT_ID=$(echo "$CAT_RESP" | jq -r .data.id)
  check "admin crea categoría" "true" "$([ -n "$CAT_ID" ] && [ "$CAT_ID" != null ] && echo true || echo false)"

  PROD_RESP=$(curl -s -X POST "$PROD/api/productos" -H "Authorization: Bearer $USER_TOKEN" \
    -H 'Content-Type: application/json' \
    -d "{\"nombre\":\"Producto CI\",\"descripcion\":\"Creado por las pruebas\",\"precio\":1990,\"sku\":\"CI-$SUFFIX\",\"categoriaId\":$CAT_ID}")
  check "producto creado (ms-producto consulta a ms-categoria)" "Categoria CI $SUFFIX" "$(echo "$PROD_RESP" | jq -r .data.categoria.nombre)"

  check "listado de productos incluye el SKU" "1" "$(curl -s "$PROD/api/productos" -H "Authorization: Bearer $USER_TOKEN" | jq "[.data[] | select(.sku==\"CI-$SUFFIX\")] | length")"
fi

echo
echo "Resultado: $PASS pruebas OK, $FAIL con falla"
[ "$FAIL" -eq 0 ]
