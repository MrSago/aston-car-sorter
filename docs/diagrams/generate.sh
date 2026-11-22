#!/usr/bin/env bash
set -euo pipefail

plantuml_version=1.2024.3
diagrams_dir=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
repo_dir=$(cd "$diagrams_dir/../.." && pwd)
src_dir="$diagrams_dir/src"
render_dir="$diagrams_dir/render"

if [[ -n "${PLANTUML_JAR:-}" ]]; then
  jar=$PLANTUML_JAR
else
  jar="$repo_dir/target/plantuml/plantuml-$plantuml_version.jar"
  if [[ ! -f "$jar" ]]; then
    mvn -q -f "$repo_dir/pom.xml" dependency:copy \
      -Dartifact="net.sourceforge.plantuml:plantuml:$plantuml_version" \
      -DoutputDirectory="$repo_dir/target/plantuml"
  fi
fi
if [[ ! -f "$jar" ]]; then
  echo "PlantUML не найден: $jar" >&2
  exit 1
fi

case "$(uname -s)" in
  MINGW* | MSYS* | CYGWIN*) ;;
  *)
    if ! command -v dot > /dev/null; then
      echo "Нужен Graphviz: команда dot не найдена" >&2
      exit 1
    fi
    ;;
esac

sources=()
while IFS= read -r -d '' file; do
  sources+=("$file")
done < <(find "$src_dir" -name '*.puml' -print0)
if [[ ${#sources[@]} -eq 0 ]]; then
  echo "Нет диаграмм в $src_dir" >&2
  exit 1
fi

java -jar "$jar" -charset UTF-8 -checkonly "${sources[@]}"

rm -rf "${render_dir:?}"
while IFS= read -r dir; do
  out="$render_dir${dir#"$src_dir"}"
  mkdir -p "$out"
  java -jar "$jar" -charset UTF-8 -tpng -failfast2 -o "$out" "$dir"/*.puml
done < <(printf '%s\n' "${sources[@]%/*}" | sort -u)

echo "Готово: ${#sources[@]} диаграмм в ${render_dir#"$repo_dir"/}"
