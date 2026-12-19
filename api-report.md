### grep net/minecraft/world/entity/LivingEntity FallFlying|Gliding|glid
  private void travelFallFlying(net.minecraft.world.phys.Vec3);
  public void stopFallFlying();
  private net.minecraft.world.phys.Vec3 updateFallFlyingMovement(net.minecraft.world.phys.Vec3);
  private void handleFallFlyingCollisions(double, double);
  protected void updateFallFlying();
  public boolean isFallFlying();
  public int getFallFlyingTicks();
  private boolean lambda$updateFallFlying$0(net.minecraft.world.entity.EquipmentSlot);
### grep net/minecraft/world/entity/player/Player FallFlying|Gliding|glid|Abilities|sendOverlayMessage
  private final net.minecraft.world.entity.player.Abilities abilities;
  public net.minecraft.world.entity.player.Abilities getAbilities();
  public void sendOverlayMessage(net.minecraft.network.chat.Component);
  public boolean tryToStartFallFlying();
  public void startFallFlying();
  public void onUpdateAbilities();
### grep net/minecraft/world/entity/Entity FallFlying|Gliding|setSharedFlag
  public void setSharedFlagOnFire(boolean);
  protected void setSharedFlag(int, boolean);
### net/minecraft/world/entity/player/Abilities
Compiled from "Abilities.java"
public class net.minecraft.world.entity.player.Abilities {
  private static final boolean DEFAULT_INVULNERABLE;
  private static final boolean DEFAULY_FLYING;
  private static final boolean DEFAULT_MAY_FLY;
  private static final boolean DEFAULT_INSTABUILD;
  private static final boolean DEFAULT_MAY_BUILD;
  private static final float DEFAULT_FLYING_SPEED;
  private static final float DEFAULT_WALKING_SPEED;
  public boolean invulnerable;
  public boolean flying;
  public boolean mayfly;
  public boolean instabuild;
  public boolean mayBuild;
  private float flyingSpeed;
  private float walkingSpeed;
  public net.minecraft.world.entity.player.Abilities();
  public float getFlyingSpeed();
  public void setFlyingSpeed(float);
  public float getWalkingSpeed();
  public void setWalkingSpeed(float);
  public net.minecraft.world.entity.player.Abilities$Packed pack();
  public void apply(net.minecraft.world.entity.player.Abilities$Packed);
}
### grep net/minecraft/world/phys/EntityHitResult getEntity
  public net.minecraft.world.entity.Entity getEntity();
### grep net/minecraft/world/damagesource/DamageSources indirectMagic|magic
  private final net.minecraft.world.damagesource.DamageSource magic;
  public net.minecraft.world.damagesource.DamageSource magic();
  public net.minecraft.world.damagesource.DamageSource indirectMagic(net.minecraft.world.entity.Entity, net.minecraft.world.entity.Entity);
### grep net/minecraft/world/entity/projectile/hurtingprojectile/SmallFireball onHit
  protected void onHitEntity(net.minecraft.world.phys.EntityHitResult);
  protected void onHitBlock(net.minecraft.world.phys.BlockHitResult);
  protected void onHit(net.minecraft.world.phys.HitResult);
### mfull net/minecraft/world/entity/projectile/hurtingprojectile/SmallFireball onHitEntity
  protected void onHitEntity(net.minecraft.world.phys.EntityHitResult);
    Code:
         0: aload_0
         1: aload_1
         2: invokespecial #19                 // Method net/minecraft/world/entity/projectile/hurtingprojectile/Fireball.onHitEntity:(Lnet/minecraft/world/phys/EntityHitResult;)V
         5: aload_0
         6: invokevirtual #23                 // Method level:()Lnet/minecraft/world/level/Level;
         9: astore_3
        10: aload_3
        11: instanceof    #29                 // class net/minecraft/server/level/ServerLevel
        14: ifeq          85
        17: aload_3
        18: checkcast     #29                 // class net/minecraft/server/level/ServerLevel
        21: astore_2
        22: aload_1
        23: invokevirtual #31                 // Method net/minecraft/world/phys/EntityHitResult.getEntity:()Lnet/minecraft/world/entity/Entity;
        26: astore_3
        27: aload_0
        28: invokevirtual #37                 // Method getOwner:()Lnet/minecraft/world/entity/Entity;
        31: astore        4
        33: aload_3
        34: invokevirtual #40                 // Method net/minecraft/world/entity/Entity.getRemainingFireTicks:()I
        37: istore        5
        39: aload_3
        40: ldc           #46                 // float 5.0f
        42: invokevirtual #47                 // Method net/minecraft/world/entity/Entity.igniteForSeconds:(F)V
        45: aload_0
        46: invokevirtual #51                 // Method damageSources:()Lnet/minecraft/world/damagesource/DamageSources;
        49: aload_0
        50: aload         4
        52: invokevirtual #55                 // Method net/minecraft/world/damagesource/DamageSources.fireball:(Lnet/minecraft/world/entity/projectile/hurtingprojectile/Fireball;Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/world/damagesource/DamageSource;
        55: astore        6
        57: aload_3
        58: aload_2
        59: aload         6
        61: ldc           #46                 // float 5.0f
        63: invokevirtual #61                 // Method net/minecraft/world/entity/Entity.hurtServer:(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Z
        66: ifne          78
        69: aload_3
        70: iload         5
        72: invokevirtual #65                 // Method net/minecraft/world/entity/Entity.setRemainingFireTicks:(I)V
        75: goto          85
        78: aload_2
        79: aload_3
        80: aload         6
        82: invokestatic  #69                 // Method net/minecraft/world/item/enchantment/EnchantmentHelper.doPostAttackEffects:(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;)V
        85: return
### grep net/neoforged/neoforge/event/entity/ProjectileImpactEvent public
public class net.neoforged.neoforge.event.entity.ProjectileImpactEvent extends net.neoforged.neoforge.event.entity.EntityEvent implements net.neoforged.bus.api.ICancellableEvent {
  public net.neoforged.neoforge.event.entity.ProjectileImpactEvent(net.minecraft.world.entity.projectile.Projectile, net.minecraft.world.phys.HitResult);
  public net.minecraft.world.phys.HitResult getRayTraceResult();
  public net.minecraft.world.entity.projectile.Projectile getProjectile();
### mfull net/minecraft/world/entity/monster/Monster isDarkEnoughToSpawn
  public static boolean isDarkEnoughToSpawn(net.minecraft.world.level.ServerLevelAccessor, net.minecraft.core.BlockPos, net.minecraft.util.RandomSource);
    Code:
         0: aload_0
         1: getstatic     #68                 // Field net/minecraft/world/level/LightLayer.SKY:Lnet/minecraft/world/level/LightLayer;
         4: aload_1
         5: invokeinterface #74,  3           // InterfaceMethod net/minecraft/world/level/ServerLevelAccessor.getBrightness:(Lnet/minecraft/world/level/LightLayer;Lnet/minecraft/core/BlockPos;)I
        10: aload_2
        11: bipush        32
        13: invokeinterface #80,  2           // InterfaceMethod net/minecraft/util/RandomSource.nextInt:(I)I
        18: if_icmple     23
        21: iconst_0
        22: ireturn
        23: aload_0
        24: invokeinterface #86,  1           // InterfaceMethod net/minecraft/world/level/ServerLevelAccessor.dimensionType:()Lnet/minecraft/world/level/dimension/DimensionType;
        29: astore_3
        30: aload_3
        31: invokevirtual #90                 // Method net/minecraft/world/level/dimension/DimensionType.monsterSpawnBlockLightLimit:()I
        34: istore        4
        36: iload         4
        38: bipush        15
        40: if_icmpge     60
        43: aload_0
        44: getstatic     #98                 // Field net/minecraft/world/level/LightLayer.BLOCK:Lnet/minecraft/world/level/LightLayer;
        47: aload_1
        48: invokeinterface #74,  3           // InterfaceMethod net/minecraft/world/level/ServerLevelAccessor.getBrightness:(Lnet/minecraft/world/level/LightLayer;Lnet/minecraft/core/BlockPos;)I
        53: iload         4
        55: if_icmple     60
        58: iconst_0
        59: ireturn
        60: aload_0
        61: invokeinterface #101,  1          // InterfaceMethod net/minecraft/world/level/ServerLevelAccessor.getLevel:()Lnet/minecraft/server/level/ServerLevel;
        66: invokevirtual #105                // Method net/minecraft/server/level/ServerLevel.isThundering:()Z
        69: ifeq          84
        72: aload_0
        73: aload_1
        74: bipush        10
        76: invokeinterface #111,  3          // InterfaceMethod net/minecraft/world/level/ServerLevelAccessor.getMaxLocalRawBrightness:(Lnet/minecraft/core/BlockPos;I)I
        81: goto          91
        84: aload_0
        85: aload_1
        86: invokeinterface #115,  2          // InterfaceMethod net/minecraft/world/level/ServerLevelAccessor.getMaxLocalRawBrightness:(Lnet/minecraft/core/BlockPos;)I
        91: istore        5
        93: iload         5
        95: aload_3
        96: invokevirtual #118                // Method net/minecraft/world/level/dimension/DimensionType.monsterSpawnLightTest:()Lnet/minecraft/util/valueproviders/IntProvider;
        99: aload_2
       100: invokeinterface #122,  2          // InterfaceMethod net/minecraft/util/valueproviders/IntProvider.sample:(Lnet/minecraft/util/RandomSource;)I
       105: if_icmpgt     112
       108: iconst_1
       109: goto          113
       112: iconst_0
       113: ireturn
### code net/minecraft/world/entity/ai/goal/SwellGoal
Compiled from "SwellGoal.java"
public class net.minecraft.world.entity.ai.goal.SwellGoal extends net.minecraft.world.entity.ai.goal.Goal {
  private final net.minecraft.world.entity.monster.Creeper creeper;

  private net.minecraft.world.entity.LivingEntity target;

  public net.minecraft.world.entity.ai.goal.SwellGoal(net.minecraft.world.entity.monster.Creeper);
    Code:
         0: aload_0
         1: invokespecial #1                  // Method net/minecraft/world/entity/ai/goal/Goal."<init>":()V
         4: aload_0
         5: aload_1
         6: putfield      #7                  // Field creeper:Lnet/minecraft/world/entity/monster/Creeper;
         9: aload_0
        10: getstatic     #13                 // Field net/minecraft/world/entity/ai/goal/Goal$Flag.MOVE:Lnet/minecraft/world/entity/ai/goal/Goal$Flag;
        13: invokestatic  #19                 // Method java/util/EnumSet.of:(Ljava/lang/Enum;)Ljava/util/EnumSet;
        16: invokevirtual #25                 // Method setFlags:(Ljava/util/EnumSet;)V
        19: return

  public boolean canUse();
    Code:
         0: aload_0
         1: getfield      #7                  // Field creeper:Lnet/minecraft/world/entity/monster/Creeper;
         4: invokevirtual #29                 // Method net/minecraft/world/entity/monster/Creeper.getTarget:()Lnet/minecraft/world/entity/LivingEntity;
         7: astore_1
         8: aload_0
         9: getfield      #7                  // Field creeper:Lnet/minecraft/world/entity/monster/Creeper;
        12: invokevirtual #35                 // Method net/minecraft/world/entity/monster/Creeper.getSwellDir:()I
        15: ifgt          44
        18: aload_1
        19: ifnull        48
        22: aload_1
        23: invokevirtual #39                 // Method net/minecraft/world/entity/LivingEntity.isDeadOrDying:()Z
        26: ifne          48
        29: aload_0
        30: getfield      #7                  // Field creeper:Lnet/minecraft/world/entity/monster/Creeper;
        33: aload_1
        34: invokevirtual #45                 // Method net/minecraft/world/entity/monster/Creeper.distanceToSqr:(Lnet/minecraft/world/entity/Entity;)D
        37: ldc2_w        #49                 // double 9.0d
        40: dcmpg
        41: ifge          48
        44: iconst_1
        45: goto          49
        48: iconst_0
        49: ireturn

  public void start();
    Code:
         0: aload_0
         1: getfield      #7                  // Field creeper:Lnet/minecraft/world/entity/monster/Creeper;
         4: invokevirtual #51                 // Method net/minecraft/world/entity/monster/Creeper.getNavigation:()Lnet/minecraft/world/entity/ai/navigation/PathNavigation;
         7: invokevirtual #55                 // Method net/minecraft/world/entity/ai/navigation/PathNavigation.stop:()V
        10: aload_0
        11: aload_0
        12: getfield      #7                  // Field creeper:Lnet/minecraft/world/entity/monster/Creeper;
        15: invokevirtual #29                 // Method net/minecraft/world/entity/monster/Creeper.getTarget:()Lnet/minecraft/world/entity/LivingEntity;
        18: putfield      #60                 // Field target:Lnet/minecraft/world/entity/LivingEntity;
        21: return

  public void stop();
    Code:
         0: aload_0
         1: aconst_null
         2: putfield      #60                 // Field target:Lnet/minecraft/world/entity/LivingEntity;
         5: return

  public boolean requiresUpdateEveryTick();
    Code:
         0: iconst_1
         1: ireturn

