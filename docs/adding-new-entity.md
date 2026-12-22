# Adding a New Entity: Step-by-Step Instructions

---

## Overview

This guide walks you through adding a new entity to a Forge 1.20.1 mod. File locations use the standard Java layout (`src/main/java` and `src/main/resources`).

---

# A - Blockbench / Asset Export (client resources)

1. **Model & animation export (Blockbench)**

    - **Java model** (Old) - file type: `.java`
        - Suggested filename: `GirlModel.java`
        - Put in:  
          `src/main/java/com/cherrybxrry/inflatablemobgirls/entity/client/model/GirlModel.java`

    - **Bedrock model** (New) - file type: `.geo.json`
        - Suggested path:  
          `src/main/resources/assets/inflatablemobgirls/models/entity/girl.geo.json`

    - **Texture** - file type: `.png`
        - Suggested path & filename:  
          `src/main/resources/assets/inflatablemobgirls/textures/entity/girl/girl.png`
        - If variants exist, use `girl_variantname.png`.

    - **Animation file** - file type: `.animation.json`.
        - Suggested path:  
          `src/main/resources/assets/inflatablemobgirls/animations/girl.animation.json`

> Tip: If Blockbench exported constants like `LAYER_LOCATION`, move them into `ModModelLayers` (see Client section).

---

# B - Java Entity Implementation (server + common)

**Files, types, and locations**

1. **Entity class** - `GirlEntity.java` (`.java`)
    - Path:  
      `src/main/java/com/cherrybxrry/inflatablemobgirls/entity/custom/GirlEntity.java`
    - Responsibilities:
        - Extend your base mob class (IMGEntity base class).
        - Define hitbox constants, constructor, `createAttributes()`, `registerGoals()`, sound functions, `tick()`, `mobInteract()`, `isFood()`, `setTame()`, `getLeashOffset()`, `stopAllAnimations()`, animation-state helpers, data accessors/serializers.
    - Constructor example:
      ```java
      public GirlEntity(EntityType<? extends TamableAnimal> type, Level level) {
          super(type, level, DEFAULT_HEIGHT, SIT_HEIGHT, WIDTH, ATTACK_LENGTH);
      }
      ```

2. **Entity registration** - `ModEntities.java` (`.java`)
    - Path:  
      `src/main/java/com/cherrybxrry/inflatablemobgirls/entity/ModEntities.java`
    - Register `EntityType<GirlEntity>` using `DeferredRegister`.

3. **Attribute registration / event subscriber** - `ModEventBusEvents.java` (`.java`)
    - Path:  
      `src/main/java/com/cherrybxrry/inflatablemobgirls/event/ModEventBusEvents.java`
    - Hook `createAttributes()` into `EntityAttributeCreationEvent` so Forge registers attributes.

4. **Spawn Restriction registration / event subscriber** - `ModEventBusEvents.java` (`.java`)
    - Path:  
      `src/main/java/com/cherrybxrry/inflatablemobgirls/event/ModEventBusEvents.java`
    - Hook `checkIMGSpawnRules()` into `SpawnPlacementRegisterEvent` so that entities spawn corectly.

5. **Loot tables (data pack)**
    - `ModEntityLootTables.java` for data generation:  
      `src/main/java/com/cherrybxrry/inflatablemobgirls/datagen/loot/ModEntityLootTables.java`

6. **Localization (lang file)**
    - JSON path:  
      `src/main/resources/assets/inflatablemobgirls/lang/en_us.json`
    - Example entries:
      ```json
      {
        "entity.inflatablemobgirls.girl": "Girl",
        "item.inflatablemobgirls.girl_spawn_egg": "Girl Spawn Egg"
      }
      ```

7. **Sounds**
    - Sound files (`.ogg`):  
      `src/main/resources/assets/inflatablemobgirls/sounds/girl/`
    - `sounds.json`:  
      `src/main/resources/assets/inflatablemobgirls/sounds.json`
    - Register `SoundEvent`s in `ModSounds.java` (under `sound/ModSounds.java`).

> Tip: If you need the entity to spawn in the dark add this method to the entity class:
> ```java
>  @Override
>  public float getWalkTargetValue(@NotNull BlockPos pos, @NotNull LevelReader level) {
>  return 0.5F;
>}
> ```

---

# B.1 - Adding Variants

