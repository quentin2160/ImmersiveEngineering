# Port 1.21.1 → Minecraft 26.1.2 / NeoForge 26.1.2.114

Branch: `port-26.1.2`. Build: `JAVA_HOME=<JDK 25> ./gradlew --no-configuration-cache compileJava`.

## Status

| Source set | State |
|---|---|
| build (Gradle 9.2.1, MDG 2.0.150, Java 25, no Parchment: 26.1 is unobfuscated) | done |
| `manual` | **compiles** |
| `api` | **compiles** |
| `main` | in progress (~570 errors, client only (javac now reaches later phases), mostly client models/rendering; common code shrinking in javac's first phase; more will appear in later phases) |
| `datagen`, `test` | not started |
| optional compat (JEI, Jade, TOP, CC:Tweaked) | excluded in `build.gradle` (sources kept) |

## Decisions / compatibility layers

- **DualCodecs** is vendored (`src/vendor/dualcodecs`, MIT, upstream master = 1.21.11, v0.2): the published 0.1.2 references `ResourceLocation`. BlockModelSplitter 3.0.0 has no MC references and is used as-is.
- **`ResourceLocation` → `Identifier`**, `GuiGraphics` → `GuiGraphicsExtractor`, `render*` → `extract*`: applied mechanically.
- **Block entity / entity NBT**: `api/utils/ValueIOCompat` bridges `ValueInput/ValueOutput` ↔ `CompoundTag` (`MapCodec.assumeMapUnsafe(CompoundTag.CODEC)`), so IE's CompoundTag-based helpers stay unchanged. The save format is unchanged.
- **ItemStack/FluidStack NBT**: `api/utils/NbtCompat` (codec based) replaces `save/parse/parseOptional`.
- **Recipes**: `RecipeSerializer` is now a record. `IERecipeSerializer` wraps one (`vanilla()`), recipe classes hold an `IERecipeSerializer.Holder`, and registration goes through `RecipeSerializers.registerIE`. `RecipeIds` converts between `Identifier` and `ResourceKey<Recipe<?>>` and resolves results through `display()`.
- **Client recipes**: the client no longer has a `RecipeManager`. `blusunrize.lib.manual.utils.ClientRecipeCache` caches what `RecipesReceivedEvent` delivers, and `CachedRecipeList` uses it on the client. **TODO (main):** call `OnDatapackSyncEvent#sendRecipes` for all IE recipe types and `RecipeType.CRAFTING` (the manual needs it).
- **Capabilities (transfer API)**: IE keeps its legacy `IItemHandler/IFluidHandler/IEnergyStorage` logic.
  - Lookups: `api/utils/CapabilityUtils.get*` wraps the new handlers (`IItemHandler.of`, …).
  - Exposing: `api/utils/transfer/Legacy*Adapter.wrap(...)` turns legacy handlers into `ResourceHandler`/`EnergyHandler`. Operations are simulated, then applied on root transaction commit. **TODO:** switch registrations (`BlockCapabilityRegistration`, `ItemCapabilityRegistration`, entities) to `Capabilities.Item/Fluid/Energy.*` + adapters. Item capabilities must use `ItemAccess` (e.g. `ItemAccessEnergyHandler`), because mutating the passed stack no longer persists.
- **BERs**: `api/client/compat/LegacyBlockEntityRenderer` + `RecordingBufferSource` let the old immediate-mode `render(be, pt, poseStack, buffers, light, overlay)` code run on the render-state/submit pipeline (vertices are recorded, then replayed via `submitCustomGeometry`). Switch IE renderers from `BlockEntityRenderer<T>` to `LegacyBlockEntityRenderer<T>`.
- **Block models**: `ICacheKeyProvider` is now a `DynamicBlockStateModel`. The render layer is per quad (`BakedQuad.MaterialInfo`), so cache keys no longer include side or layer.
- **Multiblocks**: `Block#onRemove` is gone, and disassembly moved to `preRemoveSideEffects` on the master and dummy BEs. `neighborChanged` no longer receives the neighbor position (`fromPos` = own pos, marked TODO).
- **Wire network**: no longer extends `SavedData` (level attachment only). The pre-1.20.4 migration and the `DataStorageAccess` mixin are removed.
- `ItemCallback.USE_IEOBJ_RENDER`/BEWLR removed: dynamic IEOBJ items need a special item model.

## Added in the second session

- `api/utils/transfer/LegacyCapabilities`: keys pairing a transfer capability with IE's legacy handler type. They are accepted by `BECapabilityRegistrar`, `ItemCapabilityRegistrar`, the multiblock `CapabilityRegistrar`, `IEBlockCapabilityCaches` and `ICommonMultiblockContext#getCapabilityAt`. Item capabilities go through `ItemAccessAdapters`, which run the legacy handler on a copy of the stack and commit through `ItemAccess#exchange` (transactional).
- All IE BERs go through `IEBlockEntityRenderer`, which implements `LegacyBlockEntityRenderer`.
- `CodecRecipeSerializer` (main) replaces `implements RecipeSerializer` in IE's serializer classes. Registration goes through `RecipeSerializers.registerCodec`.
- `ValueIOCompat.save/saveInto/load/loadAndReturn/loadAllItems/saveAllItems` bridge `ValueIOSerializable` (FluidTank, ItemStackHandler, EnergyStorage, `SlotwiseItemHandler`) and `ContainerHelper`.
- `TooltipCompat.forward`: `appendHoverText` now uses the new `(…, TooltipDisplay, Consumer<Component>, …)` signature.
- Villager trades (now data driven: `VillagerTrade`/`TradeSet` registries) are set aside in `src/main/oldjava/.../VillagerTrades26Todo.java.txt`, to be rewritten as datagen. Loot functions/entries/conditions are registered directly as `MapCodec`s.
- Armor: `IEArmorMaterials` are plain `ArmorMaterial` records with equipment assets `immersiveengineering:steel`/`faraday` (**TODO: add `assets/immersiveengineering/equipment/*.json`**). Steel armor and tools are plain `Item`s built with `Item.Properties#humanoidArmor/pickaxe/sword`.
- `IESaveData` is codec based (`SavedDataType`, file `immersiveengineering/save_data`): **data from 1.21.1 worlds (mineral veins, received shaders) is not migrated**.
- Gunpowder barrel: `DirectionalMiningExplosion` extends `ServerExplosion` and destroys its own block list.
- `IngredientFluidStack` JSON format is now `{"ingredient": <SizedFluidIngredient>}` (Neo removed Single/TagFluidIngredient): **recipe data must be regenerated**.
- Glider: elytra hooks were removed from NeoForge, so it uses the `GLIDER` + `EQUIPPABLE` components; the extra damage when flying too fast is applied from `inventoryTick`.
- Item hooks that became components (`isEnchantable`, `getEnchantmentValue`, `isValidRepairItem`…) are kept but marked TODO: they must move into `Item.Properties`.

## Registry ids for items/blocks (Properties#setId)

Since 1.21.2, item and block properties must know their registry id before construction. `api/utils/RegistryIds` keeps the id being registered in a ThreadLocal while the registry supplier runs. All `IEItems`/`IEBlocks`/multiblock registrations go through `RegistryIds.withId`; items build their properties with `RegistryIds.itemProperties()` (`.useBlockDescriptionPrefix()` for block items); blocks get `RegistryIds.applyBlockId`. Any new item or block must follow the same pattern, or construction fails with "Item id not set".

## Remaining work in `main` (by size)

1. Client models (`client/models`, ~250 errors): `BakedModel`/`ItemOverrides`/`IUnbakedGeometry`/`ChunkRenderTypeSet` → `BlockStateModel` (+ `UnbakedModelLoader`) and item models (`ItemModel.Unbaked`, `items/*.json`), special item renderers.
2. Block-related code (`common/blocks`, ~460): capability registration, block method signatures, BE sync, shapes/state API.
3. Items (`common/items`, ~270): `use` → `InteractionResult`, armor (`ArmorItem` removed → equipment/`Equippable`), `UseAnim` → `ItemUseAnimation`, tooltips, item capabilities via `ItemAccess`.
4. Rendering (`client/render`, `client/fx`, `client/gui`): BER bridge, entity render states, particles (`TextureSheetParticle` removed), GUI pipelines.
5. Crafting (`common/crafting`): vanilla-like recipe classes (`CraftingInput`, `PlacementInfo`, displays), loot function/condition types now `MapCodec`s.
6. Mixins (`immersiveengineering.mixins.json`): check every target and accessor against 26.1.
7. Datagen: `ExistingFileHelper` and Neo's model/blockstate generators are gone → vanilla `ModelProvider`/`BlockModelGenerators`.

Scripts used for the mechanical passes are not part of the repo; every mechanical change is visible in the branch history.

### Notes (lot code commun)
- Retrogen : le marqueur de chunk est maintenant une attachment (`immersiveengineering:retrogen_marker`), les marqueurs 1.21.1 ne sont pas migrés.
- Villageois : chaque métier pointe vers `immersiveengineering:<métier>/level_<n>` (registre `trade_set`) ; les JSON restent à générer.
- Shaders : `func_modifyRender` ignoré (plus de callbacks setup/clear sur RenderType).
- Slot shader : sprite déplacé vers `gui/sprites/container/slot/shader.png`.
- Outils (marteau, coupe-fil, scie, jerrycan) : `getCraftingRemainder(ItemInstance)` via `ItemInstanceCompat`.

### Notes (lot client 1)
- Fluides : textures/teintes via `RegisterFluidModelsEvent` + `FluidRenderUtils` (remplace IClientFluidTypeExtensions).
- Couleurs : `BlockTintSource` (4 indices) ; items via la source de teinte `immersiveengineering:coloured_item` à référencer dans les modèles d'items (datagen à faire).
- Particules portées sur `SingleQuadParticle` ; les fractales sont rendues hors du moteur de particules.
- `IERenderTypes` : pipelines vanilla ; shaders GLSL IE (fullbright, points, VBO) pas encore portés ; stencil et lightmap blanche désactivés.
- Les lignes demandent maintenant `setLineWidth` par vertex (appelants à adapter).
- Catégorie de touches : `key.category.immersiveengineering.main` (lang à ajouter).

### Notes (lot client 2 : modèles et rendu)
- Modèles IE (OBJ, convoyeurs, côtés configurables, carottes, split, miroir, traversées) : loaders `UnbakedModelLoader` via `GeometryModelLoader`, géométrie `IEDynamicGeometry`, modèle cuit `BakedIEModel` (DynamicBlockStateModel). Le mixin `SingleVariantMixin` transforme les variantes de blockstate pointant vers ces modèles en modèles dynamiques : les JSON de blockstates n'ont pas besoin de changer.
- Les quads portent leur couche (ChunkSectionLayer) ; `shouldRenderGroup` des callbacks OBJ reçoit un `ChunkSectionLayer`.
- `DynamicModel` = modèle standalone (`ModelEvent.RegisterStandalone`).
- BlockModelSplitter remis en 2.x (l'API 3.x a changé).
- BER/entités anciens : adaptateurs `LegacyBlockEntityRenderer` / `LegacyEntityRenderer` (enregistrement des vertex puis soumission) ; items rendus via `RenderUtils.renderItem` (soumission différée).
- Couche IE des bipèdes : l'entité est stockée dans l'état de rendu (`RegisterRenderStateModifiersEvent`).
- Dégradés/TODO : bannière du powerpack, police unicode du manuel, textures des blueprints (seulement la particule), stencil, transforms d'items des convoyeurs/carottes à passer en JSON, modèles d'items (`items/*.json`) à générer, seau de potion via teinte `minecraft:potion`.

## Session 3: runtime

- `main` compiles fully; datagen source set is excluded from runs (`-PwithDatagen` to include it) until ported.
- Generated resources were converted from the 1.21.1 output with `tools/convert_data.py` (recipes: ingredient
  syntax, sized fluid ingredients, NeoForge custom ingredient keys; loot tables; component formats; wolf variant;
  renamed vanilla ids), `tools/convert_assets.py` (NeoForge OBJ texture slots) and `tools/gen_item_models.py`
  (`assets/*/items/*.json`, from an item dump made with `-PdumpItems`). Rerun the data converter on the 1.21.1 data,
  not on already-converted files.
- 26.1 binds item/fluid components after recipes are parsed: recipe outputs are now lazy (`TagOutput` stores
  `ItemStackTemplate`/tag keys, new `FluidOutput`), `immersiveengineering:components` replaces NeoForge's components
  fluid ingredient (which builds stacks while parsing).
- Items/blocks get their registry id through `IdAwareDeferredRegister`; global loot modifier list file removed;
  hero gifts moved to the NeoForge data map; mixins updated to 26.1 signatures.
- Client: reload listeners via `AddClientReloadListenersEvent`, manual entries added on first resource reload,
  multiblock manual preview uses a picture-in-picture renderer.
- Dedicated server starts, client reaches a world (Xvfb + llvmpipe, `-PquickPlay=<save>`).
- Known: spawn eggs use vanilla illager egg textures as placeholders; armor trims on item icons; wall particle
  textures; IE blocks not yet checked in game.

## Session 4: datagen

- Le datagen compile et tourne : `./gradlew runData -PwithDatagen`, puis `python3 tools/convert_assets.py`
  (slots de textures OBJ + `particle`) et `python3 tools/gen_item_models.py` (définitions `assets/*/items`, nécessite
  `run/ie_items.json` produit par `-PdumpItems`).
- Les générateurs de modèles/blockstates NeoForge 1.21.1 (supprimés en 26.1) sont vendorisés dans
  `data/compat/neoforge` (LGPL, voir README.md). `RenderType` du datagen est un simple nom de couche.
- Datagen : composants d'items liés à la main (`IEDataGenerator.bindComponents`), tags non résolus via
  `HolderSet.emptyNamed` (`IngredientUtils.of/fluidTag`, `DataGenUtils.ITEMS`).
- Structures mises à jour par le DataFixer déplacées dans `src/main/resources`.
- Électrode en graphite : un item empilable ne peut plus avoir `MAX_DAMAGE` ; durabilité gérée par
  `ItemUtils.damageStackableItem` + surcharges de l'item (corrige aussi l'usure des lames de scierie).
- Crates/panneaux : `useBlockDescriptionPrefix()` (noms manquants en jeu).
- Trims d'armure : définitions `select` sur `trim_material` générées par `tools/gen_item_models.py`.
- Oeufs d'apparition : textures propres (`textures/item/*_spawn_egg.png`), plus de modèle teinté.
- `tools/fix_particles.py` ajoute une texture `particle` à tous les modèles (avertissements + textures manquantes).
- `manual/icon` (rendu des icônes pour l'export web du manuel) n'est pas porté : outil de dev, inutile au mod.

## Session 5 : tests fonctionnels et compatibilités

- Multiblocs vérifiés en jeu : four à coke, fonderie, haut fourneau (+ amélioré), four à arc, presse,
  mélangeur, raffinerie, générateur diesel, embouteilleuse, réservoir, silo, excavatrice + roue à godets.
- Corrigé : le silo sauvegardait une pile > 99 (crash à la sauvegarde/synchro).
- Compat : JEI 29.54 (26.1.2), Jade 26.1.12, The One Probe 14.0.2 portés et testés (`-PwithJade`, `-PwithTop`
  pour les lancer en dev). CC:Tweaked n'existe pas encore pour 26.1 : module exclu.
- `./gradlew build` produit le jar ; testé sur un vrai serveur NeoForge 26.1.2.114 (installeur officiel) : démarrage
  propre, 2614 recettes, monde généré.
- Les tests JUnit n'étaient jamais exécutés par le build amont (pas de plateforme JUnit) ; Gradle 9 échoue dans ce
  cas, d'où `failOnNoDiscoveredTests = false`. Lancés à la main, 18/19 passent ; `CatenaryTracerTest` échoue déjà en
  amont (connexion entre deux points du même bloc).

## Session 6 : fonctionnalités restantes

- Échanges des villageois IE : data-driven (`VillagerTradeProvider` en datagen → `villager_trade/` + `trade_set/`),
  nouvelles fonctions de loot `random_item` (teintures) et `orevein_map` (carte de filon, abandonnée s'il n'y en a pas).
  Différences : le prix des pièces de revolver est aléatoire (5-19) au lieu de dépendre du tier, et les offres
  « rerollées » après achat (pièces de revolver, cartes) se renouvellent au réapprovisionnement.
- Enchantement/réparation via composants (`enchantable`, `repairable`) et hooks NeoForge `supportsEnchantment` /
  `isPrimaryItemFor` (marteau, pince, bouclier, combinaison Faraday, objets IE de base).
- `inventoryTick` n'a plus d'index de slot : sac à dos et caisse portée testés via `EquipmentSlot.CHEST`
  (avant, le sac à dos fonctionnait aussi depuis l'inventaire).
- Infobulles des convoyeurs et rideaux via `BlockItemIE.IHoverTextBlock`.
- Rail détecteur : niveau de comparateur des wagonnets IE via `DetectorRailMixin`.
- Bannière (et bannière de shader) sur le sac à dos, rendue à partir des quads du modèle d'item.
- Pipeline de ressources : `runData -PwithDatagen` puis `tools/convert_assets.py`, `tools/gen_item_models.py`,
  `tools/fix_particles.py`.

- Infobulle d'overlay IE : style de sprite `block_overlay` (cadre orange).
- Tête cachée (easter egg « headshot ») et haut du corps caché en caisse : `ModelFeatureRendererMixin`, car la
  visibilité des parties de modèle est fixée juste avant le dessin en 26.1.

Seul reste visuel : la découpe au stencil du remplissage de l'embouteilleuse (les render types ne peuvent plus activer
le stencil) ; le chemin sans stencil est utilisé, comme avec `stencilBufferEnabled=false`.