  public void tick();
    Code:
         0: aload_0
         1: getfield      #60                 // Field target:Lnet/minecraft/world/entity/LivingEntity;
         4: ifnull        85
         7: aload_0
         8: getfield      #60                 // Field target:Lnet/minecraft/world/entity/LivingEntity;
        11: invokevirtual #39                 // Method net/minecraft/world/entity/LivingEntity.isDeadOrDying:()Z
        14: ifne          85
        17: aload_0
        18: getfield      #7                  // Field creeper:Lnet/minecraft/world/entity/monster/Creeper;
        21: aload_0
        22: getfield      #60                 // Field target:Lnet/minecraft/world/entity/LivingEntity;
        25: invokevirtual #45                 // Method net/minecraft/world/entity/monster/Creeper.distanceToSqr:(Lnet/minecraft/world/entity/Entity;)D
        28: ldc2_w        #68                 // double 49.0d
        31: dcmpl
        32: ifle          46
        35: aload_0
        36: getfield      #7                  // Field creeper:Lnet/minecraft/world/entity/monster/Creeper;
        39: iconst_m1
        40: invokevirtual #64                 // Method net/minecraft/world/entity/monster/Creeper.setSwellDir:(I)V
        43: goto          93
        46: aload_0
        47: getfield      #7                  // Field creeper:Lnet/minecraft/world/entity/monster/Creeper;
        50: invokevirtual #70                 // Method net/minecraft/world/entity/monster/Creeper.getSensing:()Lnet/minecraft/world/entity/ai/sensing/Sensing;
        53: aload_0
        54: getfield      #60                 // Field target:Lnet/minecraft/world/entity/LivingEntity;
        57: invokevirtual #74                 // Method net/minecraft/world/entity/ai/sensing/Sensing.hasLineOfSight:(Lnet/minecraft/world/entity/Entity;)Z
        60: ifne          74
        63: aload_0
        64: getfield      #7                  // Field creeper:Lnet/minecraft/world/entity/monster/Creeper;
        67: iconst_m1
        68: invokevirtual #64                 // Method net/minecraft/world/entity/monster/Creeper.setSwellDir:(I)V
        71: goto          93
        74: aload_0
        75: getfield      #7                  // Field creeper:Lnet/minecraft/world/entity/monster/Creeper;
        78: iconst_1
        79: invokevirtual #64                 // Method net/minecraft/world/entity/monster/Creeper.setSwellDir:(I)V
        82: goto          93
        85: aload_0
        86: getfield      #7                  // Field creeper:Lnet/minecraft/world/entity/monster/Creeper;
        89: iconst_m1
        90: invokevirtual #64                 // Method net/minecraft/world/entity/monster/Creeper.setSwellDir:(I)V
        93: return
}
### grep net/minecraft/world/entity/monster/Creeper Swell|swell|registerGoals|explosionRadius
  private int oldSwell;
  private int swell;
  private int maxSwell;
  private int explosionRadius;
  protected void registerGoals();
  public float getSwelling(float);
  public int getSwellDir();
  public void setSwellDir(int);
### grep net/minecraft/server/level/ServerLevel getAllEntities|setDayTime|getEntities()
  public <T extends net.minecraft.world.entity.Entity> java.util.List<? extends T> getEntities(net.minecraft.world.level.entity.EntityTypeTest<net.minecraft.world.entity.Entity, T>, java.util.function.Predicate<? super T>);
  public <T extends net.minecraft.world.entity.Entity> void getEntities(net.minecraft.world.level.entity.EntityTypeTest<net.minecraft.world.entity.Entity, T>, java.util.function.Predicate<? super T>, java.util.List<? super T>);
  public <T extends net.minecraft.world.entity.Entity> void getEntities(net.minecraft.world.level.entity.EntityTypeTest<net.minecraft.world.entity.Entity, T>, java.util.function.Predicate<? super T>, java.util.List<? super T>, int);
  public java.lang.Iterable<net.minecraft.world.entity.Entity> getAllEntities();
  public net.minecraft.world.level.entity.LevelEntityGetter<net.minecraft.world.entity.Entity> getEntities();
  private static net.minecraft.util.Continuation lambda$getEntities$0(java.util.function.Predicate, java.util.List, int, net.minecraft.world.entity.Entity);
### grep net/minecraft/world/level/CollisionGetter noCollision
  public default boolean noCollision(net.minecraft.world.phys.AABB);
  public default boolean noCollision(net.minecraft.world.entity.Entity);
  public default boolean noCollision(net.minecraft.world.entity.Entity, net.minecraft.world.phys.AABB);
  public default boolean noCollision(net.minecraft.world.entity.Entity, net.minecraft.world.phys.AABB, boolean);
### grep net/minecraft/world/entity/EntityType getSpawnAABB|create(
grep: Unmatched ( or \(
### grep net/minecraft/world/entity/EntitySelector NO_SPECTATORS
  public static final java.util.function.Predicate<net.minecraft.world.entity.Entity> NO_SPECTATORS;
### grep net/minecraft/world/entity/ai/goal/GoalSelector removeGoal|removeAllGoals|addGoal|getAvailableGoals
  public void addGoal(int, net.minecraft.world.entity.ai.goal.Goal);
  public void removeAllGoals(java.util.function.Predicate<net.minecraft.world.entity.ai.goal.Goal>);
  public void removeGoal(net.minecraft.world.entity.ai.goal.Goal);
  public java.util.Set<net.minecraft.world.entity.ai.goal.WrappedGoal> getAvailableGoals();
  private static boolean lambda$removeGoal$0(net.minecraft.world.entity.ai.goal.Goal, net.minecraft.world.entity.ai.goal.Goal);
  private static boolean lambda$removeAllGoals$0(java.util.function.Predicate, net.minecraft.world.entity.ai.goal.WrappedGoal);
### method net/minecraft/world/level/block/CropBlock randomTick
  protected void randomTick(net.minecraft.world.level.block.state.BlockState, net.minecraft.server.level.ServerLevel, net.minecraft.core.BlockPos, net.minecraft.util.RandomSource);
         3: invokevirtual #126                // Method net/minecraft/server/level/ServerLevel.isAreaLoaded:(Lnet/minecraft/core/BlockPos;I)Z
        13: invokevirtual #130                // Method net/minecraft/server/level/ServerLevel.getRawBrightness:(Lnet/minecraft/core/BlockPos;I)I
        23: invokevirtual #73                 // Method getAge:(Lnet/minecraft/world/level/block/state/BlockState;)I
        31: invokevirtual #115                // Method getMaxAge:()I
        40: invokestatic  #134                // Method getGrowthSpeed:(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)F
        58: invokeinterface #141,  2          // InterfaceMethod net/minecraft/util/RandomSource.nextInt:(I)I
        71: invokestatic  #149                // Method net/neoforged/neoforge/common/CommonHooks.canCropGrow:(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Z)Z
        84: invokevirtual #151                // Method getStateForAge:(I)Lnet/minecraft/world/level/block/state/BlockState;
        88: invokevirtual #155                // Method net/minecraft/server/level/ServerLevel.setBlock:(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z
        95: invokestatic  #159                // Method net/neoforged/neoforge/common/CommonHooks.fireCropGrowPost:(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V
### method net/minecraft/world/level/block/CropBlock hasSufficientLight
  public static boolean hasSufficientLight(net.minecraft.world.level.LevelReader, net.minecraft.core.BlockPos);
         3: invokeinterface #278,  3          // InterfaceMethod net/minecraft/world/level/LevelReader.getRawBrightness:(Lnet/minecraft/core/BlockPos;I)I
### method net/minecraft/world/level/block/CropBlock getGrowthSpeed
  protected static float getGrowthSpeed(net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.BlockGetter, net.minecraft.core.BlockPos);
         1: invokevirtual #192                // Method net/minecraft/world/level/block/state/BlockState.getBlock:()Lnet/minecraft/world/level/block/Block;
         9: invokevirtual #196                // Method net/minecraft/core/BlockPos.below:()Lnet/minecraft/core/BlockPos;
        43: invokevirtual #204                // Method net/minecraft/core/BlockPos.offset:(III)Lnet/minecraft/core/BlockPos;
        46: invokeinterface #208,  2          // InterfaceMethod net/minecraft/world/level/BlockGetter.getBlockState:(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;
        63: invokevirtual #204                // Method net/minecraft/core/BlockPos.offset:(III)Lnet/minecraft/core/BlockPos;
        70: invokevirtual #218                // Method net/minecraft/world/level/block/state/BlockState.canSustainPlant:(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/util/TriState;
        77: invokevirtual #224                // Method net/minecraft/util/TriState.isDefault:()Z
        88: invokevirtual #93                 // Method net/minecraft/world/level/block/state/BlockState.is:(Lnet/minecraft/tags/TagKey;)Z
        99: invokevirtual #230                // Method net/minecraft/util/TriState.isTrue:()Z
       117: invokevirtual #204                // Method net/minecraft/core/BlockPos.offset:(III)Lnet/minecraft/core/BlockPos;
       120: invokevirtual #234                // Method net/minecraft/world/level/block/state/BlockState.isFertile:(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Z
       167: invokevirtual #239                // Method net/minecraft/core/BlockPos.north:()Lnet/minecraft/core/BlockPos;
       173: invokevirtual #242                // Method net/minecraft/core/BlockPos.south:()Lnet/minecraft/core/BlockPos;
       179: invokevirtual #245                // Method net/minecraft/core/BlockPos.west:()Lnet/minecraft/core/BlockPos;
       185: invokevirtual #248                // Method net/minecraft/core/BlockPos.east:()Lnet/minecraft/core/BlockPos;
       193: invokeinterface #208,  2          // InterfaceMethod net/minecraft/world/level/BlockGetter.getBlockState:(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;
       199: invokevirtual #251                // Method net/minecraft/world/level/block/state/BlockState.is:(Ljava/lang/Object;)Z
       208: invokeinterface #208,  2          // InterfaceMethod net/minecraft/world/level/BlockGetter.getBlockState:(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;
       214: invokevirtual #251                // Method net/minecraft/world/level/block/state/BlockState.is:(Ljava/lang/Object;)Z
       230: invokeinterface #208,  2          // InterfaceMethod net/minecraft/world/level/BlockGetter.getBlockState:(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;
       236: invokevirtual #251                // Method net/minecraft/world/level/block/state/BlockState.is:(Ljava/lang/Object;)Z
       245: invokeinterface #208,  2          // InterfaceMethod net/minecraft/world/level/BlockGetter.getBlockState:(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;
       251: invokevirtual #251                // Method net/minecraft/world/level/block/state/BlockState.is:(Ljava/lang/Object;)Z
       286: invokevirtual #239                // Method net/minecraft/core/BlockPos.north:()Lnet/minecraft/core/BlockPos;
       289: invokeinterface #208,  2          // InterfaceMethod net/minecraft/world/level/BlockGetter.getBlockState:(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;
       295: invokevirtual #251                // Method net/minecraft/world/level/block/state/BlockState.is:(Ljava/lang/Object;)Z
       304: invokevirtual #239                // Method net/minecraft/core/BlockPos.north:()Lnet/minecraft/core/BlockPos;
       307: invokeinterface #208,  2          // InterfaceMethod net/minecraft/world/level/BlockGetter.getBlockState:(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;
       313: invokevirtual #251                // Method net/minecraft/world/level/block/state/BlockState.is:(Ljava/lang/Object;)Z
       322: invokevirtual #242                // Method net/minecraft/core/BlockPos.south:()Lnet/minecraft/core/BlockPos;
       325: invokeinterface #208,  2          // InterfaceMethod net/minecraft/world/level/BlockGetter.getBlockState:(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;
       331: invokevirtual #251                // Method net/minecraft/world/level/block/state/BlockState.is:(Ljava/lang/Object;)Z
       340: invokevirtual #242                // Method net/minecraft/core/BlockPos.south:()Lnet/minecraft/core/BlockPos;
       343: invokeinterface #208,  2          // InterfaceMethod net/minecraft/world/level/BlockGetter.getBlockState:(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;
       349: invokevirtual #251                // Method net/minecraft/world/level/block/state/BlockState.is:(Ljava/lang/Object;)Z
### method net/minecraft/world/level/block/StemBlock randomTick
  protected void randomTick(net.minecraft.world.level.block.state.BlockState, net.minecraft.server.level.ServerLevel, net.minecraft.core.BlockPos, net.minecraft.util.RandomSource);
         3: invokevirtual #124                // Method net/minecraft/server/level/ServerLevel.isAreaLoaded:(Lnet/minecraft/core/BlockPos;I)Z
        13: invokevirtual #128                // Method net/minecraft/server/level/ServerLevel.getRawBrightness:(Lnet/minecraft/core/BlockPos;I)I
        24: invokestatic  #134                // Method net/minecraft/world/level/block/CropBlock.getGrowthSpeed:(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)F
        42: invokeinterface #141,  2          // InterfaceMethod net/minecraft/util/RandomSource.nextInt:(I)I
        55: invokestatic  #149                // Method net/neoforged/neoforge/common/CommonHooks.canCropGrow:(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Z)Z
        68: invokevirtual #98                 // Method net/minecraft/world/level/block/state/BlockState.getValue:(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Comparable;
        74: invokevirtual #102                // Method java/lang/Integer.intValue:()I
        94: invokestatic  #78                 // Method java/lang/Integer.valueOf:(I)Ljava/lang/Integer;
        97: invokevirtual #82                 // Method net/minecraft/world/level/block/state/BlockState.setValue:(Lnet/minecraft/world/level/block/state/properties/Property;Ljava/lang/Comparable;)Ljava/lang/Object;
       108: invokevirtual #153                // Method net/minecraft/server/level/ServerLevel.setBlock:(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z
       120: invokevirtual #161                // Method net/minecraft/core/Direction$Plane.getRandomDirection:(Lnet/minecraft/util/RandomSource;)Lnet/minecraft/core/Direction;
       128: invokevirtual #165                // Method net/minecraft/core/BlockPos.relative:(Lnet/minecraft/core/Direction;)Lnet/minecraft/core/BlockPos;
       136: invokevirtual #169                // Method net/minecraft/core/BlockPos.below:()Lnet/minecraft/core/BlockPos;
       139: invokevirtual #173                // Method net/minecraft/server/level/ServerLevel.getBlockState:(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;
       147: invokevirtual #173                // Method net/minecraft/server/level/ServerLevel.getBlockState:(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;
       150: invokevirtual #177                // Method net/minecraft/world/level/block/state/BlockState.isAir:()Z
       162: invokevirtual #116                // Method net/minecraft/world/level/block/state/BlockState.is:(Lnet/minecraft/tags/TagKey;)Z
       169: invokevirtual #181                // Method net/minecraft/server/level/ServerLevel.registryAccess:()Lnet/minecraft/core/RegistryAccess;
       175: invokeinterface #192,  2          // InterfaceMethod net/minecraft/core/RegistryAccess.lookupOrThrow:(Lnet/minecraft/resources/ResourceKey;)Lnet/minecraft/core/Registry;
       188: invokeinterface #198,  2          // InterfaceMethod net/minecraft/core/Registry.getOptional:(Lnet/minecraft/resources/ResourceKey;)Ljava/util/Optional;
       201: invokeinterface #198,  2          // InterfaceMethod net/minecraft/core/Registry.getOptional:(Lnet/minecraft/resources/ResourceKey;)Ljava/util/Optional;
       210: invokevirtual #203                // Method java/util/Optional.isPresent:()Z
       218: invokevirtual #203                // Method java/util/Optional.isPresent:()Z
       229: invokevirtual #207                // Method java/util/Optional.get:()Ljava/lang/Object;
       235: invokevirtual #213                // Method net/minecraft/world/level/block/Block.defaultBlockState:()Lnet/minecraft/world/level/block/state/BlockState;
       238: invokevirtual #217                // Method net/minecraft/server/level/ServerLevel.setBlockAndUpdate:(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z
       246: invokevirtual #207                // Method java/util/Optional.get:()Ljava/lang/Object;
       252: invokevirtual #213                // Method net/minecraft/world/level/block/Block.defaultBlockState:()Lnet/minecraft/world/level/block/state/BlockState;
       260: invokevirtual #82                 // Method net/minecraft/world/level/block/state/BlockState.setValue:(Lnet/minecraft/world/level/block/state/properties/Property;Ljava/lang/Comparable;)Ljava/lang/Object;
       266: invokevirtual #217                // Method net/minecraft/server/level/ServerLevel.setBlockAndUpdate:(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z
       274: invokestatic  #227                // Method net/neoforged/neoforge/common/CommonHooks.fireCropGrowPost:(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V
### method net/minecraft/world/level/block/SaplingBlock randomTick
  protected void randomTick(net.minecraft.world.level.block.state.BlockState, net.minecraft.server.level.ServerLevel, net.minecraft.core.BlockPos, net.minecraft.util.RandomSource);
         3: invokevirtual #85                 // Method net/minecraft/server/level/ServerLevel.isAreaLoaded:(Lnet/minecraft/core/BlockPos;I)Z
        12: invokevirtual #91                 // Method net/minecraft/core/BlockPos.above:()Lnet/minecraft/core/BlockPos;
        15: invokevirtual #95                 // Method net/minecraft/server/level/ServerLevel.getMaxLocalRawBrightness:(Lnet/minecraft/core/BlockPos;)I
        27: invokeinterface #101,  2          // InterfaceMethod net/minecraft/util/RandomSource.nextInt:(I)I
        41: invokevirtual #105                // Method advanceTree:(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/util/RandomSource;)V
### method net/minecraft/world/level/block/SweetBerryBushBlock randomTick
  protected void randomTick(net.minecraft.world.level.block.state.BlockState, net.minecraft.server.level.ServerLevel, net.minecraft.core.BlockPos, net.minecraft.util.RandomSource);
         4: invokevirtual #52                 // Method net/minecraft/world/level/block/state/BlockState.getValue:(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Comparable;
        10: invokevirtual #56                 // Method java/lang/Integer.intValue:()I
        23: invokevirtual #79                 // Method net/minecraft/core/BlockPos.above:()Lnet/minecraft/core/BlockPos;
        27: invokevirtual #85                 // Method net/minecraft/server/level/ServerLevel.getRawBrightness:(Lnet/minecraft/core/BlockPos;I)I
        41: invokeinterface #73,  2           // InterfaceMethod net/minecraft/util/RandomSource.nextInt:(I)I
        54: invokestatic  #430                // Method net/neoforged/neoforge/common/CommonHooks.canCropGrow:(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Z)Z
        68: invokestatic  #27                 // Method java/lang/Integer.valueOf:(I)Ljava/lang/Integer;
        71: invokevirtual #33                 // Method net/minecraft/world/level/block/state/BlockState.setValue:(Lnet/minecraft/world/level/block/state/properties/Property;Ljava/lang/Comparable;)Ljava/lang/Object;
        84: invokevirtual #95                 // Method net/minecraft/server/level/ServerLevel.setBlock:(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z
        91: invokestatic  #434                // Method net/neoforged/neoforge/common/CommonHooks.fireCropGrowPost:(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V
       101: invokestatic  #105                // Method net/minecraft/world/level/gameevent/GameEvent$Context.of:(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/level/gameevent/GameEvent$Context;
       104: invokevirtual #111                // Method net/minecraft/server/level/ServerLevel.gameEvent:(Lnet/minecraft/core/Holder;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/gameevent/GameEvent$Context;)V
### method net/minecraft/world/level/block/BambooStalkBlock randomTick
  protected void randomTick(net.minecraft.world.level.block.state.BlockState, net.minecraft.server.level.ServerLevel, net.minecraft.core.BlockPos, net.minecraft.util.RandomSource);
         4: invokevirtual #60                 // Method net/minecraft/world/level/block/state/BlockState.getValue:(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Comparable;
        10: invokevirtual #144                // Method java/lang/Integer.intValue:()I
        18: invokevirtual #148                // Method net/minecraft/core/BlockPos.above:()Lnet/minecraft/core/BlockPos;
        21: invokevirtual #168                // Method net/minecraft/server/level/ServerLevel.isEmptyBlock:(Lnet/minecraft/core/BlockPos;)Z
        29: invokevirtual #148                // Method net/minecraft/core/BlockPos.above:()Lnet/minecraft/core/BlockPos;
        33: invokevirtual #172                // Method net/minecraft/server/level/ServerLevel.getRawBrightness:(Lnet/minecraft/core/BlockPos;I)I
        44: invokevirtual #176                // Method getHeightBelowUpToMax:(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)I
        64: invokeinterface #162,  2          // InterfaceMethod net/minecraft/util/RandomSource.nextInt:(I)I
        77: invokestatic  #387                // Method net/neoforged/neoforge/common/CommonHooks.canCropGrow:(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Z)Z
        91: invokevirtual #180                // Method growBamboo:(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;I)V
        97: invokestatic  #391                // Method net/neoforged/neoforge/common/CommonHooks.fireCropGrowPost:(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V
### method net/minecraft/world/level/block/PitcherCropBlock randomTick
  public void randomTick(net.minecraft.world.level.block.state.BlockState, net.minecraft.server.level.ServerLevel, net.minecraft.core.BlockPos, net.minecraft.util.RandomSource);
         3: invokestatic  #443                // Method net/minecraft/world/level/block/CropBlock.getGrowthSpeed:(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)F
        18: invokeinterface #168,  2          // InterfaceMethod net/minecraft/util/RandomSource.nextInt:(I)I
        43: invokevirtual #174                // Method grow:(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;I)V
### method net/minecraft/world/level/block/PitcherCropBlock canGrow
  private boolean canGrow(net.minecraft.world.level.LevelReader, net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState, int);
         2: invokevirtual #158                // Method isMaxAge:(Lnet/minecraft/world/level/block/state/BlockState;)Z
        10: invokestatic  #102                // Method sufficientLight:(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)Z
        18: invokevirtual #200                // Method net/minecraft/core/BlockPos.above:()Lnet/minecraft/core/BlockPos;
        21: invokeinterface #231,  2          // InterfaceMethod net/minecraft/world/level/LevelReader.isInsideBuildHeight:(Lnet/minecraft/core/BlockPos;)Z
        31: invokestatic  #77                 // Method isDouble:(I)Z
        39: invokevirtual #200                // Method net/minecraft/core/BlockPos.above:()Lnet/minecraft/core/BlockPos;
        42: invokestatic  #235                // Method canGrowInto:(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)Z
### method net/minecraft/world/level/block/PitcherCropBlock canSurvive
  public boolean canSurvive(net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.LevelReader, net.minecraft.core.BlockPos);
         2: invokevirtual #243                // Method net/minecraft/core/BlockPos.below:()Lnet/minecraft/core/BlockPos;
         5: invokeinterface #213,  2          // InterfaceMethod net/minecraft/world/level/LevelReader.getBlockState:(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;
        12: invokevirtual #243                // Method net/minecraft/core/BlockPos.below:()Lnet/minecraft/core/BlockPos;
        19: invokevirtual #433                // Method net/minecraft/world/level/block/state/BlockState.canSustainPlant:(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/util/TriState;
        25: invokestatic  #98                 // Method isLower:(Lnet/minecraft/world/level/block/state/BlockState;)Z
        33: invokestatic  #102                // Method sufficientLight:(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)Z
        41: invokevirtual #438                // Method net/minecraft/util/TriState.isTrue:()Z
        51: invokespecial #105                // Method net/minecraft/world/level/block/DoublePlantBlock.canSurvive:(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)Z
### method net/minecraft/world/level/block/SugarCaneBlock randomTick
  protected void randomTick(net.minecraft.world.level.block.state.BlockState, net.minecraft.server.level.ServerLevel, net.minecraft.core.BlockPos, net.minecraft.util.RandomSource);
         2: invokevirtual #92                 // Method net/minecraft/core/BlockPos.above:()Lnet/minecraft/core/BlockPos;
         5: invokevirtual #96                 // Method net/minecraft/server/level/ServerLevel.isEmptyBlock:(Lnet/minecraft/core/BlockPos;)Z
        18: invokevirtual #100                // Method net/minecraft/core/BlockPos.below:(I)Lnet/minecraft/core/BlockPos;
        21: invokevirtual #104                // Method net/minecraft/server/level/ServerLevel.getBlockState:(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;
        25: invokevirtual #108                // Method net/minecraft/world/level/block/state/BlockState.is:(Ljava/lang/Object;)Z
        47: invokevirtual #112                // Method net/minecraft/world/level/block/state/BlockState.getValue:(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Comparable;
        53: invokevirtual #116                // Method java/lang/Integer.intValue:()I
        62: invokestatic  #122                // Method net/neoforged/neoforge/common/CommonHooks.canCropGrow:(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Z)Z
        78: invokevirtual #92                 // Method net/minecraft/core/BlockPos.above:()Lnet/minecraft/core/BlockPos;
        82: invokevirtual #126                // Method defaultBlockState:()Lnet/minecraft/world/level/block/state/BlockState;
        85: invokevirtual #130                // Method net/minecraft/server/level/ServerLevel.setBlockAndUpdate:(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z
        91: invokevirtual #92                 // Method net/minecraft/core/BlockPos.above:()Lnet/minecraft/core/BlockPos;
        95: invokevirtual #126                // Method defaultBlockState:()Lnet/minecraft/world/level/block/state/BlockState;
        98: invokestatic  #134                // Method net/neoforged/neoforge/common/CommonHooks.fireCropGrowPost:(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V
       108: invokestatic  #46                 // Method java/lang/Integer.valueOf:(I)Ljava/lang/Integer;
       111: invokevirtual #50                 // Method net/minecraft/world/level/block/state/BlockState.setValue:(Lnet/minecraft/world/level/block/state/properties/Property;Ljava/lang/Comparable;)Ljava/lang/Object;
       120: invokevirtual #138                // Method net/minecraft/server/level/ServerLevel.setBlock:(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z
       137: invokestatic  #46                 // Method java/lang/Integer.valueOf:(I)Ljava/lang/Integer;
       140: invokevirtual #50                 // Method net/minecraft/world/level/block/state/BlockState.setValue:(Lnet/minecraft/world/level/block/state/properties/Property;Ljava/lang/Comparable;)Ljava/lang/Object;
       149: invokevirtual #138                // Method net/minecraft/server/level/ServerLevel.setBlock:(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z
### method net/minecraft/world/level/block/CactusBlock randomTick
  protected void randomTick(net.minecraft.world.level.block.state.BlockState, net.minecraft.server.level.ServerLevel, net.minecraft.core.BlockPos, net.minecraft.util.RandomSource);
         1: invokevirtual #104                // Method net/minecraft/core/BlockPos.above:()Lnet/minecraft/core/BlockPos;
         9: invokevirtual #108                // Method net/minecraft/server/level/ServerLevel.isEmptyBlock:(Lnet/minecraft/core/BlockPos;)Z
        20: invokestatic  #114                // Method net/neoforged/neoforge/common/CommonHooks.canCropGrow:(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Z)Z
        34: invokevirtual #118                // Method net/minecraft/world/level/block/state/BlockState.getValue:(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Comparable;
        40: invokevirtual #122                // Method java/lang/Integer.intValue:()I
        49: invokevirtual #126                // Method net/minecraft/core/BlockPos.below:(I)Lnet/minecraft/core/BlockPos;
        52: invokevirtual #130                // Method net/minecraft/server/level/ServerLevel.getBlockState:(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;
        56: invokevirtual #134                // Method net/minecraft/world/level/block/state/BlockState.is:(Ljava/lang/Object;)Z
        88: invokevirtual #138                // Method defaultBlockState:()Lnet/minecraft/world/level/block/state/BlockState;
        93: invokevirtual #104                // Method net/minecraft/core/BlockPos.above:()Lnet/minecraft/core/BlockPos;
        96: invokevirtual #141                // Method canSurvive:(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)Z
       121: invokeinterface #147,  1          // InterfaceMethod net/minecraft/util/RandomSource.nextDouble:()D
       138: invokevirtual #154                // Method net/minecraft/world/level/block/Block.defaultBlockState:()Lnet/minecraft/world/level/block/state/BlockState;
       141: invokevirtual #158                // Method net/minecraft/server/level/ServerLevel.setBlockAndUpdate:(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z
       165: invokevirtual #138                // Method defaultBlockState:()Lnet/minecraft/world/level/block/state/BlockState;
       168: invokevirtual #158                // Method net/minecraft/server/level/ServerLevel.setBlockAndUpdate:(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z
       177: invokestatic  #61                 // Method java/lang/Integer.valueOf:(I)Ljava/lang/Integer;
       180: invokevirtual #65                 // Method net/minecraft/world/level/block/state/BlockState.setValue:(Lnet/minecraft/world/level/block/state/properties/Property;Ljava/lang/Comparable;)Ljava/lang/Object;
       195: invokevirtual #162                // Method net/minecraft/server/level/ServerLevel.setBlock:(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z
       205: aconst_null
       207: invokevirtual #166                // Method net/minecraft/server/level/ServerLevel.neighborChanged:(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;Lnet/minecraft/world/level/redstone/Orientation;Z)V
       227: invokestatic  #61                 // Method java/lang/Integer.valueOf:(I)Ljava/lang/Integer;
       230: invokevirtual #65                 // Method net/minecraft/world/level/block/state/BlockState.setValue:(Lnet/minecraft/world/level/block/state/properties/Property;Ljava/lang/Comparable;)Ljava/lang/Object;
       239: invokevirtual #162                // Method net/minecraft/server/level/ServerLevel.setBlock:(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z
       246: invokestatic  #170                // Method net/neoforged/neoforge/common/CommonHooks.fireCropGrowPost:(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V
### method net/minecraft/world/level/block/VegetationBlock canSurvive
  protected boolean canSurvive(net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.LevelReader, net.minecraft.core.BlockPos);
         1: invokevirtual #72                 // Method net/minecraft/core/BlockPos.below:()Lnet/minecraft/core/BlockPos;
         9: invokeinterface #78,  2           // InterfaceMethod net/minecraft/world/level/LevelReader.getBlockState:(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;
        25: invokevirtual #87                 // Method net/minecraft/world/level/block/state/BlockState.canSustainPlant:(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/util/TriState;
        32: invokevirtual #93                 // Method net/minecraft/util/TriState.isDefault:()Z
        40: invokevirtual #96                 // Method net/minecraft/util/TriState.isTrue:()Z
        50: invokevirtual #98                 // Method mayPlaceOn:(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Z
### method net/minecraft/world/level/block/CropBlock canSurvive
  protected boolean canSurvive(net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.LevelReader, net.minecraft.core.BlockPos);
         2: invokevirtual #196                // Method net/minecraft/core/BlockPos.below:()Lnet/minecraft/core/BlockPos;
         5: invokeinterface #270,  2          // InterfaceMethod net/minecraft/world/level/LevelReader.getBlockState:(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;
        12: invokevirtual #196                // Method net/minecraft/core/BlockPos.below:()Lnet/minecraft/core/BlockPos;
        19: invokevirtual #218                // Method net/minecraft/world/level/block/state/BlockState.canSustainPlant:(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/util/TriState;
        26: invokevirtual #224                // Method net/minecraft/util/TriState.isDefault:()Z
        34: invokevirtual #230                // Method net/minecraft/util/TriState.isTrue:()Z
        40: invokestatic  #274                // Method hasSufficientLight:(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)Z
        50: invokespecial #276                // Method net/minecraft/world/level/block/VegetationBlock.canSurvive:(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)Z
### method net/minecraft/world/level/block/grower/TreeGrower growTree
  public boolean growTree(net.minecraft.server.level.ServerLevel, net.minecraft.world.level.chunk.ChunkGenerator, net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState, net.minecraft.util.RandomSource);
         3: invokevirtual #55                 // Method getConfiguredMegaFeature:(Lnet/minecraft/util/RandomSource;)Lnet/minecraft/resources/ResourceKey;
        14: invokevirtual #59                 // Method net/minecraft/server/level/ServerLevel.registryAccess:()Lnet/minecraft/core/RegistryAccess;
        20: invokeinterface #70,  2           // InterfaceMethod net/minecraft/core/RegistryAccess.lookupOrThrow:(Lnet/minecraft/resources/ResourceKey;)Lnet/minecraft/core/Registry;
        27: invokeinterface #76,  2           // InterfaceMethod net/minecraft/core/Registry.get:(Lnet/minecraft/resources/ResourceKey;)Ljava/util/Optional;
        32: aconst_null
        33: invokevirtual #47                 // Method java/util/Optional.orElse:(Ljava/lang/Object;)Ljava/lang/Object;
        47: invokestatic  #545                // Method net/neoforged/neoforge/event/EventHooks.fireBlockGrowFeature:(Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Holder;)Lnet/neoforged/neoforge/event/level/BlockGrowFeatureEvent;
        54: invokevirtual #550                // Method net/neoforged/neoforge/event/level/BlockGrowFeatureEvent.isCanceled:()Z
        64: invokevirtual #554                // Method net/neoforged/neoforge/event/level/BlockGrowFeatureEvent.getFeature:()Lnet/minecraft/core/Holder;
        78: invokestatic  #84                 // Method findTwoByTwoSaplingPos:(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)Ljava/util/Optional;
        85: invokevirtual #88                 // Method java/util/Optional.isPresent:()Z
        93: invokevirtual #91                 // Method java/util/Optional.get:()Ljava/lang/Object;
        99: invokevirtual #96                 // Method net/minecraft/world/level/block/grower/TreeGrower$TwoByTwoSaplingPos.offsetX:()I
       106: invokevirtual #91                 // Method java/util/Optional.get:()Ljava/lang/Object;
       112: invokevirtual #100                // Method net/minecraft/world/level/block/grower/TreeGrower$TwoByTwoSaplingPos.offsetZ:()I
       119: invokevirtual #91                 // Method java/util/Optional.get:()Ljava/lang/Object;
       125: invokevirtual #103                // Method net/minecraft/world/level/block/grower/TreeGrower$TwoByTwoSaplingPos.groundLevelSurroundingBlocks:()Ljava/util/List;
       132: invokeinterface #107,  1          // InterfaceMethod net/minecraft/core/Holder.value:()Ljava/lang/Object;
       145: invokestatic  #112                // Method removeSaplings:(Lnet/minecraft/server/level/ServerLevel;Ljava/util/List;)V
       160: invokevirtual #116                // Method net/minecraft/core/BlockPos.offset:(III)Lnet/minecraft/core/BlockPos;
       163: invokeinterface #122,  5          // InterfaceMethod net/minecraft/world/level/levelgen/feature/Feature.place:(Lnet/minecraft/world/level/WorldGenLevel;Lnet/minecraft/world/level/chunk/ChunkGenerator;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;)Z
       176: invokestatic  #126                // Method resetSaplings:(Lnet/minecraft/server/level/ServerLevel;Ljava/util/List;)V
       187: invokevirtual #129                // Method hasFlowers:(Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/core/BlockPos;)Z
       190: invokevirtual #133                // Method getConfiguredFeature:(Lnet/minecraft/util/RandomSource;Z)Lnet/minecraft/resources/ResourceKey;
       203: invokevirtual #59                 // Method net/minecraft/server/level/ServerLevel.registryAccess:()Lnet/minecraft/core/RegistryAccess;
       209: invokeinterface #70,  2           // InterfaceMethod net/minecraft/core/RegistryAccess.lookupOrThrow:(Lnet/minecraft/resources/ResourceKey;)Lnet/minecraft/core/Registry;
       216: invokeinterface #76,  2           // InterfaceMethod net/minecraft/core/Registry.get:(Lnet/minecraft/resources/ResourceKey;)Ljava/util/Optional;
       221: aconst_null
       222: invokevirtual #47                 // Method java/util/Optional.orElse:(Ljava/lang/Object;)Ljava/lang/Object;
       236: invokestatic  #545                // Method net/neoforged/neoforge/event/EventHooks.fireBlockGrowFeature:(Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Holder;)Lnet/neoforged/neoforge/event/level/BlockGrowFeatureEvent;
       243: invokevirtual #550                // Method net/neoforged/neoforge/event/level/BlockGrowFeatureEvent.isCanceled:()Z
       253: invokevirtual #554                // Method net/neoforged/neoforge/event/level/BlockGrowFeatureEvent.getFeature:()Lnet/minecraft/core/Holder;
       267: invokeinterface #107,  1          // InterfaceMethod net/minecraft/core/Holder.value:()Ljava/lang/Object;
       279: invokestatic  #137                // Method removeSapling:(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;)V
       289: invokeinterface #122,  5          // InterfaceMethod net/minecraft/world/level/levelgen/feature/Feature.place:(Lnet/minecraft/world/level/WorldGenLevel;Lnet/minecraft/world/level/chunk/ChunkGenerator;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;)Z
       303: invokestatic  #141                // Method com/mojang/datafixers/util/Pair.of:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/mojang/datafixers/util/Pair;
       306: invokestatic  #147                // InterfaceMethod java/util/List.of:(Ljava/lang/Object;)Ljava/util/List;
       309: invokestatic  #126                // Method resetSaplings:(Lnet/minecraft/server/level/ServerLevel;Ljava/util/List;)V
### grep net/minecraft/world/level/block/MushroomBlock growMushroom
  public boolean growMushroom(net.minecraft.server.level.ServerLevel, net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState, net.minecraft.util.RandomSource);
### grep net/minecraft/world/level/block/grower/TreeGrower growTree|Mega
  private net.minecraft.resources.ResourceKey<net.minecraft.world.level.levelgen.feature.Feature> getConfiguredMegaFeature(net.minecraft.util.RandomSource);
  public boolean growTree(net.minecraft.server.level.ServerLevel, net.minecraft.world.level.chunk.ChunkGenerator, net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState, net.minecraft.util.RandomSource);
### grep net/neoforged/neoforge/common/extensions/IBlockExtension canSustainPlant|isFertile|onTreeGrow
  public default net.minecraft.util.TriState canSustainPlant(net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.BlockGetter, net.minecraft.core.BlockPos, net.minecraft.core.Direction, net.minecraft.world.level.block.state.BlockState);
  public default boolean onTreeGrow(net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.WorldGenLevel, java.util.function.BiConsumer<net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState>, net.minecraft.util.RandomSource, net.minecraft.core.BlockPos, net.minecraft.world.level.levelgen.feature.TreeFeature);
  public default boolean isFertile(net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.BlockGetter, net.minecraft.core.BlockPos);
### net/neoforged/neoforge/event/level/block/CropGrowEvent$Post
Compiled from "CropGrowEvent.java"
public class net.neoforged.neoforge.event.level.block.CropGrowEvent$Post extends net.neoforged.neoforge.event.level.block.CropGrowEvent {
  private final net.minecraft.world.level.block.state.BlockState originalState;
  public net.neoforged.neoforge.event.level.block.CropGrowEvent$Post(net.minecraft.world.level.Level, net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.block.state.BlockState);
  public net.minecraft.world.level.block.state.BlockState getOriginalState();
  public net.minecraft.world.level.block.state.BlockState getState();
}
### net/neoforged/neoforge/event/level/block/CropGrowEvent
Compiled from "CropGrowEvent.java"
public abstract class net.neoforged.neoforge.event.level.block.CropGrowEvent extends net.neoforged.neoforge.event.level.BlockEvent {
  public net.neoforged.neoforge.event.level.block.CropGrowEvent(net.minecraft.world.level.Level, net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState);
}
### find BonemealEvent
net/neoforged/neoforge/event/entity/player/BonemealEvent.class
### net/neoforged/neoforge/event/entity/player/BonemealEvent
Compiled from "BonemealEvent.java"
public class net.neoforged.neoforge.event.entity.player.BonemealEvent extends net.neoforged.bus.api.Event implements net.neoforged.bus.api.ICancellableEvent {
  private final net.minecraft.world.entity.player.Player player;
  private final net.minecraft.world.level.Level level;
  private final net.minecraft.core.BlockPos pos;
  private final net.minecraft.world.level.block.state.BlockState state;
  private final net.minecraft.world.level.block.BonemealSource source;
  private final net.minecraft.world.item.ItemStack stack;
  private final boolean isValidBonemealTarget;
  private boolean isSuccess;
  public net.neoforged.neoforge.event.entity.player.BonemealEvent(net.minecraft.world.entity.player.Player, net.minecraft.world.level.Level, net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.block.BonemealSource, net.minecraft.world.item.ItemStack);
  public net.minecraft.world.entity.player.Player getPlayer();
  public net.minecraft.world.level.Level getLevel();
  public net.minecraft.core.BlockPos getPos();
  public net.minecraft.world.level.block.state.BlockState getState();
  public net.minecraft.world.level.block.BonemealSource getSource();
  public net.minecraft.world.item.ItemStack getStack();
  public boolean isValidBonemealTarget();
  public void setSuccessful(boolean);
  public boolean isSuccessful();
  public void setCanceled(boolean);
}
### grep net/minecraft/world/level/Level public
public abstract class net.minecraft.world.level.Level extends net.neoforged.neoforge.attachment.AttachmentHolder implements net.minecraft.world.level.LevelAccessor,java.lang.AutoCloseable,net.neoforged.neoforge.common.extensions.ILevelExtension {
  public static final com.mojang.serialization.Codec<net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level>> RESOURCE_KEY_CODEC;
  public static final net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> OVERWORLD;
  public static final net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> NETHER;
  public static final net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> END;
  public static final int MAX_LEVEL_SIZE;
  public static final int ACROSS_THE_WHOLE_WORLD;
  public static final int LONG_PARTICLE_CLIP_RANGE;
  public static final int SHORT_PARTICLE_CLIP_RANGE;
  public static final int MAX_BRIGHTNESS;
  public static final int MAX_ENTITY_SPAWN_Y;
  public static final int MIN_ENTITY_SPAWN_Y;
  public float oRainLevel;
  public float rainLevel;
  public float oThunderLevel;
  public float thunderLevel;
  public boolean restoringBlockSnapshots;
  public boolean captureBlockSnapshots;
  public java.util.ArrayList<net.neoforged.neoforge.common.util.BlockSnapshot> capturedBlockSnapshots;
  public int getNextEntityId();
  public boolean isClientSide();
  public net.minecraft.server.MinecraftServer getServer();
  public boolean isInWorldBounds(net.minecraft.core.BlockPos);
  public boolean isInValidBounds(net.minecraft.core.BlockPos);
  public static boolean isInSpawnableBounds(net.minecraft.core.BlockPos);
  public net.minecraft.world.level.chunk.LevelChunk getChunkAt(net.minecraft.core.BlockPos);
  public net.minecraft.world.level.chunk.LevelChunk getChunk(int, int);
  public net.minecraft.world.level.chunk.ChunkAccess getChunk(int, int, net.minecraft.world.level.chunk.status.ChunkStatus, boolean);
  public boolean setBlock(net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState, int, int);
  public void markAndNotifyBlock(net.minecraft.core.BlockPos, net.minecraft.world.level.chunk.LevelChunk, net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.block.state.BlockState, int, int);
  public void updatePOIOnBlockStateChange(net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.block.state.BlockState);
  public boolean removeBlock(net.minecraft.core.BlockPos, boolean);
  public boolean destroyBlock(net.minecraft.core.BlockPos, boolean, net.minecraft.world.entity.Entity, int);
  public void addDestroyBlockEffect(net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState);
  public abstract void sendBlockUpdated(net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.block.state.BlockState, int);
  public void setBlocksDirty(net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.block.state.BlockState);
  public void updateNeighborsAt(net.minecraft.core.BlockPos, net.minecraft.world.level.block.Block, net.minecraft.world.level.redstone.Orientation);
  public void updateNeighborsAtExceptFromFacing(net.minecraft.core.BlockPos, net.minecraft.world.level.block.Block, net.minecraft.core.Direction, net.minecraft.world.level.redstone.Orientation);
  public void neighborChanged(net.minecraft.core.BlockPos, net.minecraft.world.level.block.Block, net.minecraft.world.level.redstone.Orientation);
  public void neighborChanged(net.minecraft.world.level.block.state.BlockState, net.minecraft.core.BlockPos, net.minecraft.world.level.block.Block, net.minecraft.world.level.redstone.Orientation, boolean);
  public void neighborShapeChanged(net.minecraft.core.Direction, net.minecraft.core.BlockPos, net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState, int, int);
  public int getHeight(net.minecraft.world.level.levelgen.Heightmap$Types, int, int);
  public net.minecraft.world.level.lighting.LevelLightEngine getLightEngine();
  public net.minecraft.world.level.block.state.BlockState getBlockState(net.minecraft.core.BlockPos);
  public net.minecraft.world.level.material.FluidState getFluidState(net.minecraft.core.BlockPos);
  public boolean isBrightOutside();
  public boolean isDarkOutside();
  public void playSound(net.minecraft.world.entity.Entity, net.minecraft.core.BlockPos, net.minecraft.sounds.SoundEvent, net.minecraft.sounds.SoundSource, float, float);
  public abstract void playSeededSound(net.minecraft.world.entity.Entity, double, double, double, net.minecraft.core.Holder<net.minecraft.sounds.SoundEvent>, net.minecraft.sounds.SoundSource, float, float, long);
  public void playSeededSound(net.minecraft.world.entity.Entity, double, double, double, net.minecraft.sounds.SoundEvent, net.minecraft.sounds.SoundSource, float, float, long);
  public abstract void playSeededSound(net.minecraft.world.entity.Entity, net.minecraft.world.entity.Entity, net.minecraft.core.Holder<net.minecraft.sounds.SoundEvent>, net.minecraft.sounds.SoundSource, float, float, long);
  public void playSound(net.minecraft.world.entity.Entity, double, double, double, net.minecraft.sounds.SoundEvent, net.minecraft.sounds.SoundSource);
  public void playSound(net.minecraft.world.entity.Entity, double, double, double, net.minecraft.sounds.SoundEvent, net.minecraft.sounds.SoundSource, float, float);
  public void playSound(net.minecraft.world.entity.Entity, double, double, double, net.minecraft.core.Holder<net.minecraft.sounds.SoundEvent>, net.minecraft.sounds.SoundSource, float, float);
  public void playSound(net.minecraft.world.entity.Entity, net.minecraft.world.entity.Entity, net.minecraft.sounds.SoundEvent, net.minecraft.sounds.SoundSource, float, float);
  public void playSound(net.minecraft.world.entity.Entity, net.minecraft.world.entity.Entity, net.minecraft.core.Holder<net.minecraft.sounds.SoundEvent>, net.minecraft.sounds.SoundSource, float, float);
  public void playLocalSound(net.minecraft.core.BlockPos, net.minecraft.sounds.SoundEvent, net.minecraft.sounds.SoundSource, float, float, boolean);
  public void playLocalSound(net.minecraft.world.entity.Entity, net.minecraft.sounds.SoundEvent, net.minecraft.sounds.SoundSource, float, float);
  public void playLocalSound(double, double, double, net.minecraft.sounds.SoundEvent, net.minecraft.sounds.SoundSource, float, float, boolean);
  public void playPlayerSound(net.minecraft.sounds.SoundEvent, net.minecraft.sounds.SoundSource, float, float);
grep: write error: Broken pipe
### boolean
Error: class not found: boolean
### setBlock|destroyBlock
Error: class not found: setBlock|destroyBlock
### grep net/minecraft/world/level/block/Block getDrops|popResource
  public static java.util.List<net.minecraft.world.item.ItemStack> getDrops(net.minecraft.world.level.block.state.BlockState, net.minecraft.server.level.ServerLevel, net.minecraft.core.BlockPos, net.minecraft.world.level.block.entity.BlockEntity);
  public static java.util.List<net.minecraft.world.item.ItemStack> getDrops(net.minecraft.world.level.block.state.BlockState, net.minecraft.server.level.ServerLevel, net.minecraft.core.BlockPos, net.minecraft.world.level.block.entity.BlockEntity, net.minecraft.world.entity.Entity, net.minecraft.world.item.ItemInstance);
  public static void popResource(net.minecraft.world.level.Level, net.minecraft.core.BlockPos, net.minecraft.world.item.ItemStack);
  public static void popResourceFromFace(net.minecraft.world.level.Level, net.minecraft.core.BlockPos, net.minecraft.core.Direction, net.minecraft.world.item.ItemStack);
  private static void popResource(net.minecraft.world.level.Level, java.util.function.Supplier<net.minecraft.world.entity.item.ItemEntity>, net.minecraft.world.item.ItemStack);
  private static net.minecraft.world.entity.item.ItemEntity lambda$popResourceFromFace$0(net.minecraft.world.level.Level, double, double, double, net.minecraft.world.item.ItemStack, double, double, double);
  private static net.minecraft.world.entity.item.ItemEntity lambda$popResource$0(net.minecraft.world.level.Level, double, double, double, net.minecraft.world.item.ItemStack);
### grep net/minecraft/world/level/block/entity/BlockEntity collectComponents|ComponentMap
  private net.minecraft.core.component.DataComponentMap components;
  public final void applyComponents(net.minecraft.core.component.DataComponentMap, net.minecraft.core.component.DataComponentPatch);
  protected void collectImplicitComponents(net.minecraft.core.component.DataComponentMap$Builder);
  public final net.minecraft.core.component.DataComponentMap collectComponents();
  public net.minecraft.core.component.DataComponentMap components();
  public void setComponents(net.minecraft.core.component.DataComponentMap);
### grep net/minecraft/world/item/ItemStack applyComponents
  public void applyComponentsAndValidate(net.minecraft.core.component.DataComponentPatch);
  public void applyComponents(net.minecraft.core.component.DataComponentPatch);
  public void applyComponents(net.minecraft.core.component.DataComponentMap);
### grep net/minecraft/world/level/block/BambooStalkBlock STAGE|AGE
  public static final net.minecraft.world.level.block.state.properties.IntegerProperty AGE;
  public static final net.minecraft.world.level.block.state.properties.IntegerProperty STAGE;
  public static final int STAGE_GROWING;
  public static final int STAGE_DONE_GROWING;
  public static final int AGE_THIN_BAMBOO;
  public static final int AGE_THICK_BAMBOO;
### grep net/minecraft/world/level/block/AttachedStemBlock FACING|fruit|Key
  public static final net.minecraft.world.level.block.state.properties.EnumProperty<net.minecraft.core.Direction> FACING;
  private final net.minecraft.resources.ResourceKey<net.minecraft.world.level.block.Block> fruit;
  private final net.minecraft.resources.ResourceKey<net.minecraft.world.level.block.Block> stem;
  private final net.minecraft.resources.ResourceKey<net.minecraft.world.item.Item> seed;
  private final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> supportBlocks;
  public net.minecraft.world.level.block.AttachedStemBlock(net.minecraft.resources.ResourceKey<net.minecraft.world.level.block.Block>, net.minecraft.resources.ResourceKey<net.minecraft.world.level.block.Block>, net.minecraft.resources.ResourceKey<net.minecraft.world.item.Item>, net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block>, net.minecraft.world.level.block.state.BlockBehaviour$Properties);
### grep net/minecraft/world/level/block/StemBlock fruit|attached|Key|AGE
  public static final int MAX_AGE;
  public static final net.minecraft.world.level.block.state.properties.IntegerProperty AGE;
  private final net.minecraft.resources.ResourceKey<net.minecraft.world.level.block.Block> fruit;
  private final net.minecraft.resources.ResourceKey<net.minecraft.world.level.block.Block> attachedStem;
  private final net.minecraft.resources.ResourceKey<net.minecraft.world.item.Item> seed;
  private final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> stemSupportBlocks;
  private final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> fruitSupportBlocks;
  public net.minecraft.world.level.block.StemBlock(net.minecraft.resources.ResourceKey<net.minecraft.world.level.block.Block>, net.minecraft.resources.ResourceKey<net.minecraft.world.level.block.Block>, net.minecraft.resources.ResourceKey<net.minecraft.world.item.Item>, net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block>, net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block>, net.minecraft.world.level.block.state.BlockBehaviour$Properties);
### grep net/minecraft/world/level/block/ChorusFlowerBlock AGE|canSurvive
  public static final int DEAD_AGE;
  public static final net.minecraft.world.level.block.state.properties.IntegerProperty AGE;
  protected boolean canSurvive(net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.LevelReader, net.minecraft.core.BlockPos);
### grep net/minecraft/world/level/block/BonemealableBlock perform|isValid
  public abstract boolean isValidBonemealTarget(net.minecraft.world.level.LevelReader, net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.block.BonemealSource);
  public abstract void performBonemeal(net.minecraft.server.level.ServerLevel, net.minecraft.util.RandomSource, net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.block.BonemealSource);
### datagrep data/minecraft/tags/block/(supports|mushroom_grow|moss_repl|sculk_repl|azalea_root|beneath_|lush_ground|ice_spike|enderman_hold|dirt.json)
azalea_root_replaceable.json: #minecraft:base_stone_overworld #minecraft:substrate_overworld #minecraft:terracotta minecraft:clay minecraft:gravel minecraft:powder_snow minecraft:red_sand minecraft:sand minecraft:snow_block 
beneath_bamboo_podzol_replaceable.json: #minecraft:substrate_overworld 
beneath_tree_podzol_replaceable.json: #minecraft:substrate_overworld 
dirt.json: minecraft:coarse_dirt minecraft:dirt minecraft:rooted_dirt 
enderman_holdable.json: #minecraft:dirt #minecraft:grass_blocks #minecraft:moss_blocks #minecraft:mud #minecraft:small_flowers minecraft:brown_mushroom minecraft:cactus minecraft:cactus_flower minecraft:carved_pumpkin minecraft:clay minecraft:crimson_fungus minecraft:crimson_nylium minecraft:crimson_roots minecraft:gravel minecraft:melon minecraft:pumpkin minecraft:red_mushroom minecraft:red_sand minecraft:sand minecraft:tnt minecraft:warped_fungus minecraft:warped_nylium minecraft:warped_roots 
ice_spike_replaceable.json: #minecraft:substrate_overworld minecraft:ice minecraft:snow_block 
lush_ground_replaceable.json: #minecraft:moss_replaceable minecraft:clay minecraft:gravel minecraft:sand 
moss_replaceable.json: #minecraft:base_stone_overworld #minecraft:cave_vines #minecraft:dirt #minecraft:grass_blocks #minecraft:moss_blocks #minecraft:mud 
sculk_replaceable.json: #minecraft:base_stone_nether #minecraft:base_stone_overworld #minecraft:nylium #minecraft:substrate_overworld #minecraft:terracotta minecraft:calcite minecraft:cinnabar minecraft:clay minecraft:dripstone_block minecraft:end_stone minecraft:gravel minecraft:red_sand minecraft:red_sandstone minecraft:sand minecraft:sandstone minecraft:smooth_basalt minecraft:soul_sand minecraft:soul_soil minecraft:sulfur 
sculk_replaceable_world_gen.json: #minecraft:sculk_replaceable minecraft:cobbled_deepslate minecraft:cracked_deepslate_bricks minecraft:cracked_deepslate_tiles minecraft:deepslate_bricks minecraft:deepslate_tiles minecraft:polished_deepslate 
supports_azalea.json: #minecraft:supports_vegetation minecraft:clay 
supports_bamboo.json: #minecraft:sand #minecraft:substrate_overworld minecraft:bamboo minecraft:bamboo_sapling minecraft:gravel minecraft:suspicious_gravel 
supports_big_dripleaf.json: #minecraft:supports_small_dripleaf minecraft:coarse_dirt minecraft:dirt minecraft:farmland minecraft:grass_block minecraft:moss_block minecraft:mud minecraft:muddy_mangrove_roots minecraft:mycelium minecraft:podzol minecraft:rooted_dirt 
supports_cactus.json: #minecraft:sand 
supports_chorus_flower.json: minecraft:end_stone 
supports_chorus_plant.json: minecraft:end_stone 
supports_cocoa.json: #minecraft:jungle_logs 
supports_crimson_fungus.json: #minecraft:supports_warped_fungus 
supports_crimson_roots.json: #minecraft:supports_warped_roots 
supports_crops.json: minecraft:farmland 
supports_dry_vegetation.json: #minecraft:sand #minecraft:supports_vegetation #minecraft:terracotta 
supports_frogspawn.json: 
supports_hanging_mangrove_propagule.json: minecraft:mangrove_leaves 
supports_lily_pad.json: minecraft:frosted_ice minecraft:ice 
supports_mangrove_propagule.json: #minecraft:supports_vegetation minecraft:clay 
supports_melon_stem.json: #minecraft:supports_stem_crops 
supports_melon_stem_fruit.json: #minecraft:supports_stem_fruit 
supports_nether_sprouts.json: #minecraft:nylium #minecraft:supports_vegetation minecraft:soul_soil 
supports_nether_wart.json: minecraft:soul_sand 
supports_pumpkin_stem.json: #minecraft:supports_stem_crops 
supports_pumpkin_stem_fruit.json: #minecraft:supports_stem_fruit 
supports_small_dripleaf.json: minecraft:clay minecraft:moss_block 
supports_stem_crops.json: #minecraft:supports_crops 
supports_stem_fruit.json: #minecraft:supports_vegetation 
supports_sugar_cane.json: #minecraft:sand #minecraft:substrate_overworld 
supports_sugar_cane_adjacently.json: minecraft:frosted_ice 
supports_vegetation.json: #minecraft:substrate_overworld minecraft:farmland 
supports_warped_fungus.json: #minecraft:nylium #minecraft:supports_vegetation minecraft:mycelium minecraft:soul_soil 
supports_warped_roots.json: #minecraft:nylium #minecraft:supports_vegetation minecraft:soul_soil 
supports_wither_rose.json: #minecraft:supports_vegetation minecraft:netherrack minecraft:soul_sand minecraft:soul_soil 
### net/minecraft/client/renderer/entity/SheepRenderer
Compiled from "SheepRenderer.java"
public class net.minecraft.client.renderer.entity.SheepRenderer extends net.minecraft.client.renderer.entity.AgeableMobRenderer<net.minecraft.world.entity.animal.sheep.Sheep, net.minecraft.client.renderer.entity.state.SheepRenderState, net.minecraft.client.model.animal.sheep.SheepModel> {
  private static final net.minecraft.resources.Identifier SHEEP_LOCATION;
  private static final net.minecraft.resources.Identifier SHEEP_BABY_LOCATION;
  public net.minecraft.client.renderer.entity.SheepRenderer(net.minecraft.client.renderer.entity.EntityRendererProvider$Context);
  public net.minecraft.resources.Identifier getTextureLocation(net.minecraft.client.renderer.entity.state.SheepRenderState);
  public net.minecraft.client.renderer.entity.state.SheepRenderState createRenderState();
  public void extractRenderState(net.minecraft.world.entity.animal.sheep.Sheep, net.minecraft.client.renderer.entity.state.SheepRenderState, float);
  public void extractRenderState(net.minecraft.world.entity.LivingEntity, net.minecraft.client.renderer.entity.state.LivingEntityRenderState, float);
  public net.minecraft.resources.Identifier getTextureLocation(net.minecraft.client.renderer.entity.state.LivingEntityRenderState);
  public void extractRenderState(net.minecraft.world.entity.Entity, net.minecraft.client.renderer.entity.state.EntityRenderState, float);
  public net.minecraft.client.renderer.entity.state.EntityRenderState createRenderState();
  static {};
}
### code net/minecraft/client/renderer/entity/SheepRenderer
Compiled from "SheepRenderer.java"
public class net.minecraft.client.renderer.entity.SheepRenderer extends net.minecraft.client.renderer.entity.AgeableMobRenderer<net.minecraft.world.entity.animal.sheep.Sheep, net.minecraft.client.renderer.entity.state.SheepRenderState, net.minecraft.client.model.animal.sheep.SheepModel> {
  private static final net.minecraft.resources.Identifier SHEEP_LOCATION;

  private static final net.minecraft.resources.Identifier SHEEP_BABY_LOCATION;

  public net.minecraft.client.renderer.entity.SheepRenderer(net.minecraft.client.renderer.entity.EntityRendererProvider$Context);
    Code:
         0: aload_0
         1: aload_1
         2: new           #1                  // class net/minecraft/client/model/animal/sheep/SheepModel
         5: dup
         6: aload_1
         7: getstatic     #3                  // Field net/minecraft/client/model/geom/ModelLayers.SHEEP:Lnet/minecraft/client/model/geom/ModelLayerLocation;
        10: invokevirtual #9                  // Method net/minecraft/client/renderer/entity/EntityRendererProvider$Context.bakeLayer:(Lnet/minecraft/client/model/geom/ModelLayerLocation;)Lnet/minecraft/client/model/geom/ModelPart;
        13: invokespecial #15                 // Method net/minecraft/client/model/animal/sheep/SheepModel."<init>":(Lnet/minecraft/client/model/geom/ModelPart;)V
        16: new           #19                 // class net/minecraft/client/model/animal/sheep/BabySheepModel
        19: dup
        20: aload_1
        21: getstatic     #21                 // Field net/minecraft/client/model/geom/ModelLayers.SHEEP_BABY:Lnet/minecraft/client/model/geom/ModelLayerLocation;
        24: invokevirtual #9                  // Method net/minecraft/client/renderer/entity/EntityRendererProvider$Context.bakeLayer:(Lnet/minecraft/client/model/geom/ModelLayerLocation;)Lnet/minecraft/client/model/geom/ModelPart;
        27: invokespecial #24                 // Method net/minecraft/client/model/animal/sheep/BabySheepModel."<init>":(Lnet/minecraft/client/model/geom/ModelPart;)V
        30: ldc           #25                 // float 0.7f
        32: invokespecial #26                 // Method net/minecraft/client/renderer/entity/AgeableMobRenderer."<init>":(Lnet/minecraft/client/renderer/entity/EntityRendererProvider$Context;Lnet/minecraft/client/model/EntityModel;Lnet/minecraft/client/model/EntityModel;F)V
        35: aload_0
        36: new           #31                 // class net/minecraft/client/renderer/entity/layers/SheepWoolUndercoatLayer
        39: dup
        40: aload_0
        41: aload_1
        42: invokevirtual #33                 // Method net/minecraft/client/renderer/entity/EntityRendererProvider$Context.getModelSet:()Lnet/minecraft/client/model/geom/EntityModelSet;
        45: invokespecial #37                 // Method net/minecraft/client/renderer/entity/layers/SheepWoolUndercoatLayer."<init>":(Lnet/minecraft/client/renderer/entity/RenderLayerParent;Lnet/minecraft/client/model/geom/EntityModelSet;)V
        48: invokevirtual #40                 // Method addLayer:(Lnet/minecraft/client/renderer/entity/layers/RenderLayer;)Z
        51: pop
        52: aload_0
        53: new           #46                 // class net/minecraft/client/renderer/entity/layers/SheepWoolLayer
        56: dup
        57: aload_0
        58: aload_1
        59: invokevirtual #33                 // Method net/minecraft/client/renderer/entity/EntityRendererProvider$Context.getModelSet:()Lnet/minecraft/client/model/geom/EntityModelSet;
        62: invokespecial #48                 // Method net/minecraft/client/renderer/entity/layers/SheepWoolLayer."<init>":(Lnet/minecraft/client/renderer/entity/RenderLayerParent;Lnet/minecraft/client/model/geom/EntityModelSet;)V
        65: invokevirtual #40                 // Method addLayer:(Lnet/minecraft/client/renderer/entity/layers/RenderLayer;)Z
        68: pop
        69: return

  public net.minecraft.resources.Identifier getTextureLocation(net.minecraft.client.renderer.entity.state.SheepRenderState);
    Code:
         0: aload_1
         1: getfield      #49                 // Field net/minecraft/client/renderer/entity/state/SheepRenderState.isBaby:Z
         4: ifeq          13
         7: getstatic     #55                 // Field SHEEP_BABY_LOCATION:Lnet/minecraft/resources/Identifier;
        10: goto          16
        13: getstatic     #59                 // Field SHEEP_LOCATION:Lnet/minecraft/resources/Identifier;
        16: areturn

  public net.minecraft.client.renderer.entity.state.SheepRenderState createRenderState();
    Code:
         0: new           #50                 // class net/minecraft/client/renderer/entity/state/SheepRenderState
         3: dup
         4: invokespecial #62                 // Method net/minecraft/client/renderer/entity/state/SheepRenderState."<init>":()V
         7: areturn

  public void extractRenderState(net.minecraft.world.entity.animal.sheep.Sheep, net.minecraft.client.renderer.entity.state.SheepRenderState, float);
    Code:
         0: aload_0
         1: aload_1
         2: aload_2
         3: fload_3
         4: invokespecial #65                 // Method net/minecraft/client/renderer/entity/AgeableMobRenderer.extractRenderState:(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V
         7: aload_2
         8: aload_1
         9: fload_3
        10: invokevirtual #69                 // Method net/minecraft/world/entity/animal/sheep/Sheep.getHeadEatAngleScale:(F)F
        13: putfield      #75                 // Field net/minecraft/client/renderer/entity/state/SheepRenderState.headEatAngleScale:F
        16: aload_2
        17: aload_1
        18: fload_3
        19: invokevirtual #79                 // Method net/minecraft/world/entity/animal/sheep/Sheep.getHeadEatPositionScale:(F)F
        22: putfield      #82                 // Field net/minecraft/client/renderer/entity/state/SheepRenderState.headEatPositionScale:F
        25: aload_2
        26: aload_1
        27: invokevirtual #85                 // Method net/minecraft/world/entity/animal/sheep/Sheep.isSheared:()Z
        30: putfield      #89                 // Field net/minecraft/client/renderer/entity/state/SheepRenderState.isSheared:Z
        33: aload_2
        34: aload_1
        35: invokevirtual #91                 // Method net/minecraft/world/entity/animal/sheep/Sheep.getColor:()Lnet/minecraft/world/item/DyeColor;
        38: putfield      #95                 // Field net/minecraft/client/renderer/entity/state/SheepRenderState.woolColor:Lnet/minecraft/world/item/DyeColor;
        41: aload_2
        42: aload_1
        43: ldc           #99                 // String jeb_
        45: invokestatic  #101                // Method checkMagicName:(Lnet/minecraft/world/entity/Entity;Ljava/lang/String;)Z
        48: putfield      #105                // Field net/minecraft/client/renderer/entity/state/SheepRenderState.isJebSheep:Z
        51: return

  public void extractRenderState(net.minecraft.world.entity.LivingEntity, net.minecraft.client.renderer.entity.state.LivingEntityRenderState, float);
    Code:
         0: aload_0
         1: aload_1
         2: checkcast     #70                 // class net/minecraft/world/entity/animal/sheep/Sheep
         5: aload_2
         6: checkcast     #50                 // class net/minecraft/client/renderer/entity/state/SheepRenderState
         9: fload_3
        10: invokevirtual #108                // Method extractRenderState:(Lnet/minecraft/world/entity/animal/sheep/Sheep;Lnet/minecraft/client/renderer/entity/state/SheepRenderState;F)V
        13: return

  public net.minecraft.resources.Identifier getTextureLocation(net.minecraft.client.renderer.entity.state.LivingEntityRenderState);
    Code:
         0: aload_0
         1: aload_1
         2: checkcast     #50                 // class net/minecraft/client/renderer/entity/state/SheepRenderState
         5: invokevirtual #111                // Method getTextureLocation:(Lnet/minecraft/client/renderer/entity/state/SheepRenderState;)Lnet/minecraft/resources/Identifier;
         8: areturn

  public void extractRenderState(net.minecraft.world.entity.Entity, net.minecraft.client.renderer.entity.state.EntityRenderState, float);
    Code:
         0: aload_0
         1: aload_1
         2: checkcast     #70                 // class net/minecraft/world/entity/animal/sheep/Sheep
         5: aload_2
         6: checkcast     #50                 // class net/minecraft/client/renderer/entity/state/SheepRenderState
         9: fload_3
        10: invokevirtual #108                // Method extractRenderState:(Lnet/minecraft/world/entity/animal/sheep/Sheep;Lnet/minecraft/client/renderer/entity/state/SheepRenderState;F)V
        13: return

  public net.minecraft.client.renderer.entity.state.EntityRenderState createRenderState();
    Code:
         0: aload_0
         1: invokevirtual #115                // Method createRenderState:()Lnet/minecraft/client/renderer/entity/state/SheepRenderState;
         4: areturn

  static {};
    Code:
         0: ldc           #119                // String textures/entity/sheep/sheep.png
         2: invokestatic  #121                // Method net/minecraft/resources/Identifier.withDefaultNamespace:(Ljava/lang/String;)Lnet/minecraft/resources/Identifier;
         5: putstatic     #59                 // Field SHEEP_LOCATION:Lnet/minecraft/resources/Identifier;
         8: ldc           #127                // String textures/entity/sheep/sheep_baby.png
        10: invokestatic  #121                // Method net/minecraft/resources/Identifier.withDefaultNamespace:(Ljava/lang/String;)Lnet/minecraft/resources/Identifier;
        13: putstatic     #55                 // Field SHEEP_BABY_LOCATION:Lnet/minecraft/resources/Identifier;
        16: return
}
### find SheepWool
net/minecraft/client/renderer/entity/layers/SheepWoolLayer.class
net/minecraft/client/renderer/entity/layers/SheepWoolUndercoatLayer.class
### find SheepModel
net/minecraft/client/model/animal/sheep/BabySheepModel.class
net/minecraft/client/model/animal/sheep/SheepModel.class
### find SheepFur
net/minecraft/client/model/animal/sheep/SheepFurModel.class
### find CreeperModel
net/minecraft/client/model/monster/creeper/CreeperModel.class
### net/minecraft/client/renderer/entity/layers/SheepWoolLayer
Compiled from "SheepWoolLayer.java"
public class net.minecraft.client.renderer.entity.layers.SheepWoolLayer extends net.minecraft.client.renderer.entity.layers.RenderLayer<net.minecraft.client.renderer.entity.state.SheepRenderState, net.minecraft.client.model.animal.sheep.SheepModel> {
  private static final net.minecraft.resources.Identifier SHEEP_WOOL_LOCATION;
  private static final net.minecraft.resources.Identifier BABY_SHEEP_WOOL_LOCATION;
  private final net.minecraft.client.model.EntityModel<net.minecraft.client.renderer.entity.state.SheepRenderState> adultModel;
  private final net.minecraft.client.model.EntityModel<net.minecraft.client.renderer.entity.state.SheepRenderState> babyModel;
  public net.minecraft.client.renderer.entity.layers.SheepWoolLayer(net.minecraft.client.renderer.entity.RenderLayerParent<net.minecraft.client.renderer.entity.state.SheepRenderState, net.minecraft.client.model.animal.sheep.SheepModel>, net.minecraft.client.model.geom.EntityModelSet);
  public void submit(com.mojang.blaze3d.vertex.PoseStack, net.minecraft.client.renderer.SubmitNodeCollector, int, net.minecraft.client.renderer.entity.state.SheepRenderState, float, float);
  public void submit(com.mojang.blaze3d.vertex.PoseStack, net.minecraft.client.renderer.SubmitNodeCollector, int, net.minecraft.client.renderer.entity.state.EntityRenderState, float, float);
  static {};
}
### code net/minecraft/client/renderer/entity/layers/SheepWoolLayer
Compiled from "SheepWoolLayer.java"
public class net.minecraft.client.renderer.entity.layers.SheepWoolLayer extends net.minecraft.client.renderer.entity.layers.RenderLayer<net.minecraft.client.renderer.entity.state.SheepRenderState, net.minecraft.client.model.animal.sheep.SheepModel> {
  private static final net.minecraft.resources.Identifier SHEEP_WOOL_LOCATION;

  private static final net.minecraft.resources.Identifier BABY_SHEEP_WOOL_LOCATION;

  private final net.minecraft.client.model.EntityModel<net.minecraft.client.renderer.entity.state.SheepRenderState> adultModel;

  private final net.minecraft.client.model.EntityModel<net.minecraft.client.renderer.entity.state.SheepRenderState> babyModel;

  public net.minecraft.client.renderer.entity.layers.SheepWoolLayer(net.minecraft.client.renderer.entity.RenderLayerParent<net.minecraft.client.renderer.entity.state.SheepRenderState, net.minecraft.client.model.animal.sheep.SheepModel>, net.minecraft.client.model.geom.EntityModelSet);
    Code:
         0: aload_0
         1: aload_1
         2: invokespecial #1                  // Method net/minecraft/client/renderer/entity/layers/RenderLayer."<init>":(Lnet/minecraft/client/renderer/entity/RenderLayerParent;)V
         5: aload_0
         6: new           #7                  // class net/minecraft/client/model/animal/sheep/SheepFurModel
         9: dup
        10: aload_2
        11: getstatic     #9                  // Field net/minecraft/client/model/geom/ModelLayers.SHEEP_WOOL:Lnet/minecraft/client/model/geom/ModelLayerLocation;
        14: invokevirtual #15                 // Method net/minecraft/client/model/geom/EntityModelSet.bakeLayer:(Lnet/minecraft/client/model/geom/ModelLayerLocation;)Lnet/minecraft/client/model/geom/ModelPart;
        17: invokespecial #21                 // Method net/minecraft/client/model/animal/sheep/SheepFurModel."<init>":(Lnet/minecraft/client/model/geom/ModelPart;)V
        20: putfield      #24                 // Field adultModel:Lnet/minecraft/client/model/EntityModel;
        23: aload_0
        24: new           #7                  // class net/minecraft/client/model/animal/sheep/SheepFurModel
        27: dup
        28: aload_2
        29: getstatic     #30                 // Field net/minecraft/client/model/geom/ModelLayers.SHEEP_BABY_WOOL:Lnet/minecraft/client/model/geom/ModelLayerLocation;
        32: invokevirtual #15                 // Method net/minecraft/client/model/geom/EntityModelSet.bakeLayer:(Lnet/minecraft/client/model/geom/ModelLayerLocation;)Lnet/minecraft/client/model/geom/ModelPart;
        35: invokespecial #21                 // Method net/minecraft/client/model/animal/sheep/SheepFurModel."<init>":(Lnet/minecraft/client/model/geom/ModelPart;)V
        38: putfield      #33                 // Field babyModel:Lnet/minecraft/client/model/EntityModel;
        41: return

  public void submit(com.mojang.blaze3d.vertex.PoseStack, net.minecraft.client.renderer.SubmitNodeCollector, int, net.minecraft.client.renderer.entity.state.SheepRenderState, float, float);
    Code:
         0: aload         4
         2: getfield      #36                 // Field net/minecraft/client/renderer/entity/state/SheepRenderState.isSheared:Z
         5: ifne          128
         8: aload         4
        10: getfield      #42                 // Field net/minecraft/client/renderer/entity/state/SheepRenderState.isBaby:Z
        13: ifeq          23
        16: aload_0
        17: getfield      #33                 // Field babyModel:Lnet/minecraft/client/model/EntityModel;
        20: goto          27
        23: aload_0
        24: getfield      #24                 // Field adultModel:Lnet/minecraft/client/model/EntityModel;
        27: astore        7
        29: aload         4
        31: getfield      #42                 // Field net/minecraft/client/renderer/entity/state/SheepRenderState.isBaby:Z
        34: ifeq          43
        37: getstatic     #45                 // Field BABY_SHEEP_WOOL_LOCATION:Lnet/minecraft/resources/Identifier;
        40: goto          46
        43: getstatic     #49                 // Field SHEEP_WOOL_LOCATION:Lnet/minecraft/resources/Identifier;
        46: astore        8
        48: aload         4
        50: getfield      #52                 // Field net/minecraft/client/renderer/entity/state/SheepRenderState.isInvisible:Z
        53: ifeq          98
        56: aload         4
        58: invokevirtual #55                 // Method net/minecraft/client/renderer/entity/state/SheepRenderState.appearsGlowing:()Z
        61: ifeq          128
        64: aload_2
        65: aload         7
        67: aload         4
        69: aload_1
        70: aload         8
        72: invokestatic  #59                 // Method net/minecraft/client/renderer/rendertype/RenderTypes.outline:(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/renderer/rendertype/RenderType;
        75: iload_3
        76: aload         4
        78: fconst_0
        79: invokestatic  #65                 // Method net/minecraft/client/renderer/entity/LivingEntityRenderer.getOverlayCoords:(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)I
        82: ldc           #73                 // int -16777216
        84: aconst_null
        85: aload         4
        87: getfield      #74                 // Field net/minecraft/client/renderer/entity/state/SheepRenderState.outlineColor:I
        90: invokeinterface #78,  10          // InterfaceMethod net/minecraft/client/renderer/SubmitNodeCollector.submitModel:(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;IIILnet/minecraft/client/renderer/texture/UvMapping;I)V
        95: goto          128
        98: aload         7
       100: aload         8
       102: aload_1
       103: aload_2
       104: iload_3
       105: aload         4
       107: aload         4
       109: invokevirtual #84                 // Method net/minecraft/client/renderer/entity/state/SheepRenderState.getWoolColor:()I
       112: aload         4
       114: getfield      #42                 // Field net/minecraft/client/renderer/entity/state/SheepRenderState.isBaby:Z
       117: ifeq          124
       120: iconst_1
       121: goto          125
       124: iconst_0
       125: invokestatic  #88                 // Method coloredCutoutModelCopyLayerRender:(Lnet/minecraft/client/model/Model;Lnet/minecraft/resources/Identifier;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;II)V
       128: return

  public void submit(com.mojang.blaze3d.vertex.PoseStack, net.minecraft.client.renderer.SubmitNodeCollector, int, net.minecraft.client.renderer.entity.state.EntityRenderState, float, float);
    Code:
         0: aload_0
         1: aload_1
         2: aload_2
         3: iload_3
         4: aload         4
         6: checkcast     #37                 // class net/minecraft/client/renderer/entity/state/SheepRenderState
         9: fload         5
        11: fload         6
        13: invokevirtual #92                 // Method submit:(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/SheepRenderState;FF)V
        16: return

  static {};
    Code:
         0: ldc           #96                 // String textures/entity/sheep/sheep_wool.png
         2: invokestatic  #98                 // Method net/minecraft/resources/Identifier.withDefaultNamespace:(Ljava/lang/String;)Lnet/minecraft/resources/Identifier;
         5: putstatic     #49                 // Field SHEEP_WOOL_LOCATION:Lnet/minecraft/resources/Identifier;
         8: ldc           #104                // String textures/entity/sheep/sheep_wool_baby.png
        10: invokestatic  #98                 // Method net/minecraft/resources/Identifier.withDefaultNamespace:(Ljava/lang/String;)Lnet/minecraft/resources/Identifier;
        13: putstatic     #45                 // Field BABY_SHEEP_WOOL_LOCATION:Lnet/minecraft/resources/Identifier;
        16: return
}
### net/minecraft/client/renderer/entity/layers/SheepWoolUndercoatLayer
Compiled from "SheepWoolUndercoatLayer.java"
public class net.minecraft.client.renderer.entity.layers.SheepWoolUndercoatLayer extends net.minecraft.client.renderer.entity.layers.RenderLayer<net.minecraft.client.renderer.entity.state.SheepRenderState, net.minecraft.client.model.animal.sheep.SheepModel> {
  private static final net.minecraft.resources.Identifier SHEEP_WOOL_UNDERCOAT_LOCATION;
  private final net.minecraft.client.model.EntityModel<net.minecraft.client.renderer.entity.state.SheepRenderState> model;
  public net.minecraft.client.renderer.entity.layers.SheepWoolUndercoatLayer(net.minecraft.client.renderer.entity.RenderLayerParent<net.minecraft.client.renderer.entity.state.SheepRenderState, net.minecraft.client.model.animal.sheep.SheepModel>, net.minecraft.client.model.geom.EntityModelSet);
  public void submit(com.mojang.blaze3d.vertex.PoseStack, net.minecraft.client.renderer.SubmitNodeCollector, int, net.minecraft.client.renderer.entity.state.SheepRenderState, float, float);
  public void submit(com.mojang.blaze3d.vertex.PoseStack, net.minecraft.client.renderer.SubmitNodeCollector, int, net.minecraft.client.renderer.entity.state.EntityRenderState, float, float);
  static {};
}
### code net/minecraft/client/renderer/entity/layers/SheepWoolUndercoatLayer
Compiled from "SheepWoolUndercoatLayer.java"
public class net.minecraft.client.renderer.entity.layers.SheepWoolUndercoatLayer extends net.minecraft.client.renderer.entity.layers.RenderLayer<net.minecraft.client.renderer.entity.state.SheepRenderState, net.minecraft.client.model.animal.sheep.SheepModel> {
  private static final net.minecraft.resources.Identifier SHEEP_WOOL_UNDERCOAT_LOCATION;

  private final net.minecraft.client.model.EntityModel<net.minecraft.client.renderer.entity.state.SheepRenderState> model;

  public net.minecraft.client.renderer.entity.layers.SheepWoolUndercoatLayer(net.minecraft.client.renderer.entity.RenderLayerParent<net.minecraft.client.renderer.entity.state.SheepRenderState, net.minecraft.client.model.animal.sheep.SheepModel>, net.minecraft.client.model.geom.EntityModelSet);
    Code:
         0: aload_0
         1: aload_1
         2: invokespecial #1                  // Method net/minecraft/client/renderer/entity/layers/RenderLayer."<init>":(Lnet/minecraft/client/renderer/entity/RenderLayerParent;)V
         5: aload_0
         6: new           #7                  // class net/minecraft/client/model/animal/sheep/SheepFurModel
         9: dup
        10: aload_2
        11: getstatic     #9                  // Field net/minecraft/client/model/geom/ModelLayers.SHEEP_WOOL_UNDERCOAT:Lnet/minecraft/client/model/geom/ModelLayerLocation;
        14: invokevirtual #15                 // Method net/minecraft/client/model/geom/EntityModelSet.bakeLayer:(Lnet/minecraft/client/model/geom/ModelLayerLocation;)Lnet/minecraft/client/model/geom/ModelPart;
        17: invokespecial #21                 // Method net/minecraft/client/model/animal/sheep/SheepFurModel."<init>":(Lnet/minecraft/client/model/geom/ModelPart;)V
        20: putfield      #24                 // Field model:Lnet/minecraft/client/model/EntityModel;
        23: return

  public void submit(com.mojang.blaze3d.vertex.PoseStack, net.minecraft.client.renderer.SubmitNodeCollector, int, net.minecraft.client.renderer.entity.state.SheepRenderState, float, float);
    Code:
         0: aload         4
         2: getfield      #30                 // Field net/minecraft/client/renderer/entity/state/SheepRenderState.isInvisible:Z
         5: ifne          56
         8: aload         4
        10: getfield      #36                 // Field net/minecraft/client/renderer/entity/state/SheepRenderState.isJebSheep:Z
        13: ifne          27
        16: aload         4
        18: getfield      #39                 // Field net/minecraft/client/renderer/entity/state/SheepRenderState.woolColor:Lnet/minecraft/world/item/DyeColor;
        21: getstatic     #43                 // Field net/minecraft/world/item/DyeColor.WHITE:Lnet/minecraft/world/item/DyeColor;
        24: if_acmpeq     56
        27: aload         4
        29: getfield      #48                 // Field net/minecraft/client/renderer/entity/state/SheepRenderState.isBaby:Z
        32: ifne          56
        35: aload_0
        36: getfield      #24                 // Field model:Lnet/minecraft/client/model/EntityModel;
        39: getstatic     #51                 // Field SHEEP_WOOL_UNDERCOAT_LOCATION:Lnet/minecraft/resources/Identifier;
        42: aload_1
        43: aload_2
        44: iload_3
        45: aload         4
        47: aload         4
        49: invokevirtual #55                 // Method net/minecraft/client/renderer/entity/state/SheepRenderState.getWoolColor:()I
        52: iconst_1
        53: invokestatic  #59                 // Method coloredCutoutModelCopyLayerRender:(Lnet/minecraft/client/model/Model;Lnet/minecraft/resources/Identifier;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;II)V
        56: return

  public void submit(com.mojang.blaze3d.vertex.PoseStack, net.minecraft.client.renderer.SubmitNodeCollector, int, net.minecraft.client.renderer.entity.state.EntityRenderState, float, float);
    Code:
         0: aload_0
         1: aload_1
         2: aload_2
         3: iload_3
         4: aload         4
         6: checkcast     #31                 // class net/minecraft/client/renderer/entity/state/SheepRenderState
         9: fload         5
        11: fload         6
        13: invokevirtual #63                 // Method submit:(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/SheepRenderState;FF)V
        16: return

  static {};
    Code:
         0: ldc           #67                 // String textures/entity/sheep/sheep_wool_undercoat.png
         2: invokestatic  #69                 // Method net/minecraft/resources/Identifier.withDefaultNamespace:(Ljava/lang/String;)Lnet/minecraft/resources/Identifier;
         5: putstatic     #51                 // Field SHEEP_WOOL_UNDERCOAT_LOCATION:Lnet/minecraft/resources/Identifier;
         8: return
}
### net/minecraft/client/renderer/entity/state/SheepRenderState
Compiled from "SheepRenderState.java"
public class net.minecraft.client.renderer.entity.state.SheepRenderState extends net.minecraft.client.renderer.entity.state.LivingEntityRenderState {
  public float headEatPositionScale;
  public float headEatAngleScale;
  public boolean isSheared;
  public net.minecraft.world.item.DyeColor woolColor;
  public boolean isJebSheep;
  public net.minecraft.client.renderer.entity.state.SheepRenderState();
  public int getWoolColor();
}
### net/minecraft/client/renderer/entity/layers/EyesLayer
Compiled from "EyesLayer.java"
public abstract class net.minecraft.client.renderer.entity.layers.EyesLayer<S extends net.minecraft.client.renderer.entity.state.EntityRenderState, M extends net.minecraft.client.model.EntityModel<S>> extends net.minecraft.client.renderer.entity.layers.RenderLayer<S, M> {
  public net.minecraft.client.renderer.entity.layers.EyesLayer(net.minecraft.client.renderer.entity.RenderLayerParent<S, M>);
  public void submit(com.mojang.blaze3d.vertex.PoseStack, net.minecraft.client.renderer.SubmitNodeCollector, int, S, float, float);
  public abstract net.minecraft.client.renderer.rendertype.RenderType renderType();
}
### code net/minecraft/client/renderer/entity/layers/EyesLayer
Compiled from "EyesLayer.java"
public abstract class net.minecraft.client.renderer.entity.layers.EyesLayer<S extends net.minecraft.client.renderer.entity.state.EntityRenderState, M extends net.minecraft.client.model.EntityModel<S>> extends net.minecraft.client.renderer.entity.layers.RenderLayer<S, M> {
  public net.minecraft.client.renderer.entity.layers.EyesLayer(net.minecraft.client.renderer.entity.RenderLayerParent<S, M>);
    Code:
         0: aload_0
         1: aload_1
         2: invokespecial #1                  // Method net/minecraft/client/renderer/entity/layers/RenderLayer."<init>":(Lnet/minecraft/client/renderer/entity/RenderLayerParent;)V
         5: return

  public void submit(com.mojang.blaze3d.vertex.PoseStack, net.minecraft.client.renderer.SubmitNodeCollector, int, S, float, float);
    Code:
         0: aload_2
         1: iconst_1
         2: invokeinterface #7,  2            // InterfaceMethod net/minecraft/client/renderer/SubmitNodeCollector.order:(I)Lnet/minecraft/client/renderer/OrderedSubmitNodeCollector;
         7: aload_0
         8: invokevirtual #13                 // Method getParentModel:()Lnet/minecraft/client/model/EntityModel;
        11: aload         4
        13: aload_1
        14: aload_0
        15: invokevirtual #19                 // Method renderType:()Lnet/minecraft/client/renderer/rendertype/RenderType;
        18: iload_3
        19: getstatic     #23                 // Field net/minecraft/client/renderer/texture/OverlayTexture.NO_OVERLAY:I
        22: aload         4
        24: getfield      #29                 // Field net/minecraft/client/renderer/entity/state/EntityRenderState.outlineColor:I
        27: invokeinterface #34,  8           // InterfaceMethod net/minecraft/client/renderer/OrderedSubmitNodeCollector.submitModel:(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;III)V
        32: return

  public abstract net.minecraft.client.renderer.rendertype.RenderType renderType();
}
### net/minecraft/client/renderer/entity/layers/SpiderEyesLayer
Compiled from "SpiderEyesLayer.java"
public class net.minecraft.client.renderer.entity.layers.SpiderEyesLayer<M extends net.minecraft.client.model.monster.spider.SpiderModel> extends net.minecraft.client.renderer.entity.layers.EyesLayer<net.minecraft.client.renderer.entity.state.LivingEntityRenderState, M> {
  private static final net.minecraft.client.renderer.rendertype.RenderType SPIDER_EYES;
  public net.minecraft.client.renderer.entity.layers.SpiderEyesLayer(net.minecraft.client.renderer.entity.RenderLayerParent<net.minecraft.client.renderer.entity.state.LivingEntityRenderState, M>);
  public net.minecraft.client.renderer.rendertype.RenderType renderType();
  static {};
}
### net/minecraft/client/renderer/entity/CreeperRenderer
Compiled from "CreeperRenderer.java"
public class net.minecraft.client.renderer.entity.CreeperRenderer extends net.minecraft.client.renderer.entity.MobRenderer<net.minecraft.world.entity.monster.Creeper, net.minecraft.client.renderer.entity.state.CreeperRenderState, net.minecraft.client.model.monster.creeper.CreeperModel> {
  private static final net.minecraft.resources.Identifier CREEPER_LOCATION;
  public net.minecraft.client.renderer.entity.CreeperRenderer(net.minecraft.client.renderer.entity.EntityRendererProvider$Context);
  protected void scale(net.minecraft.client.renderer.entity.state.CreeperRenderState, com.mojang.blaze3d.vertex.PoseStack);
  protected float getWhiteOverlayProgress(net.minecraft.client.renderer.entity.state.CreeperRenderState);
  public net.minecraft.resources.Identifier getTextureLocation(net.minecraft.client.renderer.entity.state.CreeperRenderState);
  public net.minecraft.client.renderer.entity.state.CreeperRenderState createRenderState();
  public void extractRenderState(net.minecraft.world.entity.monster.Creeper, net.minecraft.client.renderer.entity.state.CreeperRenderState, float);
  public void extractRenderState(net.minecraft.world.entity.LivingEntity, net.minecraft.client.renderer.entity.state.LivingEntityRenderState, float);
  protected void scale(net.minecraft.client.renderer.entity.state.LivingEntityRenderState, com.mojang.blaze3d.vertex.PoseStack);
  protected float getWhiteOverlayProgress(net.minecraft.client.renderer.entity.state.LivingEntityRenderState);
  public net.minecraft.resources.Identifier getTextureLocation(net.minecraft.client.renderer.entity.state.LivingEntityRenderState);
  public void extractRenderState(net.minecraft.world.entity.Entity, net.minecraft.client.renderer.entity.state.EntityRenderState, float);
  public net.minecraft.client.renderer.entity.state.EntityRenderState createRenderState();
  static {};
}
### net/minecraft/client/renderer/entity/layers/RenderLayer
Compiled from "RenderLayer.java"
public abstract class net.minecraft.client.renderer.entity.layers.RenderLayer<S extends net.minecraft.client.renderer.entity.state.EntityRenderState, M extends net.minecraft.client.model.EntityModel<? super S>> {
  private final net.minecraft.client.renderer.entity.RenderLayerParent<S, M> renderer;
  public net.minecraft.client.renderer.entity.layers.RenderLayer(net.minecraft.client.renderer.entity.RenderLayerParent<S, M>);
  protected static <S extends net.minecraft.client.renderer.entity.state.LivingEntityRenderState> void coloredCutoutModelCopyLayerRender(net.minecraft.client.model.Model<? super S>, net.minecraft.resources.Identifier, com.mojang.blaze3d.vertex.PoseStack, net.minecraft.client.renderer.SubmitNodeCollector, int, S, int, int);
  protected static <S extends net.minecraft.client.renderer.entity.state.LivingEntityRenderState> void renderColoredCutoutModel(net.minecraft.client.model.Model<? super S>, net.minecraft.resources.Identifier, com.mojang.blaze3d.vertex.PoseStack, net.minecraft.client.renderer.SubmitNodeCollector, int, S, int, int);
  public M getParentModel();
  public abstract void submit(com.mojang.blaze3d.vertex.PoseStack, net.minecraft.client.renderer.SubmitNodeCollector, int, S, float, float);
}
### grep net/minecraft/client/renderer/entity/LivingEntityRenderer layers|addLayer
  protected final java.util.List<net.minecraft.client.renderer.entity.layers.RenderLayer<S, M>> layers;
  public final boolean addLayer(net.minecraft.client.renderer.entity.layers.RenderLayer<S, M>);
### grep net/minecraft/client/renderer/rendertype/RenderTypes eyes|Emissive|emissive
  public static net.minecraft.client.renderer.rendertype.RenderType entityTranslucentEmissive(net.minecraft.resources.Identifier);
  public static net.minecraft.client.renderer.rendertype.RenderType eyes(net.minecraft.resources.Identifier);
### grep net/minecraft/client/renderer/SubmitNodeCollector submitModel
### grep net/minecraft/client/renderer/OrderedSubmitNodeCollector submitModel
  public abstract <S> void submitModel(net.minecraft.client.model.Model<? super S>, S, com.mojang.blaze3d.vertex.PoseStack, net.minecraft.client.renderer.rendertype.RenderType, int, int, int, net.minecraft.client.renderer.texture.UvMapping, int);
  public default <S> void submitModel(net.minecraft.client.model.Model<? super S>, S, com.mojang.blaze3d.vertex.PoseStack, net.minecraft.client.renderer.rendertype.RenderType, int, int, int);
  public default <S> void submitModel(net.minecraft.client.model.Model<? super S>, S, com.mojang.blaze3d.vertex.PoseStack, net.minecraft.resources.Identifier, int, int, int);
  public default <S> void submitModel(net.minecraft.client.model.Model<S>, S, com.mojang.blaze3d.vertex.PoseStack, int, int, int, net.minecraft.client.resources.model.sprite.SpriteId, net.minecraft.client.resources.model.sprite.SpriteGetter, int);
  public default void submitModelPart(net.minecraft.client.model.geom.ModelPart, com.mojang.blaze3d.vertex.PoseStack, net.minecraft.client.renderer.rendertype.RenderType, int, int, net.minecraft.client.renderer.texture.UvMapping);
  public default void submitModelPart(net.minecraft.client.model.geom.ModelPart, com.mojang.blaze3d.vertex.PoseStack, net.minecraft.client.renderer.rendertype.RenderType, int, int, net.minecraft.client.renderer.texture.UvMapping, int);
  public default void submitModelPart(net.minecraft.client.model.geom.ModelPart, com.mojang.blaze3d.vertex.PoseStack, net.minecraft.client.renderer.rendertype.RenderType, int, int, net.minecraft.client.renderer.texture.UvMapping, int, int);
  private static net.minecraft.client.renderer.rendertype.RenderType lambda$submitModelPart$0(net.minecraft.client.renderer.rendertype.RenderType, net.minecraft.resources.Identifier);
### net/minecraft/client/renderer/OrderedSubmitNodeCollector
Compiled from "OrderedSubmitNodeCollector.java"
public interface net.minecraft.client.renderer.OrderedSubmitNodeCollector extends net.neoforged.neoforge.client.extensions.OrderedSubmitNodeCollectorExtension {
  public abstract void submitShadow(com.mojang.blaze3d.vertex.PoseStack, float, java.util.List<net.minecraft.client.renderer.entity.state.EntityRenderState$ShadowPiece>);
  public abstract void submitNameTag(com.mojang.blaze3d.vertex.PoseStack, net.minecraft.world.phys.Vec3, int, net.minecraft.network.chat.Component, boolean, int, net.minecraft.client.renderer.state.level.CameraRenderState);
  public abstract void submitText(com.mojang.blaze3d.vertex.PoseStack, float, float, net.minecraft.util.FormattedCharSequence, boolean, net.minecraft.client.gui.Font$DisplayMode, int, int, int, int);
  public abstract void submitTextBackground(com.mojang.blaze3d.vertex.PoseStack, float, float, float, float, int, net.minecraft.client.gui.Font$DisplayMode, int);
  public abstract void submitFlame(com.mojang.blaze3d.vertex.PoseStack, net.minecraft.client.renderer.entity.state.EntityRenderState, org.joml.Quaternionf);
  public abstract void submitLeash(com.mojang.blaze3d.vertex.PoseStack, net.minecraft.client.renderer.entity.state.EntityRenderState$LeashState);
  public abstract <S> void submitModel(net.minecraft.client.model.Model<? super S>, S, com.mojang.blaze3d.vertex.PoseStack, net.minecraft.client.renderer.rendertype.RenderType, int, int, int, net.minecraft.client.renderer.texture.UvMapping, int);
  public default <S> void submitModel(net.minecraft.client.model.Model<? super S>, S, com.mojang.blaze3d.vertex.PoseStack, net.minecraft.client.renderer.rendertype.RenderType, int, int, int);
  public default <S> void submitModel(net.minecraft.client.model.Model<? super S>, S, com.mojang.blaze3d.vertex.PoseStack, net.minecraft.resources.Identifier, int, int, int);
  public default <S> void submitModel(net.minecraft.client.model.Model<S>, S, com.mojang.blaze3d.vertex.PoseStack, int, int, int, net.minecraft.client.resources.model.sprite.SpriteId, net.minecraft.client.resources.model.sprite.SpriteGetter, int);
  public abstract <S> void submitCrumblingOverlay(net.minecraft.client.model.Model<? super S>, S, com.mojang.blaze3d.vertex.PoseStack, net.minecraft.client.renderer.rendertype.RenderType, int, int, int, net.minecraft.client.renderer.feature.ModelFeatureRenderer$CrumblingOverlay);
  public default void submitCrumblingOverlay(net.minecraft.client.model.geom.ModelPart, com.mojang.blaze3d.vertex.PoseStack, net.minecraft.client.renderer.rendertype.RenderType, int, int, int, net.minecraft.client.renderer.feature.ModelFeatureRenderer$CrumblingOverlay);
  public default void submitModelPart(net.minecraft.client.model.geom.ModelPart, com.mojang.blaze3d.vertex.PoseStack, net.minecraft.client.renderer.rendertype.RenderType, int, int, net.minecraft.client.renderer.texture.UvMapping);
  public default void submitModelPart(net.minecraft.client.model.geom.ModelPart, com.mojang.blaze3d.vertex.PoseStack, net.minecraft.client.renderer.rendertype.RenderType, int, int, net.minecraft.client.renderer.texture.UvMapping, int);
  public default void submitModelPart(net.minecraft.client.model.geom.ModelPart, com.mojang.blaze3d.vertex.PoseStack, net.minecraft.client.renderer.rendertype.RenderType, int, int, net.minecraft.client.renderer.texture.UvMapping, int, int);
  public abstract void submitMovingBlock(com.mojang.blaze3d.vertex.PoseStack, net.minecraft.client.renderer.block.MovingBlockRenderState, int);
  public abstract void submitBlockModel(com.mojang.blaze3d.vertex.PoseStack, net.minecraft.client.renderer.rendertype.RenderType, java.util.List<net.minecraft.client.renderer.block.dispatch.BlockStateModelPart>, int[], int, int, int);
  public abstract void submitBreakingBlockModel(com.mojang.blaze3d.vertex.PoseStack, java.util.List<net.minecraft.client.renderer.block.dispatch.BlockStateModelPart>, int, boolean);
  public abstract void submitShapeOutline(com.mojang.blaze3d.vertex.PoseStack, net.minecraft.world.phys.shapes.VoxelShape, net.minecraft.client.renderer.rendertype.RenderType, int, float, boolean);
  public abstract void submitItem(com.mojang.blaze3d.vertex.PoseStack, net.minecraft.world.item.ItemDisplayContext, int, int, int, int[], net.minecraft.client.resources.model.geometry.ItemQuads, net.minecraft.client.renderer.item.ItemStackRenderState$FoilType);
  public abstract void submitCustomGeometry(com.mojang.blaze3d.vertex.PoseStack, net.minecraft.client.renderer.rendertype.RenderType, net.minecraft.client.renderer.SubmitNodeCollector$CustomGeometryRenderer);
  public abstract void submitQuadParticleGroup(net.minecraft.client.renderer.state.level.QuadParticleRenderState);
  public abstract void submitGizmoPrimitives(net.minecraft.client.renderer.gizmos.DrawableGizmoPrimitives$Group, net.minecraft.client.renderer.state.level.CameraRenderState, boolean);
}
### net/minecraft/client/renderer/SubmitNodeCollector
Compiled from "SubmitNodeCollector.java"
public interface net.minecraft.client.renderer.SubmitNodeCollector extends net.minecraft.client.renderer.OrderedSubmitNodeCollector {
  public abstract net.minecraft.client.renderer.OrderedSubmitNodeCollector order(int);
}
### find BlockEntityTypeAddBlocks
net/neoforged/neoforge/event/BlockEntityTypeAddBlocksEvent.class
### net/neoforged/neoforge/event/BlockEntityTypeAddBlocksEvent
Compiled from "BlockEntityTypeAddBlocksEvent.java"
public class net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent extends net.neoforged.bus.api.Event implements net.neoforged.fml.event.IModBusEvent {
  private final java.util.function.Function<net.minecraft.world.level.block.entity.BlockEntityType<?>, ? extends java.lang.Class<?>> memoizedCommonSuperClass;
  public net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent();
  public void modify(net.minecraft.world.level.block.entity.BlockEntityType<?>, net.minecraft.world.level.block.Block...);
  public void modify(net.minecraft.resources.ResourceKey<net.minecraft.world.level.block.entity.BlockEntityType<?>>, net.minecraft.world.level.block.Block...);
  public void modify(java.util.function.BiPredicate<net.minecraft.resources.ResourceKey<net.minecraft.world.level.block.entity.BlockEntityType<?>>, net.minecraft.world.level.block.entity.BlockEntityType<?>>, net.minecraft.world.level.block.Block...);
  private void addValidBlock(net.minecraft.world.level.block.Block, java.lang.Class<?>, java.util.Set<net.minecraft.world.level.block.Block>);
  private java.lang.Class<?> getCommonSuperClassForExistingValidBlocks(java.util.Set<net.minecraft.world.level.block.Block>);
  private static java.lang.Class<?> findClosestCommonSuper(java.lang.Class<?>, java.lang.Class<?>);
}
### grep net/minecraft/world/level/block/CampfireBlock getTicker|newBlockEntity|useItemOn
  protected net.minecraft.world.InteractionResult useItemOn(net.minecraft.world.item.ItemStack, net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.Level, net.minecraft.core.BlockPos, net.minecraft.world.entity.player.Player, net.minecraft.world.InteractionHand, net.minecraft.world.phys.BlockHitResult);
  public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState);
  public <T extends net.minecraft.world.level.block.entity.BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(net.minecraft.world.level.Level, net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.block.entity.BlockEntityType<T>);
  private static void lambda$getTicker$0(net.minecraft.server.level.ServerLevel, net.minecraft.world.item.crafting.RecipeManager$CachedCheck, net.minecraft.world.level.Level, net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.block.entity.CampfireBlockEntity);
### grep net/minecraft/world/level/block/entity/CampfireBlockEntity public|static
public class net.minecraft.world.level.block.entity.CampfireBlockEntity extends net.minecraft.world.level.block.entity.BlockEntity implements net.minecraft.world.Clearable {
  private static final org.slf4j.Logger LOGGER;
  private static final int BURN_COOL_SPEED;
  private static final int NUM_SLOTS;
  public net.minecraft.world.level.block.entity.CampfireBlockEntity(net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState);
  public static void cookTick(net.minecraft.server.level.ServerLevel, net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.block.entity.CampfireBlockEntity, net.minecraft.world.item.crafting.RecipeManager$CachedCheck<net.minecraft.world.item.crafting.SingleRecipeInput, net.minecraft.world.item.crafting.CampfireCookingRecipe>);
  public static void cooldownTick(net.minecraft.world.level.Level, net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.block.entity.CampfireBlockEntity);
  public static void particleTick(net.minecraft.world.level.Level, net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.block.entity.CampfireBlockEntity);
  public net.minecraft.core.NonNullList<net.minecraft.world.item.ItemStack> getItems();
  public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket();
  public net.minecraft.nbt.CompoundTag getUpdateTag(net.minecraft.core.HolderLookup$Provider);
  public boolean placeFood(net.minecraft.server.level.ServerLevel, net.minecraft.world.entity.LivingEntity, net.minecraft.world.item.ItemStack);
  public void clearContent();
  public void preRemoveSideEffects(net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState);
  public void removeComponentsFromTag(net.minecraft.world.level.storage.ValueOutput);
  public net.minecraft.network.protocol.Packet getUpdatePacket();
  private static net.minecraft.world.item.ItemStack lambda$cookTick$0(net.minecraft.world.item.crafting.SingleRecipeInput, net.minecraft.world.item.crafting.RecipeHolder);
  static {};
### method net/minecraft/world/level/Level precipitationAt
  public net.minecraft.world.level.biome.Biome$Precipitation precipitationAt(net.minecraft.core.BlockPos);
         1: invokevirtual #1386               // Method isRaining:()Z
        10: areturn
        13: invokevirtual #1392               // Method canSeeSky:(Lnet/minecraft/core/BlockPos;)Z
        22: areturn
        28: invokevirtual #1056               // Method getHeightmapPos:(Lnet/minecraft/world/level/levelgen/Heightmap$Types;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/core/BlockPos;
        31: invokevirtual #303                // Method net/minecraft/core/BlockPos.getY:()I
        35: invokevirtual #303                // Method net/minecraft/core/BlockPos.getY:()I
        44: areturn
        47: invokevirtual #1396               // Method getBiome:(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/core/Holder;
        50: invokeinterface #1399,  1         // InterfaceMethod net/minecraft/core/Holder.value:()Ljava/lang/Object;
        62: invokevirtual #586                // Method getSeaLevel:()I
        65: invokevirtual #1403               // Method net/minecraft/world/level/biome/Biome.getPrecipitationAt:(Lnet/minecraft/core/BlockPos;I)Lnet/minecraft/world/level/biome/Biome$Precipitation;
        68: areturn
### method net/minecraft/world/level/Level isRainingAt
  public boolean isRainingAt(net.minecraft.core.BlockPos);
         2: invokevirtual #1380               // Method precipitationAt:(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/biome/Biome$Precipitation;
### method net/minecraft/server/level/ServerLevel findLightningRod
  private java.util.Optional<net.minecraft.core.BlockPos> findLightningRod(net.minecraft.core.BlockPos);
         1: invokevirtual #1441               // Method getPoiManager:()Lnet/minecraft/world/entity/ai/village/poi/PoiManager;
         4: invokedynamic #1448,  0           // InvokeDynamic #9:test:()Ljava/util/function/Predicate;
        10: invokedynamic #1456,  0           // InvokeDynamic #10:test:(Lnet/minecraft/server/level/ServerLevel;)Ljava/util/function/Predicate;
        22: invokevirtual #1464               // Method net/minecraft/world/entity/ai/village/poi/PoiManager.findClosest:(Ljava/util/function/Predicate;Ljava/util/function/Predicate;Lnet/minecraft/core/BlockPos;ILnet/minecraft/world/entity/ai/village/poi/PoiManager$Occupancy;)Ljava/util/Optional;
        27: invokedynamic #1470,  0           // InvokeDynamic #11:apply:()Ljava/util/function/Function;
        32: invokevirtual #282                // Method java/util/Optional.map:(Ljava/util/function/Function;)Ljava/util/Optional;
        35: areturn
### method net/minecraft/server/level/ServerLevel findLightningTargetAround
  protected net.minecraft.core.BlockPos findLightningTargetAround(net.minecraft.core.BlockPos);
         5: invokevirtual #1338               // Method getHeightmapPos:(Lnet/minecraft/world/level/levelgen/Heightmap$Types;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/core/BlockPos;
        11: invokevirtual #1475               // Method findLightningRod:(Lnet/minecraft/core/BlockPos;)Ljava/util/Optional;
        16: invokevirtual #838                // Method java/util/Optional.isPresent:()Z
        23: invokevirtual #853                // Method java/util/Optional.get:()Ljava/lang/Object;
        29: areturn
        33: invokevirtual #1478               // Method getMaxY:()I
        38: invokevirtual #1482               // Method net/minecraft/core/BlockPos.atY:(I)Lnet/minecraft/core/BlockPos;
        41: invokestatic  #1488               // Method net/minecraft/world/phys/AABB.encapsulatingFullBlocks:(Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/phys/AABB;
        47: invokevirtual #1494               // Method net/minecraft/world/phys/AABB.inflate:(D)Lnet/minecraft/world/phys/AABB;
        59: invokedynamic #1501,  0           // InvokeDynamic #12:test:(Lnet/minecraft/server/level/ServerLevel;)Ljava/util/function/Predicate;
        64: invokevirtual #1505               // Method getEntitiesOfClass:(Ljava/lang/Class;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;
        71: invokeinterface #1508,  1         // InterfaceMethod java/util/List.isEmpty:()Z
        87: invokeinterface #1511,  1         // InterfaceMethod java/util/List.size:()I
        92: invokeinterface #1143,  2         // InterfaceMethod net/minecraft/util/RandomSource.nextInt:(I)I
        97: invokeinterface #1514,  2         // InterfaceMethod java/util/List.get:(I)Ljava/lang/Object;
       105: invokevirtual #1517               // Method net/minecraft/world/entity/LivingEntity.blockPosition:()Lnet/minecraft/core/BlockPos;
       108: areturn
       110: invokevirtual #1179               // Method net/minecraft/core/BlockPos.getY:()I
       114: invokevirtual #1520               // Method getMinY:()I
       124: invokevirtual #1523               // Method net/minecraft/core/BlockPos.above:(I)Lnet/minecraft/core/BlockPos;
       129: areturn
### code net/minecraft/world/level/block/MangrovePropaguleBlock
Compiled from "MangrovePropaguleBlock.java"
public class net.minecraft.world.level.block.MangrovePropaguleBlock extends net.minecraft.world.level.block.SaplingBlock implements net.minecraft.world.level.block.SimpleWaterloggedBlock {
  public static final net.minecraft.world.level.block.state.properties.IntegerProperty AGE;

  public static final int MAX_AGE;

  private static final int[] SHAPE_MIN_Y;

  private static final net.minecraft.world.phys.shapes.VoxelShape[] SHAPE_PER_AGE;

  private static final net.minecraft.world.level.block.state.properties.BooleanProperty WATERLOGGED;

  public static final net.minecraft.world.level.block.state.properties.BooleanProperty HANGING;

  public net.minecraft.world.level.block.MangrovePropaguleBlock(net.minecraft.world.level.block.grower.TreeGrower, net.minecraft.world.level.block.state.BlockBehaviour$Properties);
    Code:
         0: aload_0
         1: aload_1
         2: aload_2
         3: invokespecial #3                  // Method net/minecraft/world/level/block/SaplingBlock."<init>":(Lnet/minecraft/world/level/block/grower/TreeGrower;Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)V
         6: aload_0
         7: aload_0
         8: getfield      #9                  // Field stateDefinition:Lnet/minecraft/world/level/block/state/StateDefinition;
        11: invokevirtual #15                 // Method net/minecraft/world/level/block/state/StateDefinition.any:()Lnet/minecraft/world/level/block/state/StateHolder;
        14: checkcast     #21                 // class net/minecraft/world/level/block/state/BlockState
        17: getstatic     #23                 // Field STAGE:Lnet/minecraft/world/level/block/state/properties/IntegerProperty;
        20: iconst_0
        21: invokestatic  #27                 // Method java/lang/Integer.valueOf:(I)Ljava/lang/Integer;
        24: invokevirtual #33                 // Method net/minecraft/world/level/block/state/BlockState.setValue:(Lnet/minecraft/world/level/block/state/properties/Property;Ljava/lang/Comparable;)Ljava/lang/Object;
        27: checkcast     #21                 // class net/minecraft/world/level/block/state/BlockState
        30: getstatic     #37                 // Field AGE:Lnet/minecraft/world/level/block/state/properties/IntegerProperty;
        33: iconst_0
        34: invokestatic  #27                 // Method java/lang/Integer.valueOf:(I)Ljava/lang/Integer;
        37: invokevirtual #33                 // Method net/minecraft/world/level/block/state/BlockState.setValue:(Lnet/minecraft/world/level/block/state/properties/Property;Ljava/lang/Comparable;)Ljava/lang/Object;
        40: checkcast     #21                 // class net/minecraft/world/level/block/state/BlockState
        43: getstatic     #40                 // Field WATERLOGGED:Lnet/minecraft/world/level/block/state/properties/BooleanProperty;
        46: iconst_0
        47: invokestatic  #44                 // Method java/lang/Boolean.valueOf:(Z)Ljava/lang/Boolean;
        50: invokevirtual #33                 // Method net/minecraft/world/level/block/state/BlockState.setValue:(Lnet/minecraft/world/level/block/state/properties/Property;Ljava/lang/Comparable;)Ljava/lang/Object;
        53: checkcast     #21                 // class net/minecraft/world/level/block/state/BlockState
        56: getstatic     #49                 // Field HANGING:Lnet/minecraft/world/level/block/state/properties/BooleanProperty;
        59: iconst_0
        60: invokestatic  #44                 // Method java/lang/Boolean.valueOf:(Z)Ljava/lang/Boolean;
        63: invokevirtual #33                 // Method net/minecraft/world/level/block/state/BlockState.setValue:(Lnet/minecraft/world/level/block/state/properties/Property;Ljava/lang/Comparable;)Ljava/lang/Object;
        66: checkcast     #21                 // class net/minecraft/world/level/block/state/BlockState
        69: invokevirtual #52                 // Method registerDefaultState:(Lnet/minecraft/world/level/block/state/BlockState;)V
        72: return

  protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition$Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState>);
    Code:
         0: aload_1
         1: iconst_1
         2: anewarray     #56                 // class net/minecraft/world/level/block/state/properties/Property
         5: dup
         6: iconst_0
         7: getstatic     #23                 // Field STAGE:Lnet/minecraft/world/level/block/state/properties/IntegerProperty;
        10: aastore
        11: invokevirtual #58                 // Method net/minecraft/world/level/block/state/StateDefinition$Builder.add:([Lnet/minecraft/world/level/block/state/properties/Property;)Lnet/minecraft/world/level/block/state/StateDefinition$Builder;
        14: iconst_1
        15: anewarray     #56                 // class net/minecraft/world/level/block/state/properties/Property
        18: dup
        19: iconst_0
        20: getstatic     #37                 // Field AGE:Lnet/minecraft/world/level/block/state/properties/IntegerProperty;
        23: aastore
        24: invokevirtual #58                 // Method net/minecraft/world/level/block/state/StateDefinition$Builder.add:([Lnet/minecraft/world/level/block/state/properties/Property;)Lnet/minecraft/world/level/block/state/StateDefinition$Builder;
        27: iconst_1
        28: anewarray     #56                 // class net/minecraft/world/level/block/state/properties/Property
        31: dup
        32: iconst_0
        33: getstatic     #40                 // Field WATERLOGGED:Lnet/minecraft/world/level/block/state/properties/BooleanProperty;
        36: aastore
        37: invokevirtual #58                 // Method net/minecraft/world/level/block/state/StateDefinition$Builder.add:([Lnet/minecraft/world/level/block/state/properties/Property;)Lnet/minecraft/world/level/block/state/StateDefinition$Builder;
        40: iconst_1
        41: anewarray     #56                 // class net/minecraft/world/level/block/state/properties/Property
        44: dup
        45: iconst_0
        46: getstatic     #49                 // Field HANGING:Lnet/minecraft/world/level/block/state/properties/BooleanProperty;
        49: aastore
        50: invokevirtual #58                 // Method net/minecraft/world/level/block/state/StateDefinition$Builder.add:([Lnet/minecraft/world/level/block/state/properties/Property;)Lnet/minecraft/world/level/block/state/StateDefinition$Builder;
        53: pop
        54: return

  protected boolean mayPlaceOn(net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.BlockGetter, net.minecraft.core.BlockPos);
    Code:
         0: aload_1
         1: getstatic     #64                 // Field net/minecraft/tags/BlockTags.SUPPORTS_MANGROVE_PROPAGULE:Lnet/minecraft/tags/TagKey;
         4: invokevirtual #70                 // Method net/minecraft/world/level/block/state/BlockState.is:(Lnet/minecraft/tags/TagKey;)Z
         7: ireturn

  public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext);
    Code:
         0: aload_1
         1: invokevirtual #74                 // Method net/minecraft/world/item/context/BlockPlaceContext.getLevel:()Lnet/minecraft/world/level/Level;
         4: aload_1
         5: invokevirtual #80                 // Method net/minecraft/world/item/context/BlockPlaceContext.getClickedPos:()Lnet/minecraft/core/BlockPos;
         8: invokevirtual #84                 // Method net/minecraft/world/level/Level.getFluidState:(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/material/FluidState;
        11: astore_2
        12: aload_2
        13: getstatic     #90                 // Field net/minecraft/world/level/material/Fluids.WATER:Lnet/minecraft/world/level/material/FlowingFluid;
        16: invokevirtual #96                 // Method net/minecraft/world/level/material/FluidState.is:(Ljava/lang/Object;)Z
        19: istore_3
        20: aload_0
        21: aload_1
        22: invokespecial #101                // Method net/minecraft/world/level/block/SaplingBlock.getStateForPlacement:(Lnet/minecraft/world/item/context/BlockPlaceContext;)Lnet/minecraft/world/level/block/state/BlockState;
        25: getstatic     #40                 // Field WATERLOGGED:Lnet/minecraft/world/level/block/state/properties/BooleanProperty;
        28: iload_3
        29: invokestatic  #44                 // Method java/lang/Boolean.valueOf:(Z)Ljava/lang/Boolean;
        32: invokevirtual #33                 // Method net/minecraft/world/level/block/state/BlockState.setValue:(Lnet/minecraft/world/level/block/state/properties/Property;Ljava/lang/Comparable;)Ljava/lang/Object;
        35: checkcast     #21                 // class net/minecraft/world/level/block/state/BlockState
        38: getstatic     #37                 // Field AGE:Lnet/minecraft/world/level/block/state/properties/IntegerProperty;
        41: iconst_4
        42: invokestatic  #27                 // Method java/lang/Integer.valueOf:(I)Ljava/lang/Integer;
        45: invokevirtual #33                 // Method net/minecraft/world/level/block/state/BlockState.setValue:(Lnet/minecraft/world/level/block/state/properties/Property;Ljava/lang/Comparable;)Ljava/lang/Object;
        48: checkcast     #21                 // class net/minecraft/world/level/block/state/BlockState
        51: areturn

  protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.BlockGetter, net.minecraft.core.BlockPos, net.minecraft.world.phys.shapes.CollisionContext);
    Code:
         0: aload_1
         1: getstatic     #49                 // Field HANGING:Lnet/minecraft/world/level/block/state/properties/BooleanProperty;
         4: invokevirtual #105                // Method net/minecraft/world/level/block/state/BlockState.getValue:(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Comparable;
         7: checkcast     #45                 // class java/lang/Boolean
        10: invokevirtual #109                // Method java/lang/Boolean.booleanValue:()Z
        13: ifeq          32
        16: aload_1
        17: getstatic     #37                 // Field AGE:Lnet/minecraft/world/level/block/state/properties/IntegerProperty;
        20: invokevirtual #105                // Method net/minecraft/world/level/block/state/BlockState.getValue:(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Comparable;
        23: checkcast     #28                 // class java/lang/Integer
        26: invokevirtual #113                // Method java/lang/Integer.intValue:()I
        29: goto          33
        32: iconst_4
        33: istore        5
        35: getstatic     #117                // Field SHAPE_PER_AGE:[Lnet/minecraft/world/phys/shapes/VoxelShape;
        38: iload         5
        40: aaload
        41: aload_1
        42: aload_3
        43: invokevirtual #121                // Method net/minecraft/world/level/block/state/BlockState.getOffset:(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/phys/Vec3;
        46: invokevirtual #125                // Method net/minecraft/world/phys/shapes/VoxelShape.move:(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/shapes/VoxelShape;
        49: areturn

  protected boolean canSurvive(net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.LevelReader, net.minecraft.core.BlockPos);
    Code:
         0: aload_1
         1: invokestatic  #131                // Method isHanging:(Lnet/minecraft/world/level/block/state/BlockState;)Z
         4: ifeq          58
         7: aload_2
         8: aload_3
         9: invokevirtual #135                // Method net/minecraft/core/BlockPos.above:()Lnet/minecraft/core/BlockPos;
        12: invokeinterface #140,  2          // InterfaceMethod net/minecraft/world/level/LevelReader.getBlockState:(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;
        17: astore        4
        19: aload         4
        21: aload_2
        22: aload_3
        23: invokevirtual #135                // Method net/minecraft/core/BlockPos.above:()Lnet/minecraft/core/BlockPos;
        26: getstatic     #355                // Field net/minecraft/core/Direction.DOWN:Lnet/minecraft/core/Direction;
        29: aload_1
        30: invokevirtual #359                // Method net/minecraft/world/level/block/state/BlockState.canSustainPlant:(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/util/TriState;
        33: astore        5
        35: aload         5
        37: invokevirtual #364                // Method net/minecraft/util/TriState.isDefault:()Z
        40: ifne          49
        43: aload         5
        45: invokevirtual #367                // Method net/minecraft/util/TriState.isTrue:()Z
        48: ireturn
        49: aload         4
        51: getstatic     #146                // Field net/minecraft/tags/BlockTags.SUPPORTS_HANGING_MANGROVE_PROPAGULE:Lnet/minecraft/tags/TagKey;
        54: invokevirtual #70                 // Method net/minecraft/world/level/block/state/BlockState.is:(Lnet/minecraft/tags/TagKey;)Z
        57: ireturn
        58: aload_0
        59: aload_1
        60: aload_2
        61: aload_3
        62: invokespecial #149                // Method net/minecraft/world/level/block/SaplingBlock.canSurvive:(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)Z
        65: ireturn

  protected net.minecraft.world.level.block.state.BlockState updateShape(net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.LevelReader, net.minecraft.world.level.ScheduledTickAccess, net.minecraft.core.BlockPos, net.minecraft.core.Direction, net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState, net.minecraft.util.RandomSource);
    Code:
         0: aload_1
         1: getstatic     #40                 // Field WATERLOGGED:Lnet/minecraft/world/level/block/state/properties/BooleanProperty;
         4: invokevirtual #105                // Method net/minecraft/world/level/block/state/BlockState.getValue:(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Comparable;
         7: checkcast     #45                 // class java/lang/Boolean
        10: invokevirtual #109                // Method java/lang/Boolean.booleanValue:()Z
        13: ifeq          34
        16: aload_3
        17: aload         4
        19: getstatic     #90                 // Field net/minecraft/world/level/material/Fluids.WATER:Lnet/minecraft/world/level/material/FlowingFluid;
        22: getstatic     #90                 // Field net/minecraft/world/level/material/Fluids.WATER:Lnet/minecraft/world/level/material/FlowingFluid;
        25: aload_2
        26: invokevirtual #153                // Method net/minecraft/world/level/material/FlowingFluid.getTickDelay:(Lnet/minecraft/world/level/LevelReader;)I
        29: invokeinterface #159,  4          // InterfaceMethod net/minecraft/world/level/ScheduledTickAccess.scheduleTick:(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/material/Fluid;I)V
        34: aload         5
        36: getstatic     #165                // Field net/minecraft/core/Direction.UP:Lnet/minecraft/core/Direction;
        39: if_acmpne     61
        42: aload_1
        43: aload_2
        44: aload         4
        46: invokevirtual #171                // Method net/minecraft/world/level/block/state/BlockState.canSurvive:(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)Z
        49: ifne          61
        52: getstatic     #174                // Field net/minecraft/world/level/block/Blocks.AIR:Lnet/minecraft/world/level/block/Block;
        55: invokevirtual #180                // Method net/minecraft/world/level/block/Block.defaultBlockState:()Lnet/minecraft/world/level/block/state/BlockState;
        58: goto          78
        61: aload_0
        62: aload_1
        63: aload_2
        64: aload_3
        65: aload         4
        67: aload         5
        69: aload         6
        71: aload         7
        73: aload         8
        75: invokespecial #186                // Method net/minecraft/world/level/block/SaplingBlock.updateShape:(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/world/level/ScheduledTickAccess;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/util/RandomSource;)Lnet/minecraft/world/level/block/state/BlockState;
        78: areturn

  protected net.minecraft.world.level.material.FluidState getFluidState(net.minecraft.world.level.block.state.BlockState);
    Code:
         0: aload_1
         1: getstatic     #40                 // Field WATERLOGGED:Lnet/minecraft/world/level/block/state/properties/BooleanProperty;
         4: invokevirtual #105                // Method net/minecraft/world/level/block/state/BlockState.getValue:(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Comparable;
         7: checkcast     #45                 // class java/lang/Boolean
        10: invokevirtual #109                // Method java/lang/Boolean.booleanValue:()Z
        13: ifeq          26
        16: getstatic     #90                 // Field net/minecraft/world/level/material/Fluids.WATER:Lnet/minecraft/world/level/material/FlowingFluid;
        19: iconst_0
        20: invokevirtual #190                // Method net/minecraft/world/level/material/FlowingFluid.getSource:(Z)Lnet/minecraft/world/level/material/FluidState;
        23: goto          31
        26: aload_0
        27: aload_1
        28: invokespecial #194                // Method net/minecraft/world/level/block/SaplingBlock.getFluidState:(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/level/material/FluidState;
        31: areturn

  protected void randomTick(net.minecraft.world.level.block.state.BlockState, net.minecraft.server.level.ServerLevel, net.minecraft.core.BlockPos, net.minecraft.util.RandomSource);
    Code:
         0: aload_1
         1: invokestatic  #131                // Method isHanging:(Lnet/minecraft/world/level/block/state/BlockState;)Z
         4: ifne          31
         7: aload         4
         9: bipush        7
        11: invokeinterface #197,  2          // InterfaceMethod net/minecraft/util/RandomSource.nextInt:(I)I
        16: ifne          55
        19: aload_0
        20: aload_2
        21: aload_3
        22: aload_1
        23: aload         4
        25: invokevirtual #203                // Method advanceTree:(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/util/RandomSource;)V
        28: goto          55
        31: aload_1
        32: invokestatic  #207                // Method isFullyGrown:(Lnet/minecraft/world/level/block/state/BlockState;)Z
        35: ifne          55
        38: aload_2
        39: aload_3
        40: aload_1
        41: getstatic     #37                 // Field AGE:Lnet/minecraft/world/level/block/state/properties/IntegerProperty;
        44: invokevirtual #210                // Method net/minecraft/world/level/block/state/BlockState.cycle:(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Object;
        47: checkcast     #21                 // class net/minecraft/world/level/block/state/BlockState
        50: iconst_2
        51: invokevirtual #214                // Method net/minecraft/server/level/ServerLevel.setBlock:(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z
        54: pop
        55: return

  public boolean isValidBonemealTarget(net.minecraft.world.level.LevelReader, net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.block.BonemealSource);
    Code:
         0: aload_3
         1: invokestatic  #131                // Method isHanging:(Lnet/minecraft/world/level/block/state/BlockState;)Z
         4: ifeq          14
         7: aload_3
         8: invokestatic  #207                // Method isFullyGrown:(Lnet/minecraft/world/level/block/state/BlockState;)Z
        11: ifne          18
        14: iconst_1
        15: goto          19
        18: iconst_0
        19: ireturn

  public boolean isBonemealSuccess(net.minecraft.world.level.Level, net.minecraft.util.RandomSource, net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.block.BonemealSource);
    Code:
         0: aload         4
         2: invokestatic  #131                // Method isHanging:(Lnet/minecraft/world/level/block/state/BlockState;)Z
         5: ifeq          24
         8: aload         4
        10: invokestatic  #207                // Method isFullyGrown:(Lnet/minecraft/world/level/block/state/BlockState;)Z
        13: ifne          20
        16: iconst_1
        17: goto          35
        20: iconst_0
        21: goto          35
        24: aload_0
        25: aload_1
        26: aload_2
        27: aload_3
        28: aload         4
        30: aload         5
        32: invokespecial #220                // Method net/minecraft/world/level/block/SaplingBlock.isBonemealSuccess:(Lnet/minecraft/world/level/Level;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/BonemealSource;)Z
        35: ireturn

  public void performBonemeal(net.minecraft.server.level.ServerLevel, net.minecraft.util.RandomSource, net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.block.BonemealSource);
    Code:
         0: aload         4
         2: invokestatic  #131                // Method isHanging:(Lnet/minecraft/world/level/block/state/BlockState;)Z
         5: ifeq          37
         8: aload         4
        10: invokestatic  #207                // Method isFullyGrown:(Lnet/minecraft/world/level/block/state/BlockState;)Z
        13: ifne          37
        16: aload_1
        17: aload_3
        18: aload         4
        20: getstatic     #37                 // Field AGE:Lnet/minecraft/world/level/block/state/properties/IntegerProperty;
        23: invokevirtual #210                // Method net/minecraft/world/level/block/state/BlockState.cycle:(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Object;
        26: checkcast     #21                 // class net/minecraft/world/level/block/state/BlockState
        29: iconst_2
        30: invokevirtual #214                // Method net/minecraft/server/level/ServerLevel.setBlock:(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z
        33: pop
        34: goto          48
        37: aload_0
        38: aload_1
        39: aload_2
        40: aload_3
        41: aload         4
        43: aload         5
        45: invokespecial #224                // Method net/minecraft/world/level/block/SaplingBlock.performBonemeal:(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/BonemealSource;)V
        48: return

  private static boolean isHanging(net.minecraft.world.level.block.state.BlockState);
    Code:
         0: aload_0
         1: getstatic     #49                 // Field HANGING:Lnet/minecraft/world/level/block/state/properties/BooleanProperty;
         4: invokevirtual #105                // Method net/minecraft/world/level/block/state/BlockState.getValue:(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Comparable;
         7: checkcast     #45                 // class java/lang/Boolean
        10: invokevirtual #109                // Method java/lang/Boolean.booleanValue:()Z
        13: ireturn

  private static boolean isFullyGrown(net.minecraft.world.level.block.state.BlockState);
    Code:
         0: aload_0
         1: getstatic     #37                 // Field AGE:Lnet/minecraft/world/level/block/state/properties/IntegerProperty;
         4: invokevirtual #105                // Method net/minecraft/world/level/block/state/BlockState.getValue:(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Comparable;
         7: checkcast     #28                 // class java/lang/Integer
        10: invokevirtual #113                // Method java/lang/Integer.intValue:()I
        13: iconst_4
        14: if_icmpne     21
        17: iconst_1
        18: goto          22
        21: iconst_0
        22: ireturn

  public static net.minecraft.world.level.block.state.BlockState createNewHangingPropagule();
    Code:
         0: iconst_0
         1: invokestatic  #228                // Method createNewHangingPropagule:(I)Lnet/minecraft/world/level/block/state/BlockState;
         4: areturn

  public static net.minecraft.world.level.block.state.BlockState createNewHangingPropagule(int);
    Code:
         0: getstatic     #232                // Field net/minecraft/world/level/block/Blocks.MANGROVE_PROPAGULE:Lnet/minecraft/world/level/block/Block;
         3: invokevirtual #180                // Method net/minecraft/world/level/block/Block.defaultBlockState:()Lnet/minecraft/world/level/block/state/BlockState;
         6: getstatic     #49                 // Field HANGING:Lnet/minecraft/world/level/block/state/properties/BooleanProperty;
         9: iconst_1
        10: invokestatic  #44                 // Method java/lang/Boolean.valueOf:(Z)Ljava/lang/Boolean;
        13: invokevirtual #33                 // Method net/minecraft/world/level/block/state/BlockState.setValue:(Lnet/minecraft/world/level/block/state/properties/Property;Ljava/lang/Comparable;)Ljava/lang/Object;
        16: checkcast     #21                 // class net/minecraft/world/level/block/state/BlockState
        19: getstatic     #37                 // Field AGE:Lnet/minecraft/world/level/block/state/properties/IntegerProperty;
        22: iload_0
        23: invokestatic  #27                 // Method java/lang/Integer.valueOf:(I)Ljava/lang/Integer;
        26: invokevirtual #33                 // Method net/minecraft/world/level/block/state/BlockState.setValue:(Lnet/minecraft/world/level/block/state/properties/Property;Ljava/lang/Comparable;)Ljava/lang/Object;
        29: checkcast     #21                 // class net/minecraft/world/level/block/state/BlockState
        32: areturn

    Code:
         0: ldc2_w        #235                // double 2.0d
         3: getstatic     #237                // Field SHAPE_MIN_Y:[I
         6: iload_0
         7: iaload
         8: i2d
         9: ldc2_w        #241                // double 16.0d
        12: invokestatic  #243                // Method net/minecraft/world/level/block/Block.column:(DDD)Lnet/minecraft/world/phys/shapes/VoxelShape;
        15: areturn

  static {};
    Code:
         0: getstatic     #247                // Field net/minecraft/world/level/block/state/properties/BlockStateProperties.AGE_4:Lnet/minecraft/world/level/block/state/properties/IntegerProperty;
         3: putstatic     #37                 // Field AGE:Lnet/minecraft/world/level/block/state/properties/IntegerProperty;
         6: iconst_5
         7: newarray       int
         9: dup
        10: iconst_0
        11: bipush        13
        13: iastore
        14: dup
        15: iconst_1
        16: bipush        10
        18: iastore
        19: dup
        20: iconst_2
        21: bipush        7
        23: iastore
        24: dup
        25: iconst_3
        26: iconst_3
        27: iastore
        28: dup
grep: write error: Broken pipe
### method net/minecraft/world/level/block/FungusBlock isValidBonemealTarget
### method net/minecraft/world/level/block/FungusBlock performBonemeal
### grep net/minecraft/world/level/block/FungusBlock private|protected|public
### method net/minecraft/world/level/levelgen/feature/HugeFungusFeature place
  public boolean place(net.minecraft.world.level.WorldGenLevel, net.minecraft.world.level.chunk.ChunkGenerator, net.minecraft.util.RandomSource, net.minecraft.core.BlockPos);
         4: invokevirtual #34                 // Method net/minecraft/world/level/block/state/BlockState.getBlock:()Lnet/minecraft/world/level/block/Block;
         9: aconst_null
        15: invokevirtual #40                 // Method net/minecraft/core/BlockPos.below:()Lnet/minecraft/core/BlockPos;
        18: invokeinterface #46,  2           // InterfaceMethod net/minecraft/world/level/WorldGenLevel.getBlockState:(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;
        29: invokevirtual #52                 // Method net/minecraft/world/level/block/state/BlockState.is:(Ljava/lang/Object;)Z
        50: invokestatic  #56                 // Method net/minecraft/util/Mth.nextInt:(Lnet/minecraft/util/RandomSource;II)I
        58: invokeinterface #62,  2           // InterfaceMethod net/minecraft/util/RandomSource.nextInt:(I)I
        73: invokevirtual #67                 // Method planted:()Z
        80: invokevirtual #70                 // Method net/minecraft/world/level/chunk/ChunkGenerator.getGenDepth:()I
        87: invokevirtual #76                 // Method net/minecraft/core/BlockPos.getY:()I
       103: invokevirtual #67                 // Method planted:()Z
       110: invokeinterface #79,  1           // InterfaceMethod net/minecraft/util/RandomSource.nextFloat:()F
       134: invokevirtual #90                 // Method net/minecraft/world/level/block/Block.defaultBlockState:()Lnet/minecraft/world/level/block/state/BlockState;
       140: invokeinterface #96,  4           // InterfaceMethod net/minecraft/world/level/WorldGenLevel.setBlock:(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z
       155: invokevirtual #100                // Method placeStem:(Lnet/minecraft/world/level/WorldGenLevel;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;IZ)V
       167: invokevirtual #104                // Method placeHat:(Lnet/minecraft/world/level/WorldGenLevel;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;IZ)V
### grep net/minecraft/world/level/levelgen/feature/HugeFungusConfiguration validBaseState|planted|public
### method net/minecraft/world/level/levelgen/feature/rootplacers/MangroveRootPlacer placeRoots
  public boolean placeRoots(net.minecraft.world.level.WorldGenLevel, java.util.function.BiConsumer<net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState>, net.minecraft.util.RandomSource, net.minecraft.core.BlockPos, net.minecraft.core.BlockPos, net.minecraft.world.level.levelgen.feature.TreeFeature);
         0: invokestatic  #13                 // Method com/google/common/collect/Lists.newArrayList:()Ljava/util/ArrayList;
         7: invokevirtual #19                 // Method net/minecraft/core/BlockPos.mutable:()Lnet/minecraft/core/BlockPos$MutableBlockPos;
        14: invokevirtual #25                 // Method net/minecraft/core/BlockPos$MutableBlockPos.getY:()I
        19: invokevirtual #31                 // Method net/minecraft/core/BlockPos.getY:()I
        29: invokevirtual #32                 // Method canPlaceRoot:(Lnet/minecraft/world/level/LevelSimulatedReader;Lnet/minecraft/core/BlockPos;)Z
        42: invokevirtual #42                 // Method net/minecraft/core/BlockPos$MutableBlockPos.move:(Lnet/minecraft/core/Direction;)Lnet/minecraft/core/BlockPos$MutableBlockPos;
        53: invokevirtual #46                 // Method net/minecraft/core/BlockPos.below:()Lnet/minecraft/core/BlockPos;
        56: invokeinterface #50,  2           // InterfaceMethod java/util/List.add:(Ljava/lang/Object;)Z
        65: invokevirtual #62                 // Method net/minecraft/core/Direction$Plane.iterator:()Ljava/util/Iterator;
        72: invokeinterface #66,  1           // InterfaceMethod java/util/Iterator.hasNext:()Z
        82: invokeinterface #72,  1           // InterfaceMethod java/util/Iterator.next:()Ljava/lang/Object;
        96: invokevirtual #76                 // Method net/minecraft/core/BlockPos.relative:(Lnet/minecraft/core/Direction;)Lnet/minecraft/core/BlockPos;
       101: invokestatic  #13                 // Method com/google/common/collect/Lists.newArrayList:()Ljava/util/ArrayList;
       118: invokevirtual #80                 // Method simulateRoots:(Lnet/minecraft/world/level/LevelSimulatedReader;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;Lnet/minecraft/core/BlockPos;Ljava/util/List;I)Z
       130: invokeinterface #84,  2           // InterfaceMethod java/util/List.addAll:(Ljava/util/Collection;)Z
       142: invokevirtual #76                 // Method net/minecraft/core/BlockPos.relative:(Lnet/minecraft/core/Direction;)Lnet/minecraft/core/BlockPos;
       145: invokeinterface #50,  2           // InterfaceMethod java/util/List.add:(Ljava/lang/Object;)Z
       156: invokeinterface #88,  1           // InterfaceMethod java/util/List.iterator:()Ljava/util/Iterator;
       165: invokeinterface #66,  1           // InterfaceMethod java/util/Iterator.hasNext:()Z
       175: invokeinterface #72,  1           // InterfaceMethod java/util/Iterator.next:()Ljava/lang/Object;
       193: invokevirtual #89                 // Method placeRoot:(Lnet/minecraft/world/level/WorldGenLevel;Ljava/util/function/BiConsumer;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/levelgen/feature/TreeFeature;)V
### method net/minecraft/world/level/levelgen/feature/rootplacers/RootPlacer placeRoot
  protected void placeRoot(net.minecraft.world.level.WorldGenLevel, java.util.function.BiConsumer<net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState>, net.minecraft.util.RandomSource, net.minecraft.core.BlockPos, net.minecraft.world.level.levelgen.feature.TreeFeature);
         4: invokevirtual #72                 // Method canPlaceRoot:(Lnet/minecraft/world/level/LevelSimulatedReader;Lnet/minecraft/core/BlockPos;)Z
        21: invokeinterface #75,  1           // InterfaceMethod net/minecraft/core/Holder.value:()Ljava/lang/Object;
        33: invokeinterface #81,  4           // InterfaceMethod net/minecraft/world/level/levelgen/feature/stateproviders/BlockStateProvider.getState:(Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;
        38: invokevirtual #85                 // Method getPotentiallyWaterloggedState:(Lnet/minecraft/world/level/LevelSimulatedReader;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/level/block/state/BlockState;
        41: invokeinterface #89,  3           // InterfaceMethod java/util/function/BiConsumer.accept:(Ljava/lang/Object;Ljava/lang/Object;)V
        50: invokevirtual #95                 // Method java/util/Optional.isPresent:()Z
        60: invokevirtual #101                // Method java/util/Optional.get:()Ljava/lang/Object;
        70: invokevirtual #104                // Method net/minecraft/core/BlockPos.above:()Lnet/minecraft/core/BlockPos;
        76: invokeinterface #110,  1          // InterfaceMethod net/minecraft/util/RandomSource.nextFloat:()F
        83: invokevirtual #116                // Method net/minecraft/world/level/levelgen/feature/rootplacers/AboveRootPlacement.aboveRootPlacementChance:()F
        93: invokedynamic #119,  0            // InvokeDynamic #3:test:()Ljava/util/function/Predicate;
        98: invokeinterface #123,  3          // InterfaceMethod net/minecraft/world/level/WorldGenLevel.isStateAtPosition:(Lnet/minecraft/core/BlockPos;Ljava/util/function/Predicate;)Z
       115: invokevirtual #129                // Method net/minecraft/world/level/levelgen/feature/rootplacers/AboveRootPlacement.aboveRootProvider:()Lnet/minecraft/core/Holder;
       118: invokeinterface #75,  1           // InterfaceMethod net/minecraft/core/Holder.value:()Ljava/lang/Object;
       130: invokeinterface #81,  4           // InterfaceMethod net/minecraft/world/level/levelgen/feature/stateproviders/BlockStateProvider.getState:(Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;
       135: invokevirtual #85                 // Method getPotentiallyWaterloggedState:(Lnet/minecraft/world/level/LevelSimulatedReader;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/level/block/state/BlockState;
       138: invokeinterface #89,  3           // InterfaceMethod java/util/function/BiConsumer.accept:(Ljava/lang/Object;Ljava/lang/Object;)V
### method net/minecraft/world/level/levelgen/feature/TreeFeature doPlace
  private boolean doPlace(net.minecraft.world.level.WorldGenLevel, net.minecraft.util.RandomSource, net.minecraft.core.BlockPos, java.util.function.BiConsumer<net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState>, java.util.function.BiConsumer<net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState>, net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer$FoliageSetter);
         5: invokevirtual #67                 // Method net/minecraft/world/level/levelgen/feature/trunkplacers/TrunkPlacer.getTreeHeight:(Lnet/minecraft/util/RandomSource;)I
        18: invokevirtual #73                 // Method net/minecraft/world/level/levelgen/feature/foliageplacers/FoliagePlacer.foliageHeight:(Lnet/minecraft/util/RandomSource;ILnet/minecraft/world/level/levelgen/feature/TreeFeature;)I
        37: invokevirtual #79                 // Method net/minecraft/world/level/levelgen/feature/foliageplacers/FoliagePlacer.foliageRadius:(Lnet/minecraft/util/RandomSource;I)I
        48: invokedynamic #83,  0             // InvokeDynamic #3:apply:(Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)Ljava/util/function/Function;
        53: invokevirtual #87                 // Method java/util/Optional.map:(Ljava/util/function/Function;)Ljava/util/Optional;
        57: invokevirtual #93                 // Method java/util/Optional.orElse:(Ljava/lang/Object;)Ljava/lang/Object;
        66: invokevirtual #99                 // Method net/minecraft/core/BlockPos.getY:()I
        71: invokevirtual #99                 // Method net/minecraft/core/BlockPos.getY:()I
        74: invokestatic  #103                // Method java/lang/Math.min:(II)I
        80: invokevirtual #99                 // Method net/minecraft/core/BlockPos.getY:()I
        85: invokevirtual #99                 // Method net/minecraft/core/BlockPos.getY:()I
        88: invokestatic  #109                // Method java/lang/Math.max:(II)I
       101: invokeinterface #112,  1          // InterfaceMethod net/minecraft/world/level/WorldGenLevel.getMinY:()I
       114: invokeinterface #117,  1          // InterfaceMethod net/minecraft/world/level/WorldGenLevel.getMaxY:()I
       128: invokevirtual #120                // Method net/minecraft/world/level/levelgen/feature/featuresize/FeatureSize.minClippedHeight:()Ljava/util/OptionalInt;
       139: invokevirtual #126                // Method getMaxFreeTreeHeight:(Lnet/minecraft/world/level/WorldGenLevel;ILnet/minecraft/core/BlockPos;)I
       153: invokevirtual #130                // Method java/util/OptionalInt.isEmpty:()Z
       163: invokevirtual #136                // Method java/util/OptionalInt.getAsInt:()I
       173: invokevirtual #139                // Method java/util/Optional.isPresent:()Z
       183: invokevirtual #142                // Method java/util/Optional.get:()Ljava/lang/Object;
       197: invokevirtual #148                // Method net/minecraft/world/level/levelgen/feature/rootplacers/RootPlacer.placeRoots:(Lnet/minecraft/world/level/WorldGenLevel;Ljava/util/function/BiConsumer;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/levelgen/feature/TreeFeature;)Z
       218: invokevirtual #152                // Method net/minecraft/world/level/levelgen/feature/trunkplacers/TrunkPlacer.placeTrunk:(Lnet/minecraft/world/level/WorldGenLevel;Ljava/util/function/BiConsumer;Lnet/minecraft/util/RandomSource;ILnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/levelgen/feature/TreeFeature;)Ljava/util/List;
       236: invokedynamic #156,  0            // InvokeDynamic #4:accept:(Lnet/minecraft/world/level/levelgen/feature/TreeFeature;Lnet/minecraft/world/level/WorldGenLevel;Lnet/minecraft/world/level/levelgen/feature/foliageplacers/FoliagePlacer$FoliageSetter;Lnet/minecraft/util/RandomSource;III)Ljava/util/function/Consumer;
       241: invokeinterface #160,  2          // InterfaceMethod java/util/List.forEach:(Ljava/util/function/Consumer;)V
### method net/minecraft/world/level/levelgen/feature/TreeFeature place
  public boolean place(net.minecraft.world.level.WorldGenLevel, net.minecraft.world.level.chunk.ChunkGenerator, net.minecraft.util.RandomSource, net.minecraft.core.BlockPos);
         0: invokestatic  #188                // Method com/google/common/collect/Sets.newHashSet:()Ljava/util/HashSet;
         5: invokestatic  #188                // Method com/google/common/collect/Sets.newHashSet:()Ljava/util/HashSet;
        10: invokestatic  #188                // Method com/google/common/collect/Sets.newHashSet:()Ljava/util/HashSet;
        15: invokestatic  #188                // Method com/google/common/collect/Sets.newHashSet:()Ljava/util/HashSet;
        23: invokedynamic #194,  0            // InvokeDynamic #5:accept:(Ljava/util/Set;Lnet/minecraft/world/level/WorldGenLevel;)Ljava/util/function/BiConsumer;
        33: invokedynamic #197,  0            // InvokeDynamic #6:accept:(Ljava/util/Set;Lnet/minecraft/world/level/WorldGenLevel;)Ljava/util/function/BiConsumer;
        48: invokespecial #200                // Method net/minecraft/world/level/levelgen/feature/TreeFeature$1."<init>":(Lnet/minecraft/world/level/levelgen/feature/TreeFeature;Ljava/util/Set;Lnet/minecraft/world/level/WorldGenLevel;)V
        56: invokedynamic #203,  0            // InvokeDynamic #7:accept:(Ljava/util/Set;Lnet/minecraft/world/level/WorldGenLevel;)Ljava/util/function/BiConsumer;
        74: invokevirtual #204                // Method doPlace:(Lnet/minecraft/world/level/WorldGenLevel;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;Lnet/minecraft/world/level/levelgen/feature/foliageplacers/FoliagePlacer$FoliageSetter;)Z
        86: invokeinterface #208,  1          // InterfaceMethod java/util/Set.isEmpty:()Z
        96: invokeinterface #208,  1          // InterfaceMethod java/util/Set.isEmpty:()Z
       108: invokeinterface #211,  1          // InterfaceMethod java/util/List.isEmpty:()Z
       130: invokespecial #214                // Method net/minecraft/world/level/levelgen/feature/treedecorators/TreeDecorator$Context."<init>":(Lnet/minecraft/world/level/WorldGenLevel;Ljava/util/function/BiConsumer;Lnet/minecraft/util/RandomSource;Ljava/util/Set;Ljava/util/Set;Ljava/util/Set;)V
       141: invokedynamic #217,  0            // InvokeDynamic #8:accept:(Lnet/minecraft/world/level/levelgen/feature/treedecorators/TreeDecorator$Context;)Ljava/util/function/Consumer;
       146: invokeinterface #160,  2          // InterfaceMethod java/util/List.forEach:(Ljava/util/function/Consumer;)V
       159: invokestatic  #220                // Method com/google/common/collect/Iterables.concat:(Ljava/lang/Iterable;Ljava/lang/Iterable;Ljava/lang/Iterable;Ljava/lang/Iterable;)Ljava/lang/Iterable;
       162: invokestatic  #226                // Method net/minecraft/world/level/levelgen/structure/BoundingBox.encapsulatingPositions:(Ljava/lang/Iterable;)Ljava/util/Optional;
       172: invokedynamic #232,  0            // InvokeDynamic #9:apply:(Lnet/minecraft/world/level/WorldGenLevel;Ljava/util/Set;Ljava/util/Set;Ljava/util/Set;)Ljava/util/function/Function;
       177: invokevirtual #87                 // Method java/util/Optional.map:(Ljava/util/function/Function;)Ljava/util/Optional;
       181: invokestatic  #235                // Method java/lang/Boolean.valueOf:(Z)Ljava/lang/Boolean;
       184: invokevirtual #93                 // Method java/util/Optional.orElse:(Ljava/lang/Object;)Ljava/lang/Object;
       190: invokevirtual #241                // Method java/lang/Boolean.booleanValue:()Z
### find Fungus
net/minecraft/world/level/block/NetherFungusBlock.class
net/minecraft/world/level/levelgen/feature/HugeFungusFeature.class
### code net/minecraft/world/level/levelgen/feature/HugeFungusFeature
Compiled from "HugeFungusFeature.java"
public final class net.minecraft.world.level.levelgen.feature.HugeFungusFeature extends java.lang.Record implements net.minecraft.world.level.levelgen.feature.Feature {
  private final net.minecraft.world.level.block.state.BlockState validBaseState;

  private final net.minecraft.world.level.block.state.BlockState stemState;

  private final net.minecraft.world.level.block.state.BlockState hatState;

  private final net.minecraft.world.level.block.state.BlockState decorState;

  private final net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate replaceableBlocks;

  private final boolean planted;

  private static final float HUGE_PROBABILITY;

  public static final com.mojang.serialization.MapCodec<net.minecraft.world.level.levelgen.feature.HugeFungusFeature> CODEC;

  public net.minecraft.world.level.levelgen.feature.HugeFungusFeature(net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate, boolean);
    Code:
         0: aload_0
         1: invokespecial #1                  // Method java/lang/Record."<init>":()V
         4: aload_0
         5: aload_1
         6: putfield      #7                  // Field validBaseState:Lnet/minecraft/world/level/block/state/BlockState;
         9: aload_0
        10: aload_2
        11: putfield      #13                 // Field stemState:Lnet/minecraft/world/level/block/state/BlockState;
        14: aload_0
        15: aload_3
        16: putfield      #16                 // Field hatState:Lnet/minecraft/world/level/block/state/BlockState;
        19: aload_0
        20: aload         4
        22: putfield      #19                 // Field decorState:Lnet/minecraft/world/level/block/state/BlockState;
        25: aload_0
        26: aload         5
        28: putfield      #22                 // Field replaceableBlocks:Lnet/minecraft/world/level/levelgen/blockpredicates/BlockPredicate;
        31: aload_0
        32: iload         6
        34: putfield      #26                 // Field planted:Z
        37: return

  public com.mojang.serialization.MapCodec<net.minecraft.world.level.levelgen.feature.HugeFungusFeature> codec();
    Code:
         0: getstatic     #30                 // Field CODEC:Lcom/mojang/serialization/MapCodec;
         3: areturn

  public boolean place(net.minecraft.world.level.WorldGenLevel, net.minecraft.world.level.chunk.ChunkGenerator, net.minecraft.util.RandomSource, net.minecraft.core.BlockPos);
    Code:
         0: aload_0
         1: getfield      #7                  // Field validBaseState:Lnet/minecraft/world/level/block/state/BlockState;
         4: invokevirtual #34                 // Method net/minecraft/world/level/block/state/BlockState.getBlock:()Lnet/minecraft/world/level/block/Block;
         7: astore        5
         9: aconst_null
        10: astore        6
        12: aload_1
        13: aload         4
        15: invokevirtual #40                 // Method net/minecraft/core/BlockPos.below:()Lnet/minecraft/core/BlockPos;
        18: invokeinterface #46,  2           // InterfaceMethod net/minecraft/world/level/WorldGenLevel.getBlockState:(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;
        23: astore        7
        25: aload         7
        27: aload         5
        29: invokevirtual #52                 // Method net/minecraft/world/level/block/state/BlockState.is:(Ljava/lang/Object;)Z
        32: ifeq          39
        35: aload         4
        37: astore        6
        39: aload         6
        41: ifnonnull     46
        44: iconst_0
        45: ireturn
        46: aload_3
        47: iconst_4
        48: bipush        13
        50: invokestatic  #56                 // Method net/minecraft/util/Mth.nextInt:(Lnet/minecraft/util/RandomSource;II)I
        53: istore        8
        55: aload_3
        56: bipush        12
        58: invokeinterface #62,  2           // InterfaceMethod net/minecraft/util/RandomSource.nextInt:(I)I
        63: ifne          72
        66: iload         8
        68: iconst_2
        69: imul
        70: istore        8
        72: aload_0
        73: invokevirtual #67                 // Method planted:()Z
        76: ifne          102
        79: aload_2
        80: invokevirtual #70                 // Method net/minecraft/world/level/chunk/ChunkGenerator.getGenDepth:()I
        83: istore        9
        85: aload         6
        87: invokevirtual #76                 // Method net/minecraft/core/BlockPos.getY:()I
        90: iload         8
        92: iadd
        93: iconst_1
        94: iadd
        95: iload         9
        97: if_icmplt     102
       100: iconst_0
       101: ireturn
       102: aload_0
       103: invokevirtual #67                 // Method planted:()Z
       106: ifne          125
       109: aload_3
       110: invokeinterface #79,  1           // InterfaceMethod net/minecraft/util/RandomSource.nextFloat:()F
       115: ldc           #83                 // float 0.06f
       117: fcmpg
       118: ifge          125
       121: iconst_1
       122: goto          126
       125: iconst_0
       126: istore        9
       128: aload_1
       129: aload         4
       131: getstatic     #84                 // Field net/minecraft/world/level/block/Blocks.AIR:Lnet/minecraft/world/level/block/Block;
       134: invokevirtual #90                 // Method net/minecraft/world/level/block/Block.defaultBlockState:()Lnet/minecraft/world/level/block/state/BlockState;
       137: sipush        260
       140: invokeinterface #96,  4           // InterfaceMethod net/minecraft/world/level/WorldGenLevel.setBlock:(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z
       145: pop
       146: aload_0
       147: aload_1
       148: aload_3
       149: aload         6
       151: iload         8
       153: iload         9
       155: invokevirtual #100                // Method placeStem:(Lnet/minecraft/world/level/WorldGenLevel;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;IZ)V
       158: aload_0
       159: aload_1
       160: aload_3
       161: aload         6
       163: iload         8
       165: iload         9
       167: invokevirtual #104                // Method placeHat:(Lnet/minecraft/world/level/WorldGenLevel;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;IZ)V
       170: iconst_1
       171: ireturn

  private boolean isReplaceable(net.minecraft.world.level.WorldGenLevel, net.minecraft.core.BlockPos, boolean);
    Code:
         0: aload_1
         1: aload_2
         2: invokedynamic #107,  0            // InvokeDynamic #0:test:()Ljava/util/function/Predicate;
         7: invokeinterface #111,  3          // InterfaceMethod net/minecraft/world/level/WorldGenLevel.isStateAtPosition:(Lnet/minecraft/core/BlockPos;Ljava/util/function/Predicate;)Z
        12: ifeq          17
        15: iconst_1
        16: ireturn
        17: iload_3
        18: ifeq          35
        21: aload_0
        22: getfield      #22                 // Field replaceableBlocks:Lnet/minecraft/world/level/levelgen/blockpredicates/BlockPredicate;
        25: aload_1
        26: aload_2
        27: invokeinterface #115,  3          // InterfaceMethod net/minecraft/world/level/levelgen/blockpredicates/BlockPredicate.test:(Ljava/lang/Object;Ljava/lang/Object;)Z
        32: goto          36
        35: iconst_0
        36: ireturn

  private void placeStem(net.minecraft.world.level.WorldGenLevel, net.minecraft.util.RandomSource, net.minecraft.core.BlockPos, int, boolean);
    Code:
         0: new           #120                // class net/minecraft/core/BlockPos$MutableBlockPos
         3: dup
         4: invokespecial #122                // Method net/minecraft/core/BlockPos$MutableBlockPos."<init>":()V
         7: astore        6
         9: iload         5
        11: ifeq          18
        14: iconst_1
        15: goto          19
        18: iconst_0
        19: istore        7
        21: iload         7
        23: ineg
        24: istore        8
        26: iload         8
        28: iload         7
        30: if_icmpgt     221
        33: iload         7
        35: ineg
        36: istore        9
        38: iload         9
        40: iload         7
        42: if_icmpgt     215
        45: iload         5
        47: ifeq          74
        50: iload         8
        52: invokestatic  #123                // Method net/minecraft/util/Mth.abs:(I)I
        55: iload         7
        57: if_icmpne     74
        60: iload         9
        62: invokestatic  #123                // Method net/minecraft/util/Mth.abs:(I)I
        65: iload         7
        67: if_icmpne     74
        70: iconst_1
        71: goto          75
        74: iconst_0
        75: istore        10
        77: iconst_0
        78: istore        11
        80: iload         11
        82: iload         4
        84: if_icmpge     209
        87: aload         6
        89: aload_3
        90: iload         8
        92: iload         11
        94: iload         9
        96: invokevirtual #126                // Method net/minecraft/core/BlockPos$MutableBlockPos.setWithOffset:(Lnet/minecraft/core/Vec3i;III)Lnet/minecraft/core/BlockPos$MutableBlockPos;
        99: pop
       100: aload_0
       101: aload_1
       102: aload         6
       104: iconst_1
       105: invokevirtual #130                // Method isReplaceable:(Lnet/minecraft/world/level/WorldGenLevel;Lnet/minecraft/core/BlockPos;Z)Z
       108: ifeq          203
       111: aload_0
       112: getfield      #26                 // Field planted:Z
       115: ifeq          161
       118: aload_1
       119: aload         6
       121: invokevirtual #134                // Method net/minecraft/core/BlockPos$MutableBlockPos.below:()Lnet/minecraft/core/BlockPos;
       124: invokeinterface #46,  2           // InterfaceMethod net/minecraft/world/level/WorldGenLevel.getBlockState:(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;
       129: invokevirtual #135                // Method net/minecraft/world/level/block/state/BlockState.isAir:()Z
       132: ifne          145
       135: aload_1
       136: aload         6
       138: iconst_1
       139: invokeinterface #138,  3          // InterfaceMethod net/minecraft/world/level/WorldGenLevel.destroyBlock:(Lnet/minecraft/core/BlockPos;Z)Z
       144: pop
       145: aload_1
       146: aload         6
       148: aload_0
       149: getfield      #13                 // Field stemState:Lnet/minecraft/world/level/block/state/BlockState;
       152: invokeinterface #142,  3          // InterfaceMethod net/minecraft/world/level/WorldGenLevel.setBlockAndUpdate:(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z
       157: pop
       158: goto          203
       161: iload         10
       163: ifeq          192
       166: aload_2
       167: invokeinterface #79,  1           // InterfaceMethod net/minecraft/util/RandomSource.nextFloat:()F
       172: ldc           #146                // float 0.1f
       174: fcmpg
       175: ifge          203
       178: aload_0
       179: aload_1
       180: aload         6
       182: aload_0
       183: getfield      #13                 // Field stemState:Lnet/minecraft/world/level/block/state/BlockState;
       186: invokevirtual #147                // Method setBlock:(Lnet/minecraft/world/level/LevelWriter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V
       189: goto          203
       192: aload_0
       193: aload_1
       194: aload         6
       196: aload_0
       197: getfield      #13                 // Field stemState:Lnet/minecraft/world/level/block/state/BlockState;
       200: invokevirtual #147                // Method setBlock:(Lnet/minecraft/world/level/LevelWriter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V
       203: iinc          11, 1
       206: goto          80
       209: iinc          9, 1
       212: goto          38
       215: iinc          8, 1
       218: goto          26
       221: return

  private void placeHat(net.minecraft.world.level.WorldGenLevel, net.minecraft.util.RandomSource, net.minecraft.core.BlockPos, int, boolean);
    Code:
         0: new           #120                // class net/minecraft/core/BlockPos$MutableBlockPos
         3: dup
         4: invokespecial #122                // Method net/minecraft/core/BlockPos$MutableBlockPos."<init>":()V
         7: astore        6
         9: aload_0
        10: getfield      #16                 // Field hatState:Lnet/minecraft/world/level/block/state/BlockState;
        13: getstatic     #150                // Field net/minecraft/world/level/block/Blocks.NETHER_WART_BLOCK:Lnet/minecraft/world/level/block/Block;
        16: invokevirtual #52                 // Method net/minecraft/world/level/block/state/BlockState.is:(Ljava/lang/Object;)Z
        19: istore        7
        21: aload_2
        22: iconst_1
        23: iload         4
        25: iconst_3
        26: idiv
        27: iadd
        28: invokeinterface #62,  2           // InterfaceMethod net/minecraft/util/RandomSource.nextInt:(I)I
        33: iconst_5
        34: iadd
        35: iload         4
        37: invokestatic  #153                // Method java/lang/Math.min:(II)I
        40: istore        8
        42: iload         4
        44: iload         8
        46: isub
        47: istore        9
        49: iload         9
        51: istore        10
        53: iload         10
        55: iload         4
        57: if_icmpgt     418
        60: iload         10
        62: iload         4
        64: aload_2
        65: iconst_3
        66: invokeinterface #62,  2           // InterfaceMethod net/minecraft/util/RandomSource.nextInt:(I)I
        71: isub
        72: if_icmpge     79
        75: iconst_2
        76: goto          80
        79: iconst_1
        80: istore        11
        82: iload         8
        84: bipush        8
        86: if_icmple     101
        89: iload         10
        91: iload         9
        93: iconst_4
        94: iadd
        95: if_icmpge     101
        98: iconst_3
        99: istore        11
       101: iload         5
       103: ifeq          109
       106: iinc          11, 1
       109: iload         11
       111: ineg
       112: istore        12
       114: iload         12
       116: iload         11
       118: if_icmpgt     412
       121: iload         11
       123: ineg
       124: istore        13
       126: iload         13
       128: iload         11
       130: if_icmpgt     406
       133: iload         12
       135: iload         11
       137: ineg
       138: if_icmpeq     148
       141: iload         12
       143: iload         11
       145: if_icmpne     152
       148: iconst_1
       149: goto          153
       152: iconst_0
       153: istore        14
       155: iload         13
       157: iload         11
       159: ineg
       160: if_icmpeq     170
       163: iload         13
       165: iload         11
       167: if_icmpne     174
       170: iconst_1
       171: goto          175
       174: iconst_0
       175: istore        15
       177: iload         14
       179: ifne          198
       182: iload         15
       184: ifne          198
       187: iload         10
       189: iload         4
       191: if_icmpeq     198
       194: iconst_1
       195: goto          199
       198: iconst_0
       199: istore        16
       201: iload         14
       203: ifeq          215
       206: iload         15
       208: ifeq          215
       211: iconst_1
       212: goto          216
       215: iconst_0
       216: istore        17
       218: iload         10
       220: iload         9
       222: iconst_3
       223: iadd
       224: if_icmpge     231
       227: iconst_1
       228: goto          232
       231: iconst_0
       232: istore        18
       234: aload         6
       236: aload_3
       237: iload         12
       239: iload         10
       241: iload         13
       243: invokevirtual #126                // Method net/minecraft/core/BlockPos$MutableBlockPos.setWithOffset:(Lnet/minecraft/core/Vec3i;III)Lnet/minecraft/core/BlockPos$MutableBlockPos;
       246: pop
       247: aload_0
       248: aload_1
       249: aload         6
       251: iconst_0
       252: invokevirtual #130                // Method isReplaceable:(Lnet/minecraft/world/level/WorldGenLevel;Lnet/minecraft/core/BlockPos;Z)Z
       255: ifeq          400
       258: aload_0
       259: getfield      #26                 // Field planted:Z
       262: ifeq          292
       265: aload_1
       266: aload         6
       268: invokevirtual #134                // Method net/minecraft/core/BlockPos$MutableBlockPos.below:()Lnet/minecraft/core/BlockPos;
       271: invokeinterface #46,  2           // InterfaceMethod net/minecraft/world/level/WorldGenLevel.getBlockState:(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;
       276: invokevirtual #135                // Method net/minecraft/world/level/block/state/BlockState.isAir:()Z
       279: ifne          292
grep: write error: Broken pipe
### code net/minecraft/world/level/levelgen/feature/HugeFungusConfiguration
Error: class not found: net/minecraft/world/level/levelgen/feature/HugeFungusConfiguration
### code net/minecraft/world/level/block/SugarCaneBlock
Compiled from "SugarCaneBlock.java"
public class net.minecraft.world.level.block.SugarCaneBlock extends net.minecraft.world.level.block.Block {
  public static final net.minecraft.world.level.block.state.properties.IntegerProperty AGE;

  private static final net.minecraft.world.phys.shapes.VoxelShape SHAPE;

  public net.minecraft.world.level.block.SugarCaneBlock(net.minecraft.world.level.block.state.BlockBehaviour$Properties);
    Code:
         0: aload_0
         1: aload_1
         2: invokespecial #28                 // Method net/minecraft/world/level/block/Block."<init>":(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)V
         5: aload_0
         6: aload_0
         7: getfield      #32                 // Field stateDefinition:Lnet/minecraft/world/level/block/state/StateDefinition;
        10: invokevirtual #36                 // Method net/minecraft/world/level/block/state/StateDefinition.any:()Lnet/minecraft/world/level/block/state/StateHolder;
        13: checkcast     #38                 // class net/minecraft/world/level/block/state/BlockState
        16: getstatic     #40                 // Field AGE:Lnet/minecraft/world/level/block/state/properties/IntegerProperty;
        19: iconst_0
        20: invokestatic  #46                 // Method java/lang/Integer.valueOf:(I)Ljava/lang/Integer;
        23: invokevirtual #50                 // Method net/minecraft/world/level/block/state/BlockState.setValue:(Lnet/minecraft/world/level/block/state/properties/Property;Ljava/lang/Comparable;)Ljava/lang/Object;
        26: checkcast     #38                 // class net/minecraft/world/level/block/state/BlockState
        29: invokevirtual #54                 // Method registerDefaultState:(Lnet/minecraft/world/level/block/state/BlockState;)V
        32: return

  protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.BlockGetter, net.minecraft.core.BlockPos, net.minecraft.world.phys.shapes.CollisionContext);
    Code:
         0: getstatic     #62                 // Field SHAPE:Lnet/minecraft/world/phys/shapes/VoxelShape;
         3: areturn

  protected void tick(net.minecraft.world.level.block.state.BlockState, net.minecraft.server.level.ServerLevel, net.minecraft.core.BlockPos, net.minecraft.util.RandomSource);
    Code:
         0: aload_1
         1: aload_2
         2: aload_3
         3: invokevirtual #76                 // Method net/minecraft/world/level/block/state/BlockState.canSurvive:(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)Z
         6: ifne          16
         9: aload_2
        10: aload_3
        11: iconst_1
        12: invokevirtual #82                 // Method net/minecraft/server/level/ServerLevel.destroyBlock:(Lnet/minecraft/core/BlockPos;Z)Z
        15: pop
        16: return

  protected void randomTick(net.minecraft.world.level.block.state.BlockState, net.minecraft.server.level.ServerLevel, net.minecraft.core.BlockPos, net.minecraft.util.RandomSource);
    Code:
         0: aload_2
         1: aload_3
         2: invokevirtual #92                 // Method net/minecraft/core/BlockPos.above:()Lnet/minecraft/core/BlockPos;
         5: invokevirtual #96                 // Method net/minecraft/server/level/ServerLevel.isEmptyBlock:(Lnet/minecraft/core/BlockPos;)Z
         8: ifeq          153
        11: iconst_1
        12: istore        5
        14: aload_2
        15: aload_3
        16: iload         5
        18: invokevirtual #100                // Method net/minecraft/core/BlockPos.below:(I)Lnet/minecraft/core/BlockPos;
        21: invokevirtual #104                // Method net/minecraft/server/level/ServerLevel.getBlockState:(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;
        24: aload_0
        25: invokevirtual #108                // Method net/minecraft/world/level/block/state/BlockState.is:(Ljava/lang/Object;)Z
        28: ifeq          37
        31: iinc          5, 1
        34: goto          14
        37: iload         5
        39: iconst_3
        40: if_icmpge     153
        43: aload_1
        44: getstatic     #40                 // Field AGE:Lnet/minecraft/world/level/block/state/properties/IntegerProperty;
        47: invokevirtual #112                // Method net/minecraft/world/level/block/state/BlockState.getValue:(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Comparable;
        50: checkcast     #42                 // class java/lang/Integer
        53: invokevirtual #116                // Method java/lang/Integer.intValue:()I
        56: istore        6
        58: aload_2
        59: aload_3
        60: aload_1
        61: iconst_1
        62: invokestatic  #122                // Method net/neoforged/neoforge/common/CommonHooks.canCropGrow:(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Z)Z
        65: ifne          69
        68: return
        69: iload         6
        71: bipush        15
        73: if_icmpne     127
        76: aload_2
        77: aload_3
        78: invokevirtual #92                 // Method net/minecraft/core/BlockPos.above:()Lnet/minecraft/core/BlockPos;
        81: aload_0
        82: invokevirtual #126                // Method defaultBlockState:()Lnet/minecraft/world/level/block/state/BlockState;
        85: invokevirtual #130                // Method net/minecraft/server/level/ServerLevel.setBlockAndUpdate:(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z
        88: pop
        89: aload_2
        90: aload_3
        91: invokevirtual #92                 // Method net/minecraft/core/BlockPos.above:()Lnet/minecraft/core/BlockPos;
        94: aload_0
        95: invokevirtual #126                // Method defaultBlockState:()Lnet/minecraft/world/level/block/state/BlockState;
        98: invokestatic  #134                // Method net/neoforged/neoforge/common/CommonHooks.fireCropGrowPost:(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V
       101: aload_2
       102: aload_3
       103: aload_1
       104: getstatic     #40                 // Field AGE:Lnet/minecraft/world/level/block/state/properties/IntegerProperty;
       107: iconst_0
       108: invokestatic  #46                 // Method java/lang/Integer.valueOf:(I)Ljava/lang/Integer;
       111: invokevirtual #50                 // Method net/minecraft/world/level/block/state/BlockState.setValue:(Lnet/minecraft/world/level/block/state/properties/Property;Ljava/lang/Comparable;)Ljava/lang/Object;
       114: checkcast     #38                 // class net/minecraft/world/level/block/state/BlockState
       117: sipush        260
       120: invokevirtual #138                // Method net/minecraft/server/level/ServerLevel.setBlock:(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z
       123: pop
       124: goto          153
       127: aload_2
       128: aload_3
       129: aload_1
       130: getstatic     #40                 // Field AGE:Lnet/minecraft/world/level/block/state/properties/IntegerProperty;
       133: iload         6
       135: iconst_1
       136: iadd
       137: invokestatic  #46                 // Method java/lang/Integer.valueOf:(I)Ljava/lang/Integer;
       140: invokevirtual #50                 // Method net/minecraft/world/level/block/state/BlockState.setValue:(Lnet/minecraft/world/level/block/state/properties/Property;Ljava/lang/Comparable;)Ljava/lang/Object;
       143: checkcast     #38                 // class net/minecraft/world/level/block/state/BlockState
       146: sipush        260
       149: invokevirtual #138                // Method net/minecraft/server/level/ServerLevel.setBlock:(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z
       152: pop
       153: return

  protected net.minecraft.world.level.block.state.BlockState updateShape(net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.LevelReader, net.minecraft.world.level.ScheduledTickAccess, net.minecraft.core.BlockPos, net.minecraft.core.Direction, net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState, net.minecraft.util.RandomSource);
    Code:
         0: aload_1
         1: aload_2
         2: aload         4
         4: invokevirtual #76                 // Method net/minecraft/world/level/block/state/BlockState.canSurvive:(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)Z
         7: ifne          20
        10: aload_3
        11: aload         4
        13: aload_0
        14: iconst_1
        15: invokeinterface #149,  4          // InterfaceMethod net/minecraft/world/level/ScheduledTickAccess.scheduleTick:(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;I)V
        20: aload_0
        21: aload_1
        22: aload_2
        23: aload_3
        24: aload         4
        26: aload         5
        28: aload         6
        30: aload         7
        32: aload         8
        34: invokespecial #151                // Method net/minecraft/world/level/block/Block.updateShape:(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/world/level/ScheduledTickAccess;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/util/RandomSource;)Lnet/minecraft/world/level/block/state/BlockState;
        37: areturn

  protected boolean canSurvive(net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.LevelReader, net.minecraft.core.BlockPos);
    Code:
         0: aload_2
         1: aload_3
         2: invokevirtual #161                // Method net/minecraft/core/BlockPos.below:()Lnet/minecraft/core/BlockPos;
         5: invokeinterface #164,  2          // InterfaceMethod net/minecraft/world/level/LevelReader.getBlockState:(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;
        10: astore        4
        12: aload         4
        14: aload_0
        15: invokevirtual #108                // Method net/minecraft/world/level/block/state/BlockState.is:(Ljava/lang/Object;)Z
        18: ifeq          23
        21: iconst_1
        22: ireturn
        23: aload         4
        25: aload_2
        26: aload_3
        27: invokevirtual #161                // Method net/minecraft/core/BlockPos.below:()Lnet/minecraft/core/BlockPos;
        30: getstatic     #167                // Field net/minecraft/core/Direction.UP:Lnet/minecraft/core/Direction;
        33: aload_1
        34: invokevirtual #171                // Method net/minecraft/world/level/block/state/BlockState.canSustainPlant:(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/util/TriState;
        37: astore        5
        39: aload         5
        41: invokevirtual #177                // Method net/minecraft/util/TriState.isDefault:()Z
        44: ifne          53
        47: aload         5
        49: invokevirtual #180                // Method net/minecraft/util/TriState.isTrue:()Z
        52: ireturn
        53: aload         4
        55: getstatic     #186                // Field net/minecraft/tags/BlockTags.SUPPORTS_SUGAR_CANE:Lnet/minecraft/tags/TagKey;
        58: invokevirtual #189                // Method net/minecraft/world/level/block/state/BlockState.is:(Lnet/minecraft/tags/TagKey;)Z
        61: ifeq          168
        64: aload_3
        65: invokevirtual #161                // Method net/minecraft/core/BlockPos.below:()Lnet/minecraft/core/BlockPos;
        68: astore        6
        70: getstatic     #193                // Field net/minecraft/core/Direction$Plane.HORIZONTAL:Lnet/minecraft/core/Direction$Plane;
        73: invokevirtual #197                // Method net/minecraft/core/Direction$Plane.iterator:()Ljava/util/Iterator;
        76: astore        7
        78: aload         7
        80: invokeinterface #202,  1          // InterfaceMethod java/util/Iterator.hasNext:()Z
        85: ifeq          168
        88: aload         7
        90: invokeinterface #206,  1          // InterfaceMethod java/util/Iterator.next:()Ljava/lang/Object;
        95: checkcast     #14                 // class net/minecraft/core/Direction
        98: astore        8
       100: aload_2
       101: aload         6
       103: aload         8
       105: invokevirtual #210                // Method net/minecraft/core/BlockPos.relative:(Lnet/minecraft/core/Direction;)Lnet/minecraft/core/BlockPos;
       108: invokeinterface #164,  2          // InterfaceMethod net/minecraft/world/level/LevelReader.getBlockState:(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;
       113: astore        9
       115: aload_2
       116: aload         6
       118: aload         8
       120: invokevirtual #210                // Method net/minecraft/core/BlockPos.relative:(Lnet/minecraft/core/Direction;)Lnet/minecraft/core/BlockPos;
       123: invokeinterface #214,  2          // InterfaceMethod net/minecraft/world/level/LevelReader.getFluidState:(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/material/FluidState;
       128: astore        10
       130: aload         10
       132: getstatic     #219                // Field net/minecraft/tags/FluidTags.SUPPORTS_SUGAR_CANE_ADJACENTLY:Lnet/minecraft/tags/TagKey;
       135: invokevirtual #222                // Method net/minecraft/world/level/material/FluidState.is:(Lnet/minecraft/tags/TagKey;)Z
       138: ifne          163
       141: aload         9
       143: getstatic     #223                // Field net/minecraft/tags/BlockTags.SUPPORTS_SUGAR_CANE_ADJACENTLY:Lnet/minecraft/tags/TagKey;
       146: invokevirtual #189                // Method net/minecraft/world/level/block/state/BlockState.is:(Lnet/minecraft/tags/TagKey;)Z
       149: ifne          163
       152: aload_1
       153: aload_2
       154: aload_3
       155: aload         10
       157: invokevirtual #227                // Method net/minecraft/world/level/block/state/BlockState.canBeHydrated:(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/material/FluidState;)Z
       160: ifeq          165
       163: iconst_1
       164: ireturn
       165: goto          78
       168: iconst_0
       169: ireturn

  protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition$Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState>);
    Code:
         0: aload_1
         1: iconst_1
         2: anewarray     #239                // class net/minecraft/world/level/block/state/properties/Property
         5: dup
         6: iconst_0
         7: getstatic     #40                 // Field AGE:Lnet/minecraft/world/level/block/state/properties/IntegerProperty;
        10: aastore
        11: invokevirtual #243                // Method net/minecraft/world/level/block/state/StateDefinition$Builder.add:([Lnet/minecraft/world/level/block/state/properties/Property;)Lnet/minecraft/world/level/block/state/StateDefinition$Builder;
        14: pop
        15: return

  static {};
    Code:
         0: getstatic     #253                // Field net/minecraft/world/level/block/state/properties/BlockStateProperties.AGE_15:Lnet/minecraft/world/level/block/state/properties/IntegerProperty;
         3: putstatic     #40                 // Field AGE:Lnet/minecraft/world/level/block/state/properties/IntegerProperty;
         6: ldc2_w        #254                // double 12.0d
         9: dconst_0
        10: ldc2_w        #256                // double 16.0d
        13: invokestatic  #261                // Method net/minecraft/world/level/block/Block.column:(DDD)Lnet/minecraft/world/phys/shapes/VoxelShape;
        16: putstatic     #62                 // Field SHAPE:Lnet/minecraft/world/phys/shapes/VoxelShape;
        19: return
}
### method net/minecraft/world/level/block/BambooStalkBlock growBamboo
  protected void growBamboo(net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.Level, net.minecraft.core.BlockPos, net.minecraft.util.RandomSource, int);
         2: invokevirtual #109                // Method net/minecraft/core/BlockPos.below:()Lnet/minecraft/core/BlockPos;
         5: invokevirtual #114                // Method net/minecraft/world/level/Level.getBlockState:(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;
        12: invokevirtual #221                // Method net/minecraft/core/BlockPos.below:(I)Lnet/minecraft/core/BlockPos;
        20: invokevirtual #114                // Method net/minecraft/world/level/Level.getBlockState:(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;
        41: invokevirtual #134                // Method net/minecraft/world/level/block/state/BlockState.is:(Ljava/lang/Object;)Z
        52: invokevirtual #60                 // Method net/minecraft/world/level/block/state/BlockState.getValue:(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Comparable;
        74: invokevirtual #134                // Method net/minecraft/world/level/block/state/BlockState.is:(Ljava/lang/Object;)Z
        85: invokevirtual #60                 // Method net/minecraft/world/level/block/state/BlockState.getValue:(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Comparable;
       104: invokevirtual #134                // Method net/minecraft/world/level/block/state/BlockState.is:(Ljava/lang/Object;)Z
       112: invokevirtual #109                // Method net/minecraft/core/BlockPos.below:()Lnet/minecraft/core/BlockPos;
       123: invokevirtual #31                 // Method net/minecraft/world/level/block/state/BlockState.setValue:(Lnet/minecraft/world/level/block/state/properties/Property;Ljava/lang/Comparable;)Ljava/lang/Object;
       129: invokevirtual #226                // Method net/minecraft/world/level/Level.setBlockAndUpdate:(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z
       144: invokevirtual #31                 // Method net/minecraft/world/level/block/state/BlockState.setValue:(Lnet/minecraft/world/level/block/state/properties/Property;Ljava/lang/Comparable;)Ljava/lang/Object;
       150: invokevirtual #226                // Method net/minecraft/world/level/Level.setBlockAndUpdate:(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z
       158: invokevirtual #60                 // Method net/minecraft/world/level/block/state/BlockState.getValue:(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Comparable;
       164: invokevirtual #144                // Method java/lang/Integer.intValue:()I
       176: invokevirtual #134                // Method net/minecraft/world/level/block/state/BlockState.is:(Ljava/lang/Object;)Z
       198: invokeinterface #230,  1          // InterfaceMethod net/minecraft/util/RandomSource.nextFloat:()F
       225: invokevirtual #148                // Method net/minecraft/core/BlockPos.above:()Lnet/minecraft/core/BlockPos;
       229: invokevirtual #137                // Method defaultBlockState:()Lnet/minecraft/world/level/block/state/BlockState;
       237: invokestatic  #25                 // Method java/lang/Integer.valueOf:(I)Ljava/lang/Integer;
       240: invokevirtual #31                 // Method net/minecraft/world/level/block/state/BlockState.setValue:(Lnet/minecraft/world/level/block/state/properties/Property;Ljava/lang/Comparable;)Ljava/lang/Object;
       251: invokevirtual #31                 // Method net/minecraft/world/level/block/state/BlockState.setValue:(Lnet/minecraft/world/level/block/state/properties/Property;Ljava/lang/Comparable;)Ljava/lang/Object;
       262: invokestatic  #25                 // Method java/lang/Integer.valueOf:(I)Ljava/lang/Integer;
       265: invokevirtual #31                 // Method net/minecraft/world/level/block/state/BlockState.setValue:(Lnet/minecraft/world/level/block/state/properties/Property;Ljava/lang/Comparable;)Ljava/lang/Object;
       271: invokevirtual #226                // Method net/minecraft/world/level/Level.setBlockAndUpdate:(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z
### grep net/minecraft/world/level/block/BambooStalkBlock CropGrowEvent|fireCropGrow|setBlock
### grep net/minecraft/world/entity/Mob isSunBurnTick|canSeeSky|isBrightOutside
  private boolean isSunBurnTick();
### grep net/minecraft/world/level/Level canSeeSky|setRainLevel|isRaining
  public void setRainLevel(float);
  public boolean isRaining();
  public boolean isRainingAt(net.minecraft.core.BlockPos);
### grep net/minecraft/world/level/LevelReader canSeeSky
  public default boolean canSeeSkyFromBelowWater(net.minecraft.core.BlockPos);
### grep net/minecraft/world/level/BlockAndTintGetter canSeeSky
### grep net/minecraft/world/entity/LightningBolt setVisualOnly|public
public class net.minecraft.world.entity.LightningBolt extends net.minecraft.world.entity.Entity {
  public long seed;
  public net.minecraft.world.entity.LightningBolt(net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.LightningBolt>, net.minecraft.world.level.Level);
  public void setVisualOnly(boolean);
  public net.minecraft.sounds.SoundSource getSoundSource();
  public net.minecraft.server.level.ServerPlayer getCause();
  public void setCause(net.minecraft.server.level.ServerPlayer);
  public void tick();
  public boolean shouldRenderAtSqrDistance(double);
  public int getBlocksSetOnFire();
  public java.util.stream.Stream<net.minecraft.world.entity.Entity> getHitEntities();
  public final boolean hurtServer(net.minecraft.server.level.ServerLevel, net.minecraft.world.damagesource.DamageSource, float);
  public void setDamage(float);
  public float getDamage();
### code net/minecraft/world/level/block/NetherFungusBlock
Compiled from "NetherFungusBlock.java"
public class net.minecraft.world.level.block.NetherFungusBlock extends net.minecraft.world.level.block.VegetationBlock implements net.minecraft.world.level.block.BonemealableBlock {
  private static final double BONEMEAL_SUCCESS_PROBABILITY;

