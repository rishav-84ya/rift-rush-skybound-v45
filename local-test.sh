#!/bin/bash
set -eu
"${WORKERD:-./node_modules/.bin/workerd}" serve local.capnp &
pid=$!
trap 'kill "$pid" 2>/dev/null || true' EXIT
for n in {1..60};do
 if curl -fs --noproxy '*' http://127.0.0.1:8741/v41/health;then echo;exec_test=1;break;fi
 sleep .25
done
test "${exec_test:-0}" = 1
"$@"
