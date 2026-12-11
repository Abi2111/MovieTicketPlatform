#!/usr/bin/env bash
# Build all Docker images.
#   ./scripts/build-images.sh                       -> cinebook/<service>:1.3.0
#   REGISTRY=ghcr.io/me ./scripts/build-images.sh   -> ghcr.io/me/cinebook-<service>:1.3.0  (add PUSH=1 to push)
#   KIND=1 ./scripts/build-images.sh                -> also loads the images into a local kind cluster
set -euo pipefail
cd "$(dirname "$0")/.."
TAG="${TAG:-1.3.0}"
for svc in auth-service movie-service theater-service show-service booking-service notification-service chatbot-service api-gateway frontend; do
  if [ -n "${REGISTRY:-}" ]; then image="$REGISTRY/cinebook-$svc:$TAG"; else image="cinebook/$svc:$TAG"; fi
  if [ "$svc" = frontend ]; then docker build -t "$image" ./frontend; else docker build -t "$image" -f "$svc/Dockerfile" .; fi
  [ "${PUSH:-0}" = 1 ] && docker push "$image"
  [ "${KIND:-0}" = 1 ] && kind load docker-image "$image"
  echo "built $image"
done