  private static final net.minecraft.world.phys.shapes.VoxelShape SHAPE;

  private final net.minecraft.world.level.block.Block requiredBlock;

  private final net.minecraft.resources.ResourceKey<net.minecraft.world.level.levelgen.feature.Feature> feature;

  private final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> supportBlocks;

  public net.minecraft.world.level.block.NetherFungusBlock(net.minecraft.resources.ResourceKey<net.minecraft.world.level.levelgen.feature.Feature>, net.minecraft.world.level.block.Block, net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block>, net.minecraft.world.level.block.state.BlockBehaviour$Properties);
    Code:
         0: aload_0
         1: aload         4
         3: invokespecial #37                 // Method net/minecraft/world/level/block/VegetationBlock."<init>":(Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;)V
         6: aload_0
         7: aload_1
         8: putfield      #39                 // Field feature:Lnet/minecraft/resources/ResourceKey;
        11: aload_0
        12: aload_2
        13: putfield      #41                 // Field requiredBlock:Lnet/minecraft/world/level/block/Block;
        16: aload_0
        17: aload_3
        18: putfield      #43                 // Field supportBlocks:Lnet/minecraft/tags/TagKey;
        21: return

  protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.BlockGetter, net.minecraft.core.BlockPos, net.minecraft.world.phys.shapes.CollisionContext);
    Code:
         0: getstatic     #51                 // Field SHAPE:Lnet/minecraft/world/phys/shapes/VoxelShape;
         3: areturn

