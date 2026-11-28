#!/usr/bin/env bash
# Finds the jar that holds Minecraft's client assets and packs the files Dark Torch derives its own from
# (blockstates, models, item models, textures, en_us lang, block loot tables and tags) into build/vanilla-ref.tgz.
set -uo pipefail
ASSETS=""
while IFS= read -r j; do
  if unzip -l "$j" 2>/dev/null | grep -q 'assets/minecraft/textures/block/torch.png'; then ASSETS=$j; break; fi
done < <(find build "$HOME/.gradle" -name '*.jar' -size +2M 2>/dev/null)
echo "assets jar: ${ASSETS:-none}"
[ -z "$ASSETS" ] && exit 0
rm -rf build/vanilla-ref && mkdir -p build/vanilla-ref
unzip -q -o "$ASSETS" 'assets/minecraft/blockstates/*' 'assets/minecraft/models/*' 'assets/minecraft/items/*' \
  'assets/minecraft/textures/block/*' 'assets/minecraft/textures/item/*' 'assets/minecraft/textures/particle/*' \
  'assets/minecraft/particles/*' 'assets/minecraft/lang/en_us.json' 'assets/minecraft/textures/entity/creeper/*' 'assets/minecraft/textures/entity/sheep/*' 'assets/minecraft/textures/entity/equipment/*' 'assets/minecraft/textures/entity/wither/*' 'assets/minecraft/textures/entity/illager/*' 'assets/minecraft/textures/entity/vex/*' 'assets/minecraft/equipment/*' -d build/vanilla-ref || true
JAR=$(find build/moddev/artifacts -name 'minecraft-patched-*.jar' | head -1)
unzip -q -o "$JAR" 'data/minecraft/loot_table/blocks/*' 'data/minecraft/loot_table/entities/*' 'data/minecraft/loot_table/shearing/*' 'data/minecraft/tags/block/*' 'data/minecraft/tags/entity_type/*' 'data/minecraft/worldgen/biome/*' 'data/minecraft/tags/item/*' 'data/minecraft/recipe/*' 'data/minecraft/advancement/recipes/decorations/*' 'data/minecraft/advancement/recipes/tools/*' -d build/vanilla-ref || true
unzip -q -o "$ASSETS" 'data/minecraft/loot_table/blocks/*' 'data/minecraft/loot_table/entities/*' 'data/minecraft/loot_table/shearing/*' 'data/minecraft/tags/block/*' 'data/minecraft/tags/entity_type/*' 'data/minecraft/worldgen/biome/*' 'data/minecraft/tags/item/*' 'data/minecraft/recipe/*' 'data/minecraft/advancement/recipes/decorations/*' 'data/minecraft/advancement/recipes/tools/*' -d build/vanilla-ref 2>/dev/null || true
tar -czf build/vanilla-ref.tgz -C build vanilla-ref
du -sh build/vanilla-ref.tgz
