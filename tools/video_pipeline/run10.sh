#!/bin/bash
cd "$(dirname "$0")"
for L in "$@"; do
  N=${L#G1-}
  LESSON_BG=gen/bg_$N.png HANA_ASSETS=gen/assets_$N HANA_POSESET=1 env -u HTTPS_PROXY -u HTTP_PROXY -u https_proxy -u http_proxy -u ALL_PROXY -u all_proxy python3 build_all.py $L out/$L > out/$L.log 2>&1 && python3 sheet.py $L && echo "$L ok" || echo "$L FAIL"
done