  protected boolean mayPlaceOn(net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.BlockGetter, net.minecraft.core.BlockPos);
    Code:
         0: aload_1
         1: aload_0
         2: getfield      #43                 // Field supportBlocks:Lnet/minecraft/tags/TagKey;
         5: invokevirtual #67                 // Method net/minecraft/world/level/block/state/BlockState.is:(Lnet/minecraft/tags/TagKey;)Z
         8: ireturn

  private java.util.Optional<? extends net.minecraft.core.Holder<net.minecraft.world.level.levelgen.feature.Feature>> getFeature(net.minecraft.world.level.LevelReader);
    Code:
         0: aload_1
         1: invokeinterface #76,  1           // InterfaceMethod net/minecraft/world/level/LevelReader.registryAccess:()Lnet/minecraft/core/RegistryAccess;
         6: getstatic     #81                 // Field net/minecraft/core/registries/Registries.FEATURE:Lnet/minecraft/resources/ResourceKey;
         9: invokeinterface #87,  2           // InterfaceMethod net/minecraft/core/RegistryAccess.lookupOrThrow:(Lnet/minecraft/resources/ResourceKey;)Lnet/minecraft/core/Registry;
        14: aload_0
        15: getfield      #39                 // Field feature:Lnet/minecraft/resources/ResourceKey;
        18: invokeinterface #93,  2           // InterfaceMethod net/minecraft/core/Registry.get:(Lnet/minecraft/resources/ResourceKey;)Ljava/util/Optional;
        23: areturn

