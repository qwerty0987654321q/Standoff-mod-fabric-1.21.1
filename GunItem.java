package dev.standoff;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

import java.util.List;

public class GunItem extends Item {
    private static final float HEADSHOT_MULT = 2.5f;
    private static final int RELOAD_TICKS = 40;

    private final float damage;
    private final int delay;
    private final boolean auto;
    private final float spread;
    private final double range;

    public GunItem(Settings settings, float damage, int delay, boolean auto, float spread, double range) {
        super(settings);
        this.damage = damage;
        this.delay = delay;
        this.auto = auto;
        this.spread = spread;
        this.range = range;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);

        // Shift + ПКМ = перезарядка
        if (player.isSneaking()) {
            reload(world, player, stack);
            return TypedActionResult.consume(stack);
        }
        if (player.getItemCooldownManager().isCoolingDown(this)) {
            return TypedActionResult.fail(stack);
        }
        if (auto) {
            player.setCurrentHand(hand); // зажатие ПКМ = автоогонь
            return TypedActionResult.consume(stack);
        }
        shoot(world, player, stack);
        if (!world.isClient) player.getItemCooldownManager().set(this, delay);
        return TypedActionResult.consume(stack);
    }

    @Override
    public void usageTick(World world, LivingEntity user, ItemStack stack, int remainingUseTicks) {
        if (world.isClient || !(user instanceof PlayerEntity player)) return;
        int used = getMaxUseTime(stack, user) - remainingUseTicks;
        if (used % delay == 0 && !shoot(world, player, stack)) {
            user.stopUsingItem();
        }
    }

    @Override
    public int getMaxUseTime(ItemStack stack, LivingEntity user) {
        return 72000;
    }

    @Override
    public UseAction getUseAction(ItemStack stack) {
        return UseAction.NONE;
    }

    private boolean shoot(World world, PlayerEntity player, ItemStack stack) {
        if (world.isClient) return true;
        ServerWorld sw = (ServerWorld) world;

        if (stack.getMaxDamage() - stack.getDamage() <= 0) {
            world.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_DISPENSER_FAIL,
                    SoundCategory.PLAYERS, 1f, 1.6f);
            player.sendMessage(Text.literal("Магазин пуст! Shift + ПКМ — перезарядка"), true);
            return false;
        }
        stack.setDamage(stack.getDamage() + 1);

        Random rnd = world.random;
        Vec3d start = player.getEyePos();
        Vec3d dir = player.getRotationVec(1f).add(
                (rnd.nextDouble() - 0.5) * 2 * spread,
                (rnd.nextDouble() - 0.5) * 2 * spread,
                (rnd.nextDouble() - 0.5) * 2 * spread).normalize();
        Vec3d end = start.add(dir.multiply(range));

        // Ограничиваем луч первым блоком
        BlockHitResult blockHit = world.raycast(new RaycastContext(start, end,
                RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, player));
        double maxDist = blockHit.getType() == HitResult.Type.MISS
                ? range : blockHit.getPos().distanceTo(start);
        Vec3d limited = start.add(dir.multiply(maxDist));

        Box box = player.getBoundingBox().stretch(dir.multiply(maxDist)).expand(1.0);
        EntityHitResult hit = ProjectileUtil.raycast(player, start, limited, box,
                e -> !e.isSpectator() && e.canHit() && e != player, maxDist * maxDist);

        double tracerLen = maxDist;
        if (hit != null) {
            tracerLen = hit.getPos().distanceTo(start);
            if (hit.getEntity() instanceof LivingEntity target) {
                boolean head = hit.getPos().y >= target.getEyeY() - 0.2;
                float dmg = head ? damage * HEADSHOT_MULT : damage;
                target.timeUntilRegen = 0; // чтобы автоматический огонь наносил урон каждый выстрел
                target.damage(world.getDamageSources().playerAttack(player), dmg);
                if (head) {
                    player.sendMessage(Text.literal("ХЕДШОТ!").formatted(Formatting.RED, Formatting.BOLD), true);
                    sw.spawnParticles(ParticleTypes.CRIT, hit.getPos().x, hit.getPos().y, hit.getPos().z,
                            8, 0.1, 0.1, 0.1, 0.2);
                }
            }
        }

        // Трассер
        for (double d = 1.5; d < tracerLen; d += 1.5) {
            Vec3d p = start.add(dir.multiply(d));
            sw.spawnParticles(ParticleTypes.SMOKE, p.x, p.y, p.z, 1, 0, 0, 0, 0);
        }
        sw.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_FIREWORK_ROCKET_BLAST,
                SoundCategory.PLAYERS, 1.2f, damage >= 15 ? 0.6f : 1.5f);
        return true;
    }

    private void reload(World world, PlayerEntity player, ItemStack stack) {
        if (world.isClient || stack.getDamage() == 0) return;
        if (player.getItemCooldownManager().isCoolingDown(this)) return;

        boolean ok = player.isCreative();
        if (!ok) {
            for (int i = 0; i < player.getInventory().size(); i++) {
                ItemStack s = player.getInventory().getStack(i);
                if (s.isOf(ModItems.MAGAZINE)) {
                    s.decrement(1);
                    ok = true;
                    break;
                }
            }
        }
        if (ok) {
            stack.setDamage(0);
            player.getItemCooldownManager().set(this, RELOAD_TICKS);
            world.playSound(null, player.getBlockPos(), SoundEvents.ITEM_CROSSBOW_LOADING_END.value(),
                    SoundCategory.PLAYERS, 1f, 1f);
            player.sendMessage(Text.literal("Перезарядка..."), true);
        } else {
            player.sendMessage(Text.literal("Нет магазинов!").formatted(Formatting.RED), true);
        }
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        int ammo = stack.getMaxDamage() - stack.getDamage();
        tooltip.add(Text.literal("Патроны: " + ammo + "/" + stack.getMaxDamage()).formatted(Formatting.GRAY));
        tooltip.add(Text.literal("Урон: " + damage + (auto ? " (авто)" : "")).formatted(Formatting.DARK_GRAY));
        tooltip.add(Text.literal("Shift + ПКМ — перезарядка").formatted(Formatting.DARK_GRAY));
    }
}
