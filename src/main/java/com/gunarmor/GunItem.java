package com.gunarmor;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.FireballEntity;
import net.minecraft.item.*;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.fml.RegistryObject;

import java.util.*;

public class GunItem extends Item {
    private final float damage, spread, recoil;
    private final int delay, pellets, type; // type: 0 bullet, 1 rocket, 2 flame
    private final boolean auto;
    private final RegistryObject<Item> ammo;

    public GunItem(Properties p, float damage, int delay, int pellets, float spread, float recoil,
                   boolean auto, RegistryObject<Item> ammo, int type) {
        super(p);
        this.damage = damage; this.delay = delay; this.pellets = pellets; this.spread = spread;
        this.recoil = recoil; this.auto = auto; this.ammo = ammo; this.type = type;
    }

    public static boolean has(ItemStack gun, String part) {
        return gun.hasTag() && gun.getTag().getBoolean(part);
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack gun = player.getItemInHand(hand);
        ItemStack off = player.getOffhandItem();
        // sneak + right-click with an attachment in the off hand to fit it
        String part = off.getItem() == ModItems.SILENCER.get() ? "silencer"
                : off.getItem() == ModItems.SCOPE.get() ? "scope" : null;
        if (type == 0 && player.isShiftKeyDown() && part != null && !has(gun, part)) {
            gun.getOrCreateTag().putBoolean(part, true);
            if (!player.abilities.instabuild) off.shrink(1);
            return ActionResult.success(gun);
        }
        if (auto) {
            player.startUsingItem(hand);
            return ActionResult.consume(gun);
        }
        fire(world, player, gun);
        player.getCooldowns().addCooldown(this, delay);
        return ActionResult.consume(gun);
    }

    @Override
    public int getUseDuration(ItemStack stack) { return 72000; }

    @Override
    public void onUseTick(World world, LivingEntity user, ItemStack gun, int remaining) {
        if (auto && user instanceof PlayerEntity && (72000 - remaining) % delay == 0) {
            fire(world, (PlayerEntity) user, gun);
        }
    }

    private boolean takeAmmo(World world, PlayerEntity player) {
        if (player.abilities.instabuild) return true;
        for (int i = 0; i < player.inventory.getContainerSize(); i++) {
            ItemStack s = player.inventory.getItem(i);
            if (s.getItem() == ammo.get()) {
                if (!world.isClientSide) s.shrink(1);
                return true;
            }
        }
        return false;
    }

    private void fire(World world, PlayerEntity player, ItemStack gun) {
        if (!takeAmmo(world, player)) return;
        if (world.isClientSide) {
            player.xRot -= recoil;
            return;
        }
        ServerWorld server = (ServerWorld) world;
        Vector3d look = player.getLookAngle();
        Vector3d eye = player.getEyePosition(1.0F);
        boolean quiet = has(gun, "silencer");

        if (type == 1) {
            FireballEntity rocket = new FireballEntity(world, player, look.x, look.y, look.z);
            rocket.explosionPower = 3;
            rocket.setPos(eye.x + look.x * 1.5, eye.y + look.y * 1.5, eye.z + look.z * 1.5);
            world.addFreshEntity(rocket);
        } else if (type == 2) {
            for (int i = 1; i <= 6; i++) {
                server.sendParticles(ParticleTypes.FLAME, eye.x + look.x * i, eye.y - 0.3 + look.y * i,
                        eye.z + look.z * i, 6, i * 0.08, i * 0.08, i * 0.08, 0.01);
            }
            for (LivingEntity e : world.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(6))) {
                Vector3d to = e.getBoundingBox().getCenter().subtract(eye);
                if (e != player && to.length() < 7 && to.normalize().dot(look) > 0.85 && player.canSee(e)) {
                    e.setSecondsOnFire(4);
                    e.hurt(DamageSource.playerAttack(player), damage);
                }
            }
        } else {
            float s = has(gun, "scope") ? spread * 0.4F : spread;
            Map<LivingEntity, Float> hits = new HashMap<>();
            for (int i = 0; i < pellets; i++) shoot(server, player, eye, look.add(
                    random.nextGaussian() * s, random.nextGaussian() * s, random.nextGaussian() * s).normalize(), hits);
            hits.forEach((e, d) -> {
                e.invulnerableTime = 0;
                e.hurt(DamageSource.playerAttack(player), d);
            });
        }
        if (!quiet) {
            server.sendParticles(ParticleTypes.SMOKE, eye.x + look.x, eye.y - 0.2 + look.y, eye.z + look.z,
                    4, 0.03, 0.03, 0.03, 0.01);
        }
        SoundEvent sound = type == 2 ? SoundEvents.BLAZE_SHOOT : SoundEvents.GENERIC_EXPLODE;
        world.playSound(null, player.getX(), player.getY(), player.getZ(), sound,
                SoundCategory.PLAYERS, quiet ? 0.08F : 0.6F, type == 0 ? 1.8F : 1.0F);
    }

    private void shoot(ServerWorld world, PlayerEntity player, Vector3d start, Vector3d dir,
                       Map<LivingEntity, Float> hits) {
        Vector3d end = start.add(dir.scale(80));
        end = world.clip(new RayTraceContext(start, end, RayTraceContext.BlockMode.COLLIDER,
                RayTraceContext.FluidMode.NONE, player)).getLocation();
        LivingEntity target = null;
        double best = start.distanceToSqr(end);
        for (LivingEntity e : world.getEntitiesOfClass(LivingEntity.class, new AxisAlignedBB(start, end).inflate(1))) {
            if (e == player || !e.isAlive()) continue;
            Optional<Vector3d> hit = e.getBoundingBox().inflate(0.2).clip(start, end);
            if (hit.isPresent() && start.distanceToSqr(hit.get()) < best) {
                best = start.distanceToSqr(hit.get());
                target = e;
            }
        }
        if (target != null) hits.merge(target, damage, Float::sum);
        Vector3d stop = start.add(dir.scale(Math.sqrt(best)));
        world.sendParticles(ParticleTypes.CRIT, stop.x, stop.y, stop.z, 3, 0.05, 0.05, 0.05, 0.05);
    }
}