  public boolean isValidBonemealTarget(net.minecraft.world.level.LevelReader, net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.block.BonemealSource);
    Code:
         0: aload_1
         1: aload_2
         2: invokevirtual #102                // Method net/minecraft/core/BlockPos.below:()Lnet/minecraft/core/BlockPos;
         5: invokeinterface #106,  2          // InterfaceMethod net/minecraft/world/level/LevelReader.getBlockState:(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;
        10: astore        5
        12: aload         5
        14: aload_0
        15: getfield      #41                 // Field requiredBlock:Lnet/minecraft/world/level/block/Block;
        18: invokevirtual #109                // Method net/minecraft/world/level/block/state/BlockState.is:(Ljava/lang/Object;)Z
        21: ifeq          41
        24: aload_1
        25: aload_2
        26: invokevirtual #112                // Method net/minecraft/core/BlockPos.above:()Lnet/minecraft/core/BlockPos;
        29: invokeinterface #116,  2          // InterfaceMethod net/minecraft/world/level/LevelReader.isInsideBuildHeight:(Lnet/minecraft/core/BlockPos;)Z
        34: ifeq          41
        37: iconst_1
        38: goto          42
        41: iconst_0
        42: ireturn

  public boolean isBonemealSuccess(net.minecraft.world.level.Level, net.minecraft.util.RandomSource, net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.block.BonemealSource);
    Code:
         0: aload_2
         1: invokeinterface #127,  1          // InterfaceMethod net/minecraft/util/RandomSource.nextFloat:()F
         6: f2d
         7: ldc2_w        #20                 // double 0.4d
        10: dcmpg
        11: ifge          18
        14: iconst_1
        15: goto          19
        18: iconst_0
        19: ireturn

