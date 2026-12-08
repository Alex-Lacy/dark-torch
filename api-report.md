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
