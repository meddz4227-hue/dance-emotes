mkdir -p out
gradle cp --no-daemon --stacktrace > out/gradle.log 2>&1
CP=$(cat cp.txt)
p=net.minecraft.client
for c in $p.renderer.item.ItemModelResolver $p.gui.screens.Screen $p.gui.GuiGraphicsExtractor $p.KeyMapping '$p.KeyMapping$Category' $p.Minecraft $p.gui.Gui $p.gui.components.Button '$p.gui.components.Button$Builder' $p.gui.components.CycleButton '$p.gui.components.CycleButton$Builder' \
  net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents com.mojang.blaze3d.platform.InputConstants net.minecraft.resources.Identifier net.minecraft.network.chat.Component ; do
  c=${c/\$p/$p}; echo "=== $c"; javap -cp "$CP" -p "$c"; done > out/api.txt 2>&1
javap -cp "$CP" -p -c $p.renderer.item.ItemModelResolver > out/resolver.txt 2>&1
JAR=$(echo "$CP" | tr ':' '\n' | while read j; do unzip -l "$j" 2>/dev/null | grep -q 'assets/minecraft/items/bow.json' && echo "$j" && break; done)
echo "JAR=$JAR" >> out/gradle.log
if [ -n "$JAR" ]; then
  for f in items/bow items/diamond_sword items/diamond_spear items/mace items/shield items/diamond_pickaxe models/item/bow models/item/bow_pulling_0 models/item/handheld models/item/diamond_spear models/item/diamond_spear_in_hand models/item/spear_in_hand models/item/mace models/item/handheld_mace; do echo "=== $f"; unzip -p "$JAR" assets/minecraft/$f.json; echo; done > out/assets.txt 2>&1
else find ~/.gradle .gradle -name '*.jar' | grep -i minecraft >> out/gradle.log; fi