  public void performBonemeal(net.minecraft.server.level.ServerLevel, net.minecraft.util.RandomSource, net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.block.BonemealSource);
    Code:
         0: aload_1
         1: aload_2
         2: aload_3
         3: aload_0
         4: aload_1
         5: invokevirtual #134                // Method getFeature:(Lnet/minecraft/world/level/LevelReader;)Ljava/util/Optional;
         8: aconst_null
         9: invokevirtual #140                // Method java/util/Optional.orElse:(Ljava/lang/Object;)Ljava/lang/Object;
        12: checkcast     #142                // class net/minecraft/core/Holder
        15: invokestatic  #148                // Method net/neoforged/neoforge/event/EventHooks.fireBlockGrowFeature:(Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Holder;)Lnet/neoforged/neoforge/event/level/BlockGrowFeatureEvent;
        18: astore        6
        20: aload         6
        22: invokevirtual #154                // Method net/neoforged/neoforge/event/level/BlockGrowFeatureEvent.isCanceled:()Z
        25: ifne          47
        28: aload         6
        30: invokevirtual #157                // Method net/neoforged/neoforge/event/level/BlockGrowFeatureEvent.getFeature:()Lnet/minecraft/core/Holder;
        33: invokestatic  #161                // Method java/util/Optional.ofNullable:(Ljava/lang/Object;)Ljava/util/Optional;
        36: aload_1
        37: aload_2
        38: aload_3
        39: invokedynamic #181,  0            // InvokeDynamic #0:accept:(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;)Ljava/util/function/Consumer;
        44: invokevirtual #185                // Method java/util/Optional.ifPresent:(Ljava/util/function/Consumer;)V
        47: return