1. **Create the variant enum** - `GirlVariant.json`
    - Path:
      `src/main/java/com/cherrybxrry/inflatablemobgirls/entity/variant/GirlVariant.java`
    - Example:
      ```java
      public enum GirlVariant {
         DEFAULT(0),
         SOULFIRE(1);
      
         private static final GirlVariant[] BY_ID = Arrays.stream(values()).sorted(Comparator.
               comparingInt(GirlVariant::getId)).toArray(GirlVariant[]::new);
         private final int id;
      
         GirlVariant(int id) {
           this.id = id;
         }
      
         public int getId() {
           return this.id;
         }
      
         public static GirlVariant byId(int id) {
           return BY_ID[id % BY_ID.length];
         }
      }
      ```

2. **Register the serializer** - `ModEntityDataSerializers.java`
    ```java
    public static final EntityDataSerializer<GirlVariant> GIRL_VARIANT =
           makeSerializer(GirlVariant.class);
    ```

3. **Add synced data to the entity class** - `GirlEntity.java`
    ```java
    private static final EntityDataAccessor<GirlVariant> DATA_VARIANT_ID =
        SynchedEntityData.defineId(GirlEntity.class, ModEntityDataSerializers.GIRL_VARIANT);
    
    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_VARIANT_ID, GirlVariant.DEFAULT);
    }
    
    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("variant", getVariant().name());
    }
    
    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        GirlVariant variant = GirlVariant.valueOf(tag.getString("variant"));
        this.setVariant(variant);
    }
    
    public void setVariant(GirlVariant variant) {
        this.entityData.set(DATA_VARIANT_ID, variant);
    }
    
    public GirlVariant getVariant() {
        return this.entityData.get(DATA_VARIANT_ID);
    }
    
    static {
        DATA_VARIANT_ID = SyncedEntityData.defineId(GirlEntity.class, ModEntityDataSerializers.GIRL_VARIANT);
    }
    ```

---

# C - Client-side (models, layers, renderers, client events)

1. **Model class** - `GirlModel.java`
    - Path:  
      `src/main/java/com/cherrybxrry/inflatablemobgirls/entity/client/model/GirlModel.java`
    - Extend `HierarchicalModel<T>`; ensure `root()` returns `root`. Make `setupAnim()` reset poses and apply head rotation (see tips).

2. **Model layer registration** - `ModModelLayers.java` (`.java`)
    - Path:  
      `src/main/java/com/cherrybxrry/inflatablemobgirls/entity/client/ModModelLayers.java`
    - Example constant:
      ```java
      public static final ModelLayerLocation GIRL_LAYER =
          new ModelLayerLocation(new ResourceLocation(MOD_ID, "girl_layer"), "main");
      ```

3. **Client event subscriptions** - `ModEventBusClientEvents.java` (`.java`)
    - Path:  
      `src/main/java/com/cherrybxrry/inflatablemobgirls/event/ModEventBusClientEvents.java`
    - Register model layer baking and renderer registration here (call `event.registerEntityRenderer(...)`).

4. **Renderer** - `GirlRenderer.java` (`.java`)
    - Path:  
      `src/main/java/com/cherrybxrry/inflatablemobgirls/entity/client/renderer/GirlRenderer.java`
    - Extend:  
      `MobRenderer<GirlEntity, GirlModel<GirlEntity>>`
    - Constructor example:
      ```java
      public GirlRenderer(EntityRendererProvider.Context context) {
          super(context, new GirlModel<>(context.bakeLayer(ModModelLayers.GIRL_LAYER)), 1);
      }
      ```
    - Implement `getTextureLocation()`
      - No variants example:
        ```java
        @Override
        public @NotNull ResourceLocation getTextureLocation(@NotNull GirlEntity entity) {
            ResourceLocation texture = ResourceLocation.tryParse(MOD_ID + ":textures/entity/girl/girl.png");
            if (texture == null) {
                throw new IllegalArgumentException("Invalid resource location for variant: " + entity.getVariant());
            }
            return texture;
        }
        ```
      - Variants example:
        ```java
        public static final Map<GirlVariant, ResourceLocation> LOCATION_BY_VARIANT =
            Util.make(Maps.newEnumMap(GirlVariant.class), (map) -> {
                map.put(GirlVariant.DEFAULT,
                    ResourceLocation.tryParse(MOD_ID + ":textures/entity/girl/girl.png"));
                map.put(GirlVariant.EXAMPLE,
                    ResourceLocation.tryParse(MOD_ID + ":textures/entity/girl/girl_example.png"));
            });
        
        @Override
        public @NotNull ResourceLocation getTextureLocation(@NotNull GirlEntity entity) {
            ResourceLocation texture = LOCATION_BY_VARIANT.get(entity.getVariant());
            if (texture == null) {
                throw new IllegalArgumentException("Invalid resource location for variant: " + entity.getVariant());
            }
            return texture;
        }
        ```
    - Handle baby scaling in `render()`.