    Code:
         0: aload_3
         1: invokeinterface #192,  1          // InterfaceMethod net/minecraft/core/Holder.value:()Ljava/lang/Object;
         6: checkcast     #194                // class net/minecraft/world/level/levelgen/feature/Feature
         9: aload_0
        10: aload_0
        11: invokevirtual #200                // Method net/minecraft/server/level/ServerLevel.getChunkSource:()Lnet/minecraft/server/level/ServerChunkCache;
        14: invokevirtual #206                // Method net/minecraft/server/level/ServerChunkCache.getGenerator:()Lnet/minecraft/world/level/chunk/ChunkGenerator;
        17: aload_1
        18: aload_2
        19: invokeinterface #210,  5          // InterfaceMethod net/minecraft/world/level/levelgen/feature/Feature.place:(Lnet/minecraft/world/level/WorldGenLevel;Lnet/minecraft/world/level/chunk/ChunkGenerator;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;)Z
        24: pop
        25: return

  static {};
    Code:
         0: ldc2_w        #214                // double 8.0d
         3: dconst_0
         4: ldc2_w        #216                // double 9.0d
         7: invokestatic  #223                // Method net/minecraft/world/level/block/Block.column:(DDD)Lnet/minecraft/world/phys/shapes/VoxelShape;
        10: putstatic     #51                 // Field SHAPE:Lnet/minecraft/world/phys/shapes/VoxelShape;
        13: return
}
### mfull net/minecraft/world/entity/Mob isSunBurnTick
  private boolean isSunBurnTick();
    Code:
         0: aload_0
         1: invokevirtual #632                // Method level:()Lnet/minecraft/world/level/Level;
         4: invokevirtual #635                // Method net/minecraft/world/level/Level.isClientSide:()Z
         7: ifne          132
        10: aload_0
        11: invokevirtual #632                // Method level:()Lnet/minecraft/world/level/Level;
        14: invokevirtual #1015               // Method net/minecraft/world/level/Level.environmentAttributes:()Lnet/minecraft/world/attribute/EnvironmentAttributeSystem;
        17: getstatic     #1021               // Field net/minecraft/world/attribute/EnvironmentAttributes.MONSTERS_BURN:Lnet/minecraft/world/attribute/EnvironmentAttribute;
        20: aload_0
        21: invokevirtual #1025               // Method position:()Lnet/minecraft/world/phys/Vec3;
        24: invokevirtual #1031               // Method net/minecraft/world/attribute/EnvironmentAttributeSystem.getValue:(Lnet/minecraft/world/attribute/EnvironmentAttribute;Lnet/minecraft/world/phys/Vec3;)Ljava/lang/Object;
        27: checkcast     #1033               // class java/lang/Boolean
        30: invokevirtual #1036               // Method java/lang/Boolean.booleanValue:()Z
        33: ifeq          132
        36: aload_0
        37: invokevirtual #1039               // Method getLightLevelDependentMagicValue:()F
        40: fstore_1
        41: aload_0
        42: invokevirtual #1042               // Method getX:()D
        45: aload_0
        46: invokevirtual #1045               // Method getEyeY:()D
        49: aload_0
        50: invokevirtual #1047               // Method getZ:()D
        53: invokestatic  #1051               // Method net/minecraft/core/BlockPos.containing:(DDD)Lnet/minecraft/core/BlockPos;
        56: astore_2
        57: aload_0
        58: invokevirtual #1054               // Method isInWaterOrRain:()Z
        61: ifne          78
        64: aload_0
        65: getfield      #1057               // Field isInPowderSnow:Z
        68: ifne          78
        71: aload_0
        72: getfield      #1060               // Field wasInPowderSnow:Z
        75: ifeq          82
        78: iconst_1
        79: goto          83
        82: iconst_0
        83: istore_3
        84: fload_1
        85: ldc           #145                // float 0.5f
        87: fcmpl
        88: ifle          132
        91: aload_0
        92: getfield      #560                // Field random:Lnet/minecraft/util/RandomSource;
        95: invokeinterface #1063,  1         // InterfaceMethod net/minecraft/util/RandomSource.nextFloat:()F
       100: ldc_w         #1064               // float 30.0f
       103: fmul
       104: fload_1
       105: ldc_w         #1065               // float 0.4f
       108: fsub
       109: fconst_2
       110: fmul
       111: fcmpg
       112: ifge          132
       115: iload_3
       116: ifne          132
       119: aload_0
       120: invokevirtual #632                // Method level:()Lnet/minecraft/world/level/Level;
       123: aload_2
       124: invokevirtual #1069               // Method net/minecraft/world/level/Level.canSeeSky:(Lnet/minecraft/core/BlockPos;)Z
       127: ifeq          132
       130: iconst_1
       131: ireturn
       132: iconst_0
       133: ireturn
### mfull net/minecraft/world/level/block/BambooStalkBlock randomTick
  protected void randomTick(net.minecraft.world.level.block.state.BlockState, net.minecraft.server.level.ServerLevel, net.minecraft.core.BlockPos, net.minecraft.util.RandomSource);
    Code:
         0: aload_1
         1: getstatic     #45                 // Field STAGE:Lnet/minecraft/world/level/block/state/properties/IntegerProperty;
         4: invokevirtual #60                 // Method net/minecraft/world/level/block/state/BlockState.getValue:(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Comparable;
         7: checkcast     #26                 // class java/lang/Integer
        10: invokevirtual #144                // Method java/lang/Integer.intValue:()I
        13: ifne          100
        16: aload_2
        17: aload_3
        18: invokevirtual #148                // Method net/minecraft/core/BlockPos.above:()Lnet/minecraft/core/BlockPos;
        21: invokevirtual #168                // Method net/minecraft/server/level/ServerLevel.isEmptyBlock:(Lnet/minecraft/core/BlockPos;)Z
        24: ifeq          100
        27: aload_2
        28: aload_3
        29: invokevirtual #148                // Method net/minecraft/core/BlockPos.above:()Lnet/minecraft/core/BlockPos;
        32: iconst_0
        33: invokevirtual #172                // Method net/minecraft/server/level/ServerLevel.getRawBrightness:(Lnet/minecraft/core/BlockPos;I)I
        36: bipush        9
        38: if_icmplt     100
        41: aload_0
        42: aload_2
        43: aload_3
        44: invokevirtual #176                // Method getHeightBelowUpToMax:(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)I
        47: iconst_1
        48: iadd
        49: istore        5
        51: iload         5
        53: bipush        16
        55: if_icmpge     100
        58: aload_2
        59: aload_3
        60: aload_1
        61: aload         4
        63: iconst_3
        64: invokeinterface #162,  2          // InterfaceMethod net/minecraft/util/RandomSource.nextInt:(I)I
        69: ifne          76
        72: iconst_1
        73: goto          77
        76: iconst_0
        77: invokestatic  #387                // Method net/neoforged/neoforge/common/CommonHooks.canCropGrow:(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Z)Z
        80: ifeq          100
        83: aload_0
        84: aload_1
        85: aload_2
        86: aload_3
        87: aload         4
        89: iload         5
        91: invokevirtual #180                // Method growBamboo:(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;I)V
        94: aload_2
        95: aload_3
        96: aload_1
        97: invokestatic  #391                // Method net/neoforged/neoforge/common/CommonHooks.fireCropGrowPost:(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V
       100: return
### grep net/minecraft/world/level/block/state/BlockBehaviour$BlockStateBase public
public abstract class net.minecraft.world.level.block.state.BlockBehaviour$BlockStateBase extends net.minecraft.world.level.block.state.StateHolder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> implements net.minecraft.core.TypedInstance<net.minecraft.world.level.block.Block> {
  public void initCache();
  public net.minecraft.world.level.block.Block getBlock();
  public net.minecraft.core.Holder<net.minecraft.world.level.block.Block> typeHolder();
  public boolean isSolid();
  public boolean isValidSpawn(net.minecraft.world.level.BlockGetter, net.minecraft.core.BlockPos, net.minecraft.world.entity.EntityType<?>);
  public boolean propagatesSkylightDown();
  public int getLightDampening();
  public net.minecraft.world.phys.shapes.VoxelShape getFaceOcclusionShape(net.minecraft.core.Direction);
  public net.minecraft.world.phys.shapes.VoxelShape getOcclusionShape();
  public boolean hasLargeCollisionShape();
  public boolean useShapeForLightOcclusion();
  public int getLightEmission();
  public boolean isAir();
  public boolean ignitedByLava();
  public boolean liquid();
  public net.minecraft.world.level.material.MapColor getMapColor(net.minecraft.world.level.BlockGetter, net.minecraft.core.BlockPos);
  public net.minecraft.world.level.block.state.BlockState rotate(net.minecraft.world.level.block.Rotation);
  public net.minecraft.world.level.block.state.BlockState mirror(net.minecraft.world.level.block.Mirror);
  public net.minecraft.world.level.block.RenderShape getRenderShape();
  public boolean emissiveRendering();
  public float getShadeBrightness(net.minecraft.world.level.BlockGetter, net.minecraft.core.BlockPos);
  public boolean isRedstoneConductor(net.minecraft.world.level.BlockGetter, net.minecraft.core.BlockPos);
  public boolean isSignalSource();
  public boolean shouldRedstoneWireConnectTo(net.minecraft.world.level.BlockGetter, net.minecraft.core.BlockPos, net.minecraft.core.Direction);
  public int getOwnSignal(net.minecraft.world.level.BlockGetter, net.minecraft.core.BlockPos);
  public int getSignal(net.minecraft.world.level.BlockGetter, net.minecraft.core.BlockPos, net.minecraft.core.Direction);
  public boolean hasAnalogOutputSignal();
  public int getAnalogOutputSignal(net.minecraft.world.level.Level, net.minecraft.core.BlockPos, net.minecraft.core.Direction);
  public float getDestroySpeed(net.minecraft.world.level.BlockGetter, net.minecraft.core.BlockPos);
  public float getDestroyProgress(net.minecraft.world.entity.player.Player, net.minecraft.world.level.BlockGetter, net.minecraft.core.BlockPos);
  public int getDirectSignal(net.minecraft.world.level.BlockGetter, net.minecraft.core.BlockPos, net.minecraft.core.Direction);
  public net.minecraft.world.level.material.PushReaction getPistonPushReaction();
  public boolean isSolidRender();
  public boolean canOcclude();
  public boolean skipRendering(net.minecraft.world.level.block.state.BlockState, net.minecraft.core.Direction);
  public net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.BlockGetter, net.minecraft.core.BlockPos);
  public net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.BlockGetter, net.minecraft.core.BlockPos, net.minecraft.world.phys.shapes.CollisionContext);
  public net.minecraft.world.phys.shapes.VoxelShape getCollisionShape(net.minecraft.world.level.BlockGetter, net.minecraft.core.BlockPos);
  public net.minecraft.world.phys.shapes.VoxelShape getCollisionShape(net.minecraft.world.level.BlockGetter, net.minecraft.core.BlockPos, net.minecraft.world.phys.shapes.CollisionContext);
  public net.minecraft.world.phys.shapes.VoxelShape getEntityInsideCollisionShape(net.minecraft.world.level.BlockGetter, net.minecraft.core.BlockPos, net.minecraft.world.entity.Entity);
  public net.minecraft.world.phys.shapes.VoxelShape getBlockSupportShape(net.minecraft.world.level.BlockGetter, net.minecraft.core.BlockPos);
  public net.minecraft.world.phys.shapes.VoxelShape getVisualShape(net.minecraft.world.level.BlockGetter, net.minecraft.core.BlockPos, net.minecraft.world.phys.shapes.CollisionContext);
  public net.minecraft.world.phys.shapes.VoxelShape getInteractionShape(net.minecraft.world.level.BlockGetter, net.minecraft.core.BlockPos);
  public final boolean entityCanStandOn(net.minecraft.world.level.BlockGetter, net.minecraft.core.BlockPos, net.minecraft.world.entity.Entity);
  public final boolean entityCanStandOnFace(net.minecraft.world.level.BlockGetter, net.minecraft.core.BlockPos, net.minecraft.world.entity.Entity, net.minecraft.core.Direction);
  public net.minecraft.world.phys.Vec3 getOffset(net.minecraft.core.BlockPos);
  public boolean hasOffsetFunction();
  public boolean triggerEvent(net.minecraft.world.level.Level, net.minecraft.core.BlockPos, int, int);
  public void handleNeighborChanged(net.minecraft.world.level.Level, net.minecraft.core.BlockPos, net.minecraft.world.level.block.Block, net.minecraft.world.level.redstone.Orientation, boolean);
  public final void updateNeighbourShapes(net.minecraft.world.level.LevelAccessor, net.minecraft.core.BlockPos, int);
  public final void updateNeighbourShapes(net.minecraft.world.level.LevelAccessor, net.minecraft.core.BlockPos, int, int);
  public final void updateIndirectNeighbourShapes(net.minecraft.world.level.LevelAccessor, net.minecraft.core.BlockPos, int);
  public void updateIndirectNeighbourShapes(net.minecraft.world.level.LevelAccessor, net.minecraft.core.BlockPos, int, int);
  public void onPlace(net.minecraft.world.level.Level, net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState, boolean);
  public void affectNeighborsAfterRemoval(net.minecraft.server.level.ServerLevel, net.minecraft.core.BlockPos, boolean);
  public void onExplosionHit(net.minecraft.server.level.ServerLevel, net.minecraft.core.BlockPos, net.minecraft.world.level.Explosion, java.util.function.BiConsumer<net.minecraft.world.item.ItemStack, net.minecraft.core.BlockPos>);
  public void tick(net.minecraft.server.level.ServerLevel, net.minecraft.core.BlockPos, net.minecraft.util.RandomSource);
  public void randomTick(net.minecraft.server.level.ServerLevel, net.minecraft.core.BlockPos, net.minecraft.util.RandomSource);
  public void entityInside(net.minecraft.world.level.Level, net.minecraft.core.BlockPos, net.minecraft.world.entity.Entity, net.minecraft.world.entity.InsideBlockEffectApplier, boolean);
grep: write error: Broken pipe
### boolean
Error: class not found: boolean
### is(
Error: class not found: is(
### grep net/minecraft/world/item/BoneMealItem static
  public static final int GRASS_SPREAD_WIDTH;
  public static final int GRASS_SPREAD_HEIGHT;
  public static final int GRASS_COUNT_MULTIPLIER;
  public static boolean growCrop(net.minecraft.world.item.ItemStack, net.minecraft.world.level.Level, net.minecraft.core.BlockPos);
  public static boolean applyBonemeal(net.minecraft.world.item.ItemStack, net.minecraft.world.level.Level, net.minecraft.core.BlockPos, net.minecraft.world.entity.player.Player);
  public static boolean growWaterPlant(net.minecraft.world.item.ItemStack, net.minecraft.world.level.Level, net.minecraft.core.BlockPos, net.minecraft.core.Direction);
  public static void addGrowthParticles(net.minecraft.world.level.LevelAccessor, net.minecraft.core.BlockPos, int);
  private static boolean lambda$growWaterPlant$2(net.minecraft.world.level.block.state.BlockBehaviour$BlockStateBase);
  private static net.minecraft.world.level.block.state.BlockState lambda$growWaterPlant$1(net.minecraft.core.Holder);
  private static net.minecraft.world.level.block.state.BlockState lambda$growWaterPlant$0(net.minecraft.core.Holder);
### grep net/minecraft/world/level/block/SaplingBlock public|protected
public class net.minecraft.world.level.block.SaplingBlock extends net.minecraft.world.level.block.VegetationBlock implements net.minecraft.world.level.block.BonemealableBlock {
  public static final net.minecraft.world.level.block.state.properties.IntegerProperty STAGE;
  public static final int BRIGHTNESS_FOR_SAPLING_GROWTH;
  public static final int TICK_CHANCE_FOR_SAPLING_GROWTH;
  protected final net.minecraft.world.level.block.grower.TreeGrower treeGrower;
  public net.minecraft.world.level.block.SaplingBlock(net.minecraft.world.level.block.grower.TreeGrower, net.minecraft.world.level.block.state.BlockBehaviour$Properties);
  protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.BlockGetter, net.minecraft.core.BlockPos, net.minecraft.world.phys.shapes.CollisionContext);
  protected void randomTick(net.minecraft.world.level.block.state.BlockState, net.minecraft.server.level.ServerLevel, net.minecraft.core.BlockPos, net.minecraft.util.RandomSource);
  public void advanceTree(net.minecraft.server.level.ServerLevel, net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState, net.minecraft.util.RandomSource);
  public boolean isValidBonemealTarget(net.minecraft.world.level.LevelReader, net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.block.BonemealSource);
  public boolean isBonemealSuccess(net.minecraft.world.level.Level, net.minecraft.util.RandomSource, net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.block.BonemealSource);
  public void performBonemeal(net.minecraft.server.level.ServerLevel, net.minecraft.util.RandomSource, net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState, net.minecraft.world.level.block.BonemealSource);
  protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition$Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState>);
### mfull net/minecraft/world/level/block/ChorusFlowerBlock placeDeadFlower
  private void placeDeadFlower(net.minecraft.world.level.Level, net.minecraft.core.BlockPos);
    Code:
         0: aload_1
         1: aload_2
         2: aload_0
         3: invokevirtual #237                // Method defaultBlockState:()Lnet/minecraft/world/level/block/state/BlockState;
         6: getstatic     #48                 // Field AGE:Lnet/minecraft/world/level/block/state/properties/IntegerProperty;
         9: iconst_5
        10: invokestatic  #54                 // Method java/lang/Integer.valueOf:(I)Ljava/lang/Integer;
        13: invokevirtual #58                 // Method net/minecraft/world/level/block/state/BlockState.setValue:(Lnet/minecraft/world/level/block/state/properties/Property;Ljava/lang/Comparable;)Ljava/lang/Object;
        16: checkcast     #46                 // class net/minecraft/world/level/block/state/BlockState
        19: iconst_2
        20: invokevirtual #240                // Method net/minecraft/world/level/Level.setBlock:(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z
        23: pop
        24: aload_1
        25: sipush        1034
        28: aload_2
        29: iconst_0
        30: invokevirtual #244                // Method net/minecraft/world/level/Level.levelEvent:(ILnet/minecraft/core/BlockPos;I)V
        33: return
### grep net/minecraft/client/resources/model/geometry/BakedQuad public
public final class net.minecraft.client.resources.model.geometry.BakedQuad extends java.lang.Record {
  public static final int VERTEX_COUNT;
  public static final int FLAG_TRANSLUCENT;
  public static final int FLAG_ANIMATED;
  public net.minecraft.client.resources.model.geometry.BakedQuad(org.joml.Vector3fc, org.joml.Vector3fc, org.joml.Vector3fc, org.joml.Vector3fc, long, long, long, long, net.minecraft.core.Direction, net.minecraft.client.resources.model.geometry.BakedQuad$MaterialInfo);
  public net.minecraft.client.resources.model.geometry.BakedQuad(org.joml.Vector3fc, org.joml.Vector3fc, org.joml.Vector3fc, org.joml.Vector3fc, long, long, long, long, net.minecraft.core.Direction, net.minecraft.client.resources.model.geometry.BakedQuad$MaterialInfo, net.neoforged.neoforge.client.model.quad.BakedNormals, net.neoforged.neoforge.client.model.quad.BakedColors);
  public org.joml.Vector3fc position(int);
  public long packedUV(int);
  public final java.lang.String toString();
  public final int hashCode();
  public final boolean equals(java.lang.Object);
  public org.joml.Vector3fc position0();
  public org.joml.Vector3fc position1();
  public org.joml.Vector3fc position2();
  public org.joml.Vector3fc position3();
  public long packedUV0();
  public long packedUV1();
  public long packedUV2();
  public long packedUV3();
  public net.minecraft.core.Direction direction();
  public net.minecraft.client.resources.model.geometry.BakedQuad$MaterialInfo materialInfo();
  public net.neoforged.neoforge.client.model.quad.BakedNormals bakedNormals();
  public net.neoforged.neoforge.client.model.quad.BakedColors bakedColors();
### grep net/caffeinemc/mods/sodium/client/render/chunk/compile/pipeline/BlockRenderer bufferQuad|renderModel|private|protected
  private final net.caffeinemc.mods.sodium.client.model.color.ColorProviderRegistry colorProviderRegistry;
  private final int[] vertexColors;
  private final net.caffeinemc.mods.sodium.client.render.chunk.vertex.format.ChunkVertexEncoder$Vertex[] vertices;
  private net.caffeinemc.mods.sodium.client.render.chunk.compile.ChunkBuildBuffers buffers;
  private final org.joml.Vector3f posOffset;
  private final net.minecraft.core.BlockPos$MutableBlockPos scratchPos;
  private net.caffeinemc.mods.sodium.client.model.color.ColorProvider<net.minecraft.world.level.block.state.BlockState> colorProvider;
  private net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.TranslucentGeometryCollector collector;
  private final boolean cutoutLeaves;
  private final net.caffeinemc.mods.sodium.client.model.color.ColorProvider<net.minecraft.world.level.block.state.BlockState> mutableColorProvider;
  public void renderModel(net.minecraft.client.renderer.block.dispatch.BlockStateModel, net.minecraft.world.level.block.state.BlockState, net.minecraft.core.BlockPos, net.minecraft.core.BlockPos);
  protected void processQuad(net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl);
  private void tintQuad(net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl);
  private void bufferQuad(net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl, float[], net.caffeinemc.mods.sodium.client.render.chunk.terrain.material.Material);
### grep net/caffeinemc/mods/sodium/client/render/model/MutableQuadViewImpl public
public abstract class net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl extends net.caffeinemc.mods.sodium.client.render.model.QuadViewImpl implements net.caffeinemc.mods.sodium.client.render.helper.ListStorage {
  public net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl();
  public java.util.List<net.minecraft.client.renderer.block.dispatch.BlockStateModelPart> clearAndGet();
  public net.minecraft.client.renderer.texture.TextureAtlasSprite cachedSprite();
  public void cachedSprite(net.minecraft.client.renderer.texture.TextureAtlasSprite);
  public net.minecraft.client.renderer.texture.TextureAtlasSprite sprite(net.caffeinemc.mods.sodium.client.render.texture.SodiumSpriteFinder);
  public void clear();
  public void load();
  public net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl setPos(int, float, float, float);
  public net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl setColor(int, int);
  public net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl setUV(int, float, float);
  public net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl spriteBake(net.minecraft.client.renderer.texture.TextureAtlasSprite, int);
  public net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl setLight(int, int);
  public net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl setNormal(int, float, float, float);
  public final void populateMissingNormals();
  public final net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl setCullFace(net.minecraft.core.Direction);
  public final net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl setNominalFace(net.minecraft.core.Direction);
  public net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl setRenderType(net.minecraft.client.renderer.chunk.ChunkSectionLayer);
  public net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl setEmissive(boolean);
  public net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl setShadeDirectionOverride(net.minecraft.core.Direction);
  public net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl setAmbientOcclusion(net.minecraft.util.TriState);
  public net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl setGlint(net.minecraft.client.renderer.item.ItemStackRenderState$FoilType);
  public net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl setShadeMode(net.caffeinemc.mods.sodium.client.render.model.SodiumShadeMode);
  public final net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl setTintIndex(int);
  public final net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl setQuadAtlas(net.caffeinemc.mods.sodium.client.render.model.SodiumQuadAtlas);
  public final net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl setTag(int);
  public net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl copyFrom(net.caffeinemc.mods.sodium.client.render.model.QuadViewImpl);
  public final net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl fromBakedQuad(net.minecraft.client.resources.model.geometry.BakedQuad);
  public abstract void emitDirectly();
  public net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl translate(float, float, float);
  public net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl setItemRenderType(net.minecraft.client.renderer.rendertype.RenderType);
  public net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl setItemGlintRenderType(net.minecraft.client.renderer.rendertype.RenderType);
  public net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl setItemGlintSpecialRenderType(net.minecraft.client.renderer.rendertype.RenderType);
  public net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl setAnimated(boolean);
### .*[Ff]ace|lightFace|cullFace
Error: class not found: .*[Ff]ace|lightFace|cullFace
### grep net/caffeinemc/mods/sodium/client/render/model/QuadViewImpl Face|face
  protected net.minecraft.core.Direction nominalFace;
  protected final org.joml.Vector3f faceNormal;
  public final net.minecraft.core.Direction getCullFace();
  public final net.caffeinemc.mods.sodium.client.model.quad.properties.ModelQuadFacing normalFace();
  public final net.minecraft.core.Direction getNominalFace();
  public final int packedFaceNormal();
  public final org.joml.Vector3f faceNormal();
  public int sodium$getFaceNormal();
  public net.minecraft.core.Direction sodium$getLightFace();
### mfull net/caffeinemc/mods/sodium/client/render/chunk/compile/pipeline/BlockRenderer processQuad
  protected void processQuad(net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl);
    Code:
         0: aload_1
         1: invokevirtual #222                // Method net/caffeinemc/mods/sodium/client/render/model/MutableQuadViewImpl.ambientOcclusion:()Lnet/minecraft/util/TriState;
         4: astore_2
         5: aload_1
         6: invokevirtual #228                // Method net/caffeinemc/mods/sodium/client/render/model/MutableQuadViewImpl.getShadeMode:()Lnet/caffeinemc/mods/sodium/client/render/model/SodiumShadeMode;
         9: astore_3
        10: aload_2
        11: getstatic     #232                // Field net/minecraft/util/TriState.DEFAULT:Lnet/minecraft/util/TriState;
        14: if_acmpne     26
        17: aload_0
        18: getfield      #238                // Field defaultLightMode:Lnet/caffeinemc/mods/sodium/client/model/light/LightMode;
        21: astore        4
        23: goto          51
        26: aload_0
        27: getfield      #242                // Field useAmbientOcclusion:Z
        30: ifeq          46
        33: aload_2
        34: getstatic     #245                // Field net/minecraft/util/TriState.FALSE:Lnet/minecraft/util/TriState;
        37: if_acmpeq     46
        40: getstatic     #248                // Field net/caffeinemc/mods/sodium/client/model/light/LightMode.SMOOTH:Lnet/caffeinemc/mods/sodium/client/model/light/LightMode;
        43: goto          49
        46: getstatic     #253                // Field net/caffeinemc/mods/sodium/client/model/light/LightMode.FLAT:Lnet/caffeinemc/mods/sodium/client/model/light/LightMode;
        49: astore        4
        51: aload_1
        52: invokevirtual #256                // Method net/caffeinemc/mods/sodium/client/render/model/MutableQuadViewImpl.emissive:()Z
        55: istore        5
        57: aload_1
        58: invokevirtual #259                // Method net/caffeinemc/mods/sodium/client/render/model/MutableQuadViewImpl.getRenderType:()Lnet/minecraft/client/renderer/chunk/ChunkSectionLayer;
        61: astore        6
        63: aload_0
        64: getfield      #199                // Field forceOpaque:Z
        67: ifeq          76
        70: getstatic     #263                // Field net/minecraft/client/renderer/chunk/ChunkSectionLayer.SOLID:Lnet/minecraft/client/renderer/chunk/ChunkSectionLayer;
        73: goto          78
        76: aload         6
        78: invokestatic  #269                // Method net/caffeinemc/mods/sodium/client/render/chunk/terrain/material/DefaultMaterials.forChunkLayer:(Lnet/minecraft/client/renderer/chunk/ChunkSectionLayer;)Lnet/caffeinemc/mods/sodium/client/render/chunk/terrain/material/Material;
        81: astore        7
        83: aload_0
        84: aload_1
        85: invokevirtual #275                // Method tintQuad:(Lnet/caffeinemc/mods/sodium/client/render/model/MutableQuadViewImpl;)V
        88: aload_0
        89: aload_1
        90: aload         4
        92: iload         5
        94: aload_3
        95: invokevirtual #279                // Method shadeQuad:(Lnet/caffeinemc/mods/sodium/client/render/model/MutableQuadViewImpl;Lnet/caffeinemc/mods/sodium/client/model/light/LightMode;ZLnet/caffeinemc/mods/sodium/client/render/model/SodiumShadeMode;)V
        98: aload_0
        99: aload_1
       100: aload_0
       101: getfield      #283                // Field quadLightData:Lnet/caffeinemc/mods/sodium/client/model/light/data/QuadLightData;
       104: getfield      #287                // Field net/caffeinemc/mods/sodium/client/model/light/data/QuadLightData.br:[F
       107: aload         7
       109: invokevirtual #293                // Method bufferQuad:(Lnet/caffeinemc/mods/sodium/client/render/model/MutableQuadViewImpl;[FLnet/caffeinemc/mods/sodium/client/render/chunk/terrain/material/Material;)V
       112: return