> Tip: Here's an example of the bare minimum needed for the GirlModel.java class:
>   ```java
>   public class GirlModel<T extends GirlEntity> extends HierarchicalModel<T> {
>       private static final String ID = "girl";
>       
>       private final DynamicModelParts parts;
>       private final ModelPart root, head; 
>       
>       public GhastGirlModel(ModelPart root) {
>           GeometryLoader.GeometryData geometry = GeometryLoader.getGeometry(ID);
>           this.parts = new DynamicModelParts(root, geometry.parentByName());
>           this.root = parts.root();
>
>           this.hips = this.part("hips");
>           this.head = this.part("head");
>       }
> 
>       public static LayerDefinition createBodyLayer() {
>           GeometryLoader.GeometryData geometry = GeometryLoader.getGeometry(ID);
>           return GeometryLayerBuilder.build(geometry);
>       }
> 
>       private ModelPart part(String name) {
>           return parts.get(name);
>       }
>       
>       @Override
>       public void setupAnim(@NotNull GhastGirlEntity ghastGirl, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
>           this.root.getAllParts().forEach(ModelPart::resetPose);
>           this.applyHeadRotation(netHeadYaw, headPitch, ageInTicks);
>       }
>      
>       @Override
>       public void renderToBuffer(@NotNull PoseStack poseStack, @NotNull VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
>           root.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
>       }
>
>       private void applyHeadRotation(float netHeadYaw, float headPitch, float ageInTicks) {
>           netHeadYaw = Mth.clamp(netHeadYaw, -30.0F, 30.0F);
>           headPitch = Mth.clamp(headPitch, -25.0F, 45.0F);
>
>           this.head.yRot = netHeadYaw * (float) (Math.PI / 180F);
>           this.head.xRot = headPitch * (float) (Math.PI / 180F);
>       }
>
>       @Override
>       public @NotNull ModelPart root() {
>           return root;
>       }
>   }
>   ```

---

# D - Spawn Egg & Item Registration

1. **Register spawn egg** - `ModItems.java` (`.java`)
    - Path:  
      `src/main/java/com/cherrybxrry/inflatablemobgirls/item/ModItems.java`
    - Register `SpawnEggItem` and link it to the `EntityType` you created.

2. **Lang entry** - add spawn egg name to `en_us.json` (see B.5).
3. **Creative tab** - add spawn egg to your creative tab in `ModCreativeModeTabs.java`.
4. **Item model / data gen** - generate item model JSON under:   
   `src/main/java/.../datagen/ModeItemModelProvider.java`

---

# E - Data Pack Providers & JSONs

Keep these JSONs under `src/main/resources/`:

- `assets/inflatablemobgirls/lang/en_us.json`
- `assets/inflatablemobgirls/sounds.json`
- `assets/inflatablemobgirls/models/entity/girl.geo.json`
- `assets/inflatablemobgirls/animations/entity/girl.animation.json`

---

# F - Quick Implementation Tips & Common Pitfalls

- **Java model edits:** (Old)
    - Ensure the exported class signature is:  
      `public class GirlModel<T extends Entity> extends HierarchicalModel<T>`
    - `root()` must return the `ModelPart root;`.
    - In `setupAnim()`, call:
      ```java
      this.root.getAllParts().forEach(ModelPart::resetPose);
      ```
      before applying animations.
    - Move any `LAYER_LOCATION` into `ModModelLayers` and reference it from the model and renderer.
- **Attributes:** Register attributes in `ModEventBusEvents` using the attribute creation event so they’re present at spawn.
- **ResourceLocations:** Prefer:
  ```java
  SafeResourceLocation.of(MOD_ID, "textures/entity/girl/girl.png")